import argparse
import json
from pathlib import Path


LAYOUT_FIELDS = (
    "layoutMode",
    "layoutWrap",
    "layoutPositioning",
    "layoutSizingHorizontal",
    "layoutSizingVertical",
    "layoutAlign",
    "layoutGrow",
    "primaryAxisSizingMode",
    "counterAxisSizingMode",
    "primaryAxisAlignItems",
    "counterAxisAlignItems",
    "counterAxisAlignContent",
    "itemSpacing",
    "counterAxisSpacing",
    "paddingTop",
    "paddingRight",
    "paddingBottom",
    "paddingLeft",
    "minWidth",
    "maxWidth",
    "minHeight",
    "maxHeight",
    "clipsContent",
    "constraints",
)

APPEARANCE_FIELDS = (
    "fills",
    "strokes",
    "strokeWeight",
    "strokeAlign",
    "effects",
    "opacity",
    "cornerRadius",
    "rectangleCornerRadii",
    "fillGeometry",
    "strokeGeometry",
)


def select_fields(source, fields):
    return {field: source[field] for field in fields if field in source}


def normalize_node(node, origin):
    result = select_fields(node, ("id", "name", "type", "boundVariables"))
    result["visible"] = node.get("visible", True)

    bounds = node.get("absoluteBoundingBox")
    if bounds is not None:
        result["bounds"] = {
            "x": bounds["x"] - origin["x"],
            "y": bounds["y"] - origin["y"],
            "width": bounds["width"],
            "height": bounds["height"],
        }

    result["layout"] = select_fields(node, LAYOUT_FIELDS)
    result["appearance"] = select_fields(node, APPEARANCE_FIELDS)

    if node["type"] == "TEXT":
        result["text"] = select_fields(
            node, ("characters", "style", "characterStyleOverrides", "styleOverrideTable")
        )

    if node["type"] == "INSTANCE":
        result["instance"] = select_fields(node, ("componentId", "componentProperties"))

    if "children" in node:
        result["children"] = [normalize_node(child, origin) for child in node["children"]]

    return result


def normalize(data, node_id):
    entry = data["nodes"].get(node_id)
    if entry is None:
        raise ValueError(f"The Figma response does not contain node {node_id}.")
    frame = entry["document"]
    if frame["type"] != "FRAME":
        raise ValueError(f"Expected a frame at Figma node {node_id}.")

    return {
        "schemaVersion": 1,
        "source": select_fields(data, ("version", "lastModified")),
        "frame": normalize_node(frame, frame["absoluteBoundingBox"]),
        "components": {
            key: select_fields(value, ("key", "name", "componentSetId"))
            for key, value in entry.get("components", {}).items()
        },
        "componentSets": {
            key: select_fields(value, ("key", "name"))
            for key, value in entry.get("componentSets", {}).items()
        },
    }


def component_argument(node, rule, design):
    for name in rule["path"]:
        matches = [
            child for child in node.get("children", [])
            if child["name"] == name and child["visible"]
        ]
        if len(matches) != 1:
            raise ValueError(f"expected one visible layer named {name!r}")
        node = matches[0]
    if "variantProperty" not in rule:
        return node["text"]["characters"]

    instance = node["instance"]
    component = design["components"][instance["componentId"]]
    component_set = design["componentSets"][component["componentSetId"]]
    if component_set["key"] != rule["componentSetKey"]:
        raise ValueError("variant belongs to a different component set")
    variant = instance["componentProperties"][rule["variantProperty"]]["value"]
    return rule["values"][variant]


def make_plan(design, reference):
    warnings = []

    def warn(node, message):
        warnings.append({"nodeId": node["id"], "nodeName": node["name"], "message": message})

    def property_value(node, path, value, variable_id=None):
        result = {"value": value}
        token = reference["properties"].get(node["id"], {}).get(path)
        if variable_id:
            result["variableId"] = variable_id
            token = reference["variables"].get(variable_id)
            if not token:
                warn(node, f"No Android token mapping for {variable_id} at {path}.")
        if token:
            result["token"] = token
        return result

    def visit(node):
        result = select_fields(node, ("id", "name", "type", "bounds"))
        layout = node["layout"]
        aliases = node.get("boundVariables", {})
        result["layout"] = {
            field: property_value(node, f"layout.{field}", value, aliases.get(field, {}).get("id"))
            for field, value in layout.items()
        }
        result["appearance"] = {}
        for field, value in node["appearance"].items():
            if field == "fills":
                fills = []
                for paint in value:
                    if paint.get("visible", True):
                        alias = paint.get("boundVariables", {}).get("color", {}).get("id")
                        fills.append(property_value(node, "appearance.fills", paint, alias))
                if fills:
                    result["appearance"][field] = fills
            elif value != []:
                result["appearance"][field] = property_value(node, f"appearance.{field}", value)

        hint = {"VERTICAL": "Column", "HORIZONTAL": "Row"}.get(layout.get("layoutMode"))
        if hint:
            result["layoutHint"] = hint
        if "text" in node:
            text = node["text"]
            style = text.get("style", {})
            result["text"] = text["characters"]
            matches = [
                rule["token"] for rule in reference["typography"]
                if all(style.get(field) == value for field, value in rule.items() if field != "token")
            ]
            if len(matches) == 1 and not text.get("styleOverrideTable"):
                result["typography"] = matches[0]
            else:
                result["textStyle"] = style
                warn(node, "Typography requires manual review.")

        if "instance" in node:
            component = design["components"].get(node["instance"].get("componentId"), {})
            rule = reference["components"].get(component.get("key"))
            if rule is not None:
                try:
                    arguments = {
                        name: component_argument(node, argument, design)
                        for name, argument in rule["arguments"].items()
                    }
                except (KeyError, ValueError) as error:
                    warn(node, f"Cannot resolve {rule['composable']} arguments: {error}.")
                else:
                    result["componentCall"] = {
                        **select_fields(rule, ("composable", "source", "callbacks")),
                        "arguments": arguments,
                    }
                    return result
            else:
                warn(node, f"No reusable Compose mapping for {component.get('name', node['name'])}.")
        if node["type"] == "VECTOR":
            warn(node, "Resolve this icon from the Android project or the design reference.")
        if "children" in node:
            result["children"] = [visit(child) for child in node["children"] if child["visible"]]
        return result

    return {
        "schemaVersion": 1,
        "source": design["source"],
        "screen": visit(design["frame"]),
        "warnings": warnings,
    }


def main():
    parser = argparse.ArgumentParser(description="Normalize a saved Figma node response offline.")
    parser.add_argument("input", type=Path, help="Raw Figma REST response")
    parser.add_argument("--node-id", default="1:59", help="Frame ID (default: %(default)s)")
    parser.add_argument("--reference-map", type=Path, help="Build an implementation plan using this Android reference map")
    parser.add_argument(
        "--output",
        type=Path,
        help="Output path. Defaults to the normalized JSON or implementation plan under artifacts/",
    )
    args = parser.parse_args()

    kind = "implementation-plan" if args.reference_map else "normalized"
    output_path = args.output or Path(f"artifacts/notification-screen.{kind}.json")
    inputs = [args.input, args.reference_map] if args.reference_map else [args.input]
    if any(source.resolve() == output_path.resolve() for source in inputs):
        parser.error("Input and output must be different files.")

    try:
        normalized = normalize(json.loads(args.input.read_bytes()), args.node_id)
        result = normalized
        if args.reference_map:
            result = make_plan(normalized, json.loads(args.reference_map.read_bytes()))
        output = json.dumps(result, indent=2, ensure_ascii=False, allow_nan=False)
        output_path.parent.mkdir(parents=True, exist_ok=True)
        output_path.write_text(output + "\n", encoding="utf-8")
    except (OSError, ValueError, KeyError, TypeError, AttributeError) as error:
        parser.error(str(error))

    print(f"Wrote {kind} for {normalized['frame']['name']} ({args.node_id}) to {output_path}")


if __name__ == "__main__":
    main()

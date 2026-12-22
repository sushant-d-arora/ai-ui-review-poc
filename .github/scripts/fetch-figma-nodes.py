import http.client
import json
import os
import sys
from contextlib import closing
from pathlib import Path
from tempfile import NamedTemporaryFile
from urllib.parse import urlencode


# NotificationScreen, from the Figma link to the selected frame.
FILE_KEY = "RUmozEDocpCBeJUyADLeBN"
NODE_ID = "1:59"
FRAME_NAME = "NotificationScreen"
ARTIFACTS = Path(__file__).resolve().parents[2] / "artifacts"
OUTPUT = ARTIFACTS / "figma-nodes.json"
FALLBACK = ARTIFACTS / "figma-nodes.fallback.json"


def fetch_nodes(token):
    if not token:
        raise ValueError("FIGMA_TOKEN is missing.")

    query = urlencode({"ids": NODE_ID})
    path = f"/v1/files/{FILE_KEY}/nodes?{query}"
    print(f"Requesting {FRAME_NAME} ({NODE_ID}) from api.figma.com.")
    with closing(http.client.HTTPSConnection("api.figma.com", timeout=45)) as connection:
        connection.request("GET", path, headers={"X-Figma-Token": token})
        response = connection.getresponse()
        print(f"Figma HTTP status: {response.status}")
        if response.status != 200:
            for name in (
                "Retry-After",
                "X-Figma-Plan-Tier",
                "X-Figma-Rate-Limit-Type",
                "X-Figma-Upgrade-Link",
                "Date",
            ):
                value = response.getheader(name)
                if value is not None:
                    print(f"Figma response header {name}: {value!r}")
            raise ValueError(f"Figma returned HTTP {response.status}.")
        return response.read()


def validate_nodes(data):
    try:
        frame = json.loads(data)["nodes"][NODE_ID]["document"]
    except (KeyError, TypeError, ValueError):
        raise ValueError(f"Expected Figma JSON with a document for node {NODE_ID}.") from None

    if (
        not isinstance(frame, dict)
        or frame.get("id") != NODE_ID
        or frame.get("name") != FRAME_NAME
        or frame.get("type") != "FRAME"
        or not isinstance(frame.get("children"), list)
        or not frame["children"]
    ):
        raise ValueError(f"Expected a populated {FRAME_NAME} frame at node {NODE_ID}.")
    return len(frame["children"])


def save_nodes(data):
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    with NamedTemporaryFile(dir=OUTPUT.parent, delete=False) as temporary:
        temp_path = Path(temporary.name)
        try:
            temporary.write(data)
            temporary.close()
            temp_path.replace(OUTPUT)
        finally:
            temp_path.unlink(missing_ok=True)


def main():
    try:
        data = fetch_nodes(os.environ.get("FIGMA_TOKEN"))
        child_count = validate_nodes(data)
        source = "Figma REST API"
    except (OSError, http.client.HTTPException, ValueError) as error:
        print(f"Figma fetch failed: {error}", file=sys.stderr)
        source = f"fallback {FALLBACK.relative_to(ARTIFACTS.parent)}"
        print(f"Checking {source}.")
        try:
            data = FALLBACK.read_bytes()
            child_count = validate_nodes(data)
        except (OSError, ValueError) as fallback_error:
            print(f"Could not use {source}: {fallback_error}", file=sys.stderr)
            return 1

    save_nodes(data)
    print(f"{FRAME_NAME} ({NODE_ID}): {child_count} direct children from {source}.")
    print(f"Saved {len(data)} bytes to {OUTPUT.relative_to(ARTIFACTS.parent)}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())

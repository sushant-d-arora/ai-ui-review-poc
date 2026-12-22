# ai-ui-review-poc
Compare PR screenshots with Figma designs using AI

## NotificationScreen reference export

The **Fetch Figma nodes** workflow runs on opened, edited, and synchronized PRs from the repository owner. It uses the `FIGMA_TOKEN` Actions secret with `file_content:read` access to make one request for `NotificationScreen` (node `1:59`). In the Actions run, **Fetch and validate NotificationScreen JSON** shows the HTTP status, any available rate-limit details on errors, and the source of the saved file. **Print NotificationScreen JSON** shows the complete formatted JSON. The `notification-screen-reference` artifact contains the original JSON bytes.

To seed the fallback, download and unzip a successful run's artifact, then commit its `figma-nodes.json` as `artifacts/figma-nodes.fallback.json`. If a future fetch fails, the script validates that file and uses it as the run's `figma-nodes.json`. Export the selected frame from Figma Desktop at `1×` and add it as `artifacts/reference.png` to include it in the same artifact.

For a local run, set `FIGMA_TOKEN` in your environment and run `python3 .github/scripts/fetch-figma-nodes.py`. Open `artifacts/figma-nodes.json` to inspect or copy the full response.

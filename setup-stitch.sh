#!/bin/bash
# Stitch MCP Setup Script for JSF Showcase
# Usage: source setup-stitch.sh

# Check if .env exists
if [ ! -f .env ]; then
    echo "Creating .env from template..."
    cp .env.template .env
    echo "Please edit .env and add your STITCH_API_KEY from https://stitch.withgoogle.com/settings/api-keys"
    return 1
fi

# Load environment variables
export $(grep -v '^#' .env | xargs)

# Verify API key is set
if [ -z "$STITCH_API_KEY" ] || [ "$STITCH_API_KEY" = "your_stitch_api_key_here" ]; then
    echo "ERROR: STITCH_API_KEY not set in .env"
    echo "Get your API key from: https://stitch.withgoogle.com/settings/api-keys"
    return 1
fi

echo "Stitch MCP configured successfully!"
echo "API Key: ${STITCH_API_KEY:0:10}..."
echo ""
echo "Available Stitch MCP tools:"
echo "  - list_projects"
echo "  - get_project"
echo "  - create_project"
echo "  - list_screens"
echo "  - get_screen"
echo "  - generate_screen_from_text"
echo "  - edit_screens"
echo "  - generate_variants"
echo "  - upload_design_md"
echo "  - create_design_system"
echo "  - create_design_system_from_design_md"
echo ""
echo "Example usage in your agent:"
echo '  "Create a new Stitch project for the Orchestra todo app with Daily Log, Kanban Board, and Monthly Log screens"'
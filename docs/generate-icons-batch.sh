#!/bin/bash
# Batch generate ESM designer icons via Gemini with retry and rate-limit handling.
# Usage: bash docs/generate-icons-batch.sh [start_from_icon_name]
#
# Pass an icon name to resume from that point (skips already-generated icons).

set -uo pipefail
# NOTE: no -e so that rate limit failures don't kill the entire script
cd "$(dirname "$0")/.."

MODEL="gemini-2.0-flash-exp"
GRID="docs/icon-grid.png"
OUTDIR="output"
DELAY=12  # seconds between calls to avoid rate limiting
MAX_RETRIES=3

STYLE="Look at the reference image showing a grid of existing 16x16 pixel icons for a software modeling IDE. Generate a NEW single icon in the EXACT same flat, modern, sharp pixel-art style. The icon must: fill the entire canvas edge-to-edge with NO borders/margins/padding/gaps, use flat colors with NO gradients, have clean 1px black outlines, sit on a plain white background. Keep it simple and geometric — it must be recognizable when shrunk to 16x16 pixels."

START_FROM="${1:-}"
SKIP=true
[ -z "$START_FROM" ] && SKIP=false

generate_icon() {
    local name="$1"
    local desc="$2"
    local raw="${OUTDIR}/${name}_raw.png"

    if [ "$SKIP" = true ]; then
        if [ "$name" = "$START_FROM" ]; then
            SKIP=false
        else
            echo "SKIP $name"
            return 0
        fi
    fi

    # Skip if already processed
    if [ -f "designer/icons/64/${name}.png" ]; then
        echo "EXISTS $name (64px found, skipping)"
        return 0
    fi

    for attempt in $(seq 1 $MAX_RETRIES); do
        echo "--- $name (attempt $attempt) ---"
        if npx @the-focus-ai/nano-banana \
            "${STYLE} ${desc}" \
            --model "$MODEL" \
            --file "$GRID" \
            --output "$raw" 2>&1 | grep -q "Image saved"; then

            python3 docs/process-icon.py "$raw" "$name"
            echo "OK $name"
            sleep "$DELAY"
            return 0
        else
            echo "RETRY $name (waiting 30s for rate limit)"
            sleep 30
        fi
    done
    echo "FAILED $name after $MAX_RETRIES attempts"
    return 0  # don't abort the whole script
}

mkdir -p "$OUTDIR"

echo "========================================="
echo "BATCH: Namespace & Structure"
echo "========================================="
generate_icon "package" "Icon: a BLUE folder/package symbol representing a namespace container. Blue (#4A90D9) folder shape."
generate_icon "entity" "Icon: a BLUE rectangle with a darker blue header bar at the top, representing an Entity type in a data model."
generate_icon "entitytype" "Icon: a BLUE rectangle with header bar, representing EntityType. Simple class-like box."
generate_icon "unmappedtransferobject" "Icon: a PURPLE/VIOLET rectangle representing an unmapped Transfer Object. Purple (#9B59B6) box."
generate_icon "mappedtransferobject" "Icon: a PURPLE/VIOLET rectangle with a small blue mapping indicator, representing a mapped Transfer Object."
generate_icon "mapping" "Icon: a double-headed arrow or link symbol connecting blue and purple, representing mapping between Entity and Transfer Object."
generate_icon "enum" "Icon: an enumeration — a small stacked list symbol in teal/green. Three short horizontal lines representing a list of values."
generate_icon "literal" "Icon: a small green circle or bullet representing an enum literal value — a single item marker."
generate_icon "datatype" "Icon: a yellow/amber diamond shape representing a primitive data type. Warm yellow geometric diamond with black outline."
generate_icon "inheritance" "Icon: a blue hollow triangle pointing upward with a line below, representing class inheritance in UML. Blue generalization arrow."
generate_icon "mixin" "Icon: a purple hollow triangle pointing upward, representing mixin inheritance between transfer objects. Purple (#9B59B6)."

echo ""
echo "========================================="
echo "BATCH: Attributes"
echo "========================================="
generate_icon "attribute" "Icon: a GREEN horizontal bar or field symbol representing a data attribute. Green (#27AE60) rectangle."
generate_icon "attribute_ro" "Icon: a GREEN horizontal bar with a small lock or read-only indicator. Green attribute that is read-only/derived."
generate_icon "derivedattribute" "Icon: a GREEN bar with a formula/calculated symbol, representing a derived/query attribute."

echo ""
echo "========================================="
echo "BATCH: Relations"
echo "========================================="
generate_icon "one-to-one-1-dir" "Icon: a single blue arrow pointing right, representing a one-way/unidirectional relation between entities."
generate_icon "one-to-one-2-dir" "Icon: a blue double-headed arrow pointing both left and right, representing a bidirectional relation."
generate_icon "containment" "Icon: a blue filled diamond (composition symbol from UML) representing containment/composition."
generate_icon "aggregation" "Icon: a blue open/hollow diamond (aggregation symbol from UML) representing aggregation."
generate_icon "derived-association" "Icon: a dashed blue arrow representing a derived/calculated association."
generate_icon "derived-aggregation" "Icon: a dashed blue open diamond representing a derived aggregation."
generate_icon "cascadedelete" "Icon: a red X or cross mark representing cascade delete on relations."

echo ""
echo "========================================="
echo "BATCH: Operations & Parameters"
echo "========================================="
generate_icon "action" "Icon: an ORANGE/YELLOW lightning bolt or play-button symbol representing an action/void operation. Orange (#E67E22)."
generate_icon "function" "Icon: an ORANGE/YELLOW function symbol (like f(x) or a gear with arrow) representing a function that returns a value."
generate_icon "initializer" "Icon: an ORANGE constructor symbol — a wrench or tool icon representing an initializer/constructor operation."
generate_icon "form" "Icon: a BLUE document with lines representing an input form or parameter page. Like a form/document icon."
generate_icon "delete" "Icon: a RED trash can or X symbol representing a delete action."
generate_icon "data" "Icon: a GRAY or blue cylinder/document representing generic data or a parameter."

echo ""
echo "========================================="
echo "BATCH: Access & Actors"
echo "========================================="
generate_icon "actor" "Icon: a small blue person/user silhouette representing an Actor type. Simple stick figure or head-shoulders shape."
generate_icon "accesspoint" "Icon: a blue globe or network endpoint symbol representing an access point / API endpoint."
generate_icon "menu_item" "Icon: a small blue menu item — horizontal lines with a bullet, representing a menu entry."
generate_icon "menu_item_disabled" "Icon: a GRAY menu item — same as menu_item but grayed out, representing a hidden/disabled menu entry."
generate_icon "exposedgraph" "Icon: a blue connected-nodes graph symbol representing an exposed graph element."
generate_icon "exposedservice_4" "Icon: a blue gear or service symbol representing an exposed service."

echo ""
echo "========================================="
echo "BATCH: UI Components (1/2)"
echo "========================================="
generate_icon "view" "Icon: a blue document/page with an eye symbol representing a View/Edit page."
generate_icon "table" "Icon: a blue grid/table with rows and columns representing a Table page."
generate_icon "column" "Icon: a single blue vertical bar or column representing a table column."
generate_icon "datafield" "Icon: a blue input field rectangle with a cursor, representing a data field or filter."
generate_icon "referencefield" "Icon: a blue table-within-a-box representing a tabular reference field (embedded table)."
generate_icon "operationform" "Icon: an orange/blue form with a gear, representing an operation form/dialog."
generate_icon "button" "Icon: a blue rounded rectangle representing an action button. Simple button shape."
generate_icon "action_group" "Icon: two overlapping blue buttons representing a group of action buttons."
generate_icon "group" "Icon: a blue dashed rectangle representing a container/panel group. Dashed border box."
generate_icon "tabbar" "Icon: blue horizontal tabs at the top of a rectangle, representing a tab bar component."

echo ""
echo "========================================="
echo "BATCH: UI Components (2/2)"
echo "========================================="
generate_icon "stepper" "Icon: blue numbered circles connected by a line, representing a multi-step wizard/stepper."
generate_icon "text" "Icon: a blue letter T or text symbol representing a text/label field."
generate_icon "divider" "Icon: a thin blue horizontal line representing a divider/separator."
generate_icon "icon" "Icon: a blue image/picture frame symbol representing an image/icon component."
generate_icon "placeholder" "Icon: a gray dashed square representing an empty placeholder slot."
generate_icon "split_horizontal" "Icon: a blue rectangle split into left and right halves, representing horizontal split."
generate_icon "split_vertical" "Icon: a blue rectangle split into top and bottom halves, representing vertical split."

echo ""
echo "========================================="
echo "BATCH: Toolbar & Actions"
echo "========================================="
generate_icon "find" "Icon: a blue magnifying glass representing a find/search action."
generate_icon "create" "Icon: a green plus sign (+) representing a create/add action."
generate_icon "update" "Icon: a blue pencil or edit symbol representing a move/update action."
generate_icon "ascending" "Icon: a blue upward arrow with horizontal lines (A-Z sort) representing ascending sort."
generate_icon "descending" "Icon: a blue downward arrow with horizontal lines (Z-A sort) representing descending sort."
generate_icon "up" "Icon: a simple blue upward-pointing triangle/arrow representing move up."
generate_icon "down" "Icon: a simple blue downward-pointing triangle/arrow representing move down."
generate_icon "editor" "Icon: a blue window or editor pane symbol representing show/navigate action."
generate_icon "tree" "Icon: a blue tree structure with branches representing a tree/hierarchy view."

echo ""
echo "========================================="
echo "BATCH: CRUD Badges"
echo "========================================="
generate_icon "C_16" "Icon: a bold green letter C on white background representing Create capability. The letter fills the entire canvas."
generate_icon "R_16" "Icon: a bold blue letter R on white background representing Read capability. The letter fills the entire canvas."
generate_icon "U_16" "Icon: a bold orange letter U on white background representing Update capability. The letter fills the entire canvas."
generate_icon "D_16" "Icon: a bold red letter D on white background representing Delete capability. The letter fills the entire canvas."

echo ""
echo "========================================="
echo "BATCH: CRUD Decorations"
echo "========================================="
generate_icon "create_gray" "Icon: a small gray plus sign representing createable decoration (grayed out)."
generate_icon "create_gray2" "Icon: a small gray plus sign with a subtle green tint, representing createable decoration variant."
generate_icon "update_gray" "Icon: a small gray pencil representing updateable decoration (grayed out)."
generate_icon "update2" "Icon: a small blue pencil/edit symbol representing updateable decoration variant 2."
generate_icon "update3" "Icon: a small blue pencil with checkmark representing updateable decoration variant 3."
generate_icon "delete_gray" "Icon: a small gray X or trash symbol representing deleteable decoration (grayed out)."
generate_icon "delete_widget" "Icon: a small red X representing delete widget action."
generate_icon "Add_16x16" "Icon: a green plus sign (+) in a circle representing an Add action. Legacy style."
generate_icon "Create_16x16" "Icon: a green document with plus sign representing a Create action. Legacy style."
generate_icon "Delete_16x16" "Icon: a red document with X representing a Delete action. Legacy style."

echo ""
echo "========================================="
echo "BATCH: Large Actor Icons"
echo "========================================="
generate_icon "actor64" "Icon: a large detailed person/user silhouette in blue. Full body or head-and-shoulders actor icon at higher detail."
generate_icon "monitor64" "Icon: a large computer monitor/screen in blue representing a system actor. Desktop monitor with stand."

echo ""
echo "========================================="
echo "COMPLETE"
echo "========================================="
# Count results
for size in 16 24 32 64; do
    count=$(ls designer/icons/$size/*.png 2>/dev/null | wc -l)
    echo "$size px: $count icons"
done

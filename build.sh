#!/usr/bin/env bash
# ============================================================
#  Online Voting Management System — Linux / macOS Build Script
#  Database: PostgreSQL
# ============================================================

PROJECT_ROOT="$(cd "$(dirname "$0")" && pwd)"
SRC="$PROJECT_ROOT/src"
OUT="$PROJECT_ROOT/out"
LIB="$PROJECT_ROOT/lib"
JAR_NAME="VotingSystem.jar"
MAIN_CLASS="votingsystem.Main"

echo ""
echo " ================================================"
echo "  Online Voting Management System — Build Script"
echo " ================================================"
echo ""

# ── 1. Check Java ────────────────────────────────────────────
if ! command -v javac &>/dev/null; then
    echo " [ERROR] javac not found. Install JDK 11+ and add it to PATH."
    exit 1
fi
echo " [OK] Java compiler found: $(javac -version 2>&1)"

# ── 2. Check PostgreSQL JDBC driver ──────────────────────────
CONNECTOR=$(ls "$LIB"/postgresql-*.jar 2>/dev/null | head -1)
if [ -z "$CONNECTOR" ]; then
    CONNECTOR=$(ls "$LIB"/*.jar 2>/dev/null | head -1)
fi
if [ -z "$CONNECTOR" ]; then
    echo ""
    echo " [WARNING] No .jar found in lib/"
    echo " Download the PostgreSQL JDBC driver from:"
    echo " https://jdbc.postgresql.org/download/"
    echo " Place postgresql-*.jar in lib/ then re-run this script."
    exit 1
fi
echo " [OK] Driver: $(basename "$CONNECTOR")"

# ── 3. Clean output dir ──────────────────────────────────────
rm -rf "$OUT" && mkdir -p "$OUT"
echo " [OK] Output directory ready."

# ── 4. Compile ───────────────────────────────────────────────
echo ""
echo " Compiling sources..."
find "$SRC" -name "*.java" | xargs javac -encoding UTF-8 -cp "$LIB/*" -d "$OUT"

if [ $? -ne 0 ]; then
    echo " [ERROR] Compilation failed."
    exit 1
fi
echo " [OK] Compilation successful."

# ── 5. Package JAR ───────────────────────────────────────────
echo ""
echo " Packaging $JAR_NAME ..."
CONNECTOR_NAME=$(basename "$CONNECTOR")
cat > "$PROJECT_ROOT/MANIFEST.MF" <<EOF
Manifest-Version: 1.0
Main-Class: $MAIN_CLASS
Class-Path: lib/$CONNECTOR_NAME
EOF

jar cfm "$PROJECT_ROOT/$JAR_NAME" "$PROJECT_ROOT/MANIFEST.MF" -C "$OUT" .
rm "$PROJECT_ROOT/MANIFEST.MF"

if [ $? -ne 0 ]; then
    echo " [ERROR] JAR packaging failed."
    exit 1
fi
echo " [OK] $JAR_NAME created."

echo ""
echo " ================================================"
echo "  Build complete!"
echo "  Run: java -cp \"$JAR_NAME:lib/$CONNECTOR_NAME\" $MAIN_CLASS"
echo " ================================================"
echo ""

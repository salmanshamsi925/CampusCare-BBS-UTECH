#!/usr/bin/env bash
# Build script for Render (Linux)
set -e

echo "=== Building CampusCare (BBS-UTECH) on Linux ==="
mkdir -p bin
javac -cp "lib/*" -d bin $(find src/main/java -name "*.java")
echo "=== Build Complete ==="

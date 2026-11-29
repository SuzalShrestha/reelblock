#!/bin/sh
# Renders the Google Play graphics from play/*.svg. macOS only: it uses qlmanage and sips, which are
# part of the system. Both SVGs hold the same outlines as the app's vector drawables, so the Store
# artwork and the app can never drift apart.
#   tools/play-assets.sh
# Output: play/icon-512.png (512x512) and play/feature-graphic-1024x500.png (1024x500).
set -e
cd "$(dirname "$0")/../play"
command -v qlmanage >/dev/null || { echo "needs macOS (qlmanage)"; exit 1; }
qlmanage -t -s 512 -o . icon.svg >/dev/null
mv icon.svg.png icon-512.png
# qlmanage always writes a square. The feature graphic is drawn as a band in the middle of a square
# canvas, so a centred crop gives the 1024x500 that Google Play asks for.
qlmanage -t -s 1024 -o . feature-graphic.svg >/dev/null
sips -c 500 1024 feature-graphic.svg.png --out feature-graphic-1024x500.png >/dev/null
rm -f feature-graphic.svg.png
file icon-512.png feature-graphic-1024x500.png

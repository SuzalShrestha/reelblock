#!/bin/sh
# Copies a rendered run into docs/screens/ with the names the README and the design system use.
#   tools/screens/run.sh ShotsR light,dark,font2,rtl,small
#   tools/screens/run.sh Shots light
#   tools/screens/publish.sh
# Only the files that exist are copied, so a partial run publishes only what it rendered.
set -e
cd "$(dirname "$0")"
ROOT=$(cd ../.. && pwd)
DST=$ROOT/docs/screens
R=$ROOT/out/screens/ShotsR
A=$ROOT/out/screens/Shots
[ -d "$R" ] || { echo "run tools/screens/run.sh ShotsR first"; exit 1; }
mkdir -p "$DST"
n=0
# scene -> published name. Everything else keeps its scene name with - instead of _.
map() {
  case $1 in
    welcome1) echo welcome-1 ;; welcome2) echo welcome-2 ;; welcome2full) echo welcome-2-full ;;
    welcome3) echo welcome-3 ;; dialog_pause) echo pause ;; see_again) echo disclosure-again ;;
    *) echo "$1" | tr _ - ;;
  esac
}
for f in "$R"/*.png; do
  base=$(basename "$f" .png)
  scene=${base%_*}; variant=${base##*_}
  cp "$f" "$DST/after-$(map "$scene")-$variant.png"; n=$((n + 1))
done
cp "$R/audit.txt" "$DST/audit-android11.txt"
if [ -d "$A" ]; then
  for f in "$A"/*.png; do
    base=$(basename "$f" .png)
    scene=${base%_*}; variant=${base##*_}
    cp "$f" "$DST/after-$(map "$scene")-android14-$variant.png"; n=$((n + 1))
  done
  cp "$A/audit.txt" "$DST/audit-android14.txt"
fi
echo "published $n screenshots to docs/screens/"

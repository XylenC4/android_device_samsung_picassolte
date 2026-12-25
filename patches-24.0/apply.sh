#!/bin/bash
# Apply the picassolte lineage-24.0 patch set onto a synced LineageOS 24.0 tree.
# Usage: device/samsung/picassolte/patches-24.0/apply.sh   (run from the top of the tree)
# NOT TESTED: this set has never been compiled or booted.
set -e
top=$(pwd); dir=$(cd "$(dirname "$0")" && pwd)
for d in "$dir"/*/; do
  p=$(basename "$d"); p=${p//_//}
  [ "$p" = system/fs/fs/mgr ] && p=system/fs/fs_mgr
  [ -d "$top/$p" ] || { echo "skip $p (not found)"; continue; }
  echo "== $p"
  git -C "$top/$p" am -3 "$d"/*.patch
done

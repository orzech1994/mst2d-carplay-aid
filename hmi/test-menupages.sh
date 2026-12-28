#!/bin/sh
# Every page of the menu, made by the real code with stand-ins for the widgets of the radio. Usage: sh hmi/test-menupages.sh <MIBHMI.jar> <JDK 8 directory>
# What was on the pages is in hmi/build/test-menupages/run/pages-<language>.txt afterwards.
set -eu
MIBHMI="${1:?MIBHMI.jar missing}"; JDK="${2:?JDK missing}"
HERE=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd); OUT="$HERE/build/test-menupages"
rm -rf "$OUT"; mkdir -p "$OUT/mod" "$OUT/run"
if command -v cygpath >/dev/null 2>&1; then Z=';'; O=$(cygpath -m "$OUT"); else Z=:; O=$OUT; fi
JC="$JDK/bin/javac -source 1.3 -target 1.3 -nowarn -encoding UTF-8"
cd "$HERE"
$JC -cp "$MIBHMI" -d "$OUT/mod" src/mst2/eu/cluster/*.java ../third_party/tetesh-mod-menu/src/mst2/eu/menu/*.java
$JC -d "$OUT/run" $(find test-menupages/de test-menupages/mst2/eu/cluster -name '*.java')
$JC -cp "$O/run$Z$O/mod" -d "$OUT/run" test-menupages/mst2/eu/menu/PagesCheck.java
"$JDK/bin/java" -noverify -Djava.io.tmpdir="$O/run" -cp "$O/run$Z$O/mod$Z$MIBHMI" mst2.eu.menu.PagesCheck

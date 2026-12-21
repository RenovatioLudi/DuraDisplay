#!/bin/sh
# Offline unit checks of ColorType and DurabilityFormatter. No game, no Gradle, no lock. Prints "UNIT passes=N fails=M".
set -e
cd "$(dirname "$0")/../.."
out=${TMPDIR:-/tmp}/duradisplay-unit
rm -rf "$out" && mkdir -p "$out"
javac -d "$out" -sourcepath tools/unit/stubs \
  src/common/src/main/java/gtnhqol/duradisplay/util/ColorType.java \
  src/common/src/main/java/gtnhqol/duradisplay/util/DurabilityFormatter.java \
  tools/unit/UnitTest.java
java -cp "$out" UnitTest

#!/bin/sh
# Offline unit checks of ColorType, DurabilityFormatter and the text smoothing. No game, no Gradle, no lock. Prints "UNIT passes=N fails=M" per test class.
set -e
cd "$(dirname "$0")/../.."
out=${TMPDIR:-/tmp}/duradisplay-unit
rm -rf "$out" && mkdir -p "$out"
javac -d "$out" -sourcepath tools/unit/stubs \
  src/common/src/main/java/gtnhqol/duradisplay/util/ColorType.java \
  src/common/src/main/java/gtnhqol/duradisplay/util/DurabilityFormatter.java \
  src/common/src/main/java/gtnhqol/duradisplay/render/TextRaster.java \
  tools/unit/UnitTest.java tools/unit/RasterTest.java
java -cp "$out" UnitTest
java -cp "$out" gtnhqol.duradisplay.render.RasterTest

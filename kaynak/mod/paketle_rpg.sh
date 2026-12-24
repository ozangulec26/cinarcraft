#!/bin/bash
cd /home/claude/mod; cp sahne/cikti/*.csh yeni/kaynak/assets/cinarmenu/sahne/; export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS=; mkdir -p rpg/cik; J=oyna/mc/java/bin
CP=mc.jar:dep/fapi.jar:dep/mixin.jar:dep/fabric-loader-0.20.1.jar:yeni/cik:jar:$(find oyna/mc/libraries -name "*.jar" | tr '\n' ':')
$J/javac -proc:none -g:none -Xlint:none -nowarn -encoding UTF-8 -d rpg/cik -cp $CP $(find rpg/src -name "*.java") 2>&1 | grep -vE "Picked|^Note" | head -40
python3 rpg/paketle.py && (cd rpg/kok && zip -q -X -r ../yeni.jar .) && mv rpg/yeni.jar rpg/CinarCraft-RPG.jar && ls -la rpg/CinarCraft-RPG.jar

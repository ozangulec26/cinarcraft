#!/bin/bash
# yeni kaynaklari derler, test jar'i kurar
export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS=; cd /home/claude/mod; J=oyna/mc/java/bin
CP=ic/iso:mc.jar:dep/fapi.jar:dep/mixin.jar:dep/fabric-loader-0.20.1.jar:jar:$(find oyna/mc/libraries -name "*.jar" | tr '\n' ':')
rm -rf yeni/cik; mkdir -p yeni/cik; $J/javac -proc:none -g:none -Xlint:none -nowarn -encoding UTF-8 -d yeni/cik -cp $CP $(find yeni/src -name "*.java") 2>&1 | grep -v -E "Picked up|^Note" | head -${1:-60}

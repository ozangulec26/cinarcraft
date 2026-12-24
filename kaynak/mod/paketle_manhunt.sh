#!/bin/bash
# Manhunt sürümü: ana mod - cennet, gezegen, evcil hayvan, kumarhane, araç, mobilya, yapı + yeni menü
cd /home/claude/mod; cp sahne/cikti/*.csh yeni/kaynak/assets/cinarmenu/sahne/; export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS=; H=manhunt/CinarCraft-Manhunt.jar; J=oyna/mc/java/bin; K=manhunt/kok
[ -d $K ] && mv $K manhunt/eski_$(date +%s); mkdir -p $K manhunt/cik; (cd $K && unzip -q ../../eskimod/CinarCraft.jar)
CP=yeni/cik:mc.jar:dep/fapi.jar:dep/mixin.jar:dep/fabric-loader-0.20.1.jar:jar:$(find oyna/mc/libraries -name "*.jar" | tr '\n' ':')
$J/javac -proc:none -g:none -Xlint:none -nowarn -encoding UTF-8 -d manhunt/cik -cp $CP $(find manhunt/src -name "*.java") 2>&1 | grep -v Picked | head -30
python3 manhunt/ayikla.py $K; cp -r yeni/kaynak/assets/cinarmenu yeni/kaynak/assets/minecraft $K/assets/; cp -r yeni/cik/* $K/; rm -rf /home/claude/mod/manhunt/kok/com/dortlu/rol /home/claude/mod/manhunt/kok/com/dortlu/mixin/RolHasarMixin.class; cp -r manhunt/cik/* $K/
for f in $(grep -rl "narCraft 1.3" $K/com $K/cinarmenu); do python3 manhunt/etiket.py $f "ÇınarCraft - Manhunt"; done
python3 koruma_dat.py $K
(cd $K && zip -q -X -r ../yeni.jar .) && mv manhunt/yeni.jar $H; ls -la $H

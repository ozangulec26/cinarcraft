#!/bin/bash
# test jar'i: mevcut mod + yeni siniflar + kaynaklar
cd /home/claude/mod; rm -f oyna/run/mods/*; cp /home/claude/yerel/yerel/paketler/1.3/CinarCraft-1.3.jar oyna/run/mods/CinarCraft.jar
zip -q -d oyna/run/mods/CinarCraft.jar 'META-INF/jars/better_combat*' 'cinarmenu/Layout*.class' 'cinarmenu/Menu.class' 'cinarmenu/Icons.class' 'assets/cinarmenu/textures/gui/world.png' $SIL
mkdir -p yeni/kaynak/assets/cinarmenu/sahne; cp sahne/cikti/*.csh yeni/kaynak/assets/cinarmenu/sahne/
(cd yeni/cik && zip -q -r ../../oyna/run/mods/CinarCraft.jar .); (cd yeni/kaynak && zip -q -r ../../oyna/run/mods/CinarCraft.jar .); ls -la oyna/run/mods

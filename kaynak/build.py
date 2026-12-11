#!/usr/bin/env python3
"""Self-contained CinarCraft 1.2.1 source build. Python 3.9+, JDK 17+."""
from pathlib import Path
import argparse,base64,hashlib,io,json,os,plistlib,re,shutil,struct,subprocess,sys,zipfile
P=Path(__file__).resolve().parent

def run(*args):subprocess.run([str(x) for x in args],check=True)
def javatool(name):
    if os.environ.get('JAVA_HOME'):
        f=Path(os.environ['JAVA_HOME'])/'bin'/(name+('.exe' if os.name=='nt' else ''))
        if f.exists():return str(f)
    f=shutil.which(name)
    if not f:raise SystemExit('JDK 17+ gerekli; JAVA_HOME veya PATH ayarlayın.')
    return f

def main():
    ap=argparse.ArgumentParser()
    ap.add_argument('--all-src',action='store_true',help='Compile recovered Game, Kesfet and PackStart as well')
    ap.add_argument('--package',choices=['none','windows','mac','all'],default='none')
    args=ap.parse_args()
    out=P/'dist';out.mkdir(exist_ok=True)
    classes=P/'build/classes'
    if classes.exists():shutil.rmtree(classes)
    classes.mkdir(parents=True)
    base=P/'vendor/CinarCraft-base.jar'
    sources=sorted((P/'src').glob('*.java')) if args.all_src else [P/'src/CinarCraft.java',P/'src/Appearance.java',P/'src/Guncelleme.java']
    run(javatool('javac'),'--release','17','-cp',base,'-d',classes,*sources)
    replacements={f.relative_to(classes).as_posix():f.read_bytes() for f in classes.rglob('*.class')}
    replacements.update({'ui/'+f.relative_to(P/'ui').as_posix():f.read_bytes() for f in (P/'ui').rglob('*') if f.is_file()})
    replacements['pencere.js']=(P/'pencere.js').read_bytes()
    content=json.loads((P/'content.json').read_text())
    # Optional payload directory overrides the corresponding bundled file.
    with zipfile.ZipFile(base) as z:
        for item in content:
            path=P/'payload'/item['path'];name='payload/'+item['path']
            data=path.read_bytes() if path.is_file() else z.read(name)
            replacements[name]=data;item['sha']=hashlib.sha256(data).hexdigest()
        replacements['content.json']=json.dumps(content,ensure_ascii=False).encode()
        jar=out/'CinarCraft.jar'
        with zipfile.ZipFile(jar,'w',zipfile.ZIP_DEFLATED) as target:
            for entry in z.infolist():
                if entry.filename not in replacements:target.writestr(entry,z.read(entry.filename))
            for name,data in replacements.items():target.writestr(name,data)
    with zipfile.ZipFile(jar) as z:assert z.testzip() is None
    if args.package in ['windows','all']:
        buf=io.BytesIO()
        with zipfile.ZipFile(buf,'w',zipfile.ZIP_DEFLATED) as z:
            z.write(jar,'CinarCraft.jar');z.write(P/'native/windows/CinarCraft.exe','CinarCraft.exe')
        payload=buf.getvalue();sha=hashlib.sha256(payload).hexdigest()
        stub=(P/'native/windows/installer-stub.bin').read_bytes()
        command=next(m.decode('utf-16le') for m in re.findall(rb'(?:[\x20-\x7e]\x00){5,}',stub) if 'EncodedCommand'.encode('utf-16le') in m)
        ps=base64.b64decode(command.split('EncodedCommand ')[1]).decode('utf-16le')
        old=re.search(r"\.Hash -ne '([a-f0-9]{64})'",ps).group(1)
        ps=ps.replace(old,sha).replace(old[:12],sha[:12])
        new=command.split('EncodedCommand ')[0]+'EncodedCommand '+base64.b64encode(ps.encode('utf-16le')).decode()
        assert len(new)==len(command)
        stub=stub.replace(command.encode('utf-16le'),new.encode('utf-16le'))
        exe=out/'CinarCraft-Guncel-Windows.exe';exe.write_bytes(stub+payload+struct.pack('<q',len(payload)))
        print(exe)
    if args.package in ['mac','all']:
        if sys.platform!='darwin':raise SystemExit('DMG üretimi macOS gerektirir. EXE/JAR üretildi.')
        stage=P/'build/dmg'
        if stage.exists():shutil.rmtree(stage)
        app=stage/'CinarCraft.app';contents=app/'Contents';res=contents/'Resources';res.mkdir(parents=True)
        (contents/'MacOS').mkdir()
        shutil.copy2(P/'native/mac/Info.plist',contents/'Info.plist')
        shutil.copy2(P/'native/mac/CinarCraft',contents/'MacOS/CinarCraft');(contents/'MacOS/CinarCraft').chmod(0o755)
        shutil.copy2(P/'native/mac/CinarCraft.icns',res/'CinarCraft.icns');shutil.copy2(jar,res/'CinarCraft.jar')
        run('codesign','--force','--deep','--sign','-',app)
        run('codesign','--verify','--deep','--strict',app)
        (stage/'Applications').symlink_to('/Applications')
        hybrid=P/'build/hybrid.dmg'
        if hybrid.exists():hybrid.unlink()
        run('hdiutil','makehybrid','-hfs','-hfs-volume-name','CinarCraft','-o',hybrid,stage)
        run('hdiutil','convert',hybrid,'-format','UDZO','-ov','-o',out/'CinarCraft-Guncel-Mac.dmg')
        run('hdiutil','verify',out/'CinarCraft-Guncel-Mac.dmg')
    print('OK:',jar)
if __name__=='__main__':main()

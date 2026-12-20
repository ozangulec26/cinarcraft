from pathlib import Path
import subprocess,zipfile
root=Path(__file__).resolve().parent;build=root/'build';build.mkdir(exist_ok=True)
subprocess.run(['javac','--release','17','-cp',str(root/'vendor/gson-2.14.0.jar'),'-d',str(build)]+[str(p) for p in (root/'src').glob('*.java')],check=True)
out=root.parent/'guncelleme/CinarCraft.jar';out.parent.mkdir(exist_ok=True)
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
 z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\nMain-Class: CinarCraft\nImplementation-Version: 1.3.2.1\n\n')
 for p in build.rglob('*.class'):z.write(p,p.relative_to(build).as_posix())
 for p in (root/'ui').rglob('*'):
  if p.is_file():z.write(p,'ui/'+p.relative_to(root/'ui').as_posix())
 z.write(root/'pencere.js','pencere.js')
 with zipfile.ZipFile(root/'vendor/gson-2.14.0.jar') as dep:
  for name in dep.namelist():
   if name.endswith('.class'):z.writestr(name,dep.read(name))
print(out)

from pathlib import Path
import subprocess,zipfile,hashlib,shutil
root=Path(__file__).resolve().parent;build=root/'build'
if build.exists():shutil.rmtree(build)
build.mkdir(exist_ok=True)
subprocess.run(['javac','--release','17','-cp',str(root/'vendor/gson-2.14.0.jar'),'-d',str(build)]+[str(p) for p in (root/'src').glob('*.java')],check=True)
# kurcalama denetimi: çekirdek sınıfların özetleri (Koruma'nın kendisi hariç)
kor=[]
for p in sorted(build.rglob('*.class')):
 rel=p.relative_to(build).as_posix()
 if rel.startswith('Koruma'):continue
 kor.append(rel+' '+hashlib.sha256(p.read_bytes()).hexdigest())
(build/'koruma.dat').write_text('\n'.join(kor)+'\n')
print('koruma.dat:',len(kor),'sinif')
out=root.parent/'guncelleme/CinarCraft.jar';out.parent.mkdir(exist_ok=True)
with zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as z:
 z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\nMain-Class: CinarCraft\nImplementation-Version: 1.4.4\n\n')
 z.write(build/'koruma.dat','koruma.dat')
 for p in build.rglob('*.class'):z.write(p,p.relative_to(build).as_posix())
 for p in (root/'ui').rglob('*'):
  if p.is_file():z.write(p,'ui/'+p.relative_to(root/'ui').as_posix())
 z.write(root/'pencere.js','pencere.js')
 with zipfile.ZipFile(root/'vendor/gson-2.14.0.jar') as dep:
  for name in dep.namelist():
   if name.endswith('.class'):z.writestr(name,dep.read(name))
print(out)

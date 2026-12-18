from pathlib import Path
import importlib.util, tempfile, zipfile, io, json, hashlib
spec=importlib.util.spec_from_file_location('manifest',Path(__file__).with_name('update_manifest.py'));m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
def jar_bytes(meta, children=None):
 b=io.BytesIO()
 with zipfile.ZipFile(b,'w') as z:
  z.writestr('fabric.mod.json',json.dumps(meta))
  for n,c in (children or {}).items():z.writestr(n,c)
 return b.getvalue()
with tempfile.TemporaryDirectory() as tmp:
 root=Path(tmp);opaque={'ad':m.OPAQUE,'sha256':'preserve-without-reading','sil':[]}
 (root/m.OPAQUE).write_bytes(b'not-a-zip: must never be inspected')
 (root/'guncelleme.json').write_text(json.dumps({'launcher':{'jar':'CinarCraft.jar'},'modlar':[opaque,{'ad':'old.jar','sil':['CinarCraft-']}],'kaldir':[],'haberler':[{'t':'keep'}]}))
 (root/'api.jar').write_bytes(jar_bytes({'id':'fabric-api','version':'1'}))
 child=jar_bytes({'id':'fabric-api','version':'2'})
 pack=jar_bytes({'id':'modsoforosbular','version':'1.3.0','name':'CinarCraft 1.3.0','depends':{'minecraft':'26.4'},'jars':[{'file':'META-INF/jars/api.jar'},{'file':'META-INF/jars/karimoh-original.jar'}]}, {'META-INF/jars/api.jar':child,'META-INF/jars/karimoh-original.jar':b'opaque garbage must remain unopened'})
 (root/'CinarCraft-1.3.0.jar').write_bytes(pack)
 out=m.refresh(root,lambda p:1)
 assert [e['ad'] for e in out['modlar']]==[m.OPAQUE,'CinarCraft-1.3.0.jar']
 assert out['modlar'][0]==opaque
 assert out['modlar'][1]['sha256']==hashlib.sha256(pack).hexdigest()
 assert 'fabric-api' in out['kaldir'] and out['minecraft']=='26.4'
 assert out['haberler']==[{'t':'keep'}]
 assert out==m.refresh(root,lambda p:1)
 print('PASS: merged dependency cleanup, hashes, 26.4 target, opaque no-inspection, news retention, repeatability')

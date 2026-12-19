import tempfile,json,zipfile,hashlib,io
from pathlib import Path
from update_manifest import refresh

def jar(path,version,nested=False):
 meta={'id':'modsoforosbular','version':version,'depends':{'minecraft':'~26.4'}}
 with zipfile.ZipFile(path,'w') as z:
  if nested:
   meta['jars']=[{'file':'META-INF/jars/fapi.jar'}];b=io.BytesIO()
   with zipfile.ZipFile(b,'w') as n:n.writestr('fabric.mod.json',json.dumps({'id':'fabric-api','version':'1'}))
   z.writestr('META-INF/jars/fapi.jar',b.getvalue())
  z.writestr('fabric.mod.json',json.dumps(meta))

def main():
 with tempfile.TemporaryDirectory() as temp:
  root=Path(temp);folder=root/'paketler/1.3';folder.mkdir(parents=True)
  old={'surum':'1.2.1','minecraft':'26.3','fabric':'0.20.1','modlar':[{'ad':'legacy.jar','dosya':'legacy.jar','sha256':'abc'}]}
  (root/'paketler.json').write_text(json.dumps({'paketler':{'1.2':old,'1.3':{'fabric':'0.20.1','modlar':[]}}}))
  (root/'guncelleme.json').write_text(json.dumps({'surum':'1.2.1','launcher':{'jar':'CinarCraft.jar'},'modlar':[{'ad':'legacy.jar'}]}))
  with zipfile.ZipFile(root/'CinarCraft.jar','w') as z:z.writestr('META-INF/MANIFEST.MF','Manifest-Version: 1.0\nImplementation-Version: 1.3.0\n')
  jar(folder/'CinarCraft-1.3.9.jar','1.3.9');jar(folder/'CinarCraft-1.3.10.jar','1.3.10',True)
  with zipfile.ZipFile(folder/'fabric-api.jar','w') as z:z.writestr('fabric.mod.json',json.dumps({'id':'fabric-api','version':'1'}))
  # Deliberately invalid ZIP: the opaque filename must never reach archive parsing.
  (folder/'karımoh.jar').write_bytes(b'opaque test bytes')
  result=refresh(root);assert result['paketler']['1.2']==old
  current=result['paketler']['1.3'];assert current['surum']=='1.3.10' and current['minecraft']=='26.4'
  assert len(current['modlar'])==1 and current['modlar'][0]['ad']=='CinarCraft-1.3.10.jar'
  assert current['modlar'][0]['sha256']==hashlib.sha256((folder/'CinarCraft-1.3.10.jar').read_bytes()).hexdigest()
  legacy=json.loads((root/'guncelleme.json').read_text());assert legacy['surum']=='1.2.1' and legacy['modlar']==[{'ad':'legacy.jar'}]
  assert legacy['launcher']['surum']=='1.3.0'
 print('PASS: semantic latest version, dependency deduplication, profile isolation, launcher hashes, opaque archive excluded')
if __name__=='__main__':main()

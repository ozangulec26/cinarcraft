# koruma.dat uretir: kok klasorundeki cekirdek siniflarin SHA-256 ozetleri
import sys,os,hashlib
K=sys.argv[1]; cekirdek=('cinarmenu','com/dortlu','cinar')
lines=[]
for kok_alt in cekirdek:
    base=os.path.join(K,kok_alt)
    for d,_,fs in os.walk(base):
        for f in sorted(fs):
            if not f.endswith('.class'): continue
            p=os.path.join(d,f); rel=os.path.relpath(p,K).replace(os.sep,'/')
            lines.append(rel+' '+hashlib.sha256(open(p,'rb').read()).hexdigest())
lines.sort()
open(os.path.join(K,'koruma.dat'),'w').write('\n'.join(lines)+'\n')
print('koruma.dat:',len(lines),'sinif')

import sys,struct
f,yeni=sys.argv[1],sys.argv[2]; b=open(f,'rb').read(); n=struct.unpack('>H',b[8:10])[0]; i=10; k=1; o=[]; say=0
while k<n:
    t=b[i]
    if t==1:
        L=struct.unpack('>H',b[i+1:i+3])[0]; s=b[i+3:i+3+L]
        if s.decode('utf8','ignore').endswith('narCraft 1.3'): s=yeni.encode(); say+=1
        o.append(b'\x01'+struct.pack('>H',len(s))+s); i+=3+L
    else:
        L={3:5,4:5,5:9,6:9,7:3,8:3,9:5,10:5,11:5,12:5,15:4,16:3,17:5,18:5,19:3,20:3}[t]; o.append(b[i:i+L]); i+=L
        if t in(5,6): k+=1
    k+=1
open(f,'wb').write(b[:10]+b''.join(o)+b[i:]); print(f,say)

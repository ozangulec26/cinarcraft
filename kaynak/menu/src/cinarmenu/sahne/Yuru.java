package cinarmenu.sahne;
import java.nio.ByteBuffer;import java.util.*;
/** Sahnenin çarpışma haritası ve yol bulucu (0,25 blokluk hücreler). */
final class Yuru {
 final float lx,ly,lz;final int nx,nz;private final short[][] dolu; // sütun başına alt,üst çiftleri (1/16 blok)
 private final float[][] kat; // sütunun ayak basılabilir yükseklikleri
 Yuru(ByteBuffer b){lx=b.getFloat();ly=b.getFloat();lz=b.getFloat();nx=b.getInt();nz=b.getInt();dolu=new short[nx*nz][];for(int i=0;i<dolu.length;i++){short[] s=new short[(b.get()&255)*2];for(int k=0;k<s.length;k++)s[k]=b.getShort();dolu[i]=s;}
  kat=new float[nx*nz][];for(int z=0;z<nz;z++)for(int x=0;x<nx;x++){short[] s=dolu[z*nx+x];float[] o=new float[s.length/2];int n=0;for(int k=0;k<s.length;k+=2){float y=s[k+1]/16f;if(k+2<s.length&&s[k+2]-s[k+1]<29)continue;if(genis(x,z,y))o[n++]=y;}kat[z*nx+x]=Arrays.copyOf(o,n);}}
 private boolean genis(int x,int z,float y){int a=Math.round(y*16)+10,c=Math.round(y*16)+29;for(int j=-1;j<=1;j++)for(int i=-1;i<=1;i++){int X=x+i,Z=z+j;if(X<0||Z<0||X>=nx||Z>=nz)return false;short[] s=dolu[Z*nx+X];for(int k=0;k<s.length;k+=2)if(s[k]<c&&s[k+1]>a)return false;}return true;}
 private int hx(float x){return (int)Math.floor((x-lx)*4);}private int hz(float z){return (int)Math.floor((z-lz)*4);}
 float mx(int c){return lx+(c%nx+.5f)*.25f;}float mz(int c){return lz+(c/nx+.5f)*.25f;}
 /** y'nin altındaki en yüksek zemin; yoksa NaN */
 float zemin(float x,float y,float z){int a=hx(x),b=hz(z);if(a<0||b<0||a>=nx||b>=nz)return Float.NaN;short[] s=dolu[b*nx+a];float e=Float.NaN;for(int k=1;k<s.length;k+=2)if(s[k]/16f<=y)e=s[k]/16f;return e;}
 private boolean ici(float x,float y,float z){int a=hx(x),b=hz(z);if(a<0||b<0||a>=nx||b>=nz)return false;short[] s=dolu[b*nx+a];int q=Math.round(y*16);for(int k=0;k<s.length;k+=2)if(q>=s[k]&&q<s[k+1])return true;return false;}
 private record N(int c,float y,float f,int no){}
 /** ışının değdiği yere yol; bulunamazsa null */
 List<float[]> yol(float[] i,float[] bas){
  float hX=0,hY=0,hZ=0;boolean v=false;for(float t=.5f;t<48;t+=.05f){float x=i[0]+i[3]*t,y=i[1]+i[4]*t,z=i[2]+i[5]*t;if(ici(x,y,z)){hX=x-i[3]*.05f;hY=y;hZ=z-i[5]*.05f;v=true;break;}}
  if(!v)return null;
  int b0=-1;float by=0,en=1e9f;for(int j=-3;j<=3;j++)for(int k=-3;k<=3;k++){int x=hx(bas[0])+k,z=hz(bas[2])+j;if(x<0||z<0||x>=nx||z>=nz)continue;for(float y:kat[z*nx+x]){float d=k*k+j*j+(y-bas[1])*(y-bas[1])*30;if(d<en){en=d;b0=z*nx+x;by=y;}}}
  if(b0<0)return null;
  // A*
  Map<Long,Float> g=new HashMap<>();Map<Long,Long> on=new HashMap<>();var q=new PriorityQueue<N>((p,r)->Float.compare(p.f,r.f));long s0=an(b0,by);g.put(s0,0f);q.add(new N(b0,by,0,0));long eniyi=s0;float ey=uz(b0,by,hX,hY,hZ);int say=0;Set<Long> kap=new HashSet<>();
  while(!q.isEmpty()&&say++<26000){N n=q.poll();long a=an(n.c,n.y);if(!kap.add(a))continue;float u=uz(n.c,n.y,hX,hY,hZ);if(u<ey){ey=u;eniyi=a;}if(u<.22f)break;int x=n.c%nx,z=n.c/nx;
   for(int j=-1;j<=1;j++)for(int k=-1;k<=1;k++){if(j==0&&k==0)continue;int X=x+k,Z=z+j;if(X<0||Z<0||X>=nx||Z>=nz)continue;if(j!=0&&k!=0&&(kat[z*nx+X].length==0||kat[Z*nx+x].length==0))continue;
    for(float y:kat[Z*nx+X]){float d=y-n.y;if(d>1.07f||d<-3.3f)continue;if(d>.55f&&!bosluk(x,z,n.y,d))continue;float m=g.get(a)+(j!=0&&k!=0?.354f:.25f)+(d>.3f?.8f*d:d<-.3f?-.25f*d:0);long b=an(Z*nx+X,y);if(m<g.getOrDefault(b,1e9f)-1e-4f){g.put(b,m);on.put(b,a);q.add(new N(Z*nx+X,y,m+uz(Z*nx+X,y,hX,hY,hZ),0));}}}}
  if(ey>2.6f&&eniyi==s0)return null;List<float[]> r=new ArrayList<>();for(Long a=eniyi;a!=null;a=on.get(a)){int c=(int)(a>>16);r.add(new float[]{mx(c),((short)(a&0xffff))/16f,mz(c)});}Collections.reverse(r);if(r.size()<2)return null;return sade(r);
 }
 private boolean bosluk(int x,int z,float y,float d){int a=Math.round(y*16)+29,c=Math.round((y+d)*16)+29;for(short[] s=dolu[z*nx+x];;){for(int k=0;k<s.length;k+=2)if(s[k]<c&&s[k+1]>a)return false;return true;}}
 private long an(int c,float y){return (long)c<<16|(Math.round(y*16)&0xffff);}
 private float uz(int c,float y,float a,float b,float d){float x=mx(c)-a,z=mz(c)-d,h=(y-b)*1.3f;return (float)Math.sqrt(x*x+z*z+h*h);}
 /** düz gidilebilen ara noktaları at */
 private List<float[]> sade(List<float[]> r){List<float[]> o=new ArrayList<>();int i=0;o.add(r.get(0));while(i<r.size()-1){int j=Math.min(r.size()-1,i+28);for(;j>i+1;j--)if(duz(r.get(i),r.get(j)))break;o.add(r.get(j));i=j;}return o;}
 private boolean duz(float[] a,float[] b){if(Math.abs(a[1]-b[1])>.02f)return false;float dx=b[0]-a[0],dz=b[2]-a[2],l=(float)Math.hypot(dx,dz);int n=(int)(l/.1f)+1;for(int k=0;k<=n;k++){int x=hx(a[0]+dx*k/n),z=hz(a[2]+dz*k/n);boolean v=false;for(float y:kat[z*nx+x])if(Math.abs(y-a[1])<.13f)v=true;if(!v)return false;}return true;}
}

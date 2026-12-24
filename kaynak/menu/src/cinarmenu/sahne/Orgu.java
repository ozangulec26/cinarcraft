package cinarmenu.sahne;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.lwjgl.system.MemoryUtil;
import java.nio.ByteBuffer;
/** Her karede doldurulan köşe torbası (dörtgenler). Köşe: konum, uv, ışık A, ışık B, merkez, renk = 48 bayt. */
final class Orgu implements VertexConsumer {
 static final int BOY=48;
 ByteBuffer b=MemoryUtil.memAlloc(BOY*4*2048);int n;
 Sahne isikKaynak;float ek=0,kr=1,kg=1,kb=1,ambR,ambG,ambB;boolean tamParlak;float parlak=1;
 private final float[] L=new float[6];
 static short h(float f){return Float.floatToFloat16(f);}
 void sifirla(){n=0;b.clear();}
 void yer(int k){if(b.remaining()<k*BOY){b.flip();ByteBuffer y=MemoryUtil.memAlloc(b.capacity()*2+k*BOY);y.put(b);MemoryUtil.memFree(b);b=y;}}
 void kose(float x,float y,float z,float u,float v,float ar,float ag,float ab,float br,float bg,float bb,float r,float g,float bl,float a){
  yer(1);b.putFloat(x).putFloat(y).putFloat(z).putFloat(u).putFloat(v).putShort(h(ar)).putShort(h(ag)).putShort(h(ab)).putShort((short)0).putShort(h(br)).putShort(h(bg)).putShort(h(bb)).putShort(h(1)).putLong(0L);
  b.put(k(r)).put(k(g)).put(k(bl)).put(k(a));n++;
 }
 private static byte k(float f){return (byte)Math.round(Math.max(0,Math.min(1,f))*255);}
 /** ışığı sondalardan alan köşe (varlık modelleri buradan geçer) */
 @Override public void addVertex(float x,float y,float z,int c,float u,float v,int ov,int li,float nx,float ny,float nz){
  float r=(c>>16&255)/255f*kr,g=(c>>8&255)/255f*kg,bl=(c&255)/255f*kb;
  if(tamParlak){kose(x,y,z,u,v,parlak,parlak,parlak,0,0,0,r,g,bl,.1f);return;}
  if(isikKaynak!=null)isikKaynak.sonda(x,y,z,nx,ny,nz,L);else java.util.Arrays.fill(L,0);
  kose(x,y,z,u,v,L[0]+ambR,L[1]+ambG,L[2]+ambB,L[3],L[4],L[5],r,g,bl,1);
 }
 @Override public VertexConsumer addVertex(float x,float y,float z){return this;}
 @Override public VertexConsumer setColor(int r,int g,int b,int a){return this;}
 @Override public VertexConsumer setColor(int c){return this;}
 @Override public VertexConsumer setUv(float u,float v){return this;}
 @Override public VertexConsumer setUv1(int u,int v){return this;}
 @Override public VertexConsumer setUv2(int u,int v){return this;}
 @Override public VertexConsumer setUv3(float u,float v){return this;}
 @Override public VertexConsumer setNormal(float x,float y,float z){return this;}
 @Override public VertexConsumer setLineWidth(float w){return this;}
 /** kameraya dönük kare */
 void kare(Kamera k,float x,float y,float z,float s,float r,float g,float bl,float par){
  float a=s*k.sag[0],c=s*k.sag[1],d=s*k.sag[2],e=s*k.ust[0],f=s*k.ust[1],h=s*k.ust[2];
  kose(x-a+e,y-c+f,z-d+h,0,0,par,par,par,0,0,0,r,g,bl,.1f);kose(x+a+e,y+c+f,z+d+h,1,0,par,par,par,0,0,0,r,g,bl,.1f);kose(x+a-e,y+c-f,z+d-h,1,1,par,par,par,0,0,0,r,g,bl,.1f);kose(x-a-e,y-c-f,z-d-h,0,1,par,par,par,0,0,0,r,g,bl,.1f);
 }
 /** toplamalı karışımda kameraya dönük ışık karesi */
 void kareIsik(Kamera k,float x,float y,float z,float s,float par,float r,float g,float bl){kare(k,x,y,z,s,r,g,bl,par);int i=b.position()-4*BOY;for(int q=0;q<4;q++)b.put(i+q*BOY+47,(byte)255);}
 /** renkli küp; isik<0 ise sondadan */
 void kup(float x,float y,float z,float s,float r,float g,float bl,float par){
  for(int f=0;f<6;f++){int ax=f/2;float sg=f%2==0?1:-1;float[] nn={0,0,0};nn[ax]=sg;int i=(ax+1)%3,j=(ax+2)%3;
   float ar=par,ag=par,ab=par,br=0,bg=0,bb=0,al=.1f;if(par<0&&isikKaynak!=null){isikKaynak.sonda(x,y,z,nn[0],nn[1],nn[2],L);ar=L[0]+ambR;ag=L[1]+ambG;ab=L[2]+ambB;br=L[3];bg=L[4];bb=L[5];al=1;}
   for(int q=0;q<4;q++){float[] p={x,y,z};p[ax]+=sg*s;p[i]+=(q==1||q==2?1:-1)*s;p[j]+=(q>1?1:-1)*s;kose(p[0],p[1],p[2],q==1||q==2?1:0,q>1?1:0,ar,ag,ab,br,bg,bb,r,g,bl,al);}}
 }
}

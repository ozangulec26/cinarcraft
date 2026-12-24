package cinarmenu.sahne;
import java.util.*;
/** Dünyalar ve sunucular: uzayda süzülen küp gezegenler. */
public final class Uzay {
 public static final int DUNYA=0,KAR=1,COL=2,NETHER=3,END=4,ORMAN=5,MANTAR=6,YILDIZ=7,ARTI=8;
 public static final class Gezegen{
  public final String ad;public final int tur;public final Runnable is;public String[] bilgi={};public boolean etkin=true;public Object veri;
  final long tohum;final float[] yuz;float vurgu,don,hizD;final float egimX,egimZ,boy;float x,y,z,gorunX,gorunY,gorunR;boolean gorunur;
  public Gezegen(String ad,int tur,long tohum,Runnable is){this.ad=ad;this.tur=tur;this.tohum=tohum;this.is=is;Random r=new Random(tohum);boy=tur==ARTI?.85f:1.05f+.30f*r.nextFloat();egimX=(r.nextFloat()-.5f)*.8f;egimZ=(r.nextFloat()-.5f)*.8f;don=r.nextFloat()*6;hizD=.10f+.12f*r.nextFloat();yuz=tur==ARTI?arti():uret(tur,tohum);}
  public float gx(){return gorunX;}public float gy(){return gorunY;}public float gr(){return gorunR;}public boolean gorunur(){return gorunur;}
 }
 public final List<Gezegen> liste=new ArrayList<>();public int sayfa;private float kay;public Gezegen ustunde,gidilen;private boolean acik;
 private final Orgu o=new Orgu(),is=new Orgu();
 private static final float[][] YER={{-7.6f,1.9f,14.5f},{-3.1f,2.7f,16f},{-5.0f,-2.1f,13f},{-.2f,-.5f,13.5f},{2.4f,3.3f,16.5f},{2.5f,-2.9f,14f}};
 public static final int SAYFA=YER.length;
 public int sayfaSay(){return Math.max(1,(liste.size()+SAYFA-1)/SAYFA);}
 public void ac(List<Gezegen> l){liste.clear();liste.addAll(l);sayfa=Math.min(sayfa,sayfaSay()-1);kay=sayfa;acik=true;gidilen=null;ustunde=null;dogus=0;}
 void kapat(){acik=false;gidilen=null;ustunde=null;}
 private float dogus;
 /** gezegene doğru uçuş */
 public void git(Gezegen g){gidilen=g;var k=Yonetmen.BEN.kam;float[] p={g.x+(k.p[0]-g.x)*.34f,g.y+(k.p[1]-g.y)*.34f+.2f,g.z+(k.p[2]-g.z)*.34f};k.git(p,new float[]{g.x,g.y,g.z},40,1.5f);}
 // ---- üretim
 private static float g3(long s,int x,int y,int z){long h=s*0x9E3779B97F4A7C15L^x*0x632BE59BD9B4E019L^y*0x9FB21C651E98DF25L^z*0xD6E8FEB86659FD93L;h^=h>>>32;h*=0xD6E8FEB86659FD93L;h^=h>>>32;return (h&0xffffff)/(float)0xffffff;}
 private static float gur(long s,float x,float y,float z){int i=(int)Math.floor(x),j=(int)Math.floor(y),k=(int)Math.floor(z);float a=x-i,b=y-j,c=z-k;a=a*a*(3-2*a);b=b*b*(3-2*b);c=c*c*(3-2*c);float r=0;for(int q=0;q<8;q++)r+=g3(s,i+(q&1),j+(q>>1&1),k+(q>>2))*((q&1)==0?1-a:a)*((q&2)==0?1-b:b)*((q&4)==0?1-c:c);return r;}
 private static final int[][] RENK={
  {0x2a5fc4,0x3a78dc,0xd9cc8e,0x5da64a,0x46863a,0x8a8a8a,0xf4f8ff},{0x86b6ea,0xa9d0f5,0xe6eff7,0xf4f8fc,0xdfe9f2,0x9aa6b0,0xffffff},
  {0xc98a3e,0xd9a24e,0xe0c07a,0xc7662c,0xa94e24,0x8b3d1f,0xe8d6a8},{0xff7a1a,0xe85510,0x6b1f1c,0x7c2622,0x521513,0x3b0f10,0x8c3a2a},
  {0x15101f,0x1f1830,0xdfe0a6,0xd2d392,0xe9eab8,0x9a6fb0,0xf0f0c8},{0x2f6b8a,0x3a7f96,0x7a6a3a,0x3f7a2c,0x2f6122,0x24501c,0x6fa04a},
  {0x3a6fb0,0x4a82c4,0x9a8a94,0x8b7a86,0xb0382f,0xc9a07a,0xe9dfe4},{0xffe9b0,0xffd070,0xfff4d8,0xffc04a,0xffffff,0xffdf90,0xffffff}};
 private static float[] uret(int tur,long s){
  final int N=10;int[][][] h=new int[6][N][N],c=new int[6][N][N];boolean[][][] par=new boolean[6][N][N];
  for(int f=0;f<6;f++)for(int i=0;i<N;i++)for(int j=0;j<N;j++){float[] p=nokta(f,(i+.5f)/N*2-1,(j+.5f)/N*2-1);float n=gur(s,p[0]*1.7f+9,p[1]*1.7f+9,p[2]*1.7f+9)*.62f+gur(s+1,p[0]*4+9,p[1]*4+9,p[2]*4+9)*.38f,l=Math.abs(p[1]);
    int k,y;if(tur==YILDIZ){k=n<.42?1:n<.55?3:n<.66?0:4;y=n>.6?1:0;par[f][i][j]=true;}
    else{k=n<.40?0:n<.47?1:n<.51?2:n<.60?3:n<.68?4:n<.74?5:6;y=k<2?0:k<5?1:2;if(tur==DUNYA&&l>.86f){k=6;y=1;}if((tur==NETHER)&&k<2)par[f][i][j]=true;if(tur==END&&k<2)y=0;}
    h[f][i][j]=y;c[f][i][j]=RENK[tur][k];}
  float[] o=new float[N*N*6*3*20];int n=0;float K=.075f;
  for(int f=0;f<6;f++)for(int i=0;i<N;i++)for(int j=0;j<N;j++){float y=1+K*h[f][i][j],a=i*2f/N-1,b=(i+1)*2f/N-1,d=j*2f/N-1,e=(j+1)*2f/N-1;int r=c[f][i][j];float t=.94f+.12f*g3(s+5,f*100+i,j,3);float[] nn=nokta(f,0,0);
   o=yz(o,n++,kn(f,a,d,y),kn(f,b,d,y),kn(f,b,e,y),kn(f,a,e,y),nn,r,t,par[f][i][j]);
   for(int q=0;q<4;q++){int ii=i+(q==0?-1:q==1?1:0),jj=j+(q==2?-1:q==3?1:0);float y2=ii<0||jj<0||ii>=N||jj>=N?1-K:1+K*h[f][ii][jj];if(y2>=y)continue;
    float x0=q==0?a:q==1?b:a,x1=q==0?a:q==1?b:b,z0=q==2?d:q==3?e:d,z1=q==2?d:q==3?e:e;float[] p0=nokta(f,q==0?-1:q==1?1:0,q==2?-1:q==3?1:0);float[] m={p0[0]-nn[0],p0[1]-nn[1],p0[2]-nn[2]};
    o=yz(o,n++,kn(f,x0,z0,y),kn(f,x1,z1,y),kn(f,x1,z1,y2),kn(f,x0,z0,y2),m,r,t*.9f,par[f][i][j]);}}
  if(tur==DUNYA||tur==ORMAN||tur==KAR){final int M=8;for(int f=0;f<6;f++)for(int i=0;i<M;i++)for(int j=0;j<M;j++){float[] p=nokta(f,(i+.5f)/M*2-1,(j+.5f)/M*2-1);if(i==0||j==0||i==M-1||j==M-1||gur(s+77,p[0]*2.1f+5,p[1]*3.4f+5,p[2]*2.1f+5)<.57f)continue;float y=1.34f,y2=1.27f,a=(i*2f/M-1)*1.16f,b=((i+1)*2f/M-1)*1.16f,d=(j*2f/M-1)*1.16f,e=((j+1)*2f/M-1)*1.16f;float[] nn=nokta(f,0,0);
    o=yz(o,n++,kn(f,a,d,y),kn(f,b,d,y),kn(f,b,e,y),kn(f,a,e,y),nn,0xffffff,1,false);float[][] kk={{a,d,b,d},{b,d,b,e},{b,e,a,e},{a,e,a,d}};int[][] yn={{0,-1},{1,0},{0,1},{-1,0}};for(int q=0;q<4;q++){float[] p0=nokta(f,yn[q][0],yn[q][1]);float[] m={p0[0]-nn[0],p0[1]-nn[1],p0[2]-nn[2]};o=yz(o,n++,kn(f,kk[q][0],kk[q][1],y),kn(f,kk[q][2],kk[q][3],y),kn(f,kk[q][2],kk[q][3],y2),kn(f,kk[q][0],kk[q][1],y2),m,0xe4ecf5,1,false);}}}
  return Arrays.copyOf(o,n*20);
 }
 private static float[] arti(){float[] o=new float[36*20];int n=0;for(float[] b:new float[][]{{-.85f,-.26f,-.26f,.85f,.26f,.26f},{-.26f,-.85f,-.26f,.26f,.85f,.26f}})for(int f=0;f<6;f++){int ax=f/2,i=(ax+1)%3,j=(ax+2)%3;float[] nn={0,0,0};nn[ax]=f%2==0?1:-1;float[][] p=new float[4][3];for(int q=0;q<4;q++){p[q][ax]=f%2==0?b[ax+3]:b[ax];p[q][i]=q==1||q==2?b[i+3]:b[i];p[q][j]=q>1?b[j+3]:b[j];}o=yz(o,n++,p[0],p[1],p[2],p[3],nn,0x58d068,1,false);}return Arrays.copyOf(o,n*20);}
 private static float[] nokta(int f,float a,float b){return switch(f){case 0->new float[]{1,a,b};case 1->new float[]{-1,a,b};case 2->new float[]{a,1,b};case 3->new float[]{a,-1,b};case 4->new float[]{a,b,1};default->new float[]{a,b,-1};};}
 private static float[] kn(int f,float a,float b,float y){float[] p=nokta(f,a,b);p[f/2]*=y;return p;}
 private static float[] yz(float[] o,int n,float[] a,float[] b,float[] c,float[] d,float[] nn,int r,float t,boolean par){int i=n*20;if(i+20>o.length)o=Arrays.copyOf(o,o.length*2);float[][] k={a,b,c,d};for(var q:k)for(float v:q)o[i++]=v;for(float v:nn)o[i++]=v;o[i++]=Math.min(1,(r>>16&255)/255f*t);o[i++]=Math.min(1,(r>>8&255)/255f*t);o[i++]=Math.min(1,(r&255)/255f*t);o[i++]=par?1:0;o[i]=0;return o;}
 // ---- çizim
 void ciz(Yonetmen Y,Motor m,float dt,double fx,double fy){
  if(!acik)return;dogus=Math.min(1,dogus+dt*.8f);kay+=(sayfa-kay)*Math.min(1,dt*5);o.sifirla();is.sifirla();Kamera k=Y.kam;var w=net.minecraft.client.Minecraft.getInstance().getWindow();float oran=w.getWidth()/(float)Math.max(1,w.getHeight());
  // sabit uzay çerçevesi: kameranın uzaydaki asıl konumu
  float[] c=taban;Gezegen us=null;float en=9;
  float lx=-.55f,ly=.55f,lz=.63f;float[] H=Yonetmen.HAVA[Math.max(0,Y.sahneNo())];float hr=.62f+.38f*H[1],hg=.62f+.38f*H[2],hb=.62f+.38f*H[3],alt=.30f;
  for(int i=0;i<liste.size();i++){Gezegen g=liste.get(i);float[] s=YER[i%SAYFA];float sx=s[0]+((i/SAYFA)-kay)*26;if(Math.abs(sx)>30){g.gorunur=false;continue;}
   float e=1-(float)Math.pow(1-Math.max(0,Math.min(1,dogus*1.7f-(i%SAYFA)*.1f)),3);g.x=c[0]+sx;g.y=c[1]+s[1]+.16f*(float)Math.sin(Y.zaman*.6+i*1.7);g.z=c[2]-s[2]-(1-e)*30;
   g.vurgu+=((g==ustunde?1:0)-g.vurgu)*Math.min(1,dt*9);g.don+=dt*(g.hizD+g.vurgu*.7f);float b=g.boy*(1+.13f*g.vurgu)*Math.max(.01f,e);
   float cy=(float)Math.cos(g.don),sy=(float)Math.sin(g.don),ex=g.egimX,ez=g.egimZ;
   if(g.tur==ARTI){cy=(float)Math.cos(Math.sin(Y.zaman*.8)*.5);sy=(float)Math.sin(Math.sin(Y.zaman*.8)*.5);ex=ez=0;}
   float cx=(float)Math.cos(ex),sX=(float)Math.sin(ex),cz=(float)Math.cos(ez),sz=(float)Math.sin(ez);float[] M={cz*cy+sz*sX*sy,-sz*cx,-cz*sy+sz*sX*cy,sz*cy-cz*sX*sy,cz*cx,-sz*sy-cz*sX*cy,cx*sy,sX,cx*cy};
   float[] v=g.yuz;boolean yildiz=g.tur==YILDIZ;
   for(int q=0;q<v.length;q+=20){float nx=M[0]*v[q+12]+M[1]*v[q+13]+M[2]*v[q+14],ny=M[3]*v[q+12]+M[4]*v[q+13]+M[5]*v[q+14],nz=M[6]*v[q+12]+M[7]*v[q+13]+M[8]*v[q+14];float d=Math.max(0,nx*lx+ny*ly+nz*lz),am=.07f+.05f*(ny*.5f+.5f)+.10f*g.vurgu,pr=v[q+18];float ar=am*.75f+d*1.55f,ag=am*.9f+d*1.45f,ab=am*1.6f+d*1.3f;ar=ar*hr+alt*H[1]*Math.max(0,-ny);ag=ag*hg+alt*H[2]*Math.max(0,-ny);ab=ab*hb+alt*H[3]*Math.max(0,-ny);if(pr>0){ar=ag=ab=yildiz?2.1f+.35f*(float)Math.sin(Y.zaman*2+q*.01):2.2f;}if(!g.etkin){ar*=.35f;ag*=.35f;ab*=.35f;}
    for(int t=0;t<12;t+=3){float px=v[q+t]*b,py=v[q+t+1]*b,pz=v[q+t+2]*b;o.kose(g.x+M[0]*px+M[1]*py+M[2]*pz,g.y+M[3]*px+M[4]*py+M[5]*pz,g.z+M[6]*px+M[7]*py+M[8]*pz,t==3||t==6?1:0,t>=6?1:0,ar,ag,ab,0,0,0,v[q+15],v[q+16],v[q+17],.1f);}}
   // hale ve kıvılcımlar
   float hal=g.tur==YILDIZ?.55f:.0f;hal+=g.vurgu*.16f;if(hal>.01f)hale(k,g.x,g.y,g.z,b*3.6f,hal*1.5f,yildiz?1f:.35f,yildiz?.8f:.6f,yildiz?.45f:1f);
   if(yildiz)for(int q=0;q<14;q++){float a=q*2.399f+Y.zaman*.25f*(q%2==0?1:-1),r=b*(1.45f+.35f*(float)Math.sin(q*1.7+Y.zaman*.7)),hh=b*1.1f*(float)Math.sin(q*2.1);o.kup(g.x+r*(float)Math.cos(a),g.y+hh,g.z+r*(float)Math.sin(a),.05f+.03f*(q%3),1,.85f,.5f,2.2f);}
   float[] p=k.ekran(g.x,g.y,g.z);g.gorunur=p[2]>0&&e>.9f;g.gorunX=p[0];g.gorunY=p[1];g.gorunR=(float)(b*1.25/(p[2]*Math.tan(Math.toRadians(k.fov/2))*2));
   if(gidilen==null&&g.gorunur&&dogus>.6f){double dx=(farX-p[0])*oran,dy=farY-p[1],u=Math.hypot(dx,dy);if(u<g.gorunR&&u<en){en=(float)u;us=g;}}}
  ustunde=gidilen!=null?gidilen:us;
  // başıboş küçük bloklar ve kayan yıldız
  for(int i=0;i<26;i++){float a=i*37.1f;float X=c[0]+((a*7.3f)%44)-22,Yy=c[1]+((a*3.1f)%18)-9+.3f*(float)Math.sin(Y.zaman*.5+i),Z=c[2]-9-((a*5.7f)%24);float s=.05f+.05f*(i%4);o.kup(X,Yy,Z,s,.25f+.35f*H[1],.25f+.35f*H[2],.25f+.35f*H[3],.22f+.12f*(i%3));}
  float ks=(Y.zaman%7f)/1.1f;if(ks<1)for(int i=0;i<16;i++){float t=ks-i*.012f;if(t<0)continue;is.kareIsik(k,c[0]-14+30*t,c[1]+9-7*t,c[2]-22,.10f*(1-i/16f),1.6f*(1-i/16f)*(1-ks),.8f,.9f,1);}
  m.parca.add(new Motor.Parca(o,null,false));if(is.n>0)m.parca.add(new Motor.Parca(is,null,true));
 }
 private void hale(Kamera k,float x,float y,float z,float s,float p,float r,float g,float b){is.kareIsik(k,x,y,z,s,p,r,g,b);}
 float[] taban={0,2,6};double farX,farY;
}

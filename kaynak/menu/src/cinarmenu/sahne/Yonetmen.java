package cinarmenu.sahne;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.*;
import java.io.*;import java.nio.file.*;import java.util.*;
/** Menü sahnesinin yönetmeni: hangi sahne, kamera nerede, ne kıpırdıyor. */
public final class Yonetmen {
 public static final Yonetmen BEN=new Yonetmen();
 public enum Hal{MENU,YAKIN,EKRAN,UZAY}
 private static final String[] ADLAR={"oda","kuzey","kamp","sabah"};
 private final Motor motor=new Motor();public final Kamera kam=new Kamera();final Varliklar var=new Varliklar();
 private final Orgu parcacik=new Orgu(),isikli=new Orgu(),kalp=new Orgu(),ekran=new Orgu(),top=new Orgu();
 private Sahne sahne;private int no=-1,sonraki=-1;private float karart=1,karartHedef;
 public Hal hal=Hal.MENU;float zaman,kopma,kopmaHedef,kopmaHiz=.6f;public float warp,warpHedef;
 private long son,kareNo=-1;private GpuTextureView resim;private Runnable sonra;private float sonraT;
 private double fx=.5,fy=.5;private final Random r=new Random();
 private final Properties ayar=new Properties();private final Path ayarYol=Path.of("config","cinarmenu.properties");
 public final Uzay uzay=new Uzay();
 static final class P{float x,y,z,vx,vy,vz,om,yas,s,r,g,b,par;int tur;}
 private final List<P> tane=new ArrayList<>();private float[][] kar;
 private Yonetmen(){try(var in=Files.newBufferedReader(ayarYol)){ayar.load(in);}catch(IOException e){}}
 private void kaydet(){try{Files.createDirectories(ayarYol.getParent());try(var o=Files.newBufferedWriter(ayarYol)){ayar.store(o,"CinarCraft menu");}}catch(IOException e){}}
 public boolean sessiz(){return ayar.getProperty("sessiz","0").equals("1");}
 public void sesDegistir(){ayar.setProperty("sessiz",sessiz()?"0":"1");kaydet();sesUygula();}
 public void sesUygula(){var mc=Minecraft.getInstance();if(mc.level==null&&sessiz())mc.getMusicManager().stopPlaying();}
 public String sahneAdi(){return sahne==null?"":sahne.bilgi.get("ad").getAsString();}
 public void sonrakiSahne(){int s=(Math.max(0,sonraki>=0?sonraki:no)+1)%ADLAR.length;sonraki=s;karartHedef=1;ayar.setProperty("sahne",""+s);kaydet();}
 private void ac(int i){Sahne y;try{y=Sahne.yukle(ADLAR[i]);}catch(RuntimeException e){if(sahne==null&&i!=0){ac(0);return;}if(sahne==null)throw e;org.slf4j.LoggerFactory.getLogger("cinarmenu").error("Sahne açılamadı",e);return;}if(sahne!=null)sahne.kapat();no=i;sahne=y;tane.clear();kar=null;if(hal!=Hal.UZAY)kamera(hal,0);}
 /** kamerayı bir hâle götürür; sure=0 anında */
 public void kamera(Hal h,float sure){
  hal=h;if(sahne==null)return;var a=sahne.bilgi.getAsJsonArray(switch(h){case YAKIN->"yakin";case EKRAN->"ekran";default->"kam";});
  float[] p=Sahne.d(a.get(0).getAsJsonArray()),b=Sahne.d(a.get(1).getAsJsonArray());float f=a.get(2).getAsFloat();if(sure<=0)kam.koy(p,b,f);else kam.git(p,b,f,sure);
 }
 public void sonra(float t,Runnable r){sonraT=t;sonra=r;}
 public boolean mesgul(){return sonra!=null;}
 /** tek oyunculu/çok oyunculu: sahne parçalanır, uzaya çıkılır */
 public void uzayaCik(){hal=Hal.UZAY;kopmaHedef=1;kopmaHiz=.62f;float[] o=sahne.dizi("oyuncu");uzay.taban=new float[]{o[0]-2.9f,o[1]+2.0f,o[2]+5.2f};uzayKamera(1.7f);ses(SoundEvents.AMETHYST_BLOCK_BREAK,.5f,.6f);}
 public void uzayKamera(float sure){float[] c=uzay.taban;hal=Hal.UZAY;kopmaHedef=1;kam.git(c,new float[]{c[0],c[1]-.05f,c[2]-6},52,sure);}
 public void uzaydanDon(){hal=Hal.MENU;uzay.kapat();kopmaHedef=0;kopmaHiz=.75f;kamera(Hal.MENU,1.3f);}
 /** dünyadan çıkınca: ışık hızı, sonra sahne yeniden kurulur */
 public void dunyadanDonus(){hal=Hal.MENU;uzay.kapat();kopma=1;kopmaHedef=1;warp=1.6f;warpHedef=1.6f;donusT=0;karart=1;karartHedef=0;kamera(Hal.MENU,0);}
 private float donusT=-1;
 static void ses(SoundEvent s,float v,float p){if(!BEN.sessiz())Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s,p,v));}
 static void ses(net.minecraft.core.Holder<SoundEvent> s,float v,float p){ses(s.value(),v,p);}
 public GpuTextureView kare(){
  var mc=Minecraft.getInstance();long simdi=System.nanoTime();float dt=son==0?.016f:Math.min(.1f,(simdi-son)/1e9f);if(resim!=null&&simdi-son<2_000_000L)return resim;son=simdi;zaman+=dt;
  if(sahne==null){int i=0;try{i=Integer.parseInt(ayar.getProperty("sahne","0"));}catch(NumberFormatException e){}ac(Math.floorMod(i,ADLAR.length));karart=1;karartHedef=0;}
  if(Sahne.DEV!=null&&(int)zaman!=(int)(zaman-dt))try{if(Files.getLastModifiedTime(Sahne.DEV.resolve(ADLAR[no]+".csh")).toMillis()!=sahne.zaman)ac(no);}catch(Exception e){}
  var w=mc.getWindow();int gw=Math.max(16,w.getWidth()),gh=Math.max(16,w.getHeight());double mx=mc.mouseHandler.xpos()/Math.max(1,w.getScreenWidth()),my=mc.mouseHandler.ypos()/Math.max(1,w.getScreenHeight());
  fx+=(kis(mx)-fx)*Math.min(1,dt*6);fy+=(kis(my)-fy)*Math.min(1,dt*6);
  karart+=Math.signum(karartHedef-karart)*Math.min(Math.abs(karartHedef-karart),dt*3.2f);
  if(sonraki>=0&&karart>=1){ac(sonraki);sonraki=-1;karartHedef=0;}
  kopma+=Math.signum(kopmaHedef-kopma)*Math.min(Math.abs(kopmaHedef-kopma),dt*kopmaHiz);warp+=(warpHedef-warp)*Math.min(1,dt*3.5f);
  if(donusT>=0){donusT+=dt;if(donusT>1.5f){warpHedef=0;kopmaHedef=0;kopmaHiz=.75f;}if(donusT>3){donusT=-1;var.sallama=1.9f;}}
  if(sonra!=null&&(sonraT-=dt)<=0){Runnable q=sonra;sonra=null;q.run();}
  kam.tik(dt);float par=hal==Hal.EKRAN?.0f:hal==Hal.YAKIN?.10f:.24f;
  uzay.farX=mx;uzay.farY=my;kam.hesapla(gw/(float)gh,(float)(fx-.5)*par*2,(float)(.5-fy)*par,0);
  ciz(dt,gw,gh);
  resim=motor.ciz(gw,gh,kam,new Sahne[]{sahne});return resim;
 }
 private static double kis(double v){return Math.max(0,Math.min(1,v));}
 private void ciz(float dt,int gw,int gh){
  motor.parca.clear();var m=motor;m.zaman=zaman;m.titreme=.9f+.10f*(float)Math.sin(zaman*9.1)+.07f*(float)Math.sin(zaman*23.7+1)+.05f*(float)Math.sin(zaman*41.3+2);m.kopma=kopma;m.warp=warp;m.karart=karart;
  float[] s=sahne.dizi("sis");System.arraycopy(s,0,m.sis,0,4);m.sis[3]*=(1-kopma);m.poz=sahne.sayi("poz",1);m.gokT=sahne.sayi("gok",0);m.gokT2=4;m.gokG=Math.min(1,kopma*1.8f);
  sahne.atlas.tik(zaman);
  for(Orgu o:new Orgu[]{parcacik,isikli,kalp,ekran,top}){o.sifirla();o.isikKaynak=sahne;}
  // oyuncu
  float[] o=sahne.dizi("oyuncu");var.basla();var.sahne=sahne;if(var.skin==null||((int)(zaman*2)!=(int)((zaman-dt)*2)))try{var.skin=com.dortlu.Skins.previewSkin();}catch(Throwable t){}
  float ox=o[0],oy=o[1],oz=o[2],oyaw=o[3];if(kopma>0){float k=Math.min(1,kopma);oy+=k*(.35f+.12f*(float)Math.sin(zaman*.8));}
  float[] bas=kam.ekran(ox,oy+1.62f,oz);float dy=(float)((fx-bas[0])*105),dx=(float)((fy-bas[1])*70);
  float hy=Varliklar.kis(-dy-oyaw*0f,-62,62),hx=Varliklar.kis(dx,-38,38);var.govde+=(hy*.22f-var.govde)*Math.min(1,dt*3);var.bakY+=(hy-var.govde-var.bakY)*Math.min(1,dt*9);var.bakX+=(hx-var.bakX)*Math.min(1,dt*9);
  var.sallama=Math.max(0,var.sallama-dt);var.savurma=Math.max(0,var.savurma-dt*3.2f);var.yuzme=Math.min(1,kopma*1.5f);var.sevT+=dt;var.sevK+=dt;
  float uz=Math.min(1,kopma*1.6f);for(var g:new int[]{0}){}
  var.uzayIsik=uz;
  var.oyuncu(ox,oy,oz,oyaw,zaman,true);
  if(kopma<.98f){float[] t=sahne.dizi("tilki"),k=sahne.dizi("kurt");float u=kopma*kopma*9;
   var.tilki(t[0]-u*.6f,t[1]+u*.5f,t[2]-u,t[3],zaman,bakis(t),sahne.sayi("tilkiUyur",0)>0);var.kurt(k[0]-u*.8f,k[1]+u*.9f,k[2]-u*1.2f,k[3],zaman,bakis(k));}
  var.bitir(m);
  ekranCiz();if(ekran.n>0&&ekranDoku!=null)m.parca.add(new Motor.Parca(ekran,ekranDoku.getTextureView(),false));
  parcaciklar(dt);
  if(hal==Hal.UZAY||kopma>.3f)uzay.ciz(this,m,dt,fx,fy);
  m.parca.add(new Motor.Parca(parcacik,null,false));m.parca.add(new Motor.Parca(top,null,false));
  if(kalp.n>0)m.parca.add(new Motor.Parca(kalp,Minecraft.getInstance().getTextureManager().getTexture(Identifier.parse("minecraft:textures/particle/heart.png")).getTextureView(),false));
  if(isikli.n>0)m.parca.add(new Motor.Parca(isikli,null,true));
 }
 /** hayvanın imlece bakma açısı */
 private float bakis(float[] h){float[] e=kam.ekran(h[0],h[1]+.5f,h[2]);float d=(float)(fx-e[0]);float ist=(float)Math.toDegrees(Math.atan2(d*4.2f,1));return Varliklar.kis(sar(-ist-h[3]),-55,55);}
 static float sar(float a){a%=360;return a>180?a-360:a<-180?a+360:a;}
 // ---- parçacıklar
 private P p(int tur,float x,float y,float z,float vx,float vy,float vz,float om,float s,float r,float g,float b,float par){P q=new P();q.tur=tur;q.x=x;q.y=y;q.z=z;q.vx=vx;q.vy=vy;q.vz=vz;q.om=om;q.s=s;q.r=r;q.g=g;q.b=b;q.par=par;tane.add(q);return q;}
 private float n(){return r.nextFloat()*2-1;}
 private void parcaciklar(float dt){
  int say=(int)sahne.sayi("kar",0);
  if(say>0&&kopma<.9f){if(kar==null){kar=new float[say][];for(int i=0;i<say;i++)kar[i]=new float[]{n()*11,r.nextFloat()*9-1,n()*12-3,.5f+r.nextFloat()*.7f,r.nextFloat()*7,.012f+.016f*r.nextFloat()};}
   for(float[] k:kar){k[1]-=dt*k[3];k[0]+=dt*(.25f+.25f*(float)Math.sin(zaman*.8+k[4]));if(k[1]<0){k[1]=8;k[0]=n()*11;}if(k[0]>11)k[0]-=22;float[] L=new float[6];parcacik.ambR=parcacik.ambG=.05f;parcacik.ambB=.08f;parcacik.kup(k[0],k[1],k[2],k[5],.95f,.97f,1,-1);}}
  for(float[] a:sahne.dizi2("atesler")){if(kopma>.05f)break;if(r.nextFloat()<dt*14)p(1,a[0]+n()*.25f,a[1]+.2f,a[2]+n()*.25f,n()*.25f,.9f+r.nextFloat()*.9f,n()*.25f,1.2f+r.nextFloat(),.012f+r.nextFloat()*.012f,1,.55f,.18f,5);
   if(r.nextFloat()<dt*5)p(5,a[0]+n()*.12f,a[1]+.7f,a[2]+n()*.12f,.05f+n()*.05f,.5f,n()*.05f,2.4f,.028f,.2f,.19f,.19f,-1);}
  if(sahne.sayi("toz",0)>0&&r.nextFloat()<dt*6)p(2,n()*4,.4f+r.nextFloat()*3,n()*2.5f,n()*.05f,.02f,n()*.05f,6,.008f,1,.85f,.6f,.9f);
  for(var it=tane.iterator();it.hasNext();){P q=it.next();q.yas+=dt;if(q.yas>q.om){it.remove();continue;}float k=1-q.yas/q.om;
   q.x+=q.vx*dt;q.y+=q.vy*dt;q.z+=q.vz*dt;
   switch(q.tur){
    case 1->{q.vx+=n()*dt*2;q.vz+=n()*dt*2;parcacik.kup(q.x,q.y,q.z,q.s*k,q.r,q.g*(.4f+.6f*k),q.b,q.par*k+.3f);}
    case 2->{float a=Math.min(1,Math.min(q.yas,q.om-q.yas));parcacik.kup(q.x,q.y,q.z,q.s*a,q.r,q.g,q.b,q.par*a);}
    case 3->{q.vy-=dt*.5f;kalp.kare(kam,q.x,q.y,q.z,q.s*Math.min(1,k*3),1,1,1,1.3f);}
    case 4->{q.vy-=9*dt;parcacik.kup(q.x,q.y,q.z,q.s*k,.95f,.97f,1,-1);}
    case 5->{float b=q.s*(1+q.yas*1.1f)*Math.min(1,q.yas*3);parcacik.kup(q.x,q.y,q.z,b*k,q.r,q.g,q.b,-1);}
    case 6->{ // kartopu
     q.vy-=8.5f*dt;top.kup(q.x,q.y,q.z,.085f,.97f,.98f,1,-1);boolean carp=q.y<sahne.sayi("yer",.05f)+.05f||q.z<-9;float[][] h={sahne.dizi("oyuncu"),sahne.dizi("tilki"),sahne.dizi("kurt")};
     for(int i=0;i<3;i++){float[] e=h[i];float bo=i==0?1.9f:.75f,en=i==0?.4f:.5f;if(Math.abs(q.x-e[0])<en&&Math.abs(q.z-e[2])<en&&q.y>e[1]&&q.y<e[1]+bo){carp=true;if(i==0)var.sallama=1.4f;if(i==1)var.sevT=0;if(i==2)var.sevK=0;}}
     if(carp){it.remove();List<P> y=new ArrayList<>();for(int i=0;i<18;i++){P z=new P();z.tur=4;z.x=q.x;z.y=q.y+.05f;z.z=q.z+.05f;z.vx=n()*1.6f;z.vy=1+r.nextFloat()*2.2f;z.vz=n()*1.6f+.5f;z.om=.6f+r.nextFloat()*.5f;z.s=.035f;y.add(z);}yeni.addAll(y);ses(SoundEvents.SNOW_BREAK,.8f,1.1f);}}
    default->{}
   }}
  tane.addAll(yeni);yeni.clear();
 }
 private final List<P> yeni=new ArrayList<>();
 // ---- tıklama
 private static boolean kutu(float[] i,float x,float y,float z,float e,float b){float t0=0,t1=99;float[] lo={x-e,y,z-e},hi={x+e,y+b,z+e};for(int k=0;k<3;k++){float a=(lo[k]-i[k])/i[k+3],c=(hi[k]-i[k])/i[k+3];if(a>c){float q=a;a=c;c=q;}t0=Math.max(t0,a);t1=Math.min(t1,c);}return t0<t1;}
 /** 0 yok, 1 tilki, 2 kurt, 3 oyuncu, 4 ekran, 5 kar */
 public int nerede(double mx,double my){if(sahne==null||kopma>.02f||hal==Hal.EKRAN||hal==Hal.UZAY)return 0;float[] i=kam.isin(mx,my),t=sahne.dizi("tilki"),k=sahne.dizi("kurt"),o=sahne.dizi("oyuncu"),e=sahne.dizi("monitor");
  if(kutu(i,t[0],t[1],t[2],.5f,.7f))return 1;if(kutu(i,k[0],k[1],k[2],.38f,.9f))return 2;if(kutu(i,o[0],o[1],o[2],.42f,1.95f))return 3;
  float s=(e[4]-i[2])/i[5],x=i[0]+i[3]*s,y=i[1]+i[4]*s;if(s>0&&x>e[0]&&x<e[2]&&y>e[1]&&y<e[3])return 4;return sahne.sayi("kartopu",0)>0?5:0;}
 public boolean kartopuAtti;
 public boolean tikla(double mx,double my){
  switch(nerede(mx,my)){
   case 1->{var.sevT=0;kalpler(sahne.dizi("tilki"),.75f);ses(SoundEvents.FOX_AMBIENT,.7f,1.15f);return true;}
   case 2->{var.sevK=0;kalpler(sahne.dizi("kurt"),1f);ses(SoundEvents.WOLF_WHINE_BABY,.6f,1f);return true;}
   case 5->{kartopuAtti=true;float[] i=kam.isin(mx,my);P q=p(6,i[0]+i[3]*.6f+.25f,i[1]+i[4]*.6f-.2f,i[2]+i[5]*.6f,i[3]*13,i[4]*13+2.0f,i[5]*13,4,.08f,1,1,1,1);var.savurma=0;ses(SoundEvents.SNOWBALL_THROW,.6f,.8f+r.nextFloat()*.3f);return true;}
   default->{return false;}
  }
 }
 private void kalpler(float[] h,float y){for(int i=0;i<7;i++)p(3,h[0]+n()*.35f,h[1]+y+n()*.12f,h[2]+.25f+n()*.2f,n()*.18f,.75f+r.nextFloat()*.4f,.1f,1.3f+r.nextFloat()*.5f,.075f+r.nextFloat()*.03f,1,1,1,1.4f);}
 public void selam(){var.sallama=1.9f;}
 // ---- bilgisayar ekranı
 private DynamicTexture ekranDoku;private int ekranDk=-1;static final Identifier EKRAN=Identifier.parse("cinarmenu:ekran");
 private static final String[] RAKAM={"757557","262227","717747","717117","557111","747117","747757","711111","757757","757117"};
 private void ekranCiz(){
  var t=java.time.LocalTime.now();int dk=t.getHour()*60+t.getMinute();if(ekranDk!=dk){ekranDk=dk;NativeImage i=duvarKagidi(t.getHour(),t.getMinute());if(ekranDoku==null){ekranDoku=new DynamicTexture(()->"cinar ekran",i);Minecraft.getInstance().getTextureManager().register(EKRAN,ekranDoku);}else{ekranDoku.setPixels(i);ekranDoku.upload();}}
  float[] e=sahne.dizi("monitor");if(kopma>.0f){if(kopma>.25f)return;}
  float a=1.15f;ekran.kose(e[0],e[3],e[4],0,0,a,a,a,0,0,0,1,1,1,.1f);ekran.kose(e[2],e[3],e[4],1,0,a,a,a,0,0,0,1,1,1,.1f);ekran.kose(e[2],e[1],e[4],1,1,a,a,a,0,0,0,1,1,1,.1f);ekran.kose(e[0],e[1],e[4],0,1,a,a,a,0,0,0,1,1,1,.1f);
 }
 private static NativeImage duvarKagidi(int sa,int dk){
  int W=176,H=99;NativeImage o=new NativeImage(W,H,false);Random q=new Random(5);
  double[] dag=new double[W],dag2=new double[W];for(int x=0;x<W;x++){dag[x]=74+7*Math.sin(x*.05)+4*Math.sin(x*.13+1)+2*Math.sin(x*.31);dag2[x]=84+5*Math.sin(x*.07+2)+3*Math.sin(x*.21);}
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){double k=y/(double)H,b=.5+.5*Math.sin(x*.035+y*.05+Math.sin(y*.09)*1.4);double r=.10+.20*k+.10*b*k,g=.05+.07*k+.05*b*k,bl=.28+.30*k+.10*b;
   if(Math.hypot(x-134,y-27)<11){r=.98;g=.90;bl=.80;}else{double d=Math.hypot(x-134,y-27);r+=.35*Math.exp(-d/16);g+=.22*Math.exp(-d/16);bl+=.25*Math.exp(-d/16);}
   if(y>dag[x]){r=.16;g=.09;bl=.33;}if(y>dag2[x]){r=.07;g=.05;bl=.17;}o.setPixel(x,y,renk(r,g,bl));}
  for(int i=0;i<90;i++){int x=q.nextInt(W),y=q.nextInt(66);double v=.4+.6*q.nextDouble();if(Math.hypot(x-134,y-27)>13)o.setPixel(x,y,renk(v,v,v));}
  String s=String.format("%02d:%02d",sa,dk);int px=6,x=W/2-(4*4*px/2+px)+px/2,y=34;px=3;x=W/2-(4*4+2)*px/2;
  for(char c:s.toCharArray()){if(c==':'){kare(o,x,y+px,px);kare(o,x,y+3*px,px);x+=2*px;continue;}int[] g=RKM[c-'0'];for(int yy=0;yy<5;yy++)for(int xx=0;xx<3;xx++)if((g[yy]>>(2-xx)&1)==1)kare(o,x+xx*px,y+yy*px,px);x+=4*px;}
  for(int xx=0;xx<W;xx++)for(int yy=H-8;yy<H;yy++)o.setPixel(xx,yy,renk(.06,.05,.12));int[] rk={0xff4caf50,0xffe0a030,0xff3f8fe0,0xffd04848,0xffb060e0};for(int i=0;i<5;i++)for(int a=0;a<5;a++)for(int b=0;b<5;b++)o.setPixel(W/2-20+i*8+a,H-7+b,rk[i]);
  return o;
 }
 private static final int[][] RKM={{7,5,5,5,7},{2,6,2,2,7},{7,1,7,4,7},{7,1,7,1,7},{5,5,7,1,1},{7,4,7,1,7},{7,4,7,5,7},{7,1,1,1,1},{7,5,7,5,7},{7,5,7,1,7}};
 private static void kare(NativeImage o,int x,int y,int s){for(int a=0;a<s;a++)for(int b=0;b<s;b++)o.setPixel(x+a,y+b,0xffffffff);}
 private static int renk(double r,double g,double b){return 0xff000000|k(r)<<16|k(g)<<8|k(b);}private static int k(double v){return (int)(Math.max(0,Math.min(1,v))*255);}
 // ---- ekrana basma
 public void bas(GuiGraphicsExtractor g){var v=kare();g.blit(v,motor.ornek(),0,0,g.guiWidth(),g.guiHeight(),0,1,TERS?1:0,TERS?0:1);}
 static final boolean TERS=true;
 /** menü dışı ekranların arkası: ayarlarda bilgisayarın duvar kağıdı, ötekilerde sahne */
 public void arka(GuiGraphicsExtractor g){
  if(hal!=Hal.EKRAN||kam.gidiyor()){bas(g);return;}
  if(kagit==null){kagit=new DynamicTexture(()->"cinar kagit",buyukKagit());Minecraft.getInstance().getTextureManager().register(KAGIT,kagit);}
  int w=g.guiWidth(),h=g.guiHeight();float a=w*9f/(h*16f),u=Math.min(a,1)*.5f,v=Math.min(1/a,1)*.5f;g.blit(KAGIT,0,0,w,h,.5f-u,.5f+u,.5f-v,.5f+v);
  long t=System.currentTimeMillis();for(int i=0;i<46;i++){float x=(i*97.3f)%w,y=(i*53.9f)%(h*.62f);float p=.5f+.5f*(float)Math.sin(t*.0016*(1+i%4*.4)+i);int s=i%9==0?2:1;g.fill((int)x,(int)y,(int)x+s,(int)y+s,(int)(p*210)<<24|0xffffff);}
  float k=(t%5200)/900f;if(k<1){int x=(int)(w*(.15+.6*k)),y=(int)(h*(.08+.22*k));for(int i=0;i<14;i++)g.fill(x-i*2,y-i*2*h/w,x-i*2+2,y-i*2*h/w+1,(int)(230*(1-k)*(1-i/14f))<<24|0xffffff);}
 }
 /** arka plan bulanıklaştırılmasın mı */
 public boolean net(){return hal==Hal.EKRAN||hal==Hal.UZAY;}
 private DynamicTexture kagit;private static final Identifier KAGIT=Identifier.parse("cinarmenu:kagit");
 private static NativeImage buyukKagit(){int W=480,H=270;NativeImage o=new NativeImage(W,H,false);Random q=new Random(9);double ax=372,ay=64;for(int y=0;y<H;y++)for(int x=0;x<W;x++){int X=x/3*3,Y=y/3*3;double k=Y/(double)H,b=.5+.5*Math.sin(X*.012+Y*.018+Math.sin(Y*.03)*1.5);double r=.055+.13*k+.05*b*k,g=.035+.05*k+.03*b*k,bl=.17+.24*k+.06*b,d=Math.hypot(X-ax,Y-ay);if(d<24){r=.96;g=.88;bl=.80;}else{r+=.30*Math.exp(-d/34);g+=.19*Math.exp(-d/34);bl+=.22*Math.exp(-d/34);}
   double d1=196+17*Math.sin(X*.018)+9*Math.sin(X*.043+1)+5*Math.sin(X*.1),d2=226+12*Math.sin(X*.025+2)+7*Math.sin(X*.07);if(Y>d1){r=.105;g=.06;bl=.235;}if(Y>d2){r=.05;g=.035;bl=.125;}o.setPixel(x,y,renk(r,g,bl));}
  for(int i=0;i<170;i++){int x=q.nextInt(W),y=q.nextInt(180);double v=.3+.6*q.nextDouble();if(Math.hypot(x-ax,y-ay)>27)o.setPixel(x,y,renk(v,v,v));}return o;}
 /** karakterin başının ekrandaki yeri (0..1) */
 public float[] basYeri(){if(sahne==null)return new float[]{.7f,.3f,1};float[] o=sahne.dizi("oyuncu");return kam.ekran(o[0],o[1]+2.08f+(kopma>0?.35f*kopma:0),o[2]);}
 public float[] ayakYeri(){if(sahne==null)return new float[]{.7f,.8f,1};float[] o=sahne.dizi("oyuncu");return kam.ekran(o[0],o[1]-.05f,o[2]);}
 public float kopma(){return kopma;}
}

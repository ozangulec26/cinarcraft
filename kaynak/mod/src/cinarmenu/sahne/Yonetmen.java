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
 private static final String[] ADLAR={"oda","kuzey","kamp","sabah","nether","son","gezegen","evren","okyanus","kiraz","col","magara","yankoy","kale","istila","ejderha","kusatma","mezarlik","buyucu","taht","zindan","krallik","endkapi","sonyer"};
 public static final String[] ISIMLER={"Sıcak Oda","Kuzey Işıkları","Kamp Ateşi","Karlı Sabah","Nether","End","Yabancı Gezegen","Çarpışan Evrenler","Okyanus Dibi","Kiraz Vadisi","Çöl Gün Batımı","Kristal Mağara","Yanan Köy","Kale Köprüsü","Zombi İstilası","Ejderha Saldırısı","Kale Kuşatması","Lanetli Mezarlık","Büyücü Kulesi","Taht Odası","Zindan","Şafakta Krallık","End Kapısı","Son Kaldığın Yer"};
 public static final int SONYER=23;
 /** ilk RPG sahnesinin sırası; menüde bunlar üstte durur */
 public static final int RPG=12;
 /** hiç seçim yapılmadıysa açılan sahne */
 public static int varsayilan=Yonetmen.class.getResource("/com/dortlu/rol/RolMod.class")!=null?20:0;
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
 private static java.lang.reflect.Field ARA;private static boolean araYok;
 /** menü müziği bitince yarım dakika beklemesin, hemen baştan başlasın */
 private static void muzikArasi(Minecraft mc){if(araYok)return;try{if(ARA==null){ARA=net.minecraft.client.sounds.MusicManager.class.getDeclaredField("nextSongDelay");ARA.setAccessible(true);}var m=mc.getMusicManager();if(ARA.getInt(m)>25)ARA.setInt(m,25);}catch(ReflectiveOperationException e){araYok=true;}}
 public int sahneNo(){return sonraki>=0?sonraki:Math.max(0,no);}
 public void sahneSec(int s){if(s==sahneNo())return;sonraki=Math.floorMod(s,ADLAR.length);karartHedef=1;ayar.setProperty("sahne",""+sonraki);kaydet();}
 // ---- canlılar: iki yer, her türden seçilebilir
 private final Canlilar canli=new Canlilar();private final String[] hayvan=new String[2];final float[] sev={9,9};
 public String hayvan(int i){if(hayvan[i]==null){String h=ayar.getProperty("canli"+i,i==0?"fox":"wolf");hayvan[i]=h.isEmpty()||Canlilar.liste().contains(h)?h:i==0?"fox":"wolf";}return hayvan[i];}
 public void hayvanSec(int i,String h){hayvan[i]=h;sev[i]=0;ayar.setProperty("canli"+i,h);kaydet();if(sahne!=null&&!h.isEmpty())kalpler(yerH(i),Canlilar.boy(h)*.9f);}
 public static List<String> canliListe(){return Canlilar.liste();}
 public static String canliAd(String h){return Canlilar.ad(h);}
 private float[] yerH(int i){return sahne.dizi(i==0?"tilki":"kurt");}
 // ---- yürüyen karakter
 private final float[] yer=new float[4];private float vy,durus=9,hiz;private List<float[]> yol;private int yolNo;private boolean yerde=true,kos;private final float[] isaret={0,0,0,0};private float adimSes;
 private void eve(){float[] o=sahne.dizi("oyuncu");System.arraycopy(o,0,yer,0,4);vy=0;yol=null;hiz=0;durus=9;isaret[3]=0;}
 /** ekranda tıklanan yere yürüt */
 public boolean yurut(double mx,double my){
  if(sahne==null||kopma>.02f||hal!=Hal.MENU)return false;var y=sahne.yuru.yol(kam.isin(mx,my),yer);if(y==null){ses(SoundEvents.NOTE_BLOCK_BASS,.25f,.7f);return false;}
  yol=y;yolNo=1;float l=0;for(int i=1;i<y.size();i++)l+=(float)Math.hypot(y.get(i)[0]-y.get(i-1)[0],y.get(i)[2]-y.get(i-1)[2]);kos=l>3.2f;float[] s=y.get(y.size()-1);isaret[0]=s[0];isaret[1]=s[1];isaret[2]=s[2];isaret[3]=1;return true;}
 public boolean evde(){if(sahne==null)return true;float[] o=sahne.dizi("oyuncu");return yol==null&&Math.hypot(yer[0]-o[0],yer[2]-o[2])<1.3;}
 public boolean yurumeBiliyor(){return ayar.getProperty("yurudu","0").equals("1");}
 public void yurudu(){if(!yurumeBiliyor()){ayar.setProperty("yurudu","1");kaydet();}}
 private void yuruTik(float dt){
  isaret[3]=yol!=null?Math.max(.35f,isaret[3]-dt*1.2f):Math.max(0,isaret[3]-dt*2);var h=var.h;h[0]=1;float hedef=0;
  if(yol!=null){float[] n=yol.get(yolNo);float dx=n[0]-yer[0],dz=n[2]-yer[2],u=(float)Math.hypot(dx,dz);
   if(u<.10f){if(++yolNo>=yol.size()){yol=null;durus=0;}}
   else{hedef=kos?5.4f:3.6f;float yaw=(float)Math.toDegrees(Math.atan2(-dx,dz));float f=sar(yaw-yer[3]);yer[3]=sar(yer[3]+f*Math.min(1,dt*11));h[6]+=(Varliklar.kis(f/60,-1,1)-h[6])*Math.min(1,dt*8);
    float a=Math.min(u,hiz*dt);float ex=yer[0]+dx/u*a,ez=yer[2]+dz/u*a;
    float on=sahne.yuru.zemin(yer[0]+dx/u*.42f,yer[1]+1.3f,yer[2]+dz/u*.42f);if(yerde&&on>yer[1]+.56f&&on<yer[1]+1.2f){vy=8.3f;yerde=false;}
    float ora=sahne.yuru.zemin(ex,yer[1]+1.3f,ez);if(!(ora>yer[1]+.57f)){yer[0]=ex;yer[2]=ez;}}
  }else{durus+=dt;h[6]*=Math.max(0,1-dt*8);}
  hiz+=(hedef-hiz)*Math.min(1,dt*(hedef>hiz?9:14));
  float z=sahne.yuru.zemin(yer[0],yer[1]+.6f,yer[2]);if(Float.isNaN(z))z=-40;vy-=27*dt;float ny=yer[1]+vy*dt;
  if(ny<=z){if(!yerde&&vy<-5){h[5]=Math.min(1,-vy*.075f);adim(.5f,.8f);}if(z>yer[1])ny=yer[1]+(z-yer[1])*Math.min(1,dt*22);else ny=z;vy=0;yerde=true;if(z>yer[1]&&z-ny<.01f)ny=z;}else if(yer[1]-z>.12f||vy>0)yerde=false;else{ny=z;vy=0;yerde=true;}
  yer[1]=ny;if(yer[1]<-20)eve();
  float g=Math.min(1,hiz/4.2f);h[1]+=((hiz>4.1f?1:0)-h[1])*Math.min(1,dt*8);h[2]=g;h[3]+=((yerde?0:1)-h[3])*Math.min(1,dt*(yerde?16:12));h[4]+=(vy/20-h[4])*Math.min(1,dt*14);h[5]*=Math.max(0,1-dt*7);
  var.adimHiz=yerde?Math.min(1,hiz/4.4f):var.adimHiz*Math.max(0,1-dt*5);var.adimPos+=hiz*dt*(hiz>4.1f?2.75f:2.95f);
  if(yerde&&hiz>1){adimSes+=hiz*dt;if(adimSes>1.75f){adimSes=0;adim(.16f,1);}}
 }
 private void adim(float v,float p){var s=switch(sahne.bilgi.has("adim")?sahne.bilgi.get("adim").getAsString():"stone"){case "snow"->SoundEvents.SNOW_STEP;case "wood"->SoundEvents.WOOL_STEP;case "grass"->SoundEvents.GRASS_STEP;case "gravel"->SoundEvents.GRAVEL_STEP;case "sand"->SoundEvents.SAND_STEP;default->SoundEvents.STONE_STEP;};ses(s,v,p*(.9f+.2f*r.nextFloat()));}
 /** zemine oturan yumuşak gölge */
 private void golge(float x,float y,float z,float R,float k,float kay){
  float[] g=sahne.dizi("golge");float cx=x+g[0]*kay*R,cz=z+g[1]*kay*R;for(float a=(float)Math.floor((cx-R)*4)/4;a<cx+R;a+=.25f)for(float b=(float)Math.floor((cz-R)*4)/4;b<cz+R;b+=.25f){float f=sahne.yuru.zemin(a+.125f,y+.35f,b+.125f);if(!(f>y-3.5f))continue;float s=k*Math.max(0,1-(y-f)*.42f),e=f+.014f+kay*.004f;if(s<=0)continue;
   for(int q=0;q<4;q++){float X=a+(q==1||q==2?.25f:0),Z=b+(q>1?.25f:0);golge.kose(X,e,Z,(X-cx)/R*.5f+.5f,(Z-cz)/R*.5f+.5f,0,0,0,0,0,0,0,0,0,s);}}
 }
 public float panel;private float yan;private boolean denendi;private final Orgu golge=new Orgu();
 public String sahneAdi(){return sahne==null?"":sahne.bilgi.get("ad").getAsString();}
 public void sonrakiSahne(){int s=(Math.max(0,sonraki>=0?sonraki:no)+1)%ADLAR.length;sonraki=s;karartHedef=1;ayar.setProperty("sahne",""+s);kaydet();}
 private void ac(int i){Sahne y;try{y=Sahne.yukle(ADLAR[i]);}catch(RuntimeException e){if(sahne==null&&i!=0){ac(0);return;}if(sahne==null)throw e;org.slf4j.LoggerFactory.getLogger("cinarmenu").error("Sahne açılamadı",e);return;}if(sahne!=null)sahne.kapat();no=i;sahne=y;eve();tane.clear();kar=null;if(hal!=Hal.UZAY)kamera(hal,0);}
 /** kamerayı bir hâle götürür; sure=0 anında */
 public void kamera(Hal h,float sure){
  hal=h;if(sahne==null)return;var a=sahne.bilgi.getAsJsonArray(switch(h){case YAKIN->"yakin";case EKRAN->"ekran";default->"kam";});
  float[] p=Sahne.d(a.get(0).getAsJsonArray()),b=Sahne.d(a.get(1).getAsJsonArray());float f=a.get(2).getAsFloat();if(h==Hal.YAKIN){float[] o=sahne.dizi("oyuncu");for(int i=0;i<3;i++){p[i]+=yer[i]-o[i];b[i]+=yer[i]-o[i];}}if(sure<=0)kam.koy(p,b,f);else kam.git(p,b,f,sure);
 }
 public void sonra(float t,Runnable r){sonraT=t;sonra=r;}
 public boolean mesgul(){return sonra!=null;}
 /** tek oyunculu/çok oyunculu: sahne parçalanır, uzaya çıkılır */
 private static final float[][] GECIS={ // tür, renk, merkez: 1 yanar, 2 çöker, 3 girdaba girer, 4 dalgalanır, 5 rüzgâra kapılır, 6 lava gömülür, 7 ışığa yükselir, 8 donup kırılır
  {4,1.5f,.85f,.35f,0,0,0},{8,.35f,1.5f,1.25f,0,0,0},{1,1.4f,.75f,.22f,0,0,0},{5,1.2f,1.05f,1.1f,0,0,0},{6,2.2f,.7f,.12f,0,0,0},{3,1.1f,.35f,1.9f,0,9,-12},{7,1.8f,.65f,.3f,0,0,0},{3,1.6f,1.1f,1.8f,1,9,-17},{4,.25f,1.1f,1.5f,0,0,0},{5,1.7f,.75f,1.1f,0,0,0},{5,1.6f,.95f,.4f,0,0,0},{8,1.0f,.6f,1.8f,0,0,0},
  {1,2.4f,.85f,.16f,0,0,0},{2,.7f,.9f,1.4f,0,0,0},{6,1.6f,.10f,.08f,0,0,0},{1,2.8f,.6f,.10f,0,0,0},{2,2.0f,.75f,.2f,0,0,0},{7,.3f,1.5f,1.6f,0,0,0},{3,1.3f,.45f,2.1f,-1.5f,3,-8},{4,2.0f,1.4f,.45f,0,0,0},{6,2.4f,.8f,.14f,0,0,0},{7,1.8f,1.35f,.75f,0,0,0},{3,.25f,1.7f,1.5f,.5f,2.7f,-9.5f},{7,.7f,1.0f,1.8f,0,0,0}};
 private void gecisSesi(){switch(no<0?0:(int)GECIS[no][0]){case 1->{ses(SoundEvents.FIRECHARGE_USE,.5f,.6f);ses(SoundEvents.FIRE_AMBIENT,1,.8f);if(no==15)ses(SoundEvents.ENDER_DRAGON_GROWL,.35f,.9f);}case 2->{ses(SoundEvents.GENERIC_EXPLODE,.35f,.7f);ses(SoundEvents.LIGHTNING_BOLT_THUNDER,.3f,1);ses(SoundEvents.DEEPSLATE_BREAK,.8f,.6f);}case 3->ses(no==22?SoundEvents.END_PORTAL_SPAWN:SoundEvents.PORTAL_TRIGGER,.3f,1.2f);case 4->{ses(SoundEvents.AMETHYST_BLOCK_CHIME,1,.7f);ses(no==8?SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE:SoundEvents.BELL_BLOCK,.35f,1);}case 5->{ses(SoundEvents.BREEZE_WIND_CHARGE_BURST,.6f,.6f);ses(SoundEvents.ELYTRA_FLYING,.12f,1.4f);}case 6->{ses(SoundEvents.LAVA_AMBIENT,1,.7f);ses(SoundEvents.LAVA_POP,1,.6f);ses(SoundEvents.DEEPSLATE_BREAK,.6f,.5f);}case 7->ses(no==17?SoundEvents.SOUL_ESCAPE.value():SoundEvents.BEACON_ACTIVATE,no==17?1:.4f,.9f);case 8->{ses(SoundEvents.GLASS_BREAK,.5f,.6f);ses(SoundEvents.AMETHYST_BLOCK_CHIME,1,.5f);}default->{}}}
 /** geçiş sürerken havayı dolduran parçacıklar */
 private void gecisTozu(float dt){
  if(kopmaHedef<1||kopma<=0||kopma>.6f||no<0)return;float[] g=GECIS[no],o=sahne.dizi("oyuncu");int t=(int)g[0];float m=Math.max(g[1],Math.max(g[2],g[3])),R=g[1]/m,G=g[2]/m,B=g[3]/m;
  for(float w=dt*170;w>0;w--){if(w<1&&r.nextFloat()>w)break;float x=o[0]-2+n()*8,y=o[1]+r.nextFloat()*3,z=o[2]-3+n()*8,s=.02f+.03f*r.nextFloat();
   switch(t){case 1->p(1,x,y,z,n(),3+4*r.nextFloat(),n(),1.2f,s*1.2f,1,.5f,.14f,6);case 2->p(5,x,y-.5f,z,n()*2,1+2*r.nextFloat(),n()*2,1.1f,.07f,.32f,.30f,.30f,-1);
    case 3->{float X=g[4]+n()*9,Y=g[5]+n()*3,Z=g[6]+n()*9;p(2,X,Y,Z,(g[4]-X)*1.5f+(Z-g[6])*.7f,(g[5]-Y)*1.4f,(g[6]-Z)*1.5f-(X-g[4])*.7f,.65f,s*1.4f,R,G,B,5);}
    case 4->p(no==8?7:2,x,y,z,n()*.6f,1.4f+r.nextFloat()*2,n()*.6f,1.4f,s*1.3f,R,G,B,3);case 5->p(no==9?8:2,x-6,y,z,8+5*r.nextFloat(),n()*1.4f,n()*2,1.3f,no==9?.06f:s,no==9?1:R,no==9?.66f:G,no==9?.8f:B,no==9?-1:1.6f);
    case 6->p(1,x,o[1]-.4f,z,n()*.9f,1.5f+3.5f*r.nextFloat(),n()*.9f,1.1f,s*1.5f,R,G+.12f,B,5);case 7->p(2,x,y,z,0,6+7*r.nextFloat(),0,.8f,s*1.2f,R,G,B,5);
    default->{if(kopma>.22f)p(2,x,y,z,n()*5,1+3*r.nextFloat(),n()*5,.9f,s*1.4f,R,G,B,4);}}}
 }
 private boolean gecici;
 /** "Son Oyunu Aç": son kalınan yerin haritası açılır, kamera karaktere dalar; harita yoksa false */
 public boolean sonYereDal(){if(!SonYer.var())return false;gecici=true;hal=Hal.MENU;if(no!=SONYER){sonraki=SONYER;karartHedef=1;}dal=no==SONYER?.35f:1.15f;return true;}
 private float dal=-1;
 public void uzayaCik(){gecisSesi();hal=Hal.UZAY;kopmaHedef=1;kopmaHiz=.52f;yol=null;hiz=0;float[] o=sahne.dizi("oyuncu");System.arraycopy(o,0,yer,0,3);uzay.taban=new float[]{o[0]-2.9f,o[1]+2.0f,o[2]+5.2f};uzayKamera(1.7f);ses(SoundEvents.AMETHYST_BLOCK_BREAK,.4f,.6f);}
 public void uzayKamera(float sure){float[] c=uzay.taban;hal=Hal.UZAY;kopmaHedef=1;kam.git(c,new float[]{c[0],c[1]-.05f,c[2]-6},52,sure);}
 public void uzaydanDon(){hal=Hal.MENU;uzay.kapat();kopmaHedef=0;kopmaHiz=.75f;kamera(Hal.MENU,1.3f);}
 /** dünyadan çıkınca: ışık hızı, sonra sahne yeniden kurulur */
 public void dunyadanDonus(){if(no==SONYER&&sahne!=null){sahne.kapat();sahne=null;no=-1;}gecici=false;dal=-1;hal=Hal.MENU;uzay.kapat();kopma=1;kopmaHedef=1;warp=1.6f;warpHedef=1.6f;donusT=0;karart=1;karartHedef=0;kamera(Hal.MENU,0);}
 private float donusT=-1;
 static void ses(SoundEvent s,float v,float p){if(!BEN.sessiz())Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s,p,v));}
 static void ses(net.minecraft.core.Holder<SoundEvent> s,float v,float p){ses(s.value(),v,p);}
 public GpuTextureView kare(){
  var mc=Minecraft.getInstance();if(mc.level==null)muzikArasi(mc);long simdi=System.nanoTime();float dt=son==0?.016f:Math.min(.1f,(simdi-son)/1e9f);if(resim!=null&&simdi-son<2_000_000L)return resim;son=simdi;zaman+=dt;
  if(sahne==null){int i=0;try{i=Integer.parseInt(ayar.getProperty("sahne",""+varsayilan));}catch(NumberFormatException e){}ac(i==SONYER&&!SonYer.var()?varsayilan:Math.floorMod(i,ADLAR.length));karart=1;karartHedef=0;}
  if(Sahne.DEV!=null&&(int)zaman!=(int)(zaman-dt))try{if(Files.getLastModifiedTime(Sahne.DEV.resolve(ADLAR[no]+".csh")).toMillis()!=sahne.zaman)ac(no);Path z=Sahne.DEV.resolve("sec");if(Files.exists(z)){int k=Integer.parseInt(Files.readString(z).strip());Files.delete(z);if(k!=no)ac(k);}}catch(Exception e){}
  var w=mc.getWindow();int gw=Math.max(16,w.getWidth()),gh=Math.max(16,w.getHeight());double mx=mc.mouseHandler.xpos()/Math.max(1,w.getScreenWidth()),my=mc.mouseHandler.ypos()/Math.max(1,w.getScreenHeight());
  fx+=(kis(mx)-fx)*Math.min(1,dt*6);fy+=(kis(my)-fy)*Math.min(1,dt*6);
  karart+=Math.signum(karartHedef-karart)*Math.min(Math.abs(karartHedef-karart),dt*3.2f);
  if(sonraki>=0&&karart>=1){ac(sonraki);sonraki=-1;karartHedef=0;}
  kopma+=Math.signum(kopmaHedef-kopma)*Math.min(Math.abs(kopmaHedef-kopma),dt*kopmaHiz);warp+=(warpHedef-warp)*Math.min(1,dt*3.5f);
  if(donusT>=0){donusT+=dt;if(donusT>1.5f){warpHedef=0;kopmaHedef=0;kopmaHiz=.75f;}if(donusT>3){donusT=-1;var.sallama=1.9f;}}
  if(dal>0&&(dal-=dt)<=0){float[] o=yer;kam.git(new float[]{o[0]+3.4f,o[1]+4.2f,o[2]+4.6f},new float[]{o[0],o[1]+1.1f,o[2]},38,1.9f);}
  if(sonra!=null&&(sonraT-=dt)<=0){Runnable q=sonra;sonra=null;q.run();}
  kam.tik(dt);float par=hal==Hal.EKRAN?.0f:hal==Hal.YAKIN?.10f:.24f;
  uzay.farX=mx;uzay.farY=my;yan+=((panel>0?-1.9f:0)-yan)*Math.min(1,dt*4);panel-=dt;kam.hesapla(gw/(float)gh,(float)(fx-.5)*par*2+yan,(float)(.5-fy)*par,0);
  ciz(dt,gw,gh);
  resim=motor.ciz(gw,gh,kam,new Sahne[]{sahne});return resim;
 }
 private static double kis(double v){return Math.max(0,Math.min(1,v));}
 private void ciz(float dt,int gw,int gh){
  motor.parca.clear();var m=motor;m.zaman=zaman;m.titreme=.9f+.10f*(float)Math.sin(zaman*9.1)+.07f*(float)Math.sin(zaman*23.7+1)+.05f*(float)Math.sin(zaman*41.3+2);m.kopma=kopma;m.gecis=GECIS[Math.max(0,no)];m.warp=warp;m.karart=karart;
  float[] s=sahne.dizi("sis");System.arraycopy(s,0,m.sis,0,4);m.sis[3]*=(1-kopma);m.poz=sahne.sayi("poz",1)*(1+.4f*simsek(dt)*(1-kopma));m.gokT=sahne.sayi("gok",0);m.gokT2=4;m.gokG=Math.min(1,kopma*1.8f);
  sahne.atlas.tik(zaman);
  for(Orgu o:new Orgu[]{parcacik,isikli,kalp,ekran,top}){o.sifirla();o.isikKaynak=sahne;}
  // oyuncu
  if(Sahne.DEV!=null&&System.getProperty("cinar.canli")!=null&&!denendi){denendi=true;int k=0;canli.sahne=sahne;for(String h:Canlilar.liste())if(!canli.ciz(h,0,0,0,0,0,0,0,9,0))k++;System.out.println("CINAR canli "+Canlilar.liste().size()+" bozuk "+k);}
  var.basla();canli.basla();golge.sifirla();var.sahne=canli.sahne=sahne;if(var.skin==null||((int)(zaman*2)!=(int)((zaman-dt)*2)))try{var.skin=com.dortlu.Skins.previewSkin();}catch(Throwable t){}
  if(kopma<=0)yuruTik(dt);else{var.h[1]=var.h[2]=var.h[3]=0;var.h[0]=1;var.adimHiz=0;yerde=true;vy=0;}
  float ox=yer[0],oy=yer[1],oz=yer[2];if(kopma>0){float k=Math.min(1,kopma);oy+=k*(.35f+.12f*(float)Math.sin(zaman*.8));}
  float[] bas=kam.ekran(ox,oy+1.62f,oz);float on=sahne.dizi("oyuncu")[3],bakis=on-(float)((fx-bas[0])*105),dx=(float)((fy-bas[1])*70);boolean yurur=yol!=null||hiz>.6f;
  if(!yurur&&durus>.35f)yer[3]=sar(yer[3]+sar(on+sar(bakis-on)*.22f-yer[3])*Math.min(1,dt*3.2f));
  float hy=yurur?0:Varliklar.kis(sar(bakis-yer[3]),-72,72),hx=yurur?2:Varliklar.kis(dx,-38,38);var.bakY+=(hy-var.bakY)*Math.min(1,dt*9);var.bakX+=(hx-var.bakX)*Math.min(1,dt*9);
  var.sallama=Math.max(0,var.sallama-dt);var.savurma=Math.max(0,var.savurma-dt*3.2f);var.yuzme=Math.min(1,kopma*1.5f);sev[0]+=dt;sev[1]+=dt;
  float uz=Math.min(1,kopma*1.6f);var.uzayIsik=uz;canli.ambR=uz*.42f;canli.ambG=uz*.46f;canli.ambB=uz*.72f;
  var.oyuncu(ox,oy,oz,yer[3],zaman,true);if(kopma<=0){golge(ox,oy,oz,.46f,.62f,0);golge(ox,oy,oz,1.05f,.34f,.75f);}
  if(kopma<.98f)for(int i=0;i<2;i++){float[] t=yerH(i);String h=hayvan(i);if(h.isEmpty())continue;float u=kopma*kopma*9,e=Canlilar.en(h);
   canli.ciz(h,t[0]-u*(.6f+.2f*i),t[1]+u*(.5f+.4f*i),t[2]-u*(1+.2f*i),t[3]*(i==0&&!h.equals("fox")?.45f:1),bakis(t),0,zaman+i*3.7f,sev[i],0);if(kopma<=0){golge(t[0],t[1],t[2],e*.85f,.6f,0);golge(t[0],t[1],t[2],e*1.6f,.32f,.6f);}}
  if(kopma<.98f)kadro(dt);
  if(golge.n>0)m.parca.add(new Motor.Parca(golge,null,2));
  var.bitir(m);canli.bitir(m);
  if(isaret[3]>0&&kopma<=0){float q=isaret[3],R=.34f+.10f*(float)Math.sin(zaman*6)+(1-q)*.12f,y=isaret[1]+.03f;for(int i=0;i<4;i++){int n0=isikli.b.position();float a=(i&1)==0?1:0;float X=isaret[0]+(i==0?R:i==2?-R:0),Z=isaret[2]+(i==1?R:i==3?-R:0),A=i%2==0?.05f:R*.75f,B=i%2==0?R*.75f:.05f;
    for(int c=0;c<4;c++)isikli.kose(X+(c==1||c==2?A:-A),y,Z+(c>1?B:-B),.5f,.5f,1.6f*q,2.2f*q,1.5f*q,0,0,0,.75f,1,.7f,1);}}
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
 // ---- kadro: sahnede kendi işini yapan canlılar (kaçan köylüler, zombiler, uçan ejderha…)
 private Sahne kadroSahne;private Object[][] kadro={};private float[] kadroT,kadroY;private float[][] gez;
 private void kadro(float dt){
  if(kadroSahne!=sahne){kadroSahne=sahne;var a=sahne.bilgi.getAsJsonArray("kadro");kadro=new Object[a==null?0:a.size()][];kadroT=new float[kadro.length];kadroY=new float[kadro.length];Arrays.fill(kadroT,-1);gez=new float[kadro.length][];
   for(int i=0;i<kadro.length;i++){var k=a.get(i).getAsJsonArray();float[] v=new float[9];for(int j=1;j<k.size();j++)v[j-1]=k.get(j).getAsFloat();kadro[i]=new Object[]{k.get(0).getAsString(),v};}}
  for(int i=0;i<kadro.length;i++){
   String h=(String)kadro[i][0];float[] v=(float[])kadro[i][1];int mod=(int)v[7];float x=v[0],y=v[1],z=v[2],yaw=v[8],yur=0,ol=1,yol=0;
   if(mod==1||mod==2){float ux=v[3]-v[0],uz=v[4]-v[2],l=(float)Math.hypot(ux,uz),sure=l/v[5],q=zaman/sure+v[6]*(mod==2?2:1);float t;boolean geri=false;
     if(mod==1){t=q-(float)Math.floor(q);ol=Math.min(1,Math.min(t*sure*3,(1-t)*sure*4));if(kadroT[i]>=0&&t<kadroT[i]&&kopma<=0&&kam.ekran(v[3],y+1,v[4])[2]>0)for(int j=0;j<9;j++)p(5,v[3]+n()*.3f,kadroY[i]+.2f+r.nextFloat()*1.4f,v[4]+n()*.3f,n()*.5f,.3f+.3f*r.nextFloat(),n()*.5f,.9f,.06f,.55f,.52f,.5f,-1);kadroT[i]=t;}
     else{float w=q%2;geri=w>1;t=geri?2-w:w;}
     x=v[0]+ux*t;z=v[2]+uz*t;yaw=(float)Math.toDegrees(Math.atan2(-ux,uz))+(geri?180:0);if(mod==1)yaw+=5*(float)Math.sin(zaman*2.3+i);yur=Math.min(.75f,v[5]*.19f+.08f);yol=q*l;}
   else if(mod==0&&kopma<=0){ // yerinde durmaz: çevresinde dolaşır, durup bakınır
     float[] w=gez[i];if(w==null)w=gez[i]=new float[]{x,z,x,z,r.nextFloat()*2.5f,yaw,0,0};float hz=Math.clamp(tempo(h),.5f,1.6f),dx=w[2]-w[0],dz=w[3]-w[1],uz=(float)Math.hypot(dx,dz);
     if(w[4]>0){w[4]-=dt;w[7]*=Math.max(0,1-dt*8);if(w[4]<=0)for(int d=0;d<12;d++){float a=r.nextFloat()*6.283f,R=.8f+1.8f*r.nextFloat(),hx=v[0]+R*(float)Math.cos(a),hz2=v[2]+R*(float)Math.sin(a);if(Math.hypot(hx-yer[0],hz2-yer[2])>1.1&&acik(w[0],w[1],hx,hz2,kadroY[i])){w[2]=hx;w[3]=hz2;break;}}}
     else if(uz<.06f){w[4]=.6f+2.2f*r.nextFloat();}
     else{float hedef=(float)Math.toDegrees(Math.atan2(-dx,dz)),f=sar(hedef-w[5]);w[5]=sar(w[5]+f*Math.min(1,dt*6));float k=Math.max(0,1-Math.abs(f)/70),adm=Math.min(uz,hz*k*dt);w[0]+=dx/uz*adm;w[1]+=dz/uz*adm;w[6]+=adm;w[7]+=(k*Math.min(.6f,hz*.19f+.1f)-w[7])*Math.min(1,dt*8);}
     x=w[0];z=w[1];yaw=w[5];yol=w[6];yur=w[7];}
   else if(mod==3){float a=zaman*v[5]+v[6]*6.283f;x=v[0]+v[3]*(float)Math.cos(a);z=v[2]+v[4]*(float)Math.sin(a);y+=.35f*(float)Math.sin(zaman*1.3+i);yaw=(float)Math.toDegrees(Math.atan2(v[3]*Math.sin(a),v[4]*Math.cos(a)));}
   if(mod!=3){float f=sahne.yuru.zemin(x,(kadroY[i]==0?y:kadroY[i])+1.2f,z);if(!Float.isNaN(f)&&f>y-1.5f&&f<y+3)y=f;kadroY[i]=kadroY[i]==0?y:kadroY[i]+(y-kadroY[i])*Math.min(1,dt*12);y=kadroY[i];}
   if(ol<=.02f)continue;float u=kopma*kopma*9;x+=u*(i%2==0?-.6f:.7f);y+=u*(.4f+.1f*(i%4));z-=u;
   canli.kadroOlcek=ol*(h.equals("ender_dragon")?.62f:1);canli.adim=yol*3.1f;canli.cesit=i;
   canli.ciz(h,x,y,z,yaw,mod==0?14*(float)Math.sin(zaman*.6+i*2.1):0,0,zaman+i*1.7f,9,yur);canli.kadroOlcek=0;canli.adim=0;canli.cesit=-1;
   if(kopma<=0&&mod!=3){float e=Math.min(1.2f,Canlilar.en(h))*ol;golge(x,y,z,e*1.1f,.5f,0);}}
 }
 private static float tempo(String h){return switch(h){case "skeleton","wither_skeleton"->1.15f;case "spider","cave_spider","silverfish","endermite","cat","chicken"->1.5f;case "enderman"->1.3f;case "iron_golem","evoker","witch","magma_cube"->.75f;default->1;};}
 /** iki nokta arası düz mü: duvar, çukur ya da lav yok */
 private boolean acik(float x0,float z0,float x1,float z1,float y){int k=(int)Math.ceil(Math.hypot(x1-x0,z1-z0)/.2);float on=y;for(int j=1;j<=k;j++){float t=j/(float)k,X=x0+(x1-x0)*t,Z=z0+(z1-z0)*t;for(int e=0;e<4;e++){float f=sahne.yuru.zemin(X+(e<2?.3f:-.3f),on+1.2f,Z+(e%2==0?.3f:-.3f));if(!(Math.abs(f-on)<.3f))return false;}}return true;}
 private float[][] damla;private int simsekNo=-1;
 /** gök gölgelendiricisindeki şimşekle aynı saat */
 private float simsek(float dt){
  if(sahne.sayi("simsek",0)<=0)return 0;float k=(float)Math.floor(zaman/7.3f),f=k*.61803f,u=zaman-k*7.3f-(f-(float)Math.floor(f))*3.5f;if(u<0)return 0;
  if(simsekNo!=(int)k){simsekNo=(int)k;if(u<.5f&&Minecraft.getInstance().level==null)ses(SoundEvents.LIGHTNING_BOLT_THUNDER,.16f,.75f+.3f*r.nextFloat());}
  return (float)Math.exp(-u*7)+(u>.22f?.7f*(float)Math.exp(-(u-.22f)*9):0);}
 private void yagmur(float dt){
  int say=(int)sahne.sayi("yagmur",0);if(say==0||kopma>.25f)return;float cx=kam.h[0],cz=kam.h[2],uz=(float)Math.hypot(kam.p[0]-cx,kam.p[2]-cz),en=uz>15?.022f:.007f,g=(1-kopma*4)*(uz>15?.34f:.20f);
  if(damla==null||damla.length!=say){damla=new float[say][];for(int i=0;i<say;i++)damla[i]=new float[]{n()*12,r.nextFloat()*11,n()*11,13+5*r.nextFloat()};}
  float sx=kam.sag[0]*en,sz=kam.sag[2]*en;
  for(float[] d:damla){d[1]-=d[3]*dt;d[0]-=d[3]*.16f*dt;if(d[1]<-.5f){d[1]+=11;d[0]=n()*12+1;d[2]=n()*11;}float X=cx+d[0],Y=d[1],Z=(uz>15?cz:cz+3)+d[2],b=.42f,e=.067f;
   isikli.kose(X-sx,Y,Z-sz,.5f,.5f,g*.75f,g*.88f,g*1.15f,0,0,0,1,1,1,1);isikli.kose(X+sx,Y,Z+sz,.5f,.5f,g*.75f,g*.88f,g*1.15f,0,0,0,1,1,1,1);isikli.kose(X+sx+e,Y+b,Z+sz,.5f,.5f,0,0,0,0,0,0,1,1,1,1);isikli.kose(X-sx+e,Y+b,Z-sz,.5f,.5f,0,0,0,0,0,0,1,1,1,1);}
 }
 // ---- parçacıklar
 private P p(int tur,float x,float y,float z,float vx,float vy,float vz,float om,float s,float r,float g,float b,float par){P q=new P();q.tur=tur;q.x=x;q.y=y;q.z=z;q.vx=vx;q.vy=vy;q.vz=vz;q.om=om;q.s=s;q.r=r;q.g=g;q.b=b;q.par=par;tane.add(q);return q;}
 private float n(){return r.nextFloat()*2-1;}
 private void parcaciklar(float dt){
  int say=(int)sahne.sayi("kar",0);
  if(say>0&&kopma<.9f){if(kar==null){kar=new float[say][];for(int i=0;i<say;i++)kar[i]=new float[]{n()*11,r.nextFloat()*9-1,n()*12-3,.5f+r.nextFloat()*.7f,r.nextFloat()*7,.012f+.016f*r.nextFloat()};}
   for(float[] k:kar){k[1]-=dt*k[3];k[0]+=dt*(.25f+.25f*(float)Math.sin(zaman*.8+k[4]));if(k[1]<0){k[1]=8;k[0]=n()*11;}if(k[0]>11)k[0]-=22;float[] L=new float[6];parcacik.ambR=parcacik.ambG=.05f;parcacik.ambB=.08f;parcacik.kup(k[0],k[1],k[2],k[5],.95f,.97f,1,-1);}}
  yagmur(dt);gecisTozu(dt);
  for(float[] a:sahne.dizi2("atesler")){if(kopma>.05f)break;if(r.nextFloat()<dt*14)p(1,a[0]+n()*.25f,a[1]+.2f,a[2]+n()*.25f,n()*.25f,.9f+r.nextFloat()*.9f,n()*.25f,1.2f+r.nextFloat(),.012f+r.nextFloat()*.012f,1,.55f,.18f,5);
   if(r.nextFloat()<dt*5)p(5,a[0]+n()*.12f,a[1]+.7f,a[2]+n()*.12f,.05f+n()*.05f,.5f,n()*.05f,2.4f,.028f,.2f,.19f,.19f,-1);}
  if(sahne.sayi("toz",0)>0&&r.nextFloat()<dt*6)p(2,n()*4,.4f+r.nextFloat()*3,n()*2.5f,n()*.05f,.02f,n()*.05f,6,.008f,1,.85f,.6f,.9f);
  if(kopma<.05f){
   if(sahne.sayi("kor",0)>0&&r.nextFloat()<dt*22)p(1,n()*9,.1f+r.nextFloat()*2,-2+n()*9,n()*.2f,.5f+r.nextFloat()*.6f,n()*.2f,2.5f+r.nextFloat()*2,.014f+r.nextFloat()*.014f,1,.42f,.12f,4);
   if(sahne.sayi("endtoz",0)>0&&r.nextFloat()<dt*16){float a=.45f+.4f*r.nextFloat();p(2,n()*8,.2f+r.nextFloat()*4.5f,-2+n()*8,n()*.12f,.05f+.1f*r.nextFloat(),n()*.12f,5,.014f+.012f*r.nextFloat(),a,.30f,1,2.2f);}
   if(sahne.sayi("baloncuk",0)>0&&r.nextFloat()<dt*15)p(7,n()*9,.1f,-3+n()*8,0,.8f+r.nextFloat()*.7f,0,6,.022f+.03f*r.nextFloat(),.55f,.92f,1,1.2f);
   if(sahne.sayi("yaprak",0)>0&&r.nextFloat()<dt*20)p(8,n()*11,6.5f+r.nextFloat()*2,-3+n()*9,.35f+n()*.3f,-.55f-.3f*r.nextFloat(),n()*.3f,13,.045f+.02f*r.nextFloat(),1,.62f+.15f*r.nextFloat(),.80f,-1);
   if(sahne.sayi("atesbocek",0)>0&&r.nextFloat()<dt*7)p(9,n()*8,.4f+r.nextFloat()*3.5f,-2.5f+n()*7,n()*.3f,n()*.12f,n()*.3f,6,.018f,.75f,1,.35f,4);
   float[][] cp=sahne.dizi2("carpis");if(cp.length==3&&r.nextFloat()<dt*40){float a=r.nextFloat()*6.28f,u=r.nextFloat()*2-1,q=(float)Math.sqrt(1-u*u),v=4+5*r.nextFloat();boolean kz=r.nextBoolean();p(2,cp[0][0],cp[1][0],cp[2][0],v*q*(float)Math.cos(a),v*u,v*q*(float)Math.sin(a),1.8f,.07f+.06f*r.nextFloat(),kz?1:.45f,kz?.5f:.65f,kz?.55f:1,5);}
   if(cp.length==3){float nb=1+.25f*(float)Math.sin(zaman*2.1);isikli.kareIsik(kam,cp[0][0],cp[1][0],cp[2][0],3.2f*nb,1.5f,.85f,.6f,1);isikli.kareIsik(kam,cp[0][0],cp[1][0],cp[2][0],1.1f*nb,5,1,.92f,1);for(int i=0;i<26;i++){float a=i*2.4f+zaman*(1.1f-.02f*i),R=.9f+i*.13f;top.kup(cp[0][0]+R*(float)Math.cos(a),cp[1][0]+.5f*(float)Math.sin(a*2+i),cp[2][0]+R*(float)Math.sin(a),.05f+.05f*(i%4),i%2==0?1:.5f,.62f,i%2==0?.6f:1,1.8f);}}
  }
  for(var it=tane.iterator();it.hasNext();){P q=it.next();q.yas+=dt;if(q.yas>q.om){it.remove();continue;}float k=1-q.yas/q.om;
   q.x+=q.vx*dt;q.y+=q.vy*dt;q.z+=q.vz*dt;
   switch(q.tur){
    case 1->{q.vx+=n()*dt*2;q.vz+=n()*dt*2;parcacik.kup(q.x,q.y,q.z,q.s*k,q.r,q.g*(.4f+.6f*k),q.b,q.par*k+.3f);}
    case 2->{float a=Math.min(1,Math.min(q.yas,q.om-q.yas));parcacik.kup(q.x,q.y,q.z,q.s*a,q.r,q.g,q.b,q.par*a);}
    case 3->{q.vy-=dt*.5f;kalp.kare(kam,q.x,q.y,q.z,q.s*Math.min(1,k*3),1,1,1,1.3f);}
    case 4->{q.vy-=9*dt;parcacik.kup(q.x,q.y,q.z,q.s*k,.95f,.97f,1,-1);}
    case 5->{float b=q.s*(1+q.yas*1.1f)*Math.min(1,q.yas*3);parcacik.kup(q.x,q.y,q.z,b*k,q.r,q.g,q.b,-1);}
    case 7->{q.x+=.25f*dt*(float)Math.sin(q.yas*5+q.s*900);float a=Math.min(1,Math.min(q.yas*3,(q.om-q.yas)));parcacik.kup(q.x,q.y,q.z,q.s*a,q.r,q.g,q.b,q.par);}
    case 8->{q.x+=.5f*dt*(float)Math.sin(q.yas*1.7+q.s*700);float f=sahne.yuru.zemin(q.x,q.y+.4f,q.z);if(f>q.y){q.y=f+.02f;q.vx=q.vy=q.vz=0;q.om=Math.min(q.om,q.yas+2);}parcacik.kare(kam,q.x,q.y,q.z,q.s*Math.min(1,k*8),q.r,q.g,q.b,1.0f);}
    case 9->{q.vx+=n()*dt*2;q.vy+=n()*dt;q.vz+=n()*dt*2;float a=Math.max(0,(float)Math.sin(q.yas*2.6))*Math.min(1,(q.om-q.yas));parcacik.kup(q.x,q.y,q.z,q.s,q.r,q.g,q.b,q.par*a+.05f);}
    case 6->{ // kartopu
     q.vy-=8.5f*dt;top.kup(q.x,q.y,q.z,.085f,.97f,.98f,1,-1);boolean carp=q.y<sahne.sayi("yer",.05f)+.05f||q.z<-9;float[][] h={yer,yerH(0),yerH(1)};
     for(int i=0;i<3;i++){float[] e=h[i];if(i>0&&hayvan(i-1).isEmpty())continue;float bo=i==0?1.9f:Canlilar.boy(hayvan(i-1)),en=i==0?.4f:Canlilar.en(hayvan(i-1));if(Math.abs(q.x-e[0])<en&&Math.abs(q.z-e[2])<en&&q.y>e[1]&&q.y<e[1]+bo){carp=true;if(i==0)var.sallama=1.4f;else sev[i-1]=0;}}
     if(carp){it.remove();List<P> y=new ArrayList<>();for(int i=0;i<18;i++){P z=new P();z.tur=4;z.x=q.x;z.y=q.y+.05f;z.z=q.z+.05f;z.vx=n()*1.6f;z.vy=1+r.nextFloat()*2.2f;z.vz=n()*1.6f+.5f;z.om=.6f+r.nextFloat()*.5f;z.s=.035f;y.add(z);}yeni.addAll(y);ses(SoundEvents.SNOW_BREAK,.8f,1.1f);}}
    default->{}
   }}
  tane.addAll(yeni);yeni.clear();
 }
 private final List<P> yeni=new ArrayList<>();
 // ---- tıklama
 private static boolean kutu(float[] i,float x,float y,float z,float e,float b){float t0=0,t1=99;float[] lo={x-e,y,z-e},hi={x+e,y+b,z+e};for(int k=0;k<3;k++){float a=(lo[k]-i[k])/i[k+3],c=(hi[k]-i[k])/i[k+3];if(a>c){float q=a;a=c;c=q;}t0=Math.max(t0,a);t1=Math.min(t1,c);}return t0<t1;}
 /** 0 yok, 1 tilki, 2 kurt, 3 oyuncu, 4 ekran, 5 kar */
 public int nerede(double mx,double my){if(sahne==null||kopma>.02f||hal==Hal.EKRAN||hal==Hal.UZAY)return 0;float[] i=kam.isin(mx,my),o=yer,e=sahne.dizi("monitor");
  for(int q=0;q<2;q++)if(!hayvan(q).isEmpty()){float[] t=yerH(q);if(kutu(i,t[0],t[1],t[2],Canlilar.en(hayvan(q)),Canlilar.boy(hayvan(q))+.15f))return q+1;}
  if(kutu(i,o[0],o[1],o[2],.42f,1.95f))return 3;
  float s=(e[4]-i[2])/i[5],x=i[0]+i[3]*s,y=i[1]+i[4]*s;if(s>0&&x>e[0]&&x<e[2]&&y>e[1]&&y<e[3])return 4;return sahne.sayi("kartopu",0)>0?5:0;}
 public boolean kartopuAtti;
 public boolean tikla(double mx,double my){
  switch(nerede(mx,my)){
   case 1->{oksa(0);return true;}
   case 2->{oksa(1);return true;}
   case 5->{kartopuAtti=true;float[] i=kam.isin(mx,my);P q=p(6,i[0]+i[3]*.6f+.25f,i[1]+i[4]*.6f-.2f,i[2]+i[5]*.6f,i[3]*13,i[4]*13+2.0f,i[5]*13,4,.08f,1,1,1,1);var.savurma=0;ses(SoundEvents.SNOWBALL_THROW,.6f,.8f+r.nextFloat()*.3f);return true;}
   default->{return false;}
  }
 }
 private void oksa(int i){sev[i]=0;String h=hayvan(i);kalpler(yerH(i),Canlilar.boy(h)*.95f);for(String k:new String[]{".ambient",".idle",".squirt",".jump"}){var e=net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.getOptional(Identifier.parse("minecraft:entity."+h+k));if(e.isPresent()){ses(e.get(),.6f,1.1f);return;}}ses(SoundEvents.WOLF_WHINE_BABY,.5f,1.2f);}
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
 public float[] basYeri(){if(sahne==null)return new float[]{.7f,.3f,1};return kam.ekran(yer[0],yer[1]+2.08f+(kopma>0?.35f*kopma:0),yer[2]);}
 public float[] ayakYeri(){if(sahne==null)return new float[]{.7f,.8f,1};return kam.ekran(yer[0],yer[1]-.05f,yer[2]);}
 public float kopma(){return kopma;}
}

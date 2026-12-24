package cinarmenu;
import cinarmenu.sahne.Yonetmen;
import com.dortlu.wifi.WifiScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;
import java.util.*;
/** Ana menü yerleşimi: solda düğmeler ve simgeler, sağda 3B karakter. */
public class Layout implements ClientModInitializer {
 static boolean dunyadan;
 static int size(int h){return Math.clamp(Math.round(h*.064f),20,34);}
 public void onInitializeClient(){
  ClientPlayConnectionEvents.DISCONNECT.register((a,b)->dunyadan=true);
  Giris.kur();Zindan.kur();
  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(mc->{try{net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.replaceElement(net.minecraft.resources.Identifier.parse("fallingapart:body_status"),e->(g,d)->{if(!Zindan.acik()){e.extractRenderState(g,d);return;}g.pose().pushMatrix();g.pose().translate(46,0);e.extractRenderState(g,d);g.pose().popMatrix();});}catch(RuntimeException x){}});
  ScreenEvents.AFTER_INIT.register((mc,s,w,h)->{if(s instanceof ConnectScreen){long t0=System.currentTimeMillis();ScreenEvents.afterExtract(s).register((q,g,mx,my,d)->{float k=1-(float)Math.exp(-(System.currentTimeMillis()-t0)/2600f);int bw=Math.min(w-40,220),x=(w-bw)/2,y=h/2-12;g.fill(x-1,y-1,x+bw+1,y+7,0xff08090b);g.fill(x,y,x+bw,y+6,0xff2b2c31);g.fill(x,y,x+Math.round(bw*k),y+6,0xff36893f);g.fill(x,y,x+Math.round(bw*k),y+2,0xff8df07f);});}if(s instanceof TitleScreen&&!mc.isDemo())diz(mc,s,w,h);});
 }
 private static void diz(Minecraft mc,Screen s,int w,int h){
  var list=Screens.getWidgets(s);Map<String,Button> dg=new HashMap<>();
  for(AbstractWidget e:list)if(e instanceof Button b)dg.put(b.getMessage().getString().strip(),b);
  String[] key={"menu.singleplayer","Manhunt","menu.multiplayer","✎","menu.options","☺","menu.quit"};Button[] a=new Button[7];
  for(int i=0;i<7;i++)a[i]=dg.get(key[i].startsWith("menu.")?Component.translatable(key[i]).getString().strip():key[i]);
  if(a[0]==null||a[2]==null)return;
  for(AbstractWidget e:list)e.visible=false;
  var y=Yonetmen.BEN;if(dunyadan){dunyadan=false;y.dunyadanDonus();}else if(y.hal==Yonetmen.Hal.UZAY)y.uzaydanDon();else if(y.hal!=Yonetmen.Hal.MENU)y.kamera(Yonetmen.Hal.MENU,.9f);
  List<AbstractWidget> yeni=new ArrayList<>();
  int bh=size(h),ar=Math.max(3,bh/6),en=Math.clamp(Math.round(w*.27f),118,230),x=Math.max(10,Math.round(w*.045f));
  int top=5*bh+4*ar+ar*2+bh+ar*0,y0=Math.max(Math.round(h*.30f),Math.min(Math.round(h*.36f),h-top-16));
  Runnable gizle=()->{for(var e:yeni)e.visible=false;};
  y0=satir(yeni,new Dugme(x,y0,en,bh,"Tek Oyunculu",Dugme.YESIL,-1,()->uzaya(mc,s,true,gizle)),bh+ar);
  if(a[1]!=null)y0=satir(yeni,new Dugme(x,y0,en,bh,"Manhunt",0,-1,()->bas(a[1])),bh+ar);
  y0=satir(yeni,new Dugme(x,y0,en,bh,"Çok Oyunculu",0,-1,()->uzaya(mc,s,false,gizle)),bh+ar);
  y0=satir(yeni,new Dugme(x,y0,en,bh,"Yerel Çok Oyunculu",0,-1,()->mc.gui.setScreen(new WifiScreen(s))),bh+ar*2);
  Runnable skin=()->{if(a[3]==null)return;gizle.run();y.kamera(Yonetmen.Hal.YAKIN,.85f);y.sonra(.8f,()->bas(a[3]));};
  Runnable ayar=()->{if(a[4]==null)return;gizle.run();y.kamera(Yonetmen.Hal.EKRAN,1.0f);y.sonra(1.0f,()->bas(a[4]));};
  Dugme[] ses=new Dugme[1];
  Object[][] sm={{"Skin ve pelerin",Simge.SKIN,skin,a[3]!=null},{"Arkadaşlar",Simge.ARKADAS,(Runnable)()->bas(a[5]),a[5]!=null},{"Arka planı değiştir",Simge.SAHNE,(Runnable)()->mc.gui.setScreen(new SecimEkrani(s,false)),true},{"Canlıları değiştir",Simge.PATI,(Runnable)()->mc.gui.setScreen(new SecimEkrani(s,true)),true}};
  int ad=1;for(Object[] o:sm)if((boolean)o[3])ad++;int no=0; // simge satırı düğmelerle aynı genişliği doldurur
  for(Object[] o:sm)if((boolean)o[3]){int x0=x+Math.round(no*(en+ar)/(float)ad),x1=x+Math.round((no+1)*(en+ar)/(float)ad)-ar;yeni.add(new Dugme(x0,y0,x1-x0,bh,(String)o[0],0,(int)o[1],(Runnable)o[2]));no++;}
  int sx=x+Math.round(no*(en+ar)/(float)ad);yeni.add(new SesDugmesi(sx,y0,x+en-sx,bh));y0+=bh+ar*2;
  int yar=(en-ar)/2;yeni.add(new Dugme(x,y0,yar,bh,"Ayarlar",0,-1,ayar));if(a[6]!=null)yeni.add(new Dugme(x+en-yar,y0,yar,bh,"Çıkış",0,-1,()->bas(a[6])));
  var gd=new Gorunum(Math.clamp(w/6,86,130),Math.max(16,bh-5),skin);if(a[3]!=null)yeni.add(gd);
  list.addAll(yeni);
  ScreenEvents.beforeExtract(s).register((sc,g,mx,my,d)->{gd.yerles(w,h);if(!y.mesgul()){boolean ac=y.kopma()<.12f;for(var e:yeni)e.visible=ac;gd.dugme=y.evde();}});
  ScreenEvents.afterExtract(s).register((sc,g,mx,my,d)->{
   Font f=mc.font;if(!y.yurumeBiliyor()&&!y.mesgul()&&y.kopma()<=0){String t="Sağ tık: karakterini istediğin yere yürüt";int tw=f.width(t);g.fill(w/2-tw/2-5,h-19,w/2+tw/2+5,h-6,0x90101014);g.text(f,t,w/2-tw/2,h-16,0xffe9e9ee,false);}
   if(yeni.stream().anyMatch(e->e.visible&&e.isMouseOver(mx,my))||y.mesgul())return;
   String t=switch(y.nerede(mx/(double)w,my/(double)h)){case 1,2->"Sevmek için tıkla";case 3->"Görünümü değiştir";case 4->"Ayarları aç";case 5->y.kartopuAtti?null:"Kartopu: nişan al ve tıkla";default->null;};
   if(t!=null){int tw=f.width(t),px=Math.min(mx+9,w-tw-7),py=my+8;g.fill(px-3,py-3,px+tw+3,py+10,0xb0101014);g.text(f,t,px,py-1,0xffe9e9ee,false);}
  });
  ScreenMouseEvents.allowMouseClick(s).register((sc,e)->{
   if(e.button()==com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT&&!y.mesgul()&&yeni.stream().noneMatch(q->q.visible&&q.isMouseOver(e.x(),e.y()))){y.yurudu();y.yurut(e.x()/w,e.y()/h);return false;}
   if(e.button()!=com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT||y.mesgul()||yeni.stream().anyMatch(q->q.visible&&q.isMouseOver(e.x(),e.y())))return true;double mx=e.x()/w,my=e.y()/h;
   switch(y.nerede(mx,my)){case 3->{skin.run();return false;}case 4->{ayar.run();return false;}default->{return !y.tikla(mx,my);}}
  });
  y.sesUygula();
 }
 private static int satir(List<AbstractWidget> l,Dugme d,int k){l.add(d);return d.getY()+k;}
 private static void bas(Button b){if(b!=null&&b.active)b.onPress(new KeyEvent(0,0,0));}
 private static void uzaya(Minecraft mc,Screen s,boolean tek,Runnable gizle){gizle.run();var y=Yonetmen.BEN;y.uzayaCik();y.sonra(1.25f,()->mc.gui.setScreen(new UzayEkrani(s,tek)));}
 private static final class SesDugmesi extends Dugme{
  SesDugmesi(int x,int y,int w,int h){super(x,y,w,h,"Sesi aç / kapat",0,Simge.SES,()->Yonetmen.BEN.sesDegistir());}
  @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float d){int s=Yonetmen.BEN.sessiz()?Simge.SESSIZ:Simge.SES;boolean u=isHoveredOrFocused();par+=((u?1:0)-par)*.25f;yuz(g,getX(),getY(),getWidth(),getHeight(),0,par,true);Simge.ciz(g,s,getX()+getWidth()/2,getY()+getHeight()/2-1,getHeight()>=26?2:1);}
 }
 /** karakterin adı ve altındaki "Görünümü değiştir" düğmesi */
 private static final class Gorunum extends Dugme{
  int gw=1,gh=1;boolean dugme=true;
  Gorunum(int w,int h,Runnable r){super(0,0,w,h,"Görünümü değiştir",0,-1,r);}
  @Override public boolean isMouseOver(double x,double y){return dugme&&super.isMouseOver(x,y);}
  @Override public void onPress(net.minecraft.client.input.InputWithModifiers i){if(dugme)super.onPress(i);}
  void yerles(int w,int h){gw=w;gh=h;float[] a=Yonetmen.BEN.ayakYeri();setX(Math.clamp(Math.round(a[0]*w)-getWidth()/2,4,w-getWidth()-4));setY(Math.clamp(Math.round(a[1]*h)+6,20,h-getHeight()-6));}
  @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float d){
   if(dugme)super.extractContents(g,mx,my,d);var mc=Minecraft.getInstance();float[] b=Yonetmen.BEN.basYeri();if(b[2]<=0)return;String ad=mc.getUser().getName();Font f=mc.font;float k=Math.clamp(gh/230f,1.0f,2.4f);int tw=f.width(ad);
   var p=g.pose();p.pushMatrix();p.translate(b[0]*gw,b[1]*gh-10*k);p.scale(k,k);g.fill(-tw/2-3,-2,tw/2+3,9,0x50000000);g.text(f,ad,-tw/2,0,0xffffffff,false);p.popMatrix();
  }
 }
}

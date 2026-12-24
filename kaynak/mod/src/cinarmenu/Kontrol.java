package cinarmenu;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.*;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLInit;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;

/** Oyun kontrolcüsü (gamepad) desteği — SDL3 üzerinden. 
 *  Sol çubuk hareket, sağ çubuk kamera; bütün düğmeler Ayarlar > Kontrolcü'den yeniden atanabilir. */
public final class Kontrol {
 private Kontrol(){}
 // ---- eylemler: ad, tür (0 basılı tut / 1 bas-bırak), oyunun tuş adı (null = özel), varsayılan düğme kodu
 // düğme kodu: 0..25 SDL düğmesi, 100 sol tetik, 101 sağ tetik, -1 atanmamış
 public static final class Eylem{ public final String id,ad; public final int tur; final String tus; public int kod; boolean onceki;
  Eylem(String id,String ad,int tur,String tus,int kod){this.id=id;this.ad=ad;this.tur=tur;this.tus=tus;this.kod=kod;} }
 public static final Eylem[] EYLEMLER={
  new Eylem("jump","Zıpla",0,"key.jump",0),            // A
  new Eylem("sneak","Eğil",0,"key.sneak",1),           // B
  new Eylem("sprint","Koş",0,"key.sprint",7),          // Sol çubuk bas
  new Eylem("attack","Saldır / Kır",0,"key.attack",101),// RT
  new Eylem("use","Kullan / Yerleştir",0,"key.use",100),// LT
  new Eylem("inventory","Envanter",1,"key.inventory",3),// Y
  new Eylem("swapHands","El değiştir",1,"key.swapOffhand",2), // X
  new Eylem("drop","Eşya bırak",1,"key.drop",12),      // D-pad aşağı
  new Eylem("perspective","Bakış açısı",1,"key.togglePerspective",8), // Sağ çubuk bas
  new Eylem("hotbarNext","Sonraki slot",1,null,10),    // RB
  new Eylem("hotbarPrev","Önceki slot",1,null,9),      // LB
  new Eylem("chat","Sohbet",1,"key.chat",-1),
  new Eylem("pause","Oyun menüsü (Esc)",1,null,6),     // Start
  // mod eylemleri (varsa) — oyunun tuş adlarıyla çözülür
  new Eylem("rolAgac","Rol / Yetenek ağacı",1,"key.modsoforosbular.agac",11), // D-pad yukarı
  new Eylem("guc1","Yetenek 1",1,"key.modsoforosbular.guc1",13), // D-pad sol
  new Eylem("guc2","Yetenek 2",1,"key.modsoforosbular.guc2",14), // D-pad sağ
  new Eylem("guc3","Yetenek 3",1,"key.modsoforosbular.guc3",-1),
  new Eylem("guc4","Yetenek 4",1,"key.modsoforosbular.guc4",-1),
  new Eylem("guc5","Yetenek 5(nihai)",1,"key.modsoforosbular.guc5",-1),
  new Eylem("emote","Emote çarkı",1,"key.modsoforosbular.emote",4),
 };
 public static boolean etkin=true, tersY=false; public static float oluZon=.18f, hassasiyet=1f; public static int hareketCubuk=0, kameraCubuk=1;
 private static boolean baslatildi, varSdl; private static long pad; public static volatile boolean bagli;
 private static final Properties AYAR=new Properties(); private static final Path YOL=Path.of("config","cinar_kontrol.properties");
 private static Field KEYF; // KeyMapping.key
 // --- bas-bırak/tıklama hedefi: rebinding ekranı için
 public static volatile IntConsumer yakala; public interface IntConsumer{ void al(int kod); }

 public static void kur(){ yukle(); ClientTickEvents.END_CLIENT_TICK.register(Kontrol::tik); ScreenEvents.AFTER_INIT.register((mc,s,w,h)->ScreenEvents.afterExtract(s).register((sc,g,mx,my,d)->ekranKare(sc,g))); }

 private static void yukle(){ try(var in=Files.newBufferedReader(YOL)){ AYAR.load(in);
   etkin=b("etkin",true); tersY=b("tersY",false); oluZon=f("oluZon",.18f); hassasiyet=f("hassasiyet",1f); hareketCubuk=(int)f("hareketCubuk",0); kameraCubuk=(int)f("kameraCubuk",1);
   for(Eylem e:EYLEMLER){ String v=AYAR.getProperty("b_"+e.id); if(v!=null) try{ e.kod=Integer.parseInt(v.trim()); }catch(NumberFormatException x){} }
  }catch(Exception e){} }
 public static void kaydet(){ try{ Files.createDirectories(YOL.getParent());
   AYAR.setProperty("etkin",""+etkin); AYAR.setProperty("tersY",""+tersY); AYAR.setProperty("oluZon",""+oluZon); AYAR.setProperty("hassasiyet",""+hassasiyet); AYAR.setProperty("hareketCubuk",""+hareketCubuk); AYAR.setProperty("kameraCubuk",""+kameraCubuk);
   for(Eylem e:EYLEMLER) AYAR.setProperty("b_"+e.id,""+e.kod);
   try(var o=Files.newBufferedWriter(YOL)){ AYAR.store(o,"CinarCraft kontrolcu"); } }catch(Exception e){} }
 private static boolean b(String k,boolean d){ return AYAR.getProperty(k,""+d).equals("true"); }
 private static float f(String k,float d){ try{ return Float.parseFloat(AYAR.getProperty(k,""+d)); }catch(Exception e){ return d; } }
 public static void varsayilana(){ etkin=true; tersY=false; oluZon=.18f; hassasiyet=1f; hareketCubuk=0; kameraCubuk=1;
   int[] vars={0,1,7,101,100,3,2,12,8,10,9,-1,6,11,13,14,-1,-1,-1,4};
   for(int i=0;i<EYLEMLER.length;i++) EYLEMLER[i].kod=vars[i]; kaydet(); }

 private static void sdlBaslat(){ baslatildi=true; try{
   if((SDLInit.SDL_WasInit(SDLInit.SDL_INIT_GAMEPAD)&SDLInit.SDL_INIT_GAMEPAD)==0) SDLInit.SDL_InitSubSystem(SDLInit.SDL_INIT_GAMEPAD);
   KEYF=KeyMapping.class.getDeclaredField("key"); KEYF.setAccessible(true); varSdl=true;
  }catch(Throwable t){ varSdl=false; org.slf4j.LoggerFactory.getLogger("cinarmenu").warn("Kontrolcü başlatılamadı: {}",t.toString()); } }

 private static void padBul(){ try{
   if(pad!=0 && !SDLGamepad.SDL_GamepadConnected(pad)){ SDLGamepad.SDL_CloseGamepad(pad); pad=0; }
   if(pad==0 && SDLGamepad.SDL_HasGamepad()){ var ids=SDLGamepad.SDL_GetGamepads(); if(ids!=null&&ids.limit()>0) pad=SDLGamepad.SDL_OpenGamepad(ids.get(0)); }
   bagli=pad!=0;
  }catch(Throwable t){ pad=0; bagli=false; } }

 private static float eksen(int a){ return SDLGamepad.SDL_GetGamepadAxis(pad,a)/32767f; }
 private static float olu(float v){ float m=Math.abs(v); return m<oluZon?0:Math.signum(v)*(m-oluZon)/(1-oluZon); }
 /** bir bağlama kodu şu an basılı mı */
 public static boolean basili(int kod){ if(pad==0||kod<0) return false;
   if(kod==100) return eksen(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER)>.5f;
   if(kod==101) return eksen(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHT_TRIGGER)>.5f;
   return SDLGamepad.SDL_GetGamepadButton(pad,kod); }
 /** rebinding için: ilk basılan düğme/tetik kodu, yoksa -2 */
 public static int basilan(){ if(pad==0) return -2;
   for(int i=0;i<SDLGamepad.SDL_GAMEPAD_BUTTON_COUNT;i++) if(SDLGamepad.SDL_GetGamepadButton(pad,i)) return i;
   if(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER)>.6f) return 100;
   if(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHT_TRIGGER)>.6f) return 101;
   return -2; }

 private static void tik(Minecraft mc){
  if(!etkin){ if(pad!=0){ SDLGamepad.SDL_CloseGamepad(pad); pad=0; bagli=false; } return; }
  if(!baslatildi) sdlBaslat(); if(!varSdl) return;
  try{ SDLGamepad.SDL_UpdateGamepads(); }catch(Throwable t){ return; }
  padBul(); if(pad==0) return;
  if(yakala!=null){ int k=basilan(); if(k!=-2 && !bekle){ var y=yakala; yakala=null; bekle=true; y.al(k); } if(k==-2) bekle=false; return; }
  if(mc.gui.screen()!=null){ sifirla(); return; } if(gizli) imlec(true);
  if(mc.player==null) return;
  hareket(mc); kamera(mc); dugmeler(mc);
 }
 private static boolean bekle;
 private static void sifirla(){ for(Eylem e:EYLEMLER) e.onceki=true; }

 private static void hareket(Minecraft mc){ var o=mc.options;
   float x=olu(eksen(hareketCubuk==0?SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX:SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX));
   float y=olu(eksen(hareketCubuk==0?SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY:SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY));
   o.keyUp.setDown(y<-.3f); o.keyDown.setDown(y>.3f); o.keyLeft.setDown(x<-.3f); o.keyRight.setDown(x>.3f);
   if(Math.hypot(x,y)>.9) o.keySprint.setDown(true); }
 private static void kamera(Minecraft mc){
   float x=olu(eksen(kameraCubuk==0?SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX:SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX));
   float y=olu(eksen(kameraCubuk==0?SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY:SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY));
   if(x==0&&y==0) return; float k=hassasiyet*hassasiyet*9f;
   mc.player.turn(x*k*Math.abs(x), (tersY?-1:1)*y*k*Math.abs(y)); }
 private static void dugmeler(Minecraft mc){ var o=mc.options;
  for(Eylem e:EYLEMLER){ boolean p=basili(e.kod); boolean kenar=p&&!e.onceki; e.onceki=p;
   switch(e.id){
    case "jump"->o.keyJump.setDown(p); case "sneak"->o.keyShift.setDown(p); case "sprint"->{ if(p)o.keySprint.setDown(true); }
    case "attack"->{ o.keyAttack.setDown(p); if(kenar)tikla(o.keyAttack); }
    case "use"->{ o.keyUse.setDown(p); if(kenar)tikla(o.keyUse); }
    case "inventory"->{ if(kenar)tikla(o.keyInventory); }
    case "swapHands"->{ if(kenar)tikla(o.keySwapOffhand); }
    case "drop"->{ if(kenar)tikla(o.keyDrop); }
    case "perspective"->{ if(kenar)tikla(o.keyTogglePerspective); }
    case "chat"->{ if(kenar)tikla(o.keyChat); }
    case "hotbarNext"->{ if(kenar&&mc.player!=null) slot(mc,1); }
    case "hotbarPrev"->{ if(kenar&&mc.player!=null) slot(mc,-1); }
    case "pause"->{ if(kenar) mc.gui.setScreen(new net.minecraft.client.gui.screens.PauseScreen(true)); }
    default->{ if(kenar&&e.tus!=null){ var km=KeyMapping.get(e.tus); if(km!=null) tikla(km); } } // mod eylemleri
   } }
 }
 private static void slot(Minecraft mc,int d){ var inv=mc.player.getInventory(); inv.setSelectedSlot(Math.floorMod(inv.getSelectedSlot()+d,9)); }
 /** bir KeyMapping'e tek tıklama gönder (consumeClick için) */
 private static void tikla(KeyMapping km){ try{ var key=(com.mojang.blaze3d.platform.InputConstants.Key)KEYF.get(km); KeyMapping.click(key); }catch(Throwable t){ km.setDown(true); } }

 // ---- menü/ekran gezinme: her karede çalışır; sol çubuk imleci oynatır, A sol tık, X sağ tık, B geri, yön tuşları düğmeden düğmeye atlar
 private static boolean gA,gX,gB,gizli; private static int gYon; private static double ix,iy,ax,ay; private static long sonKare; private static float hizlan,par,basma,kayan; private static Object sonEkran;
 private static boolean dugme(int b){ return SDLGamepad.SDL_GetGamepadButton(pad,b); }
 private static void imlec(boolean goster){ if(goster!=gizli) return; gizli=!goster; try{ if(goster) org.lwjgl.sdl.SDLMouse.SDL_ShowCursor(); else org.lwjgl.sdl.SDLMouse.SDL_HideCursor(); }catch(Throwable t){} }
 private static void tasi(Minecraft mc,double x,double y){ var w=mc.getWindow(); ix=Math.clamp(x,1,Math.max(2,w.getScreenWidth()-2)); iy=Math.clamp(y,1,Math.max(2,w.getScreenHeight()-2));
   double dx=ix-mc.mouseHandler.xpos(),dy=iy-mc.mouseHandler.ypos(); try{ org.lwjgl.sdl.SDLMouse.SDL_WarpMouseInWindow(w.handle(),(float)ix,(float)iy); }catch(Throwable t){}
   mc.mouseHandler.onMove(w.handle(),ix,iy,dx,dy); ax=ix; ay=iy; }
 private static void bas(Minecraft mc,int b,boolean p){ mc.mouseHandler.onButton(mc.getWindow().handle(),new MouseButtonInfo(b==0?com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT:com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT,0),p?1:0); }
 private static void ekranKare(Screen s,GuiGraphicsExtractor g){ var mc=Minecraft.getInstance(); long n=System.nanoTime(); float dt=Math.min(.05f,(n-sonKare)/1e9f); sonKare=n;
   if(etkin&&pad!=0&&yakala!=null){ gA=dugme(0); gX=dugme(2); gB=dugme(1); }
   if(!etkin||pad==0||yakala!=null||mc.gui.screen()!=s){ if(pad==0) imlec(true); return; }
   try{ SDLGamepad.SDL_UpdateGamepads(); if(!SDLGamepad.SDL_GamepadConnected(pad)){ birak(mc); return; } }catch(Throwable t){ return; }
   var w=mc.getWindow(); double W=w.getScreenWidth(),H=w.getScreenHeight();
   if(sonEkran!=s){ sonEkran=s; gA=dugme(0)||gA; gX=dugme(2)||gX; gB=dugme(1); if(gizli) { ix=ix<=0?W/2:ix; iy=iy<=0?H/2:iy; } }
   if(gizli&&Math.hypot(mc.mouseHandler.xpos()-ax,mc.mouseHandler.ypos()-ay)>6) imlec(true); // gerçek fare oynadı
   float x=olu(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX)),y=olu(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY)),u=Math.min(1,(float)Math.hypot(x,y));
   int yon=dugme(11)?1:dugme(12)?2:dugme(13)?3:dugme(14)?4:0; boolean a=dugme(0),sag=dugme(2),geri=dugme(1);
   if((u>0||yon!=0||a||sag)&&!gizli){ ix=mc.mouseHandler.xpos(); iy=mc.mouseHandler.ypos(); if(ix<=0||iy<=0||ix>=W||iy>=H){ ix=W/2; iy=H/2; } imlec(false); ax=mc.mouseHandler.xpos(); ay=mc.mouseHandler.ypos(); }
   if(u>0){ hizlan=Math.min(1,hizlan+dt*2.2f); boolean ust=dugmeUstu(s,mc)!=null; double v=H*(.45+.75*hizlan)*u*hassasiyet*(ust?.55:1)*dt; tasi(mc,ix+x*v,iy+y*v); } else hizlan=0;
   if(yon!=0&&gYon==0) atla(mc,s,yon); gYon=yon;
   if(a!=gA){ gA=a; if(a) basma=1; bas(mc,0,a); if(mc.gui.screen()!=s) return; }
   if(sag!=gX){ gX=sag; if(sag) basma=1; bas(mc,1,sag); if(mc.gui.screen()!=s) return; }
   if(geri!=gB){ gB=geri; if(geri){ try{ s.keyPressed(new KeyEvent(com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE,0,0)); }catch(Throwable t){ mc.gui.setScreen(null); } if(mc.gui.screen()!=s) return; } }
   float k=olu(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY)); if(k!=0){ kayan-=k*dt*14; while(Math.abs(kayan)>=1){ float d=Math.signum(kayan); kayan-=d; mc.mouseHandler.onScroll(w.handle(),0,d); } } else kayan=0;
   if(gizli) ciz(mc,s,g,dt); }
 private static AbstractWidget dugmeUstu(Screen s,Minecraft mc){ double x=ix*s.width/mc.getWindow().getScreenWidth(),y=iy*s.height/mc.getWindow().getScreenHeight(); for(var c:s.children()) if(c instanceof AbstractWidget b&&b.visible&&b.active&&b.isMouseOver(x,y)) return b; return null; }
 /** yön tuşu: o yöndeki en yakın düğmeye, düğme yoksa bir kutu kadar ilerle */
 private static void atla(Minecraft mc,Screen s,int yon){ var w=mc.getWindow(); double kx=w.getScreenWidth()/(double)s.width,ky=w.getScreenHeight()/(double)s.height,x=ix/kx,y=iy/ky; int dx=yon==3?-1:yon==4?1:0,dy=yon==1?-1:yon==2?1:0; var on=dugmeUstu(s,mc); AbstractWidget en=null; double puan=1e9;
   for(var c:s.children()) if(c instanceof AbstractWidget b&&b!=on&&b.visible&&b.active){ double bx=Math.clamp(x,b.getX()+Math.min(4,b.getWidth()/2),b.getX()+Math.max(4,b.getWidth()-4)),by=Math.clamp(y,b.getY()+2,b.getY()+Math.max(2,b.getHeight()-2)); double il=(bx-x)*dx+(by-y)*dy,yan=Math.abs((bx-x)*dy)+Math.abs((by-y)*dx); if(il<2) continue; double q=il+yan*2.5; if(q<puan){ puan=q; en=b; } }
   if(en!=null) tasi(mc,(en.getX()+en.getWidth()/2.0)*kx,(en.getY()+en.getHeight()/2.0)*ky); else if(s instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) tasi(mc,ix+dx*18*kx,iy+dy*18*ky); }
 /** + şeklinde imleç: düğmenin üstünde yeşerir ve büyür, basınca küçülür */
 private static void ciz(Minecraft mc,Screen s,GuiGraphicsExtractor g,float dt){ basma=Math.max(0,basma-dt*5); par+=((dugmeUstu(s,mc)!=null?1:0)-par)*Math.min(1,dt*14);
   float x=(float)(ix*s.width/mc.getWindow().getScreenWidth()),y=(float)(iy*s.height/mc.getWindow().getScreenHeight()),k=1+.25f*par-.3f*basma; int r=Dugme.kar(0xffffffff,0xff7dff86,Math.max(par,basma));
   g.nextStratum(); var p=g.pose(); p.pushMatrix(); p.translate(x,y); p.scale(k,k); g.fill(-7,-2,7,2,0xe0101014); g.fill(-2,-7,2,7,0xe0101014); g.fill(-6,-1,6,1,r); g.fill(-1,-6,1,6,r); p.popMatrix(); }
 private static void birak(Minecraft mc){ if(gA){ gA=false; bas(mc,0,false); } if(gX){ gX=false; bas(mc,1,false); } imlec(true); }
 public static String kodAd(int kod){ return switch(kod){ case -1->"—"; case 0->"A"; case 1->"B"; case 2->"X"; case 3->"Y"; case 4->"Back"; case 6->"Start"; case 7->"Sol çubuk"; case 8->"Sağ çubuk"; case 9->"LB"; case 10->"RB"; case 11->"D-Yukarı"; case 12->"D-Aşağı"; case 13->"D-Sol"; case 14->"D-Sağ"; case 100->"LT"; case 101->"RT"; default->"Düğme "+kod; }; }
}

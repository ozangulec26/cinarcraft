package cinarmenu;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.*;
import org.lwjgl.sdl.SDLGamepad;
import org.lwjgl.sdl.SDLInit;
import java.lang.reflect.Field;
import java.nio.file.*;
import java.util.*;

/** Oyun kontrolcüsü (gamepad) desteği — SDL3 üzerinden. Hem RPG hem Manhunt'ta çalışır (ortak arayüz).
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
  new Eylem("manhunt","Manhunt menüsü",1,"key.modsoforosbular.manhunt",4), // Back
  new Eylem("emote","Emote çarkı",1,"key.modsoforosbular.emote",-1),
 };
 public static boolean etkin=true, tersY=false; public static float oluZon=.18f, hassasiyet=1f; public static int hareketCubuk=0, kameraCubuk=1;
 private static boolean baslatildi, varSdl; private static long pad; public static volatile boolean bagli;
 private static final Properties AYAR=new Properties(); private static final Path YOL=Path.of("config","cinar_kontrol.properties");
 private static Field KEYF; // KeyMapping.key
 // --- bas-bırak/tıklama hedefi: rebinding ekranı için
 public static volatile IntConsumer yakala; public interface IntConsumer{ void al(int kod); }

 public static void kur(){ yukle(); ClientTickEvents.END_CLIENT_TICK.register(Kontrol::tik); }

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
   int[] vars={0,1,7,101,100,3,2,12,8,10,9,-1,6,11,13,14,-1,-1,-1,4,-1};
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
  if(mc.gui.screen()!=null){ ekranGez(mc); sifirla(); return; }
  if(mc.player==null) return;
  hareket(mc); kamera(mc); dugmeler(mc);
 }
 private static boolean bekle;
 private static void sifirla(){ for(Eylem e:EYLEMLER) e.onceki=false; }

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

 // ---- menü/ekran gezinme: gerçek imleci çubukla oynat, A ile tıkla
 private static boolean gInv,gBack; private static int bekleScroll;
 private static void ekranGez(Minecraft mc){ var s=mc.gui.screen(); if(s==null) return; var w=mc.getWindow();
   float x=olu(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTX))+olu(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTX));
   float y=olu(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_LEFTY))+olu(eksen(SDLGamepad.SDL_GAMEPAD_AXIS_RIGHTY));
   double cx=mc.mouseHandler.xpos(), cy=mc.mouseHandler.ypos();
   if(x!=0||y!=0){ double hiz=8*hassasiyet; cx=Math.max(0,Math.min(w.getWidth(), cx+x*hiz)); cy=Math.max(0,Math.min(w.getHeight(), cy+y*hiz));
     try{ org.lwjgl.sdl.SDLMouse.SDL_WarpMouseInWindow(w.handle(),(float)cx,(float)cy); }catch(Throwable t){} }
   double sx=mc.mouseHandler.getScaledXPos(w), sy=mc.mouseHandler.getScaledYPos(w);
   try{ s.mouseMoved(sx,sy); }catch(Throwable t){}
   boolean a=SDLGamepad.SDL_GetGamepadButton(pad,SDLGamepad.SDL_GAMEPAD_BUTTON_SOUTH);
   if(a&&!gInv){ try{ s.mouseClicked(new MouseButtonEvent(sx,sy,new MouseButtonInfo(0,0)),false); }catch(Throwable t){} }
   if(!a&&gInv){ try{ s.mouseReleased(new MouseButtonEvent(sx,sy,new MouseButtonInfo(0,0))); }catch(Throwable t){} } gInv=a;
   boolean back=SDLGamepad.SDL_GetGamepadButton(pad,SDLGamepad.SDL_GAMEPAD_BUTTON_EAST);
   if(back&&!gBack){ try{ s.keyPressed(new KeyEvent(256,0,0)); }catch(Throwable t){ mc.gui.setScreen(null); } } gBack=back;
   if(bekleScroll>0) bekleScroll--; else { int d=(SDLGamepad.SDL_GetGamepadButton(pad,SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_UP)?1:0)-(SDLGamepad.SDL_GetGamepadButton(pad,SDLGamepad.SDL_GAMEPAD_BUTTON_DPAD_DOWN)?1:0);
     if(d!=0){ try{ s.mouseScrolled(sx,sy,0,d); }catch(Throwable t){} bekleScroll=3; } }
 }
 public static String kodAd(int kod){ return switch(kod){ case -1->"—"; case 0->"A"; case 1->"B"; case 2->"X"; case 3->"Y"; case 4->"Back"; case 6->"Start"; case 7->"Sol çubuk"; case 8->"Sağ çubuk"; case 9->"LB"; case 10->"RB"; case 11->"D-Yukarı"; case 12->"D-Aşağı"; case 13->"D-Sol"; case 14->"D-Sağ"; case 100->"LT"; case 101->"RT"; default->"Düğme "+kod; }; }
}

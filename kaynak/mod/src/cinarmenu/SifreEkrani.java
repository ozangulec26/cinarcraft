package cinarmenu;
import cinarmenu.sahne.Yonetmen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.*;
import net.minecraft.util.FormattedCharSequence;
/** Oyun launcher dışından açılsa da şifre girilmeden hiçbir ekrana geçilmez. */
public final class SifreEkrani extends Screen {
 private final Screen sonra;private EditBox kutu;private String yazi="",mesaj="";private boolean bakiyor;private int px,py,pw,ph;
 private SifreEkrani(Screen s){super(Component.literal("ÇınarCraft girişi"));sonra=s;}
 static void kur(){ClientTickEvents.END_CLIENT_TICK.register(mc->{if(mc.gui.overlay()!=null)return;if(Kilit.acik()&&!Koruma.bozuk())return;var s=mc.gui.screen();if(!(s instanceof SifreEkrani))mc.gui.setScreen(new SifreEkrani(s));});}
 @Override protected void init(){
  pw=Math.clamp(Math.round(width*.40f),190,280);ph=132;px=(width-pw)/2;py=Math.max(Math.round(height*.30f),(height-ph)/2);int ic=px+14,iw=pw-28;
  kutu=new EditBox(font,ic,py+56,iw,20,Component.literal("Şifre"));kutu.setMaxLength(64);kutu.setHint(Component.literal("Şifre"));kutu.addFormatter((t,i)->FormattedCharSequence.forward("•".repeat(t.length()),Style.EMPTY));kutu.setValue(yazi);kutu.setResponder(t->{yazi=t;mesaj="";});addRenderableWidget(kutu);setInitialFocus(kutu);
  int w=(iw-6)*2/3;addRenderableWidget(new Dugme(ic,py+96,w,22,"Giriş Yap",Dugme.YESIL,-1,this::dene));addRenderableWidget(new Dugme(ic+w+6,py+96,iw-w-6,22,"Çıkış",0,-1,()->minecraft.stop()));
 }
 private void dene(){if(Koruma.bozuk()){mesaj="Bu kopya değiştirilmiş — giriş kapalı";return;}if(bakiyor||yazi.isBlank())return;bakiyor=true;mesaj="Kontrol ediliyor…";String s=yazi;var mc=minecraft;Thread t=new Thread(()->{boolean ok=false;try{ok=Kilit.dene(s);}catch(Exception e){}boolean o=ok;mc.execute(()->{bakiyor=false;if(o){mc.gui.setScreen(sonra);}else{mesaj="Şifre yanlış";yazi="";if(kutu!=null){kutu.setValue("");mesaj="Şifre yanlış";setFocused(kutu);}}});},"cinar-giris");t.setDaemon(true);t.start();}
 @Override public boolean keyPressed(KeyEvent e){if(e.key()==InputConstants.KEY_RETURN||e.key()==InputConstants.KEY_NUMPADENTER){dene();return true;}return super.keyPressed(e);}
 @Override public boolean shouldCloseOnEsc(){return false;}
 @Override public void extractBackground(GuiGraphicsExtractor g,int x,int y,float t){
  Yonetmen.BEN.bas(g);g.fill(0,0,width,height,0x70000000);Menu.title(g);g.fill(px,py,px+pw,py+ph,0xe0101216);g.fill(px,py,px+pw,py+2,0xff3f9142);g.fill(px,py+ph-2,px+pw,py+ph,0xff08090b);
  g.centeredText(font,"Giriş",width/2,py+12,0xffffffff);g.centeredText(font,"Oyuncu: "+minecraft.getUser().getName(),width/2,py+32,0xffa8adb8);if(Koruma.bozuk())mesaj="Bu kopya değiştirilmiş — giriş kapalı";if(!mesaj.isEmpty())g.centeredText(font,mesaj,width/2,py+82,bakiyor?0xffa8adb8:0xffff6b5e);}
}

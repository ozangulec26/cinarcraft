package cinarmenu;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Kontrolcü ayarları: etkinleştir, çubuklar, ölü bölge, hassasiyet, ters Y ve bütün düğmelerin yeniden atanması. */
public class KontrolEkrani extends Screen {
 private final Screen ana; private int kaydir, satir, gor, ust, px, pw; private int yakalanan=-1; // atanıyor olan eylem sırası
 public KontrolEkrani(Screen a){ super(Component.literal("Kontrolcü")); ana=a; }
 private String durum(){ return Kontrol.bagli?"Kontrolcü bağlı":"Kontrolcü bulunamadı — bağlayıp bekle"; }

 @Override protected void init(){
  pw=Math.min(width-40,560); px=(width-pw)/2; int bh=20, ar=4; int y=52;
  // üst: etkin / ters Y / çubuklar / ölü bölge / hassasiyet
  int w2=(pw-ar)/2;
  addRenderableWidget(new Dugme(px,y,w2,bh,"Kontrolcü: "+(Kontrol.etkin?"Açık":"Kapalı"),Kontrol.etkin?Dugme.YESIL:0,-1,()->{Kontrol.etkin=!Kontrol.etkin;Kontrol.kaydet();yenile();}));
  addRenderableWidget(new Dugme(px+w2+ar,y,w2,bh,"Y ekseni: "+(Kontrol.tersY?"Ters":"Normal"),0,-1,()->{Kontrol.tersY=!Kontrol.tersY;Kontrol.kaydet();yenile();})); y+=bh+ar;
  addRenderableWidget(new Dugme(px,y,w2,bh,"Hareket çubuğu: "+(Kontrol.hareketCubuk==0?"Sol":"Sağ"),0,-1,()->{Kontrol.hareketCubuk^=1;Kontrol.kaydet();yenile();}));
  addRenderableWidget(new Dugme(px+w2+ar,y,w2,bh,"Kamera çubuğu: "+(Kontrol.kameraCubuk==0?"Sol":"Sağ"),0,-1,()->{Kontrol.kameraCubuk^=1;Kontrol.kaydet();yenile();})); y+=bh+ar;
  int w3=(pw-2*ar)/3;
  addRenderableWidget(new Dugme(px,y,w3,bh,"Ölü bölge: "+Math.round(Kontrol.oluZon*100)+"%",0,-1,()->{Kontrol.oluZon=Math.round((Kontrol.oluZon+.05f)*100)/100f; if(Kontrol.oluZon>.45f)Kontrol.oluZon=.05f; Kontrol.kaydet();yenile();}));
  addRenderableWidget(new Dugme(px+w3+ar,y,w3,bh,"Hassasiyet: "+String.format("%.1f",Kontrol.hassasiyet),0,-1,()->{Kontrol.hassasiyet=Math.round((Kontrol.hassasiyet+.2f)*10)/10f; if(Kontrol.hassasiyet>3f)Kontrol.hassasiyet=.4f; Kontrol.kaydet();yenile();}));
  addRenderableWidget(new Dugme(px+2*(w3+ar),y,w3,bh,"Varsayılana dön",0,-1,()->{Kontrol.varsayilana();yakalanan=-1;Kontrol.yakala=null;yenile();})); y+=bh+ar+6;
  // kaydırmalı eylem listesi
  ust=y; int alt=height-34; satir=bh+ar; gor=Math.max(1,(alt-ust)/satir); int top=Kontrol.EYLEMLER.length;
  kaydir=Math.max(0,Math.min(kaydir,Math.max(0,top-gor)));
  for(int r=0;r<gor;r++){ int i=r+kaydir; if(i>=top) break; var e=Kontrol.EYLEMLER[i]; int fi=i;
   boolean ata=yakalanan==i; String sag=ata?"[ düğmeye bas ]":Kontrol.kodAd(e.kod);
   addRenderableWidget(new Dugme(px+pw-150,ust+r*satir,150,bh,sag,ata?Dugme.YESIL:0,-1,()->baslaAta(fi))); }
  addRenderableWidget(new Dugme(px,alt+2,pw,bh,"Tamam",0,-1,this::onClose));
 }
 private void yenile(){ rebuildWidgets(); }
 private void baslaAta(int i){
  if(yakalanan==i){ yakalanan=-1; Kontrol.yakala=null; yenile(); return; }
  yakalanan=i; yenile();
  Kontrol.yakala=kod->minecraft.execute(()->{ if(yakalanan==i){ Kontrol.EYLEMLER[i].kod=kod; Kontrol.EYLEMLER[i].onceki=true; yakalanan=-1; Kontrol.kaydet(); if(minecraft.gui.screen()==this) yenile(); } });
 }
 @Override public boolean mouseScrolled(double a,double b,double c,double d){ int e=kaydir; kaydir=Math.max(0,Math.min(kaydir-(int)Math.signum(d),Math.max(0,Kontrol.EYLEMLER.length-gor))); if(e!=kaydir)yenile(); return true; }
 @Override public boolean mouseClicked(MouseButtonEvent e,boolean c){ if(yakalanan>=0){ yakalanan=-1; Kontrol.yakala=null; yenile(); return true; } return super.mouseClicked(e,c); }
 @Override public void onClose(){ Kontrol.yakala=null; yakalanan=-1; Kontrol.kaydet(); minecraft.gui.setScreen(ana); }
 @Override public boolean isPauseScreen(){ return false; }
 @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float d){ extractBlurredBackground(g); g.fillGradient(0,0,width,height,0xc0101216,0xd0070809); }
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float d){
  super.extractRenderState(g,mx,my,d);
  g.centeredText(font,getTitle(),width/2,14,0xffffffff);
  g.centeredText(font,Component.literal(durum()),width/2,30,Kontrol.bagli?0xff5fd36a:0xffffb060);
  for(int r=0;r<gor;r++){ int i=r+kaydir; if(i>=Kontrol.EYLEMLER.length) break; g.text(font,Kontrol.EYLEMLER[i].ad,px,ust+r*satir+6,0xffd8d8d8,false); }
 }
}

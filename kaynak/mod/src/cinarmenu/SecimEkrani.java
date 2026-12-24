package cinarmenu;
import cinarmenu.sahne.Yonetmen;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;
/** Arka plan ve canlı seçme paneli; sahne arkada canlı kalır, seçim anında uygulanır. */
public class SecimEkrani extends Screen {
 private final Screen ana;private final boolean canli;private static int yer;private int kaydir;private String ara="";private EditBox kutu;private int px,py,pw,ph,satir,gor;private List<String> l=List.of();
 SecimEkrani(Screen a,boolean c){super(Component.literal(c?"Canlıları seç":"Arka plan seç"));ana=a;canli=c;}
 @Override protected void init(){
  var y=Yonetmen.BEN;int bh=Math.clamp(Math.round(height*.055f),16,28),ar=Math.max(2,bh/8);pw=Math.clamp(Math.round(width*.34f),150,300);px=Math.max(8,width/40);py=Math.max(8,height/30);ph=height-2*py;int ic=px+8,iw=pw-16,ust=py+22;
  if(canli){int w=(iw-ar)/2;for(int i=0;i<2;i++){int q=i;addRenderableWidget(new Dugme(ic+i*(w+ar),ust,w,bh,(i==0?"Öndeki: ":"Arkadaki: ")+Yonetmen.canliAd(y.hayvan(i)),yer==i?Dugme.YESIL:0,-1,()->{yer=q;yenile();}));}ust+=bh+ar*2;
   kutu=new EditBox(font,ic,ust,iw,bh-2,Component.literal("Ara"));kutu.setHint(Component.literal("Canlı ara…"));kutu.setValue(ara);kutu.setResponder(s->{if(!s.equals(ara)){ara=s;kaydir=0;yenile();setFocused(kutu);}});addRenderableWidget(kutu);ust+=bh+ar;
   var tr=Locale.of("tr");l=new ArrayList<>();l.add("");for(String h:Yonetmen.canliListe())if(Yonetmen.canliAd(h).toLowerCase(tr).contains(ara.toLowerCase(tr)))l.add(h);}
  else{l=new ArrayList<>();int n=Yonetmen.ISIMLER.length;for(int i=0;i<n;i++){int q=(i+Yonetmen.RPG)%n;if(q!=Yonetmen.SONYER)l.add(""+q);}if(cinarmenu.sahne.SonYer.var())l.add(0,""+Yonetmen.SONYER);}
  int alt=py+ph-bh-8,w=(iw-ar-4)/2;satir=bh+ar;gor=Math.max(1,(alt-ar*2-ust)/satir);int top=(l.size()+1)/2;kaydir=Math.clamp(kaydir,0,Math.max(0,top-gor));
  for(int r=0;r<gor;r++)for(int c=0;c<2;c++){int i=(r+kaydir)*2+c;if(i>=l.size())continue;String h=l.get(i);boolean sec=canli?h.equals(y.hayvan(yer)):Integer.parseInt(h)==y.sahneNo();
   addRenderableWidget(new Dugme(ic+c*(w+ar),ust+r*satir,w,bh,canli?Yonetmen.canliAd(h):Yonetmen.ISIMLER[Integer.parseInt(h)],sec?Dugme.YESIL:0,-1,()->{if(canli)y.hayvanSec(yer,h);else y.sahneSec(Integer.parseInt(h));yenile();}));}
  if(top>gor){cy=ust;ch=gor*satir-ar;ct=top;}else ct=0;
  addRenderableWidget(new Dugme(ic,alt,iw,bh,"Tamam",0,-1,this::onClose));
 }
 private int cy,ch,ct;
 private void yenile(){int imlec=kutu==null?0:kutu.getCursorPosition();rebuildWidgets();if(kutu!=null)kutu.moveCursorTo(imlec,false);}
 @Override public boolean mouseScrolled(double x,double y,double a,double b){int e=kaydir;kaydir=Math.clamp(kaydir-(int)Math.signum(b),0,Math.max(0,(l.size()+1)/2-gor));if(e!=kaydir)yenile();return true;}
 @Override public boolean mouseClicked(MouseButtonEvent e,boolean c){if(super.mouseClicked(e,c))return true;if(e.x()<px+pw)return false;var y=Yonetmen.BEN;double mx=e.x()/width,my=e.y()/height;if(e.button()==InputConstants.MOUSE_BUTTON_RIGHT)return y.yurut(mx,my);return e.button()==InputConstants.MOUSE_BUTTON_LEFT&&y.tikla(mx,my);}
 @Override public void onClose(){minecraft.gui.setScreen(ana);}
 @Override public void extractBackground(GuiGraphicsExtractor g,int x,int y,float t){
  if(canli)Yonetmen.BEN.panel=.3f;Yonetmen.BEN.bas(g);g.fill(px,py,px+pw,py+ph,0xc4101216);g.fill(px,py,px+pw,py+1,0xff55565c);g.fill(px,py+ph-2,px+pw,py+ph,0xff08090b);g.text(font,getTitle(),px+8,py+8,0xffffffff,true);
  if(ct>0){int bx=px+pw-9,b=Math.max(8,ch*gor/ct),o=(ch-b)*kaydir/Math.max(1,ct-gor);g.fill(bx,cy,bx+3,cy+ch,0x60000000);g.fill(bx,cy+o,bx+3,cy+o+b,0xffa8adb8);}
 }
}

package cinarmenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.components.*;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
/** Yeni menünün kabartmalı düğmesi. simge<0: yazı; simge>=0: yalnız simge */
public class Dugme extends Button {
 static final int KOYU=0,YESIL=1;
 final int tur,simge;final Runnable is;float par;private long son;private boolean oncekiUst;
 public Dugme(int x,int y,int w,int h,String ad,int tur,int simge,Runnable is){super(x,y,w,h,Component.literal(ad),b->{},DEFAULT_NARRATION);this.tur=tur;this.simge=simge;this.is=is;if(simge>=0)setTooltip(Tooltip.create(getMessage()));}
 @Override public void onPress(InputWithModifiers i){if(active)is.run();}
 static int kar(int a,int b,float t){int r=0;for(int s=0;s<32;s+=8){int p=a>>>s&255,q=b>>>s&255;r|=Math.round(p+(q-p)*t)<<s;}return r;}
 static void yuz(GuiGraphicsExtractor g,int x,int y,int w,int h,int tur,float par,boolean etkin){
  int ust=tur==YESIL?0xff58c45a:0xff55565c,on=tur==YESIL?0xff36893f:0xf02b2c31,alt=tur==YESIL?0xff1d5a2a:0xff141518;
  int ust2=tur==YESIL?0xff8df07f:0xff8d9099,on2=tur==YESIL?0xff49b04f:0xf0484b54;
  if(!etkin){ust=0xff3a3a3e;on=0xd0232327;alt=0xff141518;}
  g.fill(x,y+2,x+w,y+h+1,0x60000000);g.fill(x,y,x+w,y+h,0xff08090b);
  g.fill(x+1,y+1,x+w-1,y+h-1,kar(on,on2,par));g.fill(x+1,y+1,x+w-1,y+2,kar(ust,ust2,par));g.fill(x+1,y+h-3,x+w-1,y+h-1,alt);
 }
 @Override protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float d){
  boolean u=active&&isHoveredOrFocused();long t=System.nanoTime();float dt=son==0?0:Math.min(.1f,(t-son)/1e9f);son=t;par+=((u?1:0)-par)*Math.min(1,dt*14);
  int x=getX(),y=getY(),w=getWidth(),h=getHeight();yuz(g,x,y,w,h,tur,par,active);Font f=Minecraft.getInstance().font;
  if(simge>=0){Simge.ciz(g,simge,x+w/2,y+h/2-1,h>=26?2:1);return;}
  String s=getMessage().getString();int tw=f.width(s);float k=Math.min(h>=30?1.5f:h>=24?1.25f:1,(w-10f)/tw);var p=g.pose();p.pushMatrix();p.translate(x+w/2f-tw*k/2,y+(h-2)/2f-4*k+.5f);p.scale(k,k);g.text(f,s,0,0,active?0xffffffff:0xff8a8a8a,true);p.popMatrix();
 }
}

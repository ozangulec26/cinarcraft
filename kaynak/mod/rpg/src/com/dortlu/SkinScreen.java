package com.dortlu;
import com.dortlu.gorunum.*;
import com.dortlu.hazir.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.*;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.nio.file.*;
public class SkinScreen extends Screen {
 final Screen parent;
 int cat=0,offset=0,selected=-1;
 int left,top,w,h,side;
 String message="";
 final String[] cats={"Pelerin","Partikül","Kanat","Şapka","İsim","Simge"};
 /** her sekmedeki seçenek sayısı; hepsi serbest */
 static final int[] adet={13,13,8,10,11,15};
 private static net.minecraft.resources.Identifier onizleme;private static boolean onizlemeBos;
 /** ana menüdeki karakterde seçilen pelerini takmadan gösterir */
 public static net.minecraft.resources.Identifier previewCape(){return onizleme;}
 public static boolean previewCapeCleared(){return onizlemeBos;}
 static String dosya(String s){StringBuilder b=new StringBuilder();for(char c:s.toLowerCase(Locale.of("tr")).toCharArray()){int i="şığüöç".indexOf(c);b.append(i>=0?"siguoc".charAt(i):c==' '?'_':c);}return b.toString();}
 void onizle(){onizlemeBos=cat==0&&selected==0;onizleme=null;if(cat==0&&selected>0){var i=net.minecraft.resources.Identifier.tryParse("modsoforosbular:textures/pelerin/"+dosya(name(selected%100))+".png");if(i!=null&&minecraft.getResourceManager().getResource(i).isPresent())onizleme=i;}}
 @Override public void removed(){onizleme=null;onizlemeBos=false;}
 public SkinScreen(Screen p){super(Component.literal("Görünüşler"));parent=p;}
 void button(int x,int y,int width,int ht,String text,int bg,Runnable run){
  addRenderableWidget(new Tab(x,y,width,ht,text,bg,run));
 }
 class Tab extends Button {
  final int color;
  Tab(int x,int y,int w,int h,String s,int bg,Runnable fn){super(x,y,w,h,Component.literal(s),b->fn.run(),DEFAULT_NARRATION);color=bg;}
  protected void extractContents(GuiGraphicsExtractor g,int mx,int my,float t){
   int x=getX(),y=getY(),r=x+getWidth(),b=y+getHeight();
   g.fill(x,y,r,b,0xff100e1a);g.fill(x+1,y+1,r-1,b-1,isHoveredOrFocused()?0xff329f40:color);
   g.fill(x+1,y+1,r-1,y+2,0x65ffffff);g.fill(x+1,b-3,r-1,b-1,0x52000000);
   int mid=(x+r)/2;
   float k=Math.min(1f,(getWidth()-5f)/Math.max(1,font.width(getMessage())));
   var pose=g.pose();pose.pushMatrix();pose.translate(mid,(y+b)/2-4*k);pose.scale(k,k);g.centeredText(font,getMessage(),0,0,-1);pose.popMatrix();
  }
 }
 String name(int i){
  if(i==0)return "Varsayılan";
  return switch(cat){case 0->HazirIstemci.PELERIN[i-1];case 1->Ayar.EFEKT[i];case 2->Ayar.KANAT[i];case 3->Ayar.SAPKA[i];case 4->NameStyle.MODES[i];default->"Simge "+NameStyle.SYMBOLS[i];};
 }
 void reset(int category){cat=category;offset=0;selected=-1;message="";onizle();rebuildWidgets();}
 protected void init(){
  w=Math.min(490,width-8);h=Math.min(282,height-8);left=(width-w)/2;top=(height-h)/2;side=w*30/100;
  int right=left+side+5,avail=w-side-11;
  if(minecraft.player==null){
   var skin=new PlayerSkinWidget(side-10,h-114,minecraft.getEntityModels(),Skins::previewSkin);
   skin.setPosition(left+5,top+33);addRenderableWidget(skin);
  }
  for(int j=0;j<6;j++){
   int i=j;button(right+i*avail/6,top+24,avail/6,19,cats[i],i==cat?0xff198d99:0xff504463,()->reset(i));
  }
  int step=(h-105)/4;
  for(int j=0;j<4&&offset+j<adet[cat];j++){
   int i=offset+j,k=cat*100+i,y=top+46+j*step;
   button(right,y,avail,step-2,name(i),selected==k?0xff277e61:0xff524c61,()->{selected=k;message="";onizle();rebuildWidgets();});
  }
  int y=top+h-58;
  button(right,y,23,19,"<",0xff53465f,()->{offset=Math.max(0,offset-4);rebuildWidgets();});
  button(right+avail-23,y,23,19,">",0xff53465f,()->{if(offset+4<adet[cat])offset+=4;rebuildWidgets();});
  button(right+26,y,avail-52,19,selected<0?"Seçim yap":"Kuşan",0xff327943,()->{if(selected<0)return;equip(selected%100);});
  int a=left+5,b=side-10;
  button(a,y,b/2,18,"Çiz",0xff635281,()->minecraft.gui.setScreen(new SkinEditorScreen(this,false)));
  button(a+b/2,y,b-b/2,18,"Yükle",0xff635281,()->pick(false));
  button(a,y+19,b/2,17,"Sıfırla",0xff87394e,()->{Skins.clear(false);Skins.changed();Skins.sendMine();rebuildWidgets();});
  var config=DortluConfig.get();
  button(a+b/2,y+19,b-b/2,17,config.slimSkin?"İnce kol":"Normal kol",0xff635281,()->{config.slimSkin=!config.slimSkin;config.save();Skins.changed();Skins.sendMine();rebuildWidgets();});
  button(a,y+37,b,17,"Geri",0xff52465f,this::onClose);
  if(cat==0){
   button(right,y+22,avail/2,16,"Pelerin çiz",0xff54466b,()->minecraft.gui.setScreen(new SkinEditorScreen(this,true)));
   button(right+avail/2,y+22,avail/2,16,"PNG yükle",0xff54466b,()->pick(true));
  }else if(cat==3||cat==4){
   button(right,y+22,avail/2,16,"Renk",0xff54466b,()->{
    if(cat==3){Ayar v=GorunumIstemci.KENDI;v.sapkaRenk=(v.sapkaRenk+1)%16;message=Ayar.RENK_AD[v.sapkaRenk];GorunumIstemci.kaydetVeGonder();}
    else{int i=-1;for(int j=0;j<NameStyle.COLORS.length;j++)if(config.nameColor==NameStyle.COLORS[j])i=j;i=(i+1)%NameStyle.COLORS.length;config.nameColor=NameStyle.COLORS[i];message=NameStyle.COLOR_NAMES[i];config.save();Skins.sendMine();}
   });
   if(cat==4)button(right+avail/2,y+22,avail/2,16,"Kalın yazı",0xff54466b,()->{config.nameBold=!config.nameBold;config.save();Skins.sendMine();});
  }
 }
 void pick(boolean cape){
  var mc=minecraft;
  Thread.ofPlatform().daemon().start(()->{
   try{var method=SkinStudio.class.getDeclaredMethod("chooseFile",String.class);method.setAccessible(true);
    String file=(String)method.invoke(null,"PNG seç");
    if(file!=null&&!file.isBlank())mc.execute(()->{String error=Skins.importImage(Path.of(file),cape);message=error==null?"Yüklendi":error;Skins.changed();Skins.sendMine();rebuildWidgets();});
   }catch(Exception e){mc.execute(()->message="Dosya seçilemedi");}
  });
 }
 void equip(int i){
  var a=GorunumIstemci.KENDI;var cfg=DortluConfig.get();message=name(i)+" • Kuşanıldı";
  switch(cat){
   case 0->{if(i==0)Skins.clear(true);else{var err=WardrobeSupport.cape(i);if(err!=null)message=err;}Skins.changed();}
   case 1->a.efekt=i;case 2->a.kanat=i;case 3->a.sapka=i;case 4->cfg.nameMode=i;case 5->cfg.nameSymbol=i;
  }
  cfg.save();GorunumIstemci.kaydetVeGonder();Skins.sendMine();rebuildWidgets();
 }
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float t){
  g.fill(left,top,left+w,top+h,0xff100d19);g.fill(left+2,top+2,left+w-2,top+h-2,0xffc4bed1);
  g.fill(left+4,top+4,left+w-4,top+h-4,0xff251f32);
  g.fillGradient(left+5,top+24,left+side-4,top+h-78,0xff325779,0xff302747);
  g.fill(left+4,top+4,left+w-4,top+22,0xff59486c);
  g.centeredText(font,"GÖRÜNÜŞLER",left+w/2,top+9,-1);
  if(minecraft.player!=null){
   int bottom=top+h-79;
   net.minecraft.client.gui.screens.inventory.InventoryScreen.extractEntityInInventoryFollowsMouse(g,left+5,top+38,left+side-5,bottom,Math.min((h-125)/2,side-18),.0625f,mx,my,minecraft.player);
  }
  g.centeredText(font,NameStyle.build(minecraft.getUser().getName(),NameStyle.mine(),System.currentTimeMillis()),left+side/2,top+26,-1);
  super.extractRenderState(g,mx,my,t);
  g.centeredText(font,message.isEmpty()?((offset/4+1)+" / "+((adet[cat]+3)/4)):message,left+(w+side)/2,top+h-15,0xffffdc92);
 }
 public boolean isPauseScreen(){return false;}
 public void onClose(){minecraft.gui.setScreen(parent);}
}

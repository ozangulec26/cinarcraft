package cinarmenu;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import java.io.*;
public final class Menu {
 private static final Identifier WORLD=Identifier.parse("cinarmenu:textures/gui/world.png"), LOGO=Identifier.parse("cinarmenu:wordmark");
 private static final String SUB="MODS OF OROSBULAR";
 private static boolean ready;
 public static void background(GuiGraphicsExtractor g){cinarmenu.sahne.Yonetmen.BEN.bas(g);}
 private static void load(){
   try(InputStream in=Menu.class.getResourceAsStream("/assets/cinarmenu/textures/gui/reference.png"); NativeImage src=NativeImage.read(in)){
     NativeImage pixels=new NativeImage(730,118,true);
     for(int y=0;y<118;y++)for(int x=0;x<730;x++){
       int p=src.getPixel(x+15,y+18),r=p>>16&255,b=p&255;
       if(b-r>32)continue;
       if(y>=101 && x>=108 && x<654 && r>64)p=0xff101012;
       pixels.setPixel(x,y,p);
     }
     Minecraft.getInstance().getTextureManager().register(LOGO,new DynamicTexture(()->"CinarCraft",pixels));
     ready=true;
   }catch(IOException e){throw new UncheckedIOException(e);}
 }
 public static void splash(GuiGraphicsExtractor g,int color){
   if(!ready)load();
   int w=Math.min(Math.round(g.guiWidth()*.59f),Math.round(g.guiHeight()*1.16f)),h=Math.round(w*118f/730);
   g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED,LOGO,(g.guiWidth()-w)/2,(g.guiHeight()-h)/2,0f,0f,w,h,730,118,730,118,color);
 }
 public static void title(GuiGraphicsExtractor g){
   if(!ready)load();
   int w=g.guiWidth(),h=g.guiHeight(),width=Math.min(Math.round(w*.46f),Math.round(h*.80f));
   int height=Math.round(width*118f/730),x=(w-width)/2,y=Math.round(h*.045f);
   g.blit(LOGO,x,y,x+width,y+height,0,1,0,1);
   Font font=Minecraft.getInstance().font;
   float scale=width*.725f/font.width(SUB);
   var pose=g.pose();
   pose.pushMatrix();
   pose.translate(w*.5f,y+height-scale*1.2f);
   pose.scale(scale,scale);
   int left=-font.width(SUB)/2;
   for(int dy=-1;dy<=2;dy++)for(int dx=-1;dx<=1;dx++)
     g.text(font,SUB,left+dx,dy,0xff090a10,false);
   g.text(font,SUB,left,1,0xff56555d,false);
   g.text(font,SUB,left,0,0xffffffff,false);
   pose.popMatrix();
 }
}

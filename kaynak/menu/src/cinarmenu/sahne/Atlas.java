package cinarmenu.sahne;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import java.util.*;
/** Sahnenin kullandığı blok dokularını oyunun kendi kaynaklarından toplayan, mip'li küçük doku levhası. */
final class Atlas {
 static final int B=512;
 GpuTexture doku;GpuTextureView gor;
 float[][] yer; // x,y,w,h (0..1)
 private final List<Object[]> canli=new ArrayList<>(); // {NativeImage, x,y,kare}
 private int sonKare=-1;
 Atlas(List<String> adlar){
  NativeImage hep=new NativeImage(B,B,true);yer=new float[adlar.size()][];
  boolean[] dolu=new boolean[(B/16)*(B/16)];
  Integer[] sira=new Integer[adlar.size()];NativeImage[] im=new NativeImage[adlar.size()];
  for(int i=0;i<sira.length;i++){sira[i]=i;im[i]=oku(adlar.get(i));}
  Arrays.sort(sira,(a,b)->im[b].getWidth()-im[a].getWidth());
  for(int i:sira){
   int w=Math.min(im[i].getWidth(),128),h=Math.min(im[i].getHeight(),w),n=Math.max(1,(w+15)/16);
   int bx=0,by=0;ara:for(by=0;by+n<=B/16;by+=n)for(bx=0;bx+n<=B/16;bx+=n){boolean bos=true;for(int y=0;y<n&&bos;y++)for(int x=0;x<n;x++)if(dolu[(by+y)*(B/16)+bx+x]){bos=false;break;}if(bos)break ara;}
   if(by+n>B/16){yer[i]=new float[]{0,0,16f/B,16f/B};im[i].close();continue;}
   for(int y=0;y<n;y++)for(int x=0;x<n;x++)dolu[(by+y)*(B/16)+bx+x]=true;
   int px=bx*16,py=by*16;for(int y=0;y<h;y++)for(int x=0;x<w;x++)hep.setPixel(px+x,py+y,im[i].getPixel(x,y));
   yer[i]=new float[]{px/(float)B,py/(float)B,w/(float)B,h/(float)B};
   if(im[i].getHeight()>=2*w&&w==16&&(adlar.get(i).contains("fire")||adlar.get(i).contains("lantern")||adlar.get(i).contains("lit")))canli.add(new Object[]{im[i],px,py,im[i].getHeight()/w});else im[i].close();
  }
  var dev=RenderSystem.getDevice();doku=dev.createTexture("cinar sahne atlas",GpuTexture.USAGE_COPY_DST|GpuTexture.USAGE_TEXTURE_BINDING,GpuFormat.RGBA8_UNORM,B,B,1,5);gor=dev.createTextureView(doku);
  var ce=dev.createCommandEncoder();NativeImage m=hep;
  for(int l=0;l<5;l++){ce.writeToTexture(doku,m,l,0,0,0);if(l<4){NativeImage k=kucult(m);m.close();m=k;}}
  m.close();
 }
 private static NativeImage kucult(NativeImage a){
  int w=a.getWidth()/2,h=a.getHeight()/2;NativeImage o=new NativeImage(w,h,false);
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){double r=0,g=0,b=0,al=0;int en=0;
   for(int k=0;k<4;k++){int p=a.getPixel(x*2+(k&1),y*2+(k>>1)),A=p>>>24;en=Math.max(en,A);r+=Math.pow((p>>16&255)/255.,2.2)*A;g+=Math.pow((p>>8&255)/255.,2.2)*A;b+=Math.pow((p&255)/255.,2.2)*A;al+=A;}
   if(al==0){o.setPixel(x,y,0);continue;}
   int A=(int)Math.min(255,al/4*1.25);o.setPixel(x,y,A<<24|g(r/al)<<16|g(g/al)<<8|g(b/al));}
  return o;
 }
 private static int g(double v){return (int)Math.round(Math.pow(v,1/2.2)*255);}
 static NativeImage oku(String ad){
  Identifier id=ad.contains(":")?Identifier.parse(ad.replace(":",":textures/")+".png"):Identifier.parse("minecraft:textures/"+ad+".png");
  try(var in=Minecraft.getInstance().getResourceManager().open(id)){return NativeImage.read(in);}
  catch(Exception e){NativeImage n=new NativeImage(16,16,false);n.fillRect(0,0,16,16,0xffffffff);return n;}
 }
 void tik(float t){
  int k=(int)(t*12);if(k==sonKare||canli.isEmpty())return;sonKare=k;var ce=RenderSystem.getDevice().createCommandEncoder();
  for(var o:canli){NativeImage s=(NativeImage)o[0];int f=(k/( (int)o[3]>8?1:2))%(int)o[3];
   try(NativeImage d=new NativeImage(16,16,false)){for(int y=0;y<16;y++)for(int x=0;x<16;x++)d.setPixel(x,y,s.getPixel(x,y+f*16));ce.writeToTexture(doku,d,0,0,(int)o[1],(int)o[2]);}}
 }
 void kapat(){gor.close();doku.close();for(var o:canli)((NativeImage)o[0]).close();}
}

package cinarmenu;
import cinarmenu.sahne.Yonetmen;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import java.util.Random;
/** Dünyaya giriş sahnesi: gökten ışık iner, küplerden karakter oluşur, kamera gözüne girer. */
public final class Giris {
 private static boolean bekle;private static long bas;private static CameraType eski;private static final float SON=4.6f,DOG=2.5f;private static boolean patladi;
 private static final float[][] KUP=new float[150][];
 // karakter kutuları (blok): x0,y0,z0,x1,y1,z1
 private static final float[][] GOVDE={{-.24f,0,-.12f,0,.7f,.12f},{0,0,-.12f,.24f,.7f,.12f},{-.24f,.7f,-.12f,.24f,1.4f,.12f},{-.47f,.7f,-.12f,-.24f,1.4f,.12f},{.24f,.7f,-.12f,.47f,1.4f,.12f},{-.24f,1.4f,-.24f,.24f,1.88f,.24f}};
 static void kur(){
  Random r=new Random(3);for(int i=0;i<KUP.length;i++){float[] g=GOVDE[i%6];KUP[i]=new float[]{Mth.lerp(r.nextFloat(),g[0],g[3]),Mth.lerp(r.nextFloat(),g[1],g[4]),Mth.lerp(r.nextFloat(),g[2],g[5]),r.nextFloat(),r.nextFloat()*6.28f,2+r.nextFloat()*4,r.nextFloat()*5,.045f+r.nextFloat()*.05f};}
  ClientPlayConnectionEvents.JOIN.register((h,s,mc)->{bekle=true;bas=0;});ClientPlayConnectionEvents.DISCONNECT.register((h,mc)->bitir());
  ClientTickEvents.END_CLIENT_TICK.register(mc->{
   if(bekle&&mc.player!=null&&mc.level!=null&&mc.gui.screen()==null&&mc.player.isAlive()&&!mc.player.isPassenger()&&!mc.player.isSpectator()){bekle=false;bas=System.nanoTime();patladi=false;eski=mc.options.getCameraType();mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);ses(SoundEvents.BEACON_ACTIVATE,.6f,1.25f);}
   if(!aktif())return;if(mc.player==null||mc.level==null){bitir();return;}float t=t();var o=mc.options;
   if(t>.6f&&(o.keyUp.isDown()||o.keyDown.isDown()||o.keyLeft.isDown()||o.keyRight.isDown()||o.keyJump.isDown()||o.keyAttack.isDown()||mc.gui.screen()!=null)){bitir();return;}
   if(t>DOG&&!patladi){patladi=true;ses(SoundEvents.AMETHYST_BLOCK_CHIME,1f,1.1f);ses(SoundEvents.BEACON_POWER_SELECT,.35f,1.6f);}
   if(t>SON)bitir();});
  LevelRenderEvents.COLLECT_SUBMITS.register(Giris::ciz);
 }
 private static void ses(net.minecraft.sounds.SoundEvent s,float v,float p){Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s,p,v));}
 public static boolean aktif(){return bas!=0;}
 private static float t(){return (System.nanoTime()-bas)/1e9f;}
 private static void bitir(){if(bas!=0&&eski!=null)Minecraft.getInstance().options.setCameraType(eski);bas=0;eski=null;}
 public static boolean gizli(){return aktif()&&t()<DOG;}
 /** üçüncü şahıs kamera uzaklığı */
 public static float uzaklik(float v){if(!aktif())return v;float t=t();if(t<DOG)return Math.min(v,5.2f-.5f*t);float k=Math.min(1,(t-DOG-.35f)/(SON-DOG-.45f));k=k<=0?0:k*k*(3-2*k);return Math.min(v,Math.max(.05f,3.95f*(1-k)));}
 private static void ciz(LevelRenderContext c){
  if(!aktif())return;var mc=Minecraft.getInstance();if(mc.player==null)return;float t=t(),pt=mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);if(t>DOG+1.2f)return;var kam=c.levelState().cameraRenderState.pos;
  float x=(float)(Mth.lerp(pt,mc.player.xo,mc.player.getX())-kam.x),y=(float)(Mth.lerp(pt,mc.player.yo,mc.player.getY())-kam.y),z=(float)(Mth.lerp(pt,mc.player.zo,mc.player.getZ())-kam.z);float yaw=(float)Math.toRadians(-mc.player.yBodyRot);
  c.submitNodeCollector().submitCustomGeometry(c.poseStack(),RenderTypes.lightning(),(pose,v)->{
   var m=pose.pose();float cs=(float)Math.cos(yaw),sn=(float)Math.sin(yaw);
   float in=Math.min(1,t/.55f);in=in*in;float so=t<DOG?1:Math.max(0,1-(t-DOG)/.5f);
   for(int i=0;i<3;i++){float w=(.10f+.13f*i)*(.7f+.3f*(float)Math.sin(t*9+i))*Math.min(1,t*1.6f)*(t<DOG?1:1+(1-so)*3),a=(i==0?.75f:.24f)*so;kutu(v,m,x,z,cs,sn,-w,y+(1-in)*42,-w,w,y+60,w,.80f,.92f,1f,a);}
   if(t<DOG){float bir=Math.clamp((t-.35f)/(DOG-.75f),0,1);
    for(float[] k:KUP){float g=Math.clamp(bir*1.7f-k[3]*.7f,0,1);g=g*g*(3-2*g);float a=k[4]+t*(3.2f-2.6f*g),r=k[5]*(1-g);float px=k[0]*g+(float)Math.cos(a)*r,py=k[1]*g+(k[6]*(1-g)),pz=k[2]*g+(float)Math.sin(a)*r,s=k[7]*(1+.8f*g)*Math.min(1,t*2);kutu(v,m,x,z,cs,sn,px-s,y+py-s,pz-s,px+s,y+py+s,pz+s,.85f,.94f,1f,.75f);}
    float d=Math.clamp((bir-.62f)/.38f,0,1);if(d>0)for(float[] b:GOVDE)kutu(v,m,x,z,cs,sn,b[0],y+b[1],b[2],b[3],y+b[1]+(b[4]-b[1])*d,b[5],1,1,1,.9f*d);
   }else{float q=t-DOG;for(float[] k:KUP){float a=k[4]*3,h=1.4f+k[3]*2.4f,s=k[7]*(1-q/1.2f);if(s<=0)continue;float px=k[0]+(float)Math.cos(a)*h*q,py=k[1]+k[6]*.55f*q-1.6f*q*q,pz=k[2]+(float)Math.sin(a)*h*q;kutu(v,m,x,z,cs,sn,px-s,y+py-s,pz-s,px+s,y+py+s,pz+s,.8f,.92f,1f,.7f*(1-q/1.2f));}
    if(so>0)for(float[] b:GOVDE){float e=.03f;kutu(v,m,x,z,cs,sn,b[0]-e,y+b[1],b[2]-e,b[3]+e,y+b[4]+e,b[5]+e,1,1,1,.8f*so);}}
  });
 }
 private static void kutu(VertexConsumer v,org.joml.Matrix4fc m,float ox,float oz,float c,float s,float x0,float y0,float z0,float x1,float y1,float z1,float r,float g,float b,float a){
  float[][] p={{x0,y0,z0},{x1,y0,z0},{x1,y1,z0},{x0,y1,z0},{x0,y0,z1},{x1,y0,z1},{x1,y1,z1},{x0,y1,z1}};int[] f={0,1,2,3,5,4,7,6,4,0,3,7,1,5,6,2,3,2,6,7,4,5,1,0};
  for(int i:f){float[] q=p[i];v.addVertex(m,ox+q[0]*c+q[2]*s,q[1],oz-q[0]*s+q[2]*c).setColor(r,g,b,a);}
 }
 /** sinema bantları ve parlama; true dönerse oyun arayüzü gizlenir */
 public static boolean arayuz(GuiGraphicsExtractor g){
  if(!aktif())return false;float t=t();int w=g.guiWidth(),h=g.guiHeight();float k=Math.min(1,Math.min(1,(SON-t)/.6f));int b=Math.round(h*.105f*Math.max(0,k));g.fill(0,0,w,b,0xff000000);g.fill(0,h-b,w,h,0xff000000);
  if(t<.8f)g.fill(0,0,w,h,(int)(255*(1-t/.8f))<<24);if(t>DOG-.06f&&t<DOG+.6f)g.fill(0,0,w,h,(int)(215*(1-Math.max(0,t-DOG)/.6f))<<24|0xffffff);return true;
 }
}

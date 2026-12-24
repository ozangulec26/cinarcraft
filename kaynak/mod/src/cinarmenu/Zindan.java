package cinarmenu;
import com.mojang.blaze3d.platform.NativeImage;
import com.runefist.isocraft.camera.IsoCamera;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
/** Zindan kamerasının arayüzü: ortada can kalbi, iki yanda eşya kutuları, sağ üstte küçük harita. */
public final class Zindan {
 private static float can=20,vurus;private static int adT;private static ItemStack adE=ItemStack.EMPTY;private static long son;
 private Zindan(){}
 private static final boolean VAR=net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("isocraft");
 private static final class Iso{static boolean acik(){var c=IsoCamera.controller();return c!=null&&c.isEnabled();}}
 public static boolean acik(){return VAR&&Iso.acik();}
 static void kur(){
  if(!VAR)return;
  for(Identifier i:new Identifier[]{VanillaHudElements.HOTBAR,VanillaHudElements.ARMOR_BAR,VanillaHudElements.HEALTH_BAR,VanillaHudElements.FOOD_BAR,VanillaHudElements.AIR_BAR,VanillaHudElements.MOUNT_HEALTH,VanillaHudElements.INFO_BAR,VanillaHudElements.INFO_BAR_FOREGROUND,VanillaHudElements.EXPERIENCE_LEVEL,VanillaHudElements.HELD_ITEM_TOOLTIP})
   HudElementRegistry.replaceElement(i,e->(g,d)->{if(!gorunur())e.extractRenderState(g,d);});
  HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR,Identifier.parse("cinarmenu:zindan"),(g,d)->{if(gorunur())ciz(g,d);});
 }
 private static boolean gorunur(){var mc=Minecraft.getInstance();return acik()&&mc.player!=null&&!mc.player.isSpectator();}
 private static final String[] KALP={"..####...####..",".######.######.","###############","###############","###############","###############",".#############.","..###########..","...#########...","....#######....",".....#####.....","......###......",".......#......."};
 private static void kalp(GuiGraphicsExtractor g,int cx,int y,int k,int renk,float dol){int x0=cx-15*k/2;for(int r=0;r<13;r++)for(int x=0;x<15;){if(KALP[r].charAt(x)!='#'){x++;continue;}int e=x;while(e<15&&KALP[r].charAt(e)=='#')e++;boolean d=1-r/13f<=dol+.02f;int c=d?renk:0xff2a1214;g.fill(x0+x*k,y+r*k,x0+e*k,y+r*k+k,c);
   if(d&&r<8){g.fill(x0+x*k,y+r*k,x0+x*k+k,y+r*k+k,isikli(c,.28f));}x=e;}
  if(dol>.55f){g.fill(x0+3*k,y+2*k,x0+5*k,y+3*k,0xb0ffffff);g.fill(x0+2*k,y+3*k,x0+3*k,y+4*k,0x90ffffff);}}
 private static int isikli(int c,float k){return Dugme.kar(c,0xffffffff,k);}
 private static void kutu(GuiGraphicsExtractor g,Font f,ItemStack s,int x,int y,int b,boolean sec,LivingEntity p,int no){
  g.fill(x,y,x+b,y+b,sec?0xffffffff:0xff3b3e45);g.fill(x+(sec?2:1),y+(sec?2:1),x+b-(sec?2:1),y+b-(sec?2:1),0xff101216);g.fill(x+(sec?2:1),y+(sec?2:1),x+b-(sec?2:1),y+(sec?3:2),0xff1d2026);
  if(!s.isEmpty()){int o=(b-16)/2;float a=s.getPopTime()-Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);if(a>0){float q=1+a/5;var z=g.pose();z.pushMatrix();z.translate(x+b/2f,y+b/2f+4);z.scale(1/q,(q+1)/2);z.translate(-x-b/2f,-y-b/2f-4);g.item(p,s,x+o,y+o,no);z.popMatrix();}else g.item(p,s,x+o,y+o,no);g.itemDecorations(f,s,x+o,y+o);}
 }
 private static void yazi(GuiGraphicsExtractor g,Font f,String s,float x,float y,float k,int c,int hiza){var p=g.pose();p.pushMatrix();p.translate(x-(hiza==0?f.width(s)*k/2:hiza>0?f.width(s)*k:0),y);p.scale(k,k);g.text(f,s,0,0,c,true);p.popMatrix();}
 private static void ciz(GuiGraphicsExtractor g,DeltaTracker d){
  var mc=Minecraft.getInstance();Player p=mc.player;Font f=mc.font;int w=g.guiWidth(),h=g.guiHeight(),cx=w/2,b=22,ara=2,kw=52,y=h-32;long n=System.nanoTime();float dt=son==0?0:Math.min(.1f,(n-son)/1e9f);son=n;
  float hp=p.getHealth(),mx=p.getMaxHealth(),em=p.getAbsorptionAmount();if(hp<can-.1f)vurus=1;can+=(hp-can)*Math.min(1,dt*7);vurus=Math.max(0,vurus-dt*2.2f);
  int sol=cx-kw/2-4*(b+ara)-b-6,sag=cx+kw/2+5*(b+ara)+4;
  // gövde
  g.fill(sol-4,y+7,sag,h-1,0xff17191e);g.fill(sol-4,y+7,sag,y+8,0xff41454d);g.fill(sol+6,h-5,sag-10,h-1,0xff0b0c0f);
  g.fill(sol-8,y+12,sol-4,h-6,0xff17191e);g.fill(sag,y+12,sag+4,h-6,0xff17191e);
  // xp
  int xs=sol+4,xe=sag-6;g.fill(xs,h-4,xe,h-2,0xff26292f);g.fill(xs,h-4,xs+Math.round((xe-xs)*p.experienceProgress),h-2,0xff7ede3a);
  // ikinci el (altıgen)
  int ox=sol-2,oy=y-3;for(int i=0;i<24;i++){int e=i<6?6-i:i>17?i-17:0;g.fill(ox+e*2-1>ox+11?ox+11:ox+e*2-1,oy+i,Math.max(ox+13,ox+25-e*2),oy+i+1,i==0||i==23?0xff4b4f58:0xff0f1115);if(e>0||true){g.fill(Math.min(ox+11,ox+e*2-1),oy+i,Math.min(ox+12,ox+e*2),oy+i+1,0xff4b4f58);g.fill(Math.max(ox+12,ox+24-e*2),oy+i,Math.max(ox+13,ox+25-e*2),oy+i+1,0xff4b4f58);}}
  ItemStack el=p.getOffhandItem();if(!el.isEmpty()){g.item(p,el,ox+4,oy+4,99);g.itemDecorations(f,el,ox+4,oy+4);}
  int secili=p.getInventory().getSelectedSlot();for(int i=0;i<9;i++){int x=i<4?cx-kw/2-(4-i)*(b+ara)+0:cx+kw/2+(i-4)*(b+ara)+ara;boolean s=i==secili;kutu(g,f,p.getInventory().getItem(i),x,y-(s?2:0),b,s,p,i);}
  // kalp
  float at=hp<=mx*.3f?1+.06f*(float)Math.sin(n/1e9*9):1;var z=g.pose();z.pushMatrix();z.translate(cx,y-1);z.scale(at,at);z.translate(-cx,-(y-1));int ky=y-19;
  int zk=p.hasEffect(net.minecraft.world.effect.MobEffects.POISON)?0xff7a9a2a:p.hasEffect(net.minecraft.world.effect.MobEffects.WITHER)?0xff34302e:p.isFullyFrozen()?0xff86c8ea:0xffd8302a;
  kalpGolge(g,cx,ky);kalp(g,cx,ky,3,Dugme.kar(zk,0xffffffff,vurus*.7f),Math.clamp(can/mx,0,1));yazi(g,f,Math.round(hp)+"/"+Math.round(mx),cx,ky+12,.9f,0xffffffff,0);if(em>0)yazi(g,f,"+"+Math.round(em),cx,ky+21,.7f,0xffffd84a,0);z.popMatrix();
  // zırh, açlık, seviye
  simge(g,cx-kw/2-3,h-17,0);yazi(g,f,p.getArmorValue()+"/20",cx-kw/2+7,h-12,.62f,0xffe3e6ec,-1);simge(g,cx+kw/2-11,h-17,1);yazi(g,f,p.getFoodData().getFoodLevel()+"/20",cx+kw/2+0,h-12,.62f,0xffe8b05a,-1);
  yazi(g,f,"SV "+p.experienceLevel,cx,h-9,.62f,0xffa6f06a,0);
  if(p.getAirSupply()<p.getMaxAirSupply()){float a=Math.max(0,p.getAirSupply()/(float)p.getMaxAirSupply());g.fill(cx-21,ky-5,cx+21,ky-1,0xff0b0c0f);g.fill(cx-20,ky-4,cx-20+Math.round(40*a),ky-2,0xff55b7ff);}
  if(p.getVehicle() instanceof LivingEntity b2){yazi(g,f,"Binek "+Math.round(b2.getHealth())+"/"+Math.round(b2.getMaxHealth()),cx,ky-14,.7f,0xffffb27a,0);}
  // seçili eşya adı
  ItemStack s=p.getInventory().getItem(secili);if(!ItemStack.isSameItemSameComponents(s,adE)){adE=s.copy();adT=(int)(System.currentTimeMillis()&0x7fffffff);}int gec=((int)(System.currentTimeMillis()&0x7fffffff))-adT;if(!s.isEmpty()&&gec<2600){int al=gec<2000?255:Math.max(8,255-(gec-2000)*255/600);var c=s.getHoverName().copy().withStyle(s.getRarity().color());g.text(f,c,cx-f.width(c)/2,ky-13,al<<24|0xffffff,true);}
  harita(g,mc,p,f,w);
 }
 private static void kalpGolge(GuiGraphicsExtractor g,int cx,int y){for(int[] o:new int[][]{{-2,0},{2,0},{0,-2},{0,2},{-1,-1},{1,1},{1,-1},{-1,1}}){for(int r=0;r<13;r++){int x0=cx-45/2;for(int x=0;x<15;){if(KALP[r].charAt(x)!='#'){x++;continue;}int q=x;while(q<15&&KALP[r].charAt(q)=='#')q++;g.fill(x0+x*3+o[0],y+r*3+o[1],x0+q*3+o[0],y+r*3+3+o[1],0xff2b2e35);x=q;}}}}
 private static final String[][] SIMGE={{"##..##","######",".####.",".####.",".####."},{"...##.","..####","..####",".#.##.","#....."}};
 private static void simge(GuiGraphicsExtractor g,int x,int y,int n){for(int r=0;r<5;r++)for(int c=0;c<6;c++)if(SIMGE[n][r].charAt(c)=='#')g.fill(x+c,y+r+4,x+c+1,y+r+5,n==0?0xffd4d8e0:r>2?0xfff0e6d0:0xffc07a3a);}
 // ---- küçük harita
 private static DynamicTexture hrt;private static final Identifier HARITA=Identifier.parse("cinarmenu:harita");private static final int N=80;private static int satir;private static final int[] on=new int[N*N];private static BlockPos mer=BlockPos.ZERO;private static final int[] onceki=new int[N];
 private static void harita(GuiGraphicsExtractor g,Minecraft mc,Player p,Font f,int w){
  var l=mc.level;if(l==null)return;if(hrt==null){hrt=new DynamicTexture(()->"cinar harita",new NativeImage(N,N,true));mc.getTextureManager().register(HARITA,hrt);}
  for(int t=0;t<5;t++){if(satir==0)mer=p.blockPosition();int z=mer.getZ()-N/2+satir;BlockPos.MutableBlockPos q=new BlockPos.MutableBlockPos();boolean tavan=l.dimensionType().hasCeiling();
   for(int i=0;i<N;i++){int x=mer.getX()-N/2+i,y=tavan?Math.min(p.getBlockY()+3,l.getMaxY()):l.getHeight(Heightmap.Types.WORLD_SURFACE,x,z)-1;q.set(x,y,z);var s=l.getBlockState(q);int k=0;while(k++<(tavan?14:5)&&s.getMapColor(l,q)==MapColor.NONE&&y>l.getMinY()){q.setY(--y);s=l.getBlockState(q);}
    MapColor m=s.getMapColor(l,q);int fark=satir==0?0:y-onceki[i];onceki[i]=y;var pr=fark>0?MapColor.Brightness.HIGH:fark<0?MapColor.Brightness.LOW:MapColor.Brightness.NORMAL;int a=m==MapColor.NONE?0xff14161a:m.calculateARGBColor(pr)|0xff000000;hrt.getPixels().setPixel(i,satir,a);}
   if(++satir==N){satir=0;hrt.upload();}}
  int b=64,x=w-b-8,y=16;g.fill(x-2,y-2,x+b+2,y+b+2,0xff2b2e35);g.fill(x-1,y-1,x+b+1,y+b+1,0xff0b0c0f);g.blit(HARITA,x,y,x+b,y+b,0,1,0,1);
  for(var e:l.entitiesForRendering())if(e!=p&&e instanceof LivingEntity&&Math.abs(e.getY()-p.getY())<9){float ex=(float)(e.getX()-p.getX()),ez=(float)(e.getZ()-p.getZ());if(Math.abs(ex)<N/2f-2&&Math.abs(ez)<N/2f-2){int X=x+b/2+Math.round(ex*b/N),Y=y+b/2+Math.round(ez*b/N);int c=e instanceof Player?0xff5ab8ff:e instanceof net.minecraft.world.entity.monster.Enemy?0xffff4a3a:0xffe8e8e8;g.fill(X-1,Y-1,X+1,Y+1,c);}}
  var z=g.pose();z.pushMatrix();z.translate(x+b/2f,y+b/2f);z.rotate((float)Math.toRadians(p.getYRot()+180));for(int i=0;i<6;i++)g.fill(-i/2-1,i-4,i/2+1,i-3,0xffffffff);z.popMatrix();
  long t=l.getOverworldClockTime();boolean gece=t%24000>12800&&t%24000<23200;yazi(g,f,"GÜN "+(t/24000+1),x+b-10,y-11,.8f,0xffffffff,1);int gx=x+b-7,gy=y-11;if(gece){g.fill(gx+1,gy,gx+5,gy+6,0xffdfe6ff);g.fill(gx+3,gy+1,gx+6,gy+5,0xff000000&0);g.fill(gx+3,gy-1,gx+7,gy+4,0x00000000);}else g.fill(gx+1,gy+1,gx+6,gy+6,0xffffd84a);
 }
}

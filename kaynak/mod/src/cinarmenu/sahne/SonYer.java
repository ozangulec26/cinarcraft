package cinarmenu.sahne;
import com.google.gson.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import java.io.*;import java.nio.file.*;import java.util.*;import java.util.zip.GZIPOutputStream;
/** Oyundan çıkarken bulunulan yerin çevresini 3B sahne olarak saklar; menüde izometrik harita olur. */
public final class SonYer {
 static final Path DOSYA=Path.of("config","cinarmenu_son.csh");private static final int R=22,N=2*R+1,ALT=10,H=30;
 private static volatile boolean calisiyor;private static int say;
 private SonYer(){}
 public static boolean var(){return Files.isRegularFile(DOSYA);}
 public static void kur(){
  ScreenEvents.AFTER_INIT.register((mc,s,w,h)->{if(s instanceof PauseScreen)kaydet(mc);});
  ClientTickEvents.END_CLIENT_TICK.register(mc->{if(mc.level==null||mc.player==null)say=0;else if(++say%2400==200)kaydet(mc);});
 }
 private BlockState[] st;private byte[] gok,blok;private int[] boya,su;private boolean kes,gece;private float px,py,pz;private final JsonArray kadro=new JsonArray();private boolean[] kapali;
 private static int no(int x,int y,int z){return (y*N+z)*N+x;}
 static void kaydet(Minecraft mc){
  if(calisiyor||mc.level==null||mc.player==null||!mc.hasSingleplayerServer())return;calisiyor=true;
  try{SonYer s=new SonYer();s.topla(mc);Thread t=new Thread(()->{try{s.yaz(mc);}catch(Throwable e){org.slf4j.LoggerFactory.getLogger("cinarmenu").warn("Son yer kaydedilemedi",e);}finally{calisiyor=false;}},"cinar-sonyer");t.setDaemon(true);t.setPriority(Thread.MIN_PRIORITY);t.start();}
  catch(Throwable e){calisiyor=false;org.slf4j.LoggerFactory.getLogger("cinarmenu").warn("Son yer okunamadı",e);}
 }
 private void topla(Minecraft mc){
  var l=mc.level;var p=mc.player;BlockPos o=p.blockPosition();int n=N*N*H;st=new BlockState[n];gok=new byte[n];blok=new byte[n];boya=new int[n];su=new int[n];kapali=new boolean[n];
  kes=!l.canSeeSky(o.above());if(kes){boolean k=false;for(int y=2;y<=9&&!k;y++)k=l.getBlockState(o.above(y)).canOcclude();kes=k||l.dimensionType().hasCeiling();}
  gece=l.isDarkOutside();var m=new BlockPos.MutableBlockPos();var bc=mc.getBlockColors();
  for(int y=0;y<H;y++)for(int z=0;z<N;z++)for(int x=0;x<N;x++){int i=no(x,y,z);m.set(o.getX()+x-R,o.getY()+y-ALT,o.getZ()+z-R);BlockState b=l.getBlockState(m);if(kes&&y>ALT+3)b=Blocks.AIR.defaultBlockState();st[i]=b;
   gok[i]=(byte)l.getBrightness(LightLayer.SKY,m);blok[i]=(byte)l.getBrightness(LightLayer.BLOCK,m);kapali[i]=b.canOcclude()&&b.isSolidRender()||b.is(BlockTags.LEAVES);boya[i]=-1;
   if(!b.isAir()){var t=bc.getTintSource(b,0);if(t!=null)boya[i]=t.colorInWorld(b,l,m)|0xff000000;if(b.getFluidState().is(FluidTags.WATER))su[i]=BiomeColors.getAverageWaterColor(l,m)|0xff000000;}}
  px=(float)(p.getX()-o.getX());pz=(float)(p.getZ()-o.getZ());py=(float)(p.getY()-o.getY());
  for(var e:l.entitiesForRendering())if(e instanceof LivingEntity c&&!(e instanceof Player)&&kadro.size()<24&&Math.abs(e.getX()-o.getX())<15&&Math.abs(e.getZ()-o.getZ())<15&&Math.abs(e.getY()-o.getY())<7&&!c.isInvisible()){
   var id=BuiltInRegistries.ENTITY_TYPE.getKey(e.getType());if(!id.getNamespace().equals("minecraft")||id.getPath().equals("armor_stand"))continue;var a=new JsonArray();a.add(id.getPath());for(double d:new double[]{e.getX()-o.getX(),e.getY()-o.getY(),e.getZ()-o.getZ(),0,0,0,0,0,c.yBodyRot})a.add((float)d);kadro.add(a);}
 }
 private boolean kap(int x,int y,int z){return x>=0&&y>=0&&z>=0&&x<N&&y<H&&z<N&&kapali[no(x,y,z)];}
 private static final float[] G={.42f,.78f,.46f}; // güneş yönü
 private float gunes(float x,float y,float z){for(float t=.3f;t<26;t+=.45f){int a=(int)Math.floor(x+G[0]*t),b=(int)Math.floor(y+G[1]*t),c=(int)Math.floor(z+G[2]*t);if(b>=H||a<0||c<0||a>=N||c>=N)return 1;if(kapali[no(a,Math.max(0,b),c)])return 0;}return 1;}
 /** dizi koordinatında bir noktanın ışığı */
 private void isik(float x,float y,float z,float nx,float ny,float nz,boolean duz,float[] o){
  float ao=1,s=0,b=0;int k=0;float X=x+nx*.5f,Y=y+ny*.5f,Z=z+nz*.5f;
  if(duz){int ek=Math.abs(nx)>.9?0:Math.abs(ny)>.9?1:2,kapa=0;for(int i=0;i<4;i++){float u=(i&1)==0?-.48f:.48f,v=(i&2)==0?-.48f:.48f;int a=(int)Math.floor(X+(ek==0?0:u)),c=(int)Math.floor(Y+(ek==1?0:ek==0?u:v)),d=(int)Math.floor(Z+(ek==2?0:v));if(kap(a,c,d)){kapa++;continue;}k++;s+=ok(gok,a,c,d,15);b+=ok(blok,a,c,d,0);}ao=1-.19f*kapa;}
  else{k=1;int a=(int)Math.floor(x),c=(int)Math.floor(y+.1f),d=(int)Math.floor(z);s=ok(gok,a,c,d,15);b=ok(blok,a,c,d,0);}
  if(k>0){s/=k*15;b/=k*15;}s*=s;b=b*b*2.6f*ao;float gn=Math.max(0,nx*G[0]+ny*G[1]+nz*G[2])/(float)Math.sqrt(G[0]*G[0]+G[1]*G[1]+G[2]*G[2]);if(gn>0&&!kes)gn*=gunes(x+nx*.06f,y+ny*.06f,z+nz*.06f);
  float yon=.62f+.30f*ny+.08f*nz;
  if(kes){float a=.34f*ao*yon+.10f*Math.max(0,gn);o[0]=a;o[1]=a*1.02f;o[2]=a*1.18f;}
  else if(gece){float a=.20f*ao*yon*s;o[0]=a*.7f+.16f*gn;o[1]=a+.21f*gn;o[2]=a*1.7f+.36f*gn;}
  else{float a=.95f*ao*yon*(.12f+.88f*s);o[0]=a*.72f+1.75f*gn;o[1]=a*.84f+1.52f*gn;o[2]=a*1.12f+1.18f*gn;}
  o[3]=b;o[4]=b*.60f;o[5]=b*.27f;}
 private static int ok(byte[] a,int x,int y,int z,int v){return x<0||y<0||z<0||x>=N||y>=H||z>=N?v:a[no(x,y,z)];}
 private final LinkedHashMap<String,Integer> doku=new LinkedHashMap<>();private final ByteArrayOutputStream yb=new ByteArrayOutputStream(1<<21);private final Cikis yuz=new Cikis(yb);private int yuzSay;
 private static final class Cikis{final OutputStream o;Cikis(OutputStream o){this.o=o;}void i(int v)throws IOException{o.write(v);o.write(v>>8);o.write(v>>16);o.write(v>>24);}void s(int v)throws IOException{o.write(v);o.write(v>>8);}void f(float v)throws IOException{i(Float.floatToRawIntBits(v));}void b(int v)throws IOException{o.write(v);}void h(float v)throws IOException{s(Float.floatToFloat16(Math.min(60000,Math.max(0,v))));}}
 private int dno(TextureAtlasSprite s){var id=s.contents().name();String a=id.getNamespace().equals("minecraft")?id.getPath():id.toString();Integer k=doku.get(a);if(k==null)doku.put(a,k=doku.size());return k;}
 /** P dizi koordinatında, U 0..16 */
 private void yuzYaz(float[] P,float[] U,int d,int renk,float[] e,float cx,float cy,float cz,float[] n,boolean iki,boolean duz)throws IOException{
  float bak=n[0]*16+n[1]*19+n[2]*19;boolean arka=!iki&&duz&&bak<-.5f;if(arka&&Math.hypot(cx-R,cz-R)>9)return;yuzSay++;
  for(int k=0;k<4;k++){yuz.f(P[k*3]-R);yuz.f(P[k*3+1]-ALT);yuz.f(P[k*3+2]-R);}for(float u:U)yuz.f(u);yuz.s(d);yuz.b(renk>>16);yuz.b(renk>>8);yuz.b(renk);for(float v:e)yuz.f(v);yuz.f(cx+.5f-R);yuz.f(cy+.5f-ALT);yuz.f(cz+.5f-R);for(float v:n)yuz.f(v);
  yuz.b(arka?1:0);yuz.b(1);yuz.b(1);yuz.b(iki?1:0);if(arka)return;float[] o=new float[6];for(int k:new int[]{0,1,3,2}){isik(P[k*3],P[k*3+1],P[k*3+2],iki?0:n[0],iki?1:n[1],iki?0:n[2],duz&&!iki,o);for(float v:o)yuz.h(v);}
 }
 private static final float[] SIFIR={0,0,0};
 private float tepe(float x,float z,float y){int a=(int)Math.floor(x)+R,c=(int)Math.floor(z)+R;if(a<0||c<0||a>=N||c>=N)return Float.NaN;for(int j=Math.min(H-1,(int)Math.floor(y)+ALT+1);j>=0;j--){BlockState b=st[no(a,j,c)];if(b.isAir())continue;var s=b.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);if(!s.isEmpty()){float t=j-ALT+(float)s.max(Direction.Axis.Y);if(t<=y+1.05f)return t;}}return Float.NaN;}
 private void yaz(Minecraft mc)throws IOException{
  var modeller=mc.getModelManager().getBlockStateModelSet();List<BlockStateModelPart> parca=new ArrayList<>();var atesler=new JsonArray();
  for(int y=0;y<H;y++)for(int z=0;z<N;z++)for(int x=0;x<N;x++){int i=no(x,y,z);BlockState b=st[i];if(b.isAir())continue;var f=b.getFluidState();
   if(!f.isEmpty()){boolean lav=f.is(FluidTags.LAVA);boolean ustu=y+1<H&&!st[no(x,y+1,z)].getFluidState().isEmpty();float t=ustu?1:.875f;int d=doku.computeIfAbsent(lav?"block/lava_still":"block/water_still",q->doku.size());float[] e=lav?new float[]{4.4f,1.8f,.4f}:SIFIR;int rk=lav?-1:su[i];
    if(!ustu&&!kap(x,y+1,z))yuzYaz(new float[]{x,y+t,z,x+1,y+t,z,x+1,y+t,z+1,x,y+t,z+1},new float[]{0,0,16,0,16,16,0,16},d,rk,e,x,y,z,new float[]{0,1,0},false,true);
    if(x==N-1||st[no(x+1,y,z)].isAir())yuzYaz(new float[]{x+1,y+t,z+1,x+1,y+t,z,x+1,y,z,x+1,y,z+1},new float[]{0,0,16,0,16,16,0,16},d,rk,e,x,y,z,new float[]{1,0,0},false,true);
    if(z==N-1||st[no(x,y,z+1)].isAir())yuzYaz(new float[]{x,y+t,z+1,x+1,y+t,z+1,x+1,y,z+1,x,y,z+1},new float[]{0,0,16,0,16,16,0,16},d,rk,e,x,y,z,new float[]{0,0,1},false,true);}
   if(b.getBlock() instanceof LiquidBlock)continue;
   int isl=b.getLightEmission();String ad=BuiltInRegistries.BLOCK.getKey(b.getBlock()).getPath();boolean alev=isl>0&&(ad.contains("torch")||ad.contains("lantern")&&!ad.equals("sea_lantern")||ad.contains("fire")||ad.contains("candle")||ad.contains("furnace")||ad.contains("smoker"));
   float[] e=isl<8?SIFIR:alev?(ad.contains("soul")?new float[]{.4f,1.3f,1.6f}:new float[]{1.5f,.8f,.3f}):ad.contains("sea")?new float[]{1.3f,2.0f,2.1f}:new float[]{2.4f,1.7f,.9f};
   if(ad.contains("campfire")||ad.equals("fire")){var a=new JsonArray();a.add(x+.5f-R);a.add(y+.4f-ALT);a.add(z+.5f-R);if(atesler.size()<4)atesler.add(a);}
   parca.clear();var m=modeller.get(b);m.collectParts(RandomSource.create(b.getSeed(new BlockPos(x,y,z))),parca);int cizilen=0;
   for(var pr:parca)for(int k=-1;k<6;k++){Direction yon=k<0?null:Direction.values()[k];if(yon!=null){int a=x+yon.getStepX(),c=y+yon.getStepY(),d=z+yon.getStepZ();if(c<0)continue;if(a>=0&&d>=0&&a<N&&d<N&&c<H){BlockState q=st[no(a,c,d)];if(q.canOcclude()&&q.isSolidRender()||q==b&&(!b.canOcclude()||b.is(BlockTags.LEAVES)&&(R-Math.abs(x-R)>4)))  {cizilen++;continue;}}}
     for(BakedQuad g:pr.getQuads(yon)){cizilen++;var mi=g.materialInfo();var s=mi.sprite();float[] P=new float[12],U=new float[8];float uu=s.getU1()-s.getU0(),vv=s.getV1()-s.getV0();
      for(int j=0;j<4;j++){var p=g.position(j);P[j*3]=x+p.x();P[j*3+1]=y+p.y();P[j*3+2]=z+p.z();long u=g.packedUV(j);U[j*2]=(UVPair.unpackU(u)-s.getU0())/uu*16;U[j*2+1]=(UVPair.unpackV(u)-s.getV0())/vv*16;}
      float ax=P[3]-P[0],ay=P[4]-P[1],az=P[5]-P[2],bx=P[9]-P[0],by=P[10]-P[1],bz=P[11]-P[2],nx=ay*bz-az*by,ny=az*bx-ax*bz,nz=ax*by-ay*bx,l=(float)Math.sqrt(nx*nx+ny*ny+nz*nz);if(l<1e-7)continue;nx/=l;ny/=l;nz/=l;var gd=g.direction();if(nx*gd.getStepX()+ny*gd.getStepY()+nz*gd.getStepZ()<0){nx=-nx;ny=-ny;nz=-nz;}
      boolean duz=Math.max(Math.abs(nx),Math.max(Math.abs(ny),Math.abs(nz)))>.99f,iki=!duz||alev;yuzYaz(P,U,dno(s),mi.isTinted()?boya[i]:-1,e,x,y,z,new float[]{nx,ny,nz},iki,duz);}}
   if(cizilen==0){ // sandık, yatak gibi modelsiz bloklar: şeklini kutu olarak çiz
    var sh=b.getShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO);if(sh.isEmpty())continue;int d=dno(m.particleMaterial().sprite());for(var q:sh.toAabbs()){float a0=x+(float)q.minX,b0=y+(float)q.minY,c0=z+(float)q.minZ,a1=x+(float)q.maxX,b1=y+(float)q.maxY,c1=z+(float)q.maxZ;float[] U={0,0,16,0,16,16,0,16};
     yuzYaz(new float[]{a0,b1,c0,a1,b1,c0,a1,b1,c1,a0,b1,c1},U,d,-1,SIFIR,x,y,z,new float[]{0,1,0},false,true);yuzYaz(new float[]{a1,b1,c1,a1,b1,c0,a1,b0,c0,a1,b0,c1},U,d,-1,SIFIR,x,y,z,new float[]{1,0,0},false,true);yuzYaz(new float[]{a0,b1,c1,a1,b1,c1,a1,b0,c1,a0,b0,c1},U,d,-1,SIFIR,x,y,z,new float[]{0,0,1},false,true);}}
  }
  if(yuzSay<20)return;
  float t=tepe(px,pz,py);if(!Float.isNaN(t))py=t;JsonObject j=new JsonObject();j.addProperty("ad","Son Kaldığın Yer");j.addProperty("gok",4);j.add("sis",d(.03f,.03f,.06f,0));
  float hx=px-4.2f,hy=py+.5f,hz=pz-3.9f;j.add("kam",k3(d(hx+16,hy+19,hz+19),d(hx,hy,hz),42));j.add("yakin",k3(d(px-.7f,py+1.65f,pz+2.7f),d(px-.35f,py+1.38f,pz-.4f),40));float ux=hx+16,uy=hy+19,uz=hz+25;j.add("monitor",d(ux-.78f,uy-.44f,ux+.78f,uy+.44f,uz));j.add("ekran",k3(d(ux,uy,uz+1.67f),d(ux,uy,uz),36));
  j.add("oyuncu",d(px,py,pz,-32));j.add("tilki",yan(-1.7f,.9f,58));j.add("kurt",yan(-1.0f,-1.8f,-28));j.addProperty("kar",0);j.addProperty("yer",py);j.addProperty("poz",kes?1.15f:gece?1.2f:.50f);j.add("atesler",atesler);j.addProperty("adim","grass");j.add("golge",d(-.35f,-.4f));if(kadro.size()>0)j.add("kadro",kadro);
  Files.createDirectories(DOSYA.getParent());Path g=DOSYA.resolveSibling("cinarmenu_son.tmp");
  try(var z=new BufferedOutputStream(new GZIPOutputStream(Files.newOutputStream(g)),1<<16)){var c=new Cikis(z);z.write("CSH1".getBytes());byte[] q=j.toString().getBytes("UTF-8");c.i(q.length);z.write(q);c.i(doku.size());for(String a:doku.keySet()){byte[] w=a.getBytes("UTF-8");c.s(w.length);z.write(w);}c.i(yuzSay);yb.writeTo(z);sondalar(c);carpisma(c);}
  Files.move(g,DOSYA,StandardCopyOption.REPLACE_EXISTING);
 }
 private JsonArray yan(float dx,float dz,float yaw){for(int i=0;i<8;i++){double a=Math.toRadians(i*45);float x=px+(float)(dx*Math.cos(a)-dz*Math.sin(a)),z=pz+(float)(dx*Math.sin(a)+dz*Math.cos(a)),t=tepe(x,z,py);if(!Float.isNaN(t)&&Math.abs(t-py)<1.6f)return d(x,t,z,yaw);}return d(px+dx,py,pz+dz,yaw);}
 private static JsonArray d(float... v){var a=new JsonArray();for(float f:v)a.add(f);return a;}
 private static JsonArray k3(JsonArray a,JsonArray b,float f){var r=new JsonArray();r.add(a);r.add(b);r.add(f);return r;}
 private void sondalar(Cikis c)throws IOException{int nx=19,ny=9,nz=19;float ad=1.5f,lx=-13,ly=-4,lz=-13;c.f(lx);c.f(ly);c.f(lz);c.i(nx);c.i(ny);c.i(nz);c.f(ad);float[] o=new float[6];
  for(int y=0;y<ny;y++)for(int z=0;z<nz;z++)for(int x=0;x<nx;x++){float X=lx+x*ad+R,Y=ly+y*ad+ALT+.2f,Z=lz+z*ad+R;for(int k=0;k<4&&kap((int)Math.floor(X),(int)Math.floor(Y),(int)Math.floor(Z));k++)Y+=1;for(float[] n:new float[][]{{1,0,0},{-1,0,0},{0,1,0},{0,-1,0},{0,0,1},{0,0,-1}}){isik(X,Y,Z,n[0],n[1],n[2],false,o);for(float v:o)c.h(v);}}}
 private void carpisma(Cikis c)throws IOException{c.f(-R);c.f(-ALT);c.f(-R);c.i(N*4);c.i(N*4);var ony=new IdentityHashMap<BlockState,List<net.minecraft.world.phys.AABB>>();
  for(int z=0;z<N*4;z++)for(int x=0;x<N*4;x++){List<int[]> a=new ArrayList<>();double cx=(x%4+.5)/4,cz=(z%4+.5)/4;for(int y=0;y<H;y++){BlockState b=st[no(x/4,y,z/4)];if(b.isAir())continue;for(var q:ony.computeIfAbsent(b,s->s.getCollisionShape(EmptyBlockGetter.INSTANCE,BlockPos.ZERO).toAabbs()))if(cx>q.minX&&cx<q.maxX&&cz>q.minZ&&cz<q.maxZ){int lo=(int)Math.round((y-ALT+q.minY)*16),hi=(int)Math.round((y-ALT+Math.min(q.maxY,1))*16);if(!a.isEmpty()&&lo<=a.getLast()[1])a.getLast()[1]=Math.max(hi,a.getLast()[1]);else a.add(new int[]{lo,hi});}}c.b(a.size());for(int[] q:a){c.s(q[0]);c.s(q[1]);}}}
}

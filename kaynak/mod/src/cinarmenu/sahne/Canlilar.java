package cinarmenu.sahne;
import com.mojang.blaze3d.vertex.*;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.block.*;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.*;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.*;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.variant.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.*;
import java.lang.Math;import java.lang.reflect.*;import java.util.*;
/** Bütün Minecraft canlıları: oyunun kendi çizicileri çalıştırılır, çıkan modeller sahnenin ışığıyla boyanır. Dünya gerekmez. */
final class Canlilar implements SubmitNodeCollector {
 private static final org.slf4j.Logger LOG=org.slf4j.LoggerFactory.getLogger("cinarmenu");
 private static Map<EntityType<?>,EntityRenderer<?,?>> cizici;private static BlockModelResolver blok;private static List<String> liste;
 private static final Set<String> BOZUK=new HashSet<>();
 private final Map<String,EntityRenderState> durum=new HashMap<>();
 private final Map<Object,Orgu> opak=new LinkedHashMap<>(),yari=new LinkedHashMap<>();private final CameraRenderState kam=new CameraRenderState();
 Sahne sahne;float ambR,ambG,ambB;
 /** kadrodaki canlılar için: gerçek boy çarpanı (0 = seçilen canlı), yürünen yol, çeşit numarası */
 float kadroOlcek,adim,kAlpha=1;int cesit=-1;
 @SuppressWarnings("unchecked") private static void hazir(){
  if(cizici!=null)return;try{var d=Minecraft.getInstance().getEntityRenderDispatcher();Field f=EntityRenderDispatcher.class.getDeclaredField("renderers");f.setAccessible(true);cizici=(Map<EntityType<?>,EntityRenderer<?,?>>)f.get(d);Field b=EntityRenderDispatcher.class.getDeclaredField("blockModelResolver");b.setAccessible(true);blok=(BlockModelResolver)b.get(d);}catch(ReflectiveOperationException e){throw new RuntimeException(e);}
 }
 static void yenile(){cizici=null;}
 /** seçilebilen türler, ada göre sıralı */
 static List<String> liste(){
  if(liste!=null)return liste;hazir();List<String> l=new ArrayList<>();
  for(var e:cizici.entrySet()){Identifier id=BuiltInRegistries.ENTITY_TYPE.getKey(e.getKey());String p=id.getPath();if(!id.getNamespace().equals("minecraft")||p.equals("player")||p.equals("mannequin")||p.equals("armor_stand"))continue;if(e.getValue() instanceof LivingEntityRenderer||p.equals("ender_dragon"))l.add(p);}
  var tr=java.text.Collator.getInstance(Locale.of("tr"));l.sort((a,b)->tr.compare(ad(a),ad(b)));return liste=l;
 }
 static EntityType<?> tur(String p){return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("minecraft:"+p));}
 static String ad(String p){return p.equals("")?"Boş":tur(p).getDescription().getString();}
 static float boy(String p){var t=tur(p);return Math.min(2.3f,t.getHeight()*olcek(p));}
 static float en(String p){var t=tur(p);return Math.max(.3f,Math.min(1.3f,t.getWidth()*olcek(p)*.5f));}
 static float olcek(String p){var t=tur(p);if(p.equals("ender_dragon"))return .20f;if(p.equals("ghast")||p.equals("happy_ghast"))return .42f;float m=Math.max(t.getHeight()/2.35f,t.getWidth()/1.75f);return m>1?1/m:1;}
 private static boolean ucar(String p){return switch(p){case "ghast","happy_ghast","bat","bee","allay","vex","phantom","blaze","breeze","parrot","ender_dragon","wither"->true;default->false;};}
 private static boolean yuzer(String p){return switch(p){case "cod","salmon","pufferfish","tropical_fish","squid","glow_squid","dolphin","guardian","elder_guardian","tadpole","nautilus","zombie_nautilus"->true;default->false;};}
 // ---- durum doldurma: dünyadan gelmesi gereken boş alanlara makul değerler
 private static Object varsayilan(Class<?> t,Field f,String tur){
  if(t==ItemStack.class)return ItemStack.EMPTY;if(t==Identifier.class)return doku(tur);
  if(t.isEnum()){Object[] c=t.getEnumConstants();String n=f.getName();if(t==DyeColor.class)return n.equals("collarColor")?DyeColor.RED:n.equals("woolColor")?DyeColor.WHITE:null;if(t==Direction.class)return n.equals("attachFace")?Direction.DOWN:null;if(t==HumanoidArm.class)return HumanoidArm.RIGHT;if(t.getName().endsWith("InteractionHand"))return c[0];for(Object o:c){String a=((Enum<?>)o).name();if(a.equals("NONE")||a.equals("EMPTY")||a.equals("STANDING")||a.equals("NORMAL")||a.equals("DEFAULT"))return o;}return c[0];}
  if(t==Vec3.class)return Vec3.ZERO;
  if(t==net.minecraft.world.entity.npc.villager.VillagerData.class)return new net.minecraft.world.entity.npc.villager.VillagerData(BuiltInRegistries.VILLAGER_TYPE.getOrThrow(net.minecraft.world.entity.npc.villager.VillagerType.PLAINS),BuiltInRegistries.VILLAGER_PROFESSION.getOrThrow(net.minecraft.world.entity.npc.villager.VillagerProfession.LIBRARIAN),2);
  if(t.isRecord()&&t.getSimpleName().endsWith("Variant"))return varyant(t,tur);return null;
 }
 private static Object varyant(Class<?> t,String tur){
  try{Object[] a=new Object[t.getRecordComponents().length];int i=0;for(RecordComponent r:t.getRecordComponents()){Class<?> c=r.getType();
    if(c==ModelAndTexture.class){Type g=((ParameterizedType)r.getGenericType()).getActualTypeArguments()[0];a[i]=new ModelAndTexture<>(((Class<?>)g).getEnumConstants()[0],new ClientAsset.ResourceTexture(id(tur,false)));}
    else if(c==ClientAsset.ResourceTexture.class)a[i]=new ClientAsset.ResourceTexture(id(tur,r.getName().toLowerCase().contains("baby")));else if(c==SpawnPrioritySelectors.class)a[i]=SpawnPrioritySelectors.EMPTY;else a[i]=null;i++;}
   var k=t.getDeclaredConstructors()[0];k.setAccessible(true);return k.newInstance(a);}catch(ReflectiveOperationException e){LOG.warn("varyant {}: {}",t,e.toString());return null;}
 }
 private static Identifier id(String t,boolean b){String p=doku(t).getPath();return Identifier.parse("minecraft:"+p.substring(9,p.length()-4)+(b?"_baby":""));}
 private static Identifier doku(String t){
  String[] aday=switch(t){case "cat"->new String[]{"cat/cat_calico","cat/calico"};case "frog"->new String[]{"frog/frog_temperate","frog/temperate_frog"};case "wolf"->new String[]{"wolf/wolf_tame"};default->new String[]{t+"/"+t+"_temperate",t+"/temperate_"+t,t+"/"+t,t};};
  for(String a:aday){var i=Identifier.parse("minecraft:textures/entity/"+a+".png");if(Minecraft.getInstance().getResourceManager().getResource(i).isPresent())return i;}return Identifier.parse("minecraft:textures/entity/pig/pig_temperate.png");
 }
 private EntityRenderState durum(String p,EntityRenderer<?,?> r){
  return durum.computeIfAbsent(p,k->{EntityRenderState s=r.createRenderState();s.entityType=tur(p);
   for(Class<?> c=s.getClass();c!=Object.class;c=c.getSuperclass())for(Field f:c.getDeclaredFields())try{if(Modifier.isStatic(f.getModifiers()))continue;f.setAccessible(true);if(f.getType()==AnimationState.class&&f.get(s)!=null&&f.getName().toLowerCase().contains("idle")&&!f.getName().contains("Water")&&!f.getName().contains("Tilt"))((AnimationState)f.get(s)).start(0);
     if(f.getType().isPrimitive()||f.get(s)!=null)continue;Object v=varsayilan(f.getType(),f,p);if(v!=null)f.set(s,v);}catch(ReflectiveOperationException|RuntimeException e){LOG.debug("{} {}",f,e.toString());}
   if(s instanceof LivingEntityRenderState l){l.scale=1;l.ageScale=1;l.pose=Pose.STANDING;}
   if(s instanceof ArmedEntityRenderState a){a.rightArmPose=a.leftArmPose=net.minecraft.client.model.HumanoidModel.ArmPose.EMPTY;}
   if(s instanceof HumanoidRenderState h)h.speedValue=1;
   if(s instanceof FelineRenderState f)f.isSitting=true;if(s instanceof WolfRenderState w){w.isSitting=true;w.tailAngle=.9f;}if(s instanceof FoxRenderState f)f.isSitting=true;
   if(s instanceof SlimeRenderState z)z.size=p.equals("slime")?2:2;if(s instanceof SheepRenderState z&&z.woolColor==null)z.woolColor=DyeColor.WHITE;if(s instanceof BeeRenderState b){b.hasStinger=true;b.isOnGround=false;}
   if(s instanceof TropicalFishRenderState b){b.baseColor=0xffff7a1a;b.patternColor=0xffffffff;}
   try{if(s instanceof SnowGolemRenderState g)blok.update(g.headBlock,Blocks.CARVED_PUMPKIN.defaultBlockState(),BlockDisplayContext.create());if(s instanceof MushroomCowRenderState m)blok.update(m.mushroomModel,Blocks.RED_MUSHROOM.defaultBlockState(),BlockDisplayContext.create());}catch(RuntimeException e){LOG.debug("blok modeli {}",e.toString());}
   return s;});
 }
 void basla(){for(var o:opak.values())o.sifirla();for(var o:yari.values())o.sifirla();}
 void bitir(Motor m){for(int y=0;y<2;y++)for(var e:(y==0?opak:yari).entrySet())if(e.getValue().n>0){Object k=e.getKey() instanceof List<?> l?l.get(0):e.getKey();GpuTextureView v=Minecraft.getInstance().getTextureManager().getTexture((Identifier)k).getTextureView();m.parca.add(new Motor.Parca(e.getValue(),v,y));}}
 /** çizilemeyen türde false */
 @SuppressWarnings({"unchecked","rawtypes"}) boolean ciz(String p,float x,float y,float z,float yaw,float bak,float bakX,float t,float sev,float yur){
  if(p.isEmpty()||BOZUK.contains(p))return false;hazir();EntityRenderer r=cizici.get(tur(p));if(r==null)return false;
  try{EntityRenderState s=durum(p,r);s.ageInTicks=t*20;s.lightCoords=0xF000F0;s.boundingBoxHeight=tur(p).getHeight();s.boundingBoxWidth=tur(p).getWidth();float ol=kadroOlcek>0?kadroOlcek:olcek(p);boolean ilgi=sev<3;
   if(cesit>=0)rol(s,cesit);if(ucar(p)&&kadroOlcek<=0)y+=.55f+.12f*(float)Math.sin(t*1.7);if(yuzer(p))y+=.45f+.09f*(float)Math.sin(t*1.3);if(ilgi)y+=Math.abs((float)Math.sin(sev*7))*.12f*Math.max(0,1-sev/1.4f);
   if(s instanceof LivingEntityRenderState l){l.bodyRot=yaw;l.yRot=Math.max(-45,Math.min(45,bak));l.xRot=ilgi?-15+5*(float)Math.sin(t*9):bakX+2.5f*(float)Math.sin(t*.7);l.walkAnimationSpeed=yuzer(p)?.5f:yur;l.walkAnimationPos=cesit>=0?adim:t*(yuzer(p)?6:0);l.isInWater=yuzer(p);}
   if(s instanceof FoxRenderState f)f.headRollAngle=ilgi?.35f*(float)Math.sin(sev*4)*Math.max(0,1-sev/3):0;if(s instanceof WolfRenderState w){w.headRollAngle=ilgi?.45f*(float)Math.sin(sev*3.3)*Math.max(0,1-sev/3):0;w.walkAnimationPos=t*(ilgi?26:5);w.walkAnimationSpeed=ilgi?.5f:.12f;}
   if(s instanceof ChickenRenderState c){c.flap=ilgi?t*18:0;c.flapSpeed=ilgi?1:0;}if(s instanceof ParrotRenderState c)c.flapAngle=(float)(Math.sin(t*22)+1);if(s instanceof SquidRenderState q){q.tentacleAngle=.5f+.4f*(float)Math.sin(t*2);}
   if(s instanceof EnderDragonRenderState d){d.flapTime=t*.55f;d.isSitting=false;}if(s instanceof WitherRenderState w)for(int i=0;i<2;i++)w.yHeadRots[i]=yaw+bak;if(s instanceof AxolotlRenderState a)a.onGroundFactor=1;
   if(s instanceof ShulkerRenderState h){h.peekAmount=.35f+.25f*(float)Math.sin(t*.8);h.yBodyRot=180+yaw;h.yHeadRot=180+yaw+bak;h.renderOffset=Vec3.ZERO;}
   if(p.equals("ender_dragon"))y+=.5f;
   PoseStack ps=new PoseStack();ps.translate(x,y,z);ps.scale(ol,ol,ol);if(p.equals("ender_dragon"))ps.mulPose(new Matrix4f().rotationY((float)Math.toRadians(-yaw+25)));r.submit(s,ps,this,kam);return true;
  }catch(Throwable e){BOZUK.add(p);LOG.warn("Menü canlısı çizilemedi: {}",p,e);return false;}
 }
 private static List<net.minecraft.world.entity.npc.villager.VillagerData> meslek;
 /** savaşan canlılar kollarını kaldırır, köylüler farklı mesleklerden olur */
 private static void rol(EntityRenderState s,int c){
  if(s instanceof VillagerRenderState v){if(meslek==null){meslek=new ArrayList<>();var t=BuiltInRegistries.VILLAGER_TYPE.getOrThrow(net.minecraft.world.entity.npc.villager.VillagerType.PLAINS);BuiltInRegistries.VILLAGER_PROFESSION.listElements().forEach(m->meslek.add(new net.minecraft.world.entity.npc.villager.VillagerData(t,m,2)));}v.villagerData=meslek.get((c*5+3)%meslek.size());}
  if(s instanceof ZombieRenderState z)z.isAggressive=true;if(s instanceof FelineRenderState f)f.isSitting=true;
 }
 // ---- toplayıcı
 private static final Field DURUM;private static final Field DOKULAR;
 static{try{DURUM=RenderType.class.getDeclaredField("state");DURUM.setAccessible(true);DOKULAR=Class.forName("net.minecraft.client.renderer.rendertype.RenderSetup").getDeclaredField("textures");DOKULAR.setAccessible(true);}catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
 private static final Map<RenderType,Object[]> TIP=new IdentityHashMap<>();
 private static Object[] tip(RenderType r){return TIP.computeIfAbsent(r,k->{try{var m=(Map<String,?>)DOKULAR.get(DURUM.get(k));Object b=m.get("Sampler0");if(b==null)b=m.values().iterator().next();Method l=b.getClass().getDeclaredMethod("location");l.setAccessible(true);String n=k.toString().toLowerCase();return new Object[]{l.invoke(b),n.contains("eyes")||n.contains("emissive"),k.hasBlending()&&!n.contains("cutout"),n.contains("swirl")||n.contains("glint")||n.contains("shadow")};}catch(Exception e){return new Object[]{null,false,false,true};}});}
 private Orgu orgu(Identifier d,boolean isil,boolean ys,int renk){Orgu o=(ys?yari:opak).computeIfAbsent(isil?List.of(d):d,k->new Orgu());o.isikKaynak=sahne;o.tamParlak=isil;o.parlak=2.2f;o.ambR=ambR;o.ambG=ambG;o.ambB=ambB;return o;}
 @Override public OrderedSubmitNodeCollector order(int i){return this;}
 @Override public <S> void submitModel(Model<? super S> m,S s,PoseStack p,RenderType r,int l,int ov,int renk,UvMapping uv,int dis){Object[] t=tip(r);boolean ys=(boolean)t[2];if(kAlpha<1f){int a=Math.round(((renk>>>24)&0xff)*kAlpha);if(a<2)return;renk=(renk&0xffffff)|(a<<24);ys=true;}if((boolean)t[3]||(renk>>>24)<12)return;VertexConsumer o=orgu((Identifier)t[0],(boolean)t[1],ys,renk);if(uv!=null)o=uv.wrap(o);m.setupAnim(s);m.root().render(p,o,l,ov,renk);}
 @Override public void submitBlockModel(PoseStack p,RenderType r,List<BlockStateModelPart> k,int[] renk,int l,int ov,int dis){
  Object[] t=tip(r);if((boolean)t[3])return;Orgu o=orgu((Identifier)t[0],false,false,-1);var z=p.last();org.joml.Vector3f q=new org.joml.Vector3f(),n=new org.joml.Vector3f();
  for(var b:k)for(int d=-1;d<6;d++)for(BakedQuad g:b.getQuads(d<0?null:Direction.values()[d])){var N=g.direction();z.transformNormal(N.getStepX(),N.getStepY(),N.getStepZ(),n);for(int i=0;i<4;i++){z.pose().transformPosition(g.position(i),q);long u=g.packedUV(i);o.addVertex(q.x,q.y,q.z,-1,UVPair.unpackU(u),UVPair.unpackV(u),ov,l,n.x,n.y,n.z);}}
 }
 @Override public void submitShadow(PoseStack p,float f,List<EntityRenderState.ShadowPiece> l){}
 @Override public void submitNameTag(PoseStack p,Vec3 v,int i,Component c,boolean b,int j,CameraRenderState k){}
 @Override public void submitText(PoseStack p,float a,float b,FormattedCharSequence f,boolean c,Font.DisplayMode d,int e,int g,int h,int i){}
 @Override public void submitTextBackground(PoseStack p,float a,float b,float c,float d,int e,Font.DisplayMode f,int g){}
 @Override public void submitFlame(PoseStack p,EntityRenderState s,Quaternionf q){}
 @Override public void submitLeash(PoseStack p,EntityRenderState.LeashState l){}
 @Override public <S> void submitCrumblingOverlay(Model<? super S> m,S s,PoseStack p,RenderType r,int a,int b,int c,ModelFeatureRenderer.CrumblingOverlay o){}
 @Override public void submitMovingBlock(PoseStack p,MovingBlockRenderState m,int i){}
 @Override public void submitBreakingBlockModel(PoseStack p,List<BlockStateModelPart> l,int i,boolean b){}
 @Override public void submitShapeOutline(PoseStack p,net.minecraft.world.phys.shapes.VoxelShape v,RenderType r,int i,float f,boolean b){}
 @Override public void submitItem(PoseStack p,ItemDisplayContext c,int a,int b,int d,int[] e,ItemQuads q,ItemStackRenderState.FoilType f){}
 @Override public void submitCustomGeometry(PoseStack p,RenderType r,SubmitNodeCollector.CustomGeometryRenderer c){}
 @Override public void submitQuadParticleGroup(QuadParticleRenderState q){}
 @Override public void submitGizmoPrimitives(DrawableGizmoPrimitives.Group g,CameraRenderState c,boolean b){}
}

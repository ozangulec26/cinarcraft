package cinarmenu.sahne;
import com.dortlu.SkinScreen;
import com.dortlu.gorunum.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.animal.fox.*;
import net.minecraft.client.model.animal.wolf.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.player.*;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.*;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import java.util.*;
/** Oyuncu, tilki ve kurt: oyunun kendi modelleri, sahnenin pişmiş ışığıyla boyanır. */
final class Varliklar {
 private PlayerModel genis,ince;private PlayerCapeModel pelerin;private AdultFoxModel tilki;private AdultWolfModel kurt;
 private final AvatarRenderState os=new AvatarRenderState();private final FoxRenderState ts=new FoxRenderState();private final WolfRenderState ks=new WolfRenderState();
 private final Map<Identifier,Orgu> orgu=new LinkedHashMap<>();
 PlayerSkin skin;Sahne sahne;
 float bakY,bakX,govde,sallama,savurma,yuzme; // oyuncu
 float sevT=9,sevK=9; // tilki / kurt sevilme süresi
 float uzayIsik;
 void basla(){for(var o:orgu.values())o.sifirla();}
 private Orgu o(Identifier id){Orgu o=orgu.computeIfAbsent(id,k->new Orgu());o.isikKaynak=sahne;o.kr=o.kg=o.kb=1;o.ambR=uzayIsik*.42f;o.ambG=uzayIsik*.46f;o.ambB=uzayIsik*.72f;return o;}
 void bitir(Motor m){for(var e:orgu.entrySet())if(e.getValue().n>0){GpuTextureView v=Minecraft.getInstance().getTextureManager().getTexture(e.getKey()).getTextureView();m.parca.add(new Motor.Parca(e.getValue(),v,false));}}
 private static org.joml.Matrix4f q(org.joml.Quaternionf a){return new org.joml.Matrix4f().rotation(a);}
 private static PoseStack yer(float x,float y,float z,float yaw,float olcek){var p=new PoseStack();p.translate(x,y,z);p.scale(olcek,olcek,olcek);p.mulPose(q(Axis.YP.rotationDegrees(180-yaw)));p.scale(-1,-1,1);p.translate(0,-1.501f,0);return p;}
 private void ciz(ModelPart r,PoseStack p,Identifier t){r.render(p,o(t),0,0,-1);}
 void oyuncu(float x,float y,float z,float yaw,float t,boolean goster){
  if(!goster||skin==null)return;var set=Minecraft.getInstance().getEntityModels();
  if(genis==null){genis=new PlayerModel(set.bakeLayer(ModelLayers.PLAYER),false);ince=new PlayerModel(set.bakeLayer(ModelLayers.PLAYER_SLIM),true);pelerin=new PlayerCapeModel(set.bakeLayer(ModelLayers.PLAYER_CAPE));}
  os.skin=skin;os.ageInTicks=t*20;os.yRot=bakY;os.xRot=bakX;os.bodyRot=yaw;os.showHat=os.showJacket=os.showLeftPants=os.showRightPants=os.showLeftSleeve=os.showRightSleeve=os.showCape=true;os.speedValue=1;os.scale=1;os.ageScale=1;os.capeLean=4+2*(float)Math.sin(t*.9);os.capeFlap=1.5f*(float)Math.sin(t*1.7);
  PlayerModel m=skin.model()==PlayerModelType.SLIM?ince:genis;m.setupAnim(os);
  float ne=(float)Math.sin(t*1.6);m.body.y+=ne*.0f;
  if(sallama>0){float k=Math.min(1,Math.min(sallama*3,(1.9f-Math.min(1.9f,1.9f-sallama))*2.2f));k=Math.min(k,Math.min(1,sallama*2.5f));m.rightArm.xRot=-.15f*k;m.rightArm.zRot=(2.55f+.32f*(float)Math.sin(t*11))*k+m.rightArm.zRot*(1-k);esle(m);}
  if(savurma>0){float k=savurma;m.rightArm.xRot=-2.9f*(float)Math.sin(k*Math.PI)*(k>.5f?1:.9f)-.2f;m.rightArm.yRot=.25f;esle(m);}
  if(yuzme>0){float s=(float)Math.sin(t*.9),c=(float)Math.cos(t*.7);m.rightArm.zRot+=(.5f+.15f*s)*yuzme;m.leftArm.zRot-=(.55f+.15f*c)*yuzme;m.rightArm.xRot+=(.35f*c)*yuzme;m.leftArm.xRot-=(.3f*s)*yuzme;m.rightLeg.xRot+=(.25f+.2f*s)*yuzme;m.leftLeg.xRot+=(-.12f+.2f*c)*yuzme;m.rightLeg.zRot+=.09f*yuzme;m.leftLeg.zRot-=.09f*yuzme;esle(m);}
  var p=yer(x,y,z,yaw+govde,.9375f);if(yuzme>0){p.translate(0,.9f,0);p.mulPose(q(Axis.ZP.rotation(.16f*(float)Math.sin(t*.35)*yuzme)));p.mulPose(q(Axis.XP.rotation(.22f*(float)Math.sin(t*.27+1)*yuzme)));p.translate(0,-.9f,0);}
  ciz(m.root(),p,skin.body().texturePath());
  Identifier pel=SkinScreen.previewCape()!=null?SkinScreen.previewCape():SkinScreen.previewCapeCleared()||skin.cape()==null?null:skin.cape().texturePath();
  if(pel!=null){pelerin.setupAnim(os);ciz(pelerin.root(),p,pel);}
  try{susler(m,p,t);}catch(RuntimeException e){}
 }
 private static void esle(PlayerModel m){}
 private void susler(PlayerModel m,PoseStack p,float t){
  Ayar a=GorunumIstemci.ONIZLEME!=null?GorunumIstemci.ONIZLEME:GorunumIstemci.KENDI;if(a==null)return;
  if(a.kanat>0&&a.kanat<GorunumKatman.KANAT_TEX.length&&GorunumKatman.KANAT_TEX[a.kanat]!=null){
   float f=(float)Math.toRadians(Math.sin(t*5)*12+22);p.pushPose();m.root().translateAndRotate(p);m.body.translateAndRotate(p);
   ModelPart s=GorunumKatman.KANAT_SAG,l=GorunumKatman.KANAT_SOL;s.setPos(.5f,3,2.2f);s.setRotation(0,-f,0);l.setPos(-.5f,3,2.2f);l.setRotation(0,f,0);ciz(s,p,GorunumKatman.KANAT_TEX[a.kanat]);ciz(l,p,GorunumKatman.KANAT_TEX[a.kanat]);p.popPose();}
  if(a.sapka<=0)return;Identifier al=GorunumKatman.RENK[4],sr=GorunumKatman.RENK[Math.max(0,Math.min(15,a.sapkaRenk))];
  p.pushPose();m.root().translateAndRotate(p);m.head.translateAndRotate(p);
  switch(a.sapka){
   case 1->{ciz(GorunumKatman.TAC_HALKA,p,al);hep(GorunumKatman.TAC_DIS,p,al);}
   case 2->{ciz(GorunumKatman.SILINDIR_KENAR,p,sr);ciz(GorunumKatman.SILINDIR_GOVDE,p,sr);}
   case 3->{ciz(GorunumKatman.CADI_KENAR,p,sr);ciz(GorunumKatman.CADI_1,p,sr);ciz(GorunumKatman.CADI_2,p,sr);ciz(GorunumKatman.CADI_3,p,sr);}
   case 4->hep(GorunumKatman.HALE,p,al);
   case 5->hep(GorunumKatman.BOYNUZ,p,GorunumKatman.RENK[15]);
   case 6->hep(GorunumKatman.KEDI,p,sr);
   case 7->{ciz(GorunumKatman.KOVBOY_KENAR,p,sr);ciz(GorunumKatman.KOVBOY_GOVDE,p,sr);}
   case 8->{ciz(GorunumKatman.TAC_HALKA,p,GorunumKatman.RENK[12]);hep(GorunumKatman.TAC_DIS,p,GorunumKatman.RENK[13]);}
   case 9->{int i=0,k=(int)(t*6.7);for(var q:GorunumKatman.HALE)ciz(q,p,GorunumKatman.RENK[(i+++k)%4==0?13:11]);}
   default->{}
  }
  p.popPose();
 }
 private void hep(ModelPart[] a,PoseStack p,Identifier t){for(var q:a)ciz(q,p,t);}
 private static final Identifier TILKI=Identifier.parse("minecraft:textures/entity/fox/fox.png"),TILKI_U=Identifier.parse("minecraft:textures/entity/fox/fox_sleep.png"),KURT=Identifier.parse("minecraft:textures/entity/wolf/wolf_tame.png"),TASMA=Identifier.parse("minecraft:textures/entity/wolf/wolf_collar.png");
 void tilki(float x,float y,float z,float yaw,float t,float bak,boolean uyur){
  if(tilki==null)tilki=new AdultFoxModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.FOX));
  boolean sev=sevT<3;ts.ageInTicks=t*20;ts.isSleeping=uyur&&!sev;ts.isSitting=!ts.isSleeping;ts.yRot=ts.isSleeping?0:kis(bak,-45,45);ts.xRot=sev?-18+6*(float)Math.sin(t*9):4*(float)Math.sin(t*.7);ts.headRollAngle=sev?.35f*(float)Math.sin(sevT*4)*Math.max(0,1-sevT/3):.05f*(float)Math.sin(t*.5);
  tilki.setupAnim(ts);float z0=sev?(float)Math.abs(Math.sin(sevT*7))*.09f*Math.max(0,1-sevT/1.4f):0;ciz(tilki.root(),yer(x,y+z0,z,yaw,1),ts.isSleeping?TILKI_U:TILKI);
 }
 void kurt(float x,float y,float z,float yaw,float t,float bak){
  if(kurt==null)kurt=new AdultWolfModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.WOLF));
  boolean sev=sevK<3;ks.ageInTicks=t*20;ks.isSitting=true;ks.yRot=kis(bak,-50,50);ks.xRot=sev?-20:3*(float)Math.sin(t*.6);ks.headRollAngle=sev?.45f*(float)Math.sin(sevK*3.3)*Math.max(0,1-sevK/3):.04f*(float)Math.sin(t*.43);ks.tailAngle=.9f;ks.walkAnimationPos=t*(sev?26:5);ks.walkAnimationSpeed=sev?.5f:.12f;
  kurt.setupAnim(ks);var p=yer(x,y,z,yaw,1);ciz(kurt.root(),p,KURT);Orgu o=o(TASMA);o.kr=.72f;o.kg=.16f;o.kb=.13f;kurt.root().render(p,o,0,0,-1);
 }
 static float kis(float v,float a,float b){return Math.max(a,Math.min(b,v));}
}

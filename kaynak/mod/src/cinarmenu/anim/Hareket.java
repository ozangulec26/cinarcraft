package cinarmenu.anim;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.util.Mth;
import java.util.*;
/** Eklemli yürüyüş, koşu, zıplama ve duruş. Verisi her oyuncunun kendi hareketinden çıkar; modu olan herkes herkesi böyle görür. */
public final class Hareket {
 private static final class D{float kosu,yur,hava,inis,yat,vy,govde;long t;boolean yerde=true;}
 private static final Map<Avatar,D> KIM=new WeakHashMap<>();
 private Hareket(){}
 private static float yak(float a,float b,float dt,float h){return a+(b-a)*(1-(float)Math.exp(-dt*h));}
 public static void topla(Avatar e,AvatarRenderState s){
  float[] h=((HareketVerisi)s).cinar$hareket();if(h==null)return;D d=KIM.computeIfAbsent(e,k->new D());long n=System.nanoTime();float dt=d.t==0?.05f:Math.min(.1f,(n-d.t)/1e9f);d.t=n;
  double dx=e.getX()-e.xo,dz=e.getZ()-e.zo,dy=e.getY()-e.yo,v=Math.hypot(dx,dz);boolean suda=e.isInWater()||s.isInWater,yer=e.onGround()||e.onClimbable()||suda;
  d.kosu=yak(d.kosu,e.isSprinting()&&v>.05||v>.25?1:0,dt,9);d.yur=yak(d.yur,(float)Math.min(1,v/.2),dt,12);d.hava=yak(d.hava,yer?0:1,dt,yer?16:11);d.vy=yak(d.vy,(float)dy,dt,14);
  if(yer&&!d.yerde&&d.vy<-.18f)d.inis=Math.min(1,-d.vy*1.7f);d.yerde=yer;d.inis=yak(d.inis,0,dt,7);
  float don=Mth.wrapDegrees(s.bodyRot-d.govde);d.govde=s.bodyRot;d.yat=yak(d.yat,Mth.clamp(don/Math.max(dt,.004f)/520f,-1,1)*d.yur,dt,7);
  h[0]=1;h[1]=d.kosu;h[2]=d.yur;h[3]=d.hava;h[4]=d.vy;h[5]=d.inis;h[6]=d.yat;
  s.capeLean+=d.kosu*22+Math.min(26,Math.max(0,-d.vy*60))*d.hava;
 }
 private static float k(float a,float b,float t){return a+(b-a)*t;}
 private static void buk(ModelPart p,float a,float orta){((Bukulen)(Object)p).cinar$buk(a,orta);}
 public static void uygula(HumanoidModel<?> m,HumanoidRenderState st){
  if(!(st instanceof AvatarRenderState s)||!(st instanceof HareketVerisi hv))return;float[] h=hv.cinar$hareket();if(h[0]==0)return;
  if(s.isPassenger||s.isFallFlying||s.isVisuallySwimming||s.swimAmount>.01f||s.isAutoSpinAttack||s.isSpectator||s.bedOrientation!=null||s.deathTime>0||s.isBaby)return;
  float t=s.ageInTicks,f=s.walkAnimationPos*.6662f,g=Math.min(1,s.walkAnimationSpeed*1.15f),kos=h[1]*g,yu=g*(1-h[1]),hava=h[3],yer=1-hava,cok=s.isCrouching?1:0;
  float c=(float)Math.cos(f),sn=(float)Math.sin(f);
  // bacaklar: r için faz f, l için f+pi  (+ geri, - ileri)
  float gen=(yu*.62f+kos*.98f)*yer,one=-(kos*.26f+yu*.05f)*yer;
  float rU=c*gen+one,lU=-c*gen+one;
  float rD=(.06f+yer*(yu*(.12f+.85f*art(sn))+kos*(.20f+1.75f*(float)Math.pow(art(sn),.8))));
  float lD=(.06f+yer*(yu*(.12f+.85f*art(-sn))+kos*(.20f+1.75f*(float)Math.pow(art(-sn),.8))));
  float egil=.10f*yu*yer+.40f*kos*yer;
  // hava: çıkarken bir diz yukarıda, düşerken bacaklar açık
  if(hava>.01f){float cik=Mth.clamp(h[4]*3.2f+.25f,0,1),dus=1-cik,sal=(float)Math.sin(t*.55f);
   rU+=hava*(cik*-1.05f+dus*(-.42f+.16f*sal));rD+=hava*(cik*1.45f+dus*(.75f+.2f*sal));lU+=hava*(cik*.32f+dus*(.22f-.16f*sal));lD+=hava*(cik*.62f+dus*(.50f-.2f*sal));egil+=hava*(cik*.16f+dus*.10f+.12f*h[1]);}
  float in=h[5]*yer;rU-=in*.75f;lU-=in*.6f;rD+=in*1.35f;lD+=in*1.2f;egil+=in*.32f;
  if(cok>0){rU-=.62f;lU-=.62f;rD+=1.05f;lD+=1.05f;}
  // duruşta hafif ağırlık kaydırma
  float dur=(1-g)*yer*(1-cok),nef=(float)Math.sin(t*.085f);rU-=dur*.03f;rD+=dur*.05f;lU+=dur*.05f;lD+=dur*.03f;
  float inme=ayak(rU,rD),inme2=ayak(lU,lD);float dusu=12-Math.max(inme,inme2); // en uzun bacak yere bassın
  float zip=yer*(kos*1.5f*art(-(float)Math.cos(2*f+.5f))+yu*.35f*art(-(float)Math.cos(2*f)));
  float asagi=(yer>0?dusu*yer*(1-.5f*kos):0)-zip;
  float se=(float)Math.sin(egil),ce=(float)Math.cos(egil);
  float burk=(kos*.26f+yu*.12f)*c*yer,yan=h[6]*(.10f+.10f*h[1])*yer;
  float cz=cok>0?4:0; // eğilmede vanilla kalça kaydırması
  float ust=12*(1-ce)+asagi,on=-12*se*.80f;
  m.rightLeg.xRot=rU;m.leftLeg.xRot=lU;m.rightLeg.yRot=.03f;m.leftLeg.yRot=-.03f;m.rightLeg.zRot=.03f+hava*.09f;m.leftLeg.zRot=-.03f-hava*.09f;
  buk(m.rightLeg,rD,6);buk(m.leftLeg,lD,6);
  m.body.xRot+=egil;m.body.yRot+=burk;m.body.zRot+=yan;
  float hz=12*se+on;m.rightLeg.z+=hz;m.leftLeg.z+=hz;m.rightLeg.y+=asagi;m.leftLeg.y+=asagi;m.rightLeg.x-=yan*12;m.leftLeg.x-=yan*12;
  m.body.y+=ust;m.body.z+=on;m.head.y+=ust;m.head.z+=on-se*.5f;m.head.zRot+=-yan*.5f;
  // kollar
  float omz=5,by=(float)Math.sin(burk);m.rightArm.y+=ust+nef*dur*.15f;m.leftArm.y+=ust+nef*dur*.15f;m.rightArm.z+=on+by*omz;m.leftArm.z+=on-by*omz;
  boolean vur=s.swingAnimation>0;
  kol(m,s,HumanoidArm.RIGHT,m.rightArm,-c,1,kos,yu,hava,dur,nef,h,t,vur&&s.mainArm==HumanoidArm.RIGHT,egil,cok);
  kol(m,s,HumanoidArm.LEFT,m.leftArm,c,-1,kos,yu,hava,dur,nef,h,t,vur&&s.mainArm==HumanoidArm.LEFT,egil,cok);
 }
 private static float art(float v){return Math.max(0,v);}
 /** kalçadan ayağa dikey uzaklık */
 private static float ayak(float u,float d){return 6*(float)Math.cos(u)+6*(float)Math.cos(u+d)+2*Math.abs((float)Math.sin(u+d))*.6f;}
 private static void kol(HumanoidModel<?> m,HumanoidRenderState s,HumanoidArm a,ModelPart p,float faz,int yon,float kos,float yu,float hava,float dur,float nef,float[] h,float t,boolean vur,float egil,float cok){
  var poz=s.getArmPose(a);boolean bos=poz==HumanoidModel.ArmPose.EMPTY,esya=poz==HumanoidModel.ArmPose.ITEM;
  if(!bos&&!esya||s.isUsingItem&&s.useItemHand==(a==s.mainArm?net.minecraft.world.InteractionHand.MAIN_HAND:net.minecraft.world.InteractionHand.OFF_HAND)){buk(p,-.12f,4);return;}
  if(vur){buk(p,-.35f,4);return;}
  // faz +1: kol geride, -1: kol önde
  float yer=1-hava,x=(faz*(yu*.55f+kos*.98f)+kos*.12f)*yer,ileri=art(-faz)*.5f+.5f;
  float dirsek=dur*.13f+yer*(yu*(.18f+.38f*ileri)+kos*(.80f+.78f*ileri));float z=.06f+dur*(.03f+.02f*nef)+yer*(kos*.15f+yu*.04f);
  if(hava>.01f){float dus=Mth.clamp(-h[4]*2.2f,0,1),sl=(float)Math.sin(t*.7f+yon);x+=hava*(-.35f+.28f*sl*dus-.3f*h[1]*faz);z+=hava*(.55f+1.0f*dus+.12f*sl);dirsek+=hava*(.55f+.25f*dus);}
  if(esya){x-=.22f;dirsek+=.22f;}
  if(cok>0){x+=.35f;dirsek+=.25f;}
  p.xRot=x;p.yRot=-yon*kos*.10f*yer;p.zRot=yon*z;buk(p,-dirsek,4);
 }
}

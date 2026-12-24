package com.dortlu.mixin;
import cinarmenu.anim.Bukulen;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.*;
/** Model parçasını ortasından, dikişte boşluk kalmayacak biçimde büker. */
@Mixin(ModelPart.class)
public abstract class BukModelMixin implements Bukulen {
 @Shadow @Final private List<ModelPart.Cube> cubes;
 @Shadow @Final private Map<String,ModelPart> children;
 @Shadow public boolean visible;
 @Shadow public boolean skipDraw;
 @Shadow public abstract void translateAndRotate(PoseStack p);
 @Unique private float cinar$a,cinar$o;
 @Override public void cinar$buk(float a,float o){cinar$a=a;cinar$o=o;}
 @Override public float cinar$aci(){return cinar$a;}
 @Override public float cinar$orta(){return cinar$o;}
 @Inject(method="resetPose",at=@At("HEAD"))
 private void cinar$sifir(CallbackInfo c){cinar$a=0;}
 @Inject(method="render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V",at=@At("HEAD"),cancellable=true)
 private void cinar$ciz(PoseStack p,VertexConsumer v,int l,int ov,int r,CallbackInfo ci){
  if(cinar$a==0)return;ci.cancel();if(!visible)return;p.pushPose();translateAndRotate(p);
  if(!skipDraw){PoseStack.Pose z=p.last();float a=cinar$a,o=cinar$o,c=(float)Math.cos(a),s=(float)Math.sin(a),t=(float)Math.tan(a/2);Vector3f q=new Vector3f(),n=new Vector3f();
   for(ModelPart.Cube k:cubes)for(ModelPart.Polygon g:k.polygons){ModelPart.Vertex[] w=g.vertices();float mn=1e9f,mx=-1e9f;for(var e:w){mn=Math.min(mn,e.y());mx=Math.max(mx,e.y());}
    if(mx<=o+1e-3f||mn>=o-1e-3f){boolean alt=mn>=o-1e-3f&&mx>o+1e-3f;for(var e:w)cinar$k(z,v,q,n,g,e.x(),e.y(),e.z(),e.u(),e.v(),alt?1:0,o,c,s,t,l,ov,r);continue;}
    // yan yüz: halka çizgisinden ikiye böl
    for(int yari=0;yari<2;yari++)for(int i=0;i<4;i++){var e=w[i];boolean ic=yari==0?e.y()<=o:e.y()>=o;
     if(ic){cinar$k(z,v,q,n,g,e.x(),e.y(),e.z(),e.u(),e.v(),yari,o,c,s,t,l,ov,r);continue;}
     // aynı kenardaki karşı köşe: x,z aynı, y farklı
     ModelPart.Vertex b=null;for(var d:w)if(d!=e&&Math.abs(d.x()-e.x())<1e-3f&&Math.abs(d.z()-e.z())<1e-3f){b=d;break;}
     if(b==null)b=e;float m=b.y()==e.y()?0:(o-e.y())/(b.y()-e.y());cinar$k(z,v,q,n,g,e.x(),o,e.z(),e.u()+(b.u()-e.u())*m,e.v()+(b.v()-e.v())*m,yari==0?2:3,o,c,s,t,l,ov,r);}
   }}
  for(ModelPart ch:children.values()){Bukulen b=(Bukulen)(Object)ch;float ea=b.cinar$aci(),eo=b.cinar$orta();b.cinar$buk(cinar$a,cinar$o);ch.render(p,v,l,ov,r);b.cinar$buk(ea,eo);}
  p.popPose();
 }
 /** tur: 0 üst, 1 alt (döner), 2 üst yarının halkası, 3 alt yarının halkası */
 @Unique private static void cinar$k(PoseStack.Pose z,VertexConsumer v,Vector3f q,Vector3f n,ModelPart.Polygon g,float x,float y,float zz,float u,float vv,int tur,float o,float c,float s,float t,int l,int ov,int r){
  float Y=y,Z=zz;if(tur==1){float d=y-o;Y=o+d*c-zz*s;Z=d*s+zz*c;}else if(tur>=2)Y=o-zz*t;
  z.pose().transformPosition(x/16f,Y/16f,Z/16f,q);var N=g.normal();float ny=N.y(),nz=N.z();if((tur&1)==1){float a=ny*c-nz*s;nz=ny*s+nz*c;ny=a;}
  z.transformNormal(N.x(),ny,nz,n);v.addVertex(q.x,q.y,q.z,r,u,vv,ov,l,n.x,n.y,n.z);
 }
}

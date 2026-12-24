package com.dortlu.mixin;
import cinarmenu.anim.*;
import com.dortlu.pet.RiderPose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(value=HumanoidModel.class,priority=1100)
public abstract class HareketModelMixin {
 @Inject(method="setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",at=@At("TAIL"))
 private void cinar$hareket(HumanoidRenderState s,CallbackInfo c){if(com.dortlu.emote.EmotePoz.uygula((HumanoidModel<?>)(Object)this,s))return;if(s instanceof RiderPose r&&r.cinar$ride()!=0)return;Hareket.uygula((HumanoidModel<?>)(Object)this,s);}
 @Inject(method="translateToHand(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;)V",at=@At("TAIL"))
 private void cinar$el(HumanoidRenderState s,HumanoidArm a,PoseStack p,CallbackInfo c){dirsek((HumanoidModel<?>)(Object)this,a,p);}
 private static void dirsek(HumanoidModel<?> m,HumanoidArm a,PoseStack p){ModelPart k=m.getArm(a);Bukulen b=(Bukulen)(Object)k;if(b.cinar$aci()==0)return;float o=b.cinar$orta()/16f;p.translate(0,o,0);p.mulPose(new org.joml.Matrix4f().rotationX(b.cinar$aci()));p.translate(0,-o,0);}
}

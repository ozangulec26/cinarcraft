package com.dortlu.mixin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(EntityRenderDispatcher.class)
public abstract class GirisGizleMixin {
 @Inject(method="shouldRender",at=@At("HEAD"),cancellable=true)
 private void cinar$gizle(Entity e,Frustum f,double x,double y,double z,float d,CallbackInfoReturnable<Boolean> c){if(cinarmenu.Giris.gizli()&&e==Minecraft.getInstance().player)c.setReturnValue(false);}
}

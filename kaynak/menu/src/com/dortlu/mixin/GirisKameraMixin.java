package com.dortlu.mixin;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Camera.class)
public abstract class GirisKameraMixin {
 @Inject(method="getMaxZoom",at=@At("RETURN"),cancellable=true)
 private void cinar$giris(float v,CallbackInfoReturnable<Float> c){if(cinarmenu.Giris.aktif())c.setReturnValue(cinarmenu.Giris.uzaklik(c.getReturnValueF()));}
}

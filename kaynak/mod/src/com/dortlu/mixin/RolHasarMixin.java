package com.dortlu.mixin;
import com.dortlu.rol.RolMod;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public abstract class RolHasarMixin {
 @Unique private float cinar$h;
 @Inject(method="hurtServer",at=@At("HEAD"),cancellable=true)
 private void cinar$bak(ServerLevel l,DamageSource s,float f,CallbackInfoReturnable<Boolean> c){cinar$h=RolMod.hasar((LivingEntity)(Object)this,l,s,f);if(cinar$h<0)c.setReturnValue(false);}
 @ModifyVariable(method="hurtServer",at=@At(value="HEAD",shift=At.Shift.AFTER),argsOnly=true,ordinal=0)
 private float cinar$degis(float f){float h=cinar$h;cinar$h=0;return h>0?h:f;}
}

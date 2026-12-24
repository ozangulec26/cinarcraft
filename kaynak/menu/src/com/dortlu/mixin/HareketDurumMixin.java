package com.dortlu.mixin;
import cinarmenu.anim.HareketVerisi;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.*;
@Mixin(AvatarRenderState.class)
public abstract class HareketDurumMixin implements HareketVerisi {
 @Unique private final float[] cinar$h=new float[8];
 @Override public float[] cinar$hareket(){return cinar$h;}
}

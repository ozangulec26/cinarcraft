package com.dortlu.mixin;
import cinarmenu.anim.HareketVerisi;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.*;
@Mixin(AvatarRenderState.class)
public abstract class HareketDurumMixin implements HareketVerisi {
 @Unique private float[] cinar$h;
 @Override public float[] cinar$hareket(){float[] a=cinar$h;if(a==null)a=cinar$h=new float[8];return a;}
}

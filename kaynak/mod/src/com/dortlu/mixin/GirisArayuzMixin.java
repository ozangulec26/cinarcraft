package com.dortlu.mixin;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Hud.class)
public abstract class GirisArayuzMixin {
 @Inject(method="extractRenderState",at=@At("HEAD"),cancellable=true)
 private void cinar$giris(GuiGraphicsExtractor g,DeltaTracker d,CallbackInfo c){if(cinarmenu.Giris.arayuz(g))c.cancel();}
}

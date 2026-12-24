package com.dortlu.mixin;
import cinarmenu.sahne.Yonetmen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
/** Menü dışındaki ekranların arkasına da 3B sahneyi (ayarlarda bilgisayar ekranını) koyar. */
@Mixin(Screen.class)
public abstract class MenuArkaMixin {
 @Inject(method="extractPanorama",at=@At("HEAD"),cancellable=true)
 private void cinar$arka(GuiGraphicsExtractor g,float d,CallbackInfo ci){if(Minecraft.getInstance().level==null){Yonetmen.BEN.arka(g);ci.cancel();}}
 @Inject(method="extractBlurredBackground",at=@At("HEAD"),cancellable=true)
 private void cinar$bulanik(GuiGraphicsExtractor g,CallbackInfo ci){if(Minecraft.getInstance().level==null&&Yonetmen.BEN.net())ci.cancel();}
}

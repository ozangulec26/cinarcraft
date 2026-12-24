package com.dortlu.mixin;

import com.dortlu.emote.*;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.InputStream;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.world.entity.player.PlayerModelType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Replaces just the player body node; vanilla transforms, layers and stack cleanup still run. */
@Mixin(LivingEntityRenderer.class)
public abstract class EmoteSubmitMixin {
    private static volatile BobjSkinnedMesh wide, slim;
    private static BobjSkinnedMesh model(boolean slimSkin) {
        BobjSkinnedMesh cached = slimSkin ? slim : wide;
        if (cached != null) return cached;
        synchronized (EmoteSubmitMixin.class) {
            cached = slimSkin ? slim : wide;
            if (cached != null) return cached;
            String name = slimSkin ? "slim.bobj" : "default.bobj";
            String path = "/assets/modsoforosbular/emotes/animasyonlar/emoticons/models/entity/" + name;
            try (InputStream in = EmoteSubmitMixin.class.getResourceAsStream(path)) {
                if (in == null) throw new IllegalStateException("Missing " + path);
                cached = BobjSkinnedMesh.read(in);
            } catch (Exception e) { throw new IllegalStateException("Could not load " + path, e); }
            if (slimSkin) slim = cached; else wide = cached;
            return cached;
        }
    }

    @Redirect(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"))
    private void cinar$emoteBody(SubmitNodeCollector collector, Model<?> vanilla, Object renderState, PoseStack stack,
        RenderType type, int light, int overlay, int tint, UvMapping uv, int outline,
        LivingEntityRenderState state) {
        if (state instanceof AvatarRenderState avatar && avatar.skin != null && !avatar.isInvisibleToPlayer) {
            EmoteRenderBinding.Snapshot snapshot = EmoteRenderBinding.get(avatar);
            // zırh varken gövde de aynı pozla çizilir (EmotePoz), arada boşluk kalmaz
            if (snapshot != null && avatar.headEquipment.isEmpty() && avatar.chestEquipment.isEmpty() && avatar.legsEquipment.isEmpty() && avatar.feetEquipment.isEmpty()) {
                BobjSkinnedMesh mesh = model(avatar.skin.model() == PlayerModelType.SLIM);
                // Vanilla player models use head-origin coordinates with inverted X/Y.
                // BOBJ is feet-origin and Y-up; undo only that model-space transform.
                stack.pushPose();
                try {
                    stack.translate(0.0, 1.5, 0.0);
                    stack.scale(1.0f, -1.0f, -1.0f);
                    collector.submitCustomGeometry(stack, type, (pose, out) ->
                        mesh.draw(snapshot.clip(), snapshot.frame(), new BobjMinecraftSink(pose, out, light, overlay)));
                } finally {
                    stack.popPose();
                }
                return;
            }
        }
        submitOriginal(collector, vanilla, renderState, stack, type, light, overlay, tint, uv, outline);
    }
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void submitOriginal(SubmitNodeCollector collector, Model vanilla, Object state, PoseStack stack,
        RenderType type, int light, int overlay, int tint, UvMapping uv, int outline) {
        collector.submitModel(vanilla, state, stack, type, light, overlay, tint, uv, outline);
    }
}

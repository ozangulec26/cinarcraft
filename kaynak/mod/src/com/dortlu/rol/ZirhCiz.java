package com.dortlu.rol;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import java.util.*;

/** Rol zırhları: 3B omuzluklar, şapkalar, cüppe etekleri ve dalgalanan pelerinler. */
public class ZirhCiz implements ArmorRenderer {
    static final String[] YUVA = {"B", "G", "P", "A"};
    static class M extends HumanoidModel<HumanoidRenderState> {
        final Map<String, ModelPart> p; M(SekilYukle y) { super(y.kok, RenderTypes::armorCutoutNoCull); p = y.parca; }
        private void x(String n, float a) { ModelPart m = p.get(n); if (m != null) m.xRot += a; }
        @Override public void setupAnim(HumanoidRenderState s) {
            super.setupAnim(s); float t = s.ageInTicks, g = Math.min(1, s.walkAnimationSpeed), nef = Mth.sin(t * .08f), on = Math.min(rightLeg.xRot, leftLeg.xRot) - body.xRot, ar = Math.max(rightLeg.xRot, leftLeg.xRot) - body.xRot;
            if (s.isPassenger) { on = -1.35f; ar = 0; } x("etek_on", Math.min(0, on) * .92f + nef * .015f); x("etek_arka", Math.max(0, ar) * .85f); if (p.containsKey("sag_etek") && p.containsKey("sol_etek")) { p.get("sag_etek").xRot += (rightLeg.xRot - body.xRot) * .45f; p.get("sol_etek").xRot += (leftLeg.xRot - body.xRot) * .45f; p.get("sag_etek").zRot += Math.max(0, rightLeg.zRot) + .05f * g; p.get("sol_etek").zRot += Math.min(0, leftLeg.zRot) - .05f * g; }
            float r = s instanceof AvatarRenderState a ? Mth.clamp((a.capeLean / 2 + a.capeFlap) * Mth.DEG_TO_RAD, -.05f, 1.2f) : .05f + .4f * g; if (s.isFallFlying || s.isVisuallySwimming) r = .05f; r = Math.max(0, r - body.xRot * .3f); x("pelerin", r * .6f + nef * .02f); x("pelerin2", r * .32f + Mth.sin(t * .11f + 1) * (.03f + .05f * g)); x("pelerin3", r * .25f + Mth.sin(t * .13f + 2) * (.04f + .07f * g));
            ModelPart h = p.get("hale"); if (h != null) h.y += nef * .4f; ModelPart u = p.get("uc"); if (u != null) u.xRot -= r * .35f; x("tug", -r * .3f); x("s4", -r * .12f - nef * .02f); x("s5", -r * .2f - nef * .05f);
            for (int i = 0; i < 4; i++) { ModelPart a = p.get("sag_kanat" + i), b = p.get("sol_kanat" + i); if (a == null) break; float k = nef * .06f + (s.isFallFlying ? .5f : 0) + g * .1f; a.yRot += k; b.yRot -= k; }
        }
    }
    private final M m; private final SekilYukle y;
    ZirhCiz(EntityRendererProvider.Context c, String set, int yuva) { y = new SekilYukle(c.getResourceManager(), set, YUVA[yuva]); m = new M(y); }
    @Override public void render(PoseStack p, SubmitNodeCollector k, ItemStack st, HumanoidRenderState s, EquipmentSlot e, int l, HumanoidModel<HumanoidRenderState> b) {
        k.submitModel(m, s, p, RenderTypes.armorCutoutNoCull(y.doku), l, OverlayTexture.NO_OVERLAY, s.outlineColor); if (y.isik) k.order(1).submitModel(m, s, p, RenderTypes.entityTranslucentEmissive(y.isikDoku), 0xF000F0, OverlayTexture.NO_OVERLAY, s.outlineColor); if (st.hasFoil()) k.order(2).submitModel(m, s, p, RenderTypes.armorCutoutNoCullGlint(y.doku), l, OverlayTexture.NO_OVERLAY, s.outlineColor);
    }
    static void kaydet() { for (Rol r : Rol.values()) for (int t = 0; t < 3; t++) for (int i = 0; i < 4; i++) { String set = r.id + (t + 1); int yu = i; ArmorRenderer.register((ArmorRenderer.Factory) c -> new ZirhCiz(c, set, yu), RolMod.SET[r.ordinal()][t][i]); } }
}

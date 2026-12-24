package com.dortlu.rol;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** Kutu modelli yaratık çizimi; parlayan parçalar karanlıkta da ışır. */
public class SekilCiz<T extends Mob> extends MobRenderer<T, SekilModel.Durum, SekilModel> {
    final SekilYukle y; final float olcek; final boolean ucan, buyucu, dev;
    public SekilCiz(EntityRendererProvider.Context c, String ad, float golge, float olcek, boolean ucan, boolean buyucu, boolean dev) { this(c, new SekilYukle(c.getResourceManager(), ad, null), golge, olcek, ucan, buyucu, dev); }
    private SekilCiz(EntityRendererProvider.Context c, SekilYukle y, float golge, float o, boolean ucan, boolean buyucu, boolean dev) {
        super(c, new SekilModel(y), golge); this.y = y; olcek = o; this.ucan = ucan; this.buyucu = buyucu; this.dev = dev;
        if (y.isik) addLayer(new RenderLayer<>(this) { @Override public void submit(PoseStack p, SubmitNodeCollector k, int l, SekilModel.Durum s, float a, float b) { if (!s.isInvisible) k.order(1).submitModel(getParentModel(), s, p, RenderTypes.entityTranslucentEmissive(SekilCiz.this.y.isikDoku), 0xF000F0, OverlayTexture.NO_OVERLAY, s.outlineColor); } });
    }
    @Override public Identifier getTextureLocation(SekilModel.Durum s) { return y.doku; }
    @Override public SekilModel.Durum createRenderState() { return new SekilModel.Durum(); }
    @Override protected void scale(SekilModel.Durum s, PoseStack p) { p.scale(olcek, olcek, olcek); }
    @Override public void extractRenderState(T e, SekilModel.Durum s, float t) { super.extractRenderState(e, s, t); s.saldiri = e.getSwingAnimation(t); s.hedefli = e.isAggressive(); s.ucan = ucan; s.buyucu = buyucu; s.dev = dev; s.kimlik = e.getId() % 97; }
}

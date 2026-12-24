package com.dortlu.rol;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import java.util.*;

/** Eklemli yaratık modeli: insanlar, golemler, dört ayaklılar ve uçanlar için ortak canlandırma. */
public class SekilModel extends EntityModel<SekilModel.Durum> {
    public static class Durum extends LivingEntityRenderState { public float saldiri; public boolean hedefli, ucan, buyucu, dev; public int kimlik; }
    final Map<String, ModelPart> p; private final List<ModelPart> donen = new ArrayList<>(), yuzen = new ArrayList<>();
    public SekilModel(SekilYukle y) { super(y.kok, RenderTypes::entityCutout); p = y.parca; for (var e : p.entrySet()) { if (e.getKey().startsWith("don_")) donen.add(e.getValue()); if (e.getKey().startsWith("yuz_")) yuzen.add(e.getValue()); } }
    private void x(String n, float a) { ModelPart m = p.get(n); if (m != null) m.xRot += a; }
    private void y(String n, float a) { ModelPart m = p.get(n); if (m != null) m.yRot += a; }
    private void z(String n, float a) { ModelPart m = p.get(n); if (m != null) m.zRot += a; }
    private static float sin(float a) { return (float) Math.sin(a); }
    private static float cos(float a) { return (float) Math.cos(a); }
    private static float art(float a) { return Math.max(0, a); }
    private static float yum(float a) { a = Mth.clamp(a, 0, 1); return a * a * (3 - 2 * a); }
    @Override public void setupAnim(Durum s) {
        super.setupAnim(s); float t = s.ageInTicks + s.kimlik * 7, g = Math.min(1, s.walkAnimationSpeed * 1.2f), f = s.walkAnimationPos * (s.dev ? .42f : .66f), c = cos(f), n = sin(f), nef = sin(t * .08f), a = s.saldiri; ModelPart govde = p.get("govde");
        x("bas", s.xRot * Mth.DEG_TO_RAD * .8f); y("bas", Mth.clamp(s.yRot, -60, 60) * Mth.DEG_TO_RAD); for (ModelPart m : donen) m.yRot += t * .06f; for (ModelPart m : yuzen) m.y += sin(t * .09f + m.x) * .8f; { ModelPart h = p.get("hale"); if (h != null) h.y += nef * .5f; }
        y("sag_kanat", sin(t * (s.ucan ? 1.1f : .12f)) * (s.ucan ? .55f : .12f)); y("sol_kanat", -sin(t * (s.ucan ? 1.1f : .12f)) * (s.ucan ? .55f : .12f));
        if (p.containsKey("sag_on")) { dortAyak(s, t, g, c, n, a, govde); return; }
        if (s.ucan) { if (govde != null) govde.xRot += .15f + g * .3f; x("sag_bacak", .25f + sin(t * .15f) * .12f); x("sol_bacak", .1f - sin(t * .15f) * .12f); x("sag_kol", -.5f - .9f * sin(a * Mth.PI)); x("sol_kol", -.2f + nef * .1f); z("sag_kol", .1f); z("sol_kol", -.25f); return; }
        float adim = s.dev ? .62f : .85f, by = (float) Math.abs(sin(f)) * g * (s.dev ? 1.2f : .7f);
        float rU = c * adim * g, lU = -c * adim * g, rD = .05f + g * 1.05f * art(n), lD = .05f + g * 1.05f * art(-n);
        if (g < .99f) { rU -= (1 - g) * .06f; rD += (1 - g) * .10f; lU += (1 - g) * .05f; }
        x("sag_bacak", rU); x("sol_bacak", lU); x("sag_baldir", rD); x("sol_baldir", lD); z("sag_bacak", .03f); z("sol_bacak", -.03f);
        float dus = 12 - Math.max(ayak(rU, rD), ayak(lU, lD)); // ayak yerde kalsın
        for (String b : new String[]{"sag_bacak", "sol_bacak"}) { ModelPart m = p.get(b); if (m != null) m.y += dus * .9f - by * .5f; }
        if (govde != null) { govde.y += dus * .9f - by * .5f; govde.xRot += .04f + .12f * g; govde.yRot += c * .12f * g; govde.zRot += n * (s.dev ? .07f : .03f) * g; }
        x("bas", -.04f - .12f * g); y("bas", -c * .12f * g);
        float kr = -c * .65f * g, kl = c * .65f * g; x("sag_kol", kr - .12f + nef * .03f); x("sol_kol", kl + .02f - nef * .03f); z("sag_kol", .07f + nef * .02f); z("sol_kol", -.07f - nef * .02f); x("sag_onkol", -.55f - .25f * g); x("sol_onkol", -.28f - .35f * g);
        if (s.hedefli && !s.buyucu) { x("sag_kol", -.45f); x("sol_kol", -.35f); x("sag_onkol", -.35f); x("sol_onkol", -.5f); if (govde != null) govde.xRot += .06f; }
        if (s.buyucu && s.hedefli) { x("sol_kol", -1.5f + sin(t * .25f) * .12f); x("sol_onkol", -.2f + sin(t * .3f) * .15f); z("sol_kol", -.25f); x("sag_kol", -.35f); }
        if (a > 0) { // kaldır, indir, toparlan
            float kal = yum(a / .3f) * (1 - yum((a - .3f) / .18f)), in = yum((a - .3f) / .18f) * (1 - yum((a - .6f) / .4f));
            x("sag_kol", -kal * 2.3f - in * .35f - (s.hedefli ? -.4f * (kal + in) : 0)); x("sag_onkol", -kal * .7f + in * .75f); z("sag_kol", kal * .25f); if (s.dev) { x("sol_kol", -kal * 2.3f - in * .35f); x("sol_onkol", -kal * .7f + in * .4f); } if (govde != null) { govde.xRot += -kal * .22f + in * .38f; govde.yRot += s.dev ? 0 : kal * .45f - in * .5f; } x("bas", kal * .2f - in * .25f);
        }
        float on = Math.min(rU, lU), ar = Math.max(rU, lU), gx = govde == null ? 0 : govde.xRot; x("etek_on", Math.min(0, on - gx) * .9f + nef * .02f); x("etek_arka", Math.max(0, ar - gx) * .8f); x("sag_etek", (rU - gx) * .45f); x("sol_etek", (lU - gx) * .45f); z("sag_etek", .04f * g); z("sol_etek", -.04f * g);
        float ruz = .06f + .55f * g; x("pelerin", ruz * .55f + nef * .03f); x("pelerin2", ruz * .35f + sin(t * .11f + 1) * .05f); x("pelerin3", ruz * .25f + sin(t * .13f + 2) * .07f);
        for (int i = 1; i <= 4; i++) { y("kuyruk" + (i == 1 ? "" : i), sin(t * .1f - i * .6f) * .14f); }
    }
    private static float ayak(float u, float d) { return 6 * cos(u) + 6 * cos(u + d); }
    private void dortAyak(Durum s, float t, float g, float c, float n, float a, ModelPart govde) {
        float k = .85f * g; x("sag_on", c * k); x("sol_on", -c * k); x("sag_arka", -c * k); x("sol_arka", c * k); x("sag_on2", art(-n) * 1.0f * g); x("sol_on2", art(n) * 1.0f * g); x("sag_arka2", art(n) * .9f * g); x("sol_arka2", art(-n) * .9f * g);
        if (govde != null) { govde.y -= (float) Math.abs(n) * g; govde.xRot += sin(a * Mth.PI) * -.22f; } x("bas", sin(t * .07f) * .04f - sin(a * Mth.PI) * .3f + (s.hedefli ? .1f : 0)); x("cene", (s.hedefli ? .18f : .04f) + sin(a * Mth.PI) * .7f); x("kuyruk", s.hedefli ? .5f : 0); y("kuyruk", sin(t * .22f) * .35f); y("kuyruk2", sin(t * .22f - .7f) * .3f); y("kuyruk3", sin(t * .22f - 1.4f) * .25f); x("sag_kulak", s.hedefli ? -.35f : 0); x("sol_kulak", s.hedefli ? -.35f : 0);
    }
}

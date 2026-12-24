package com.dortlu.takim;

import cinarmenu.Dugme;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import java.util.*;

/** Manhunt başında çıkan karakter ekranı: Saldıran, Ölü, Kaçan. */
public class TarafEkrani extends Screen {
    private int sec, kart, px, pw, ky, kh, kw, kx, kaydir, enKaydir; private final float[] acil = new float[3], don = new float[3]; private long son, vur; private double fareX;
    public TarafEkrani() { super(Component.literal("Tarafını seç")); sec = 0; }
    @Override protected void init() {
        Taraf m = Taraf.bul(TarafIstemci.durum.benim()); if (m != null && son == 0) sec = m.ordinal(); int bh = Math.clamp(Math.round(height * .075f), 17, 26); ky = Math.max(30, height / 9); kh = height - ky - bh - 20; pw = Math.clamp(Math.round(width * .37f), 150, 300); px = width - pw - 10; kx = 10; kw = (px - kx - 8 - 8) / 3; int by = height - bh - 9;
        Taraf r = Taraf.values()[sec]; boolean benim = m == r;
        addRenderableWidget(new Dugme(px, by, pw * 2 / 3 - 2, bh, benim ? "Bu taraftasın" : r.ad + " ol", 1, -1, () -> { if (Taraf.bul(TarafIstemci.durum.benim()) != Taraf.values()[sec]) TarafIstemci.gonder(Taraf.values()[sec].id); onClose(); })); addRenderableWidget(new Dugme(px + pw * 2 / 3 + 2, by, pw - pw * 2 / 3 - 2, bh, m == null ? "Sonra" : "Kapat", 0, -1, this::onClose));
        int w = Math.min(130, (px - kx - 12) / 2); addRenderableWidget(new Dugme(kx, by, w, bh, "Oyun menüsü (M)", 0, -1, () -> { onClose(); TarafIstemci.menu(minecraft); }));
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float d) { extractBlurredBackground(g); g.fillGradient(0, 0, width, height, 0xc00c0e14, 0xe8060709); }
    private int kartta(double x, double y) { if (y < ky || y > ky + kh) return -1; for (int i = 0; i < 3; i++) { int a = kx + i * (kw + 4); if (x >= a && x < a + kw) return i; } return -1; }
    @Override public boolean mouseClicked(MouseButtonEvent e, boolean c) { if (super.mouseClicked(e, c)) return true; int k = kartta(e.x(), e.y()); if (k >= 0 && e.button() == InputConstants.MOUSE_BUTTON_LEFT) { sec = k; kaydir = 0; vur = System.nanoTime(); rebuildWidgets(); minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1)); return true; } return false; }
    @Override public boolean mouseScrolled(double x, double y, double a, double b) { kaydir = Math.clamp(kaydir - (int) (b * 14), 0, enKaydir); return true; }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
        super.extractRenderState(g, mx, my, d); long n = System.nanoTime(); float dt = son == 0 ? 0 : Math.min(.1f, (n - son) / 1e9f); son = n; int ust = kartta(mx, my);
        TarafIstemci.yazi(g, "TARAFINI SEÇ", kx, 9, Math.min(2, height / 160f), 0xffffffff, -1); TarafIstemci.yazi(g, "Oyun başlayana kadar değiştirebilirsin", kx + font.width("TARAFINI SEÇ") * Math.min(2, height / 160f) + 8, 14, .75f, 0xffa8adb8, -1);
        for (int i = 0; i < 3; i++) {
            Taraf r = Taraf.values()[i]; boolean s = i == sec; acil[i] += ((s ? 1 : i == ust ? .5f : 0) - acil[i]) * Math.min(1, dt * 10); don[i] += ((s ? (float) Math.sin(n / 1e9 * .7) * 32 : i == ust ? (float) (mx - (kx + i * (kw + 4) + kw / 2)) * -.8f : 18) - don[i]) * Math.min(1, dt * 7); int x = kx + i * (kw + 4), y = ky - Math.round(acil[i] * 4), a = r.renk & 0xffffff;
            g.fill(x - 1, y - 1, x + kw + 1, y + kh + 1, s ? 0xff000000 | a : 0xff2b2e35); g.fillGradient(x, y, x + kw, y + kh, 0xff20232a, 0xff0e1014); for (int q = 0; q < kh / 9; q++) for (int w = 0; w < kw / 18 + 1; w++) { int bx = x + w * 18 + (q % 2) * 9 - 9, by = y + q * 9; g.fill(Math.max(x, bx + 1), by + 1, Math.min(x + kw, bx + 17), Math.min(y + kh, by + 8), ((q * 7 + w * 13) % 5 == 0 ? 0x16ffffff : 0x0cffffff)); }
            g.fillGradient(x, y + kh / 2, x + kw, y + kh, a, (s ? 0x70000000 : 0x28000000) | a); int zy = y + kh - 30; g.fill(x + 4, zy, x + kw - 4, zy + 3, 0xff3a3d46); g.fill(x + 7, zy + 3, x + kw - 7, zy + 6, 0xff23262d);
            float vs = s && n - vur < 500_000_000L ? (n - vur) / 5e8f : 0, boy = Math.min(kh * .36f, kw * .66f); int or = zy + 1 - Math.round(boy * 1.04f), H = Math.round(boy * 1.5f); TarafVitrin.ciz(g, r, x + 1, or - H, x + kw - 1, or + H, boy, don[i], vs); 
            float k = Math.min(1.3f, (kw - 6f) / font.width(r.ad)); TarafIstemci.yazi(g, r.ad, x + kw / 2f, y + kh - 21, k, s ? 0xffffffff : 0xffc4c8d0, 0); TarafIstemci.yazi(g, TarafIstemci.sayi(r) + (r == Taraf.KACAN ? "/3 kişi" : " kişi"), x + kw / 2f, y + kh - 9, .7f, 0xff000000 | a, 0);
        }
        Taraf r = Taraf.values()[sec]; int y = ky, a = 0xff000000 | r.renk; g.fill(px - 1, ky - 1, px + pw + 1, ky + kh + 1, 0xff2b2e35); g.fill(px, ky, px + pw, ky + kh, 0xf0121419); g.fill(px, ky, px + pw, ky + 2, a); g.enableScissor(px, ky + 2, px + pw, ky + kh); y += 7 - kaydir; int bas = y;
        TarafIstemci.yazi(g, r.ad, px + 8, y, 1.5f, a, -1); y += 14; TarafIstemci.yazi(g, r.slogan, px + 8, y, .8f, 0xffc4c8d0, -1); y += 12; y = paragraf(g, r.hikaye, y, 0xffe3e6ec) + 5;
        for (int i = 0; i < 6; i++) { int c = i % 2, w = (pw - 22) / 2, x = px + 8 + c * (w + 6), yy = y + i / 2 * 12, bw = w - 42; TarafIstemci.yazi(g, Taraf.PUAN_AD[i], x, yy, .75f, 0xffa8adb8, -1); for (int q = 0; q < 10; q++) g.fill(x + 40 + q * bw / 10, yy + 1, x + 40 + (q + 1) * bw / 10 - 1, yy + 6, q < r.puan[i] ? a : 0xff2b2e35); } y += 40;
        for (String s : r.ozellik) { g.fill(px + 9, y + 2, px + 11, y + 4, a); TarafIstemci.yazi(g, s, px + 15, y, .75f, 0xffe3e6ec, -1); y += 9; } y += 4; y = paragraf(g, r.ozel, y, 0xffffe07a) + 5;
        String uy = TarafIstemci.uyeler(r); if (!uy.isEmpty()) { TarafIstemci.yazi(g, "Oyuncular", px + 8, y, .9f, 0xffffffff, -1); y = paragraf(g, uy.replace(",", ", "), y + 11, 0xffc4c8d0) + 5; }
        TarafIstemci.yazi(g, "Neler yapar", px + 8, y, .9f, 0xffffffff, -1); y += 11; for (Taraf.Guc q : r.guc) { g.fill(px + 8, y, px + 26, y + 18, 0xff1d2026); g.item(new net.minecraft.world.item.ItemStack(q.simge()), px + 9, y + 1); TarafIstemci.yazi(g, q.ad(), px + 31, y, .8f, a, -1); int yy = y + 8; for (FormattedCharSequence l : font.split(Component.literal(q.aciklama()), Math.round((pw - 42) / .68f))) { var p = g.pose(); p.pushMatrix(); p.translate(px + 31, yy); p.scale(.68f, .68f); g.text(font, l, 0, 0, 0xffa8adb8, false); p.popMatrix(); yy += 7; } y = Math.max(y + 21, yy + 3); }
        g.disableScissor(); enKaydir = Math.max(0, y - bas - kh + 12); if (enKaydir > 0) { int h = Math.max(12, kh * kh / (kh + enKaydir)), o = (kh - 4 - h) * kaydir / enKaydir; g.fill(px + pw - 3, ky + 3 + o, px + pw - 1, ky + 3 + o + h, 0xff6a6e78); }
    }
    private int paragraf(GuiGraphicsExtractor g, String s, int y, int c) { for (FormattedCharSequence l : font.split(Component.literal(s), Math.round((pw - 18) / .78f))) { var p = g.pose(); p.pushMatrix(); p.translate(px + 8, y); p.scale(.78f, .78f); g.text(font, l, 0, 0, c, false); p.popMatrix(); y += 8; } return y; }
}

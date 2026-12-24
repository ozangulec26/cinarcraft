package com.dortlu.rol;

import cinarmenu.Dugme;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Yetenek ağacı: başlangıçtan nihai yeteneğe üç dal; solda karakter ve zırh yükseltme. */
public class AgacEkrani extends Screen {
    private int lw, ax, ay, aw, ah, dy, nb; private Rol.Dugum sec; private long parla; private String parlayan = ""; private int onay;
    public AgacEkrani() { super(Component.literal("Yetenek ağacı")); }
    private Rol rol() { return RolVeri.rol(minecraft.player); }
    @Override protected void init() {
        lw = Math.clamp(Math.round(width * .25f), 96, 180); int dh = Math.clamp(height / 6, 38, 56); ax = lw + 14; ay = 26; aw = width - ax - 8; ah = height - ay - dh - 14; dy = ay + ah + 6; nb = Math.clamp(Math.min(aw / 9, ah / 5), 20, 32); int bh = 17, y = height - 8 - bh; Rol r = rol(); if (r == null) return;
        int w = (lw - 3) / 2; addRenderableWidget(new Dugme(8, y, w, bh, "Rolü değiştir", 0, -1, () -> minecraft.gui.setScreen(new RolEkrani()))); addRenderableWidget(new Dugme(8 + w + 3, y, w, bh, onay == 1 ? "Emin misin?" : "Sıfırla", onay, -1, () -> { if (onay == 0) { onay = 1; rebuildWidgets(); } else { onay = 0; RolIstemci.gonder("sifirla", ""); rebuildWidgets(); } }));
        int u = (lw - 6) / 3; for (int i = 1; i <= 3; i++) { int q = i; addRenderableWidget(new Dugme(8 + (i - 1) * (u + 3), y - 20, u, bh, RolVeri.seviye(minecraft.player) >= Rol.SET_SEVIYE[i] || minecraft.player.isCreative() ? "Üret" : "Sv " + Rol.SET_SEVIYE[i], RolVeri.seviye(minecraft.player) >= Rol.SET_SEVIYE[i] ? 1 : 0, -1, () -> RolIstemci.gonder("ekipman", "" + q))); }
    }
    private int[] yer(Rol.Dugum d) { double k = aw / 7.0; int s = d.dal() == 3 ? 0 : d.dal() == 4 ? 6 : d.sira() + 1; double y = d.dal() >= 3 ? .5 : .5 + (d.dal() - 1) * .31; return new int[]{(int) (ax + k * (s + .5)), (int) (ay + 6 + ah * y)}; }
    private Rol.Dugum bul(double x, double y) { Rol r = rol(); if (r != null) for (Rol.Dugum d : r.agac()) { int[] p = yer(d); int b = nb / 2 + 1 + (d.dal() == 4 ? 4 : 0); if (Math.abs(x - p[0]) <= b && Math.abs(y - p[1]) <= b) return d; } return null; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean keyPressed(KeyEvent e) { if (RolIstemci.AGAC.matches(e)) { onClose(); return true; } return super.keyPressed(e); }
    @Override public boolean mouseClicked(MouseButtonEvent e, boolean c) { if (super.mouseClicked(e, c)) return true; Rol.Dugum d = bul(e.x(), e.y()); if (d == null || e.button() != InputConstants.MOUSE_BUTTON_LEFT) return false; sec = d; boolean ok = RolVeri.engel(rol(), RolVeri.al(minecraft.player).aktif(), d) == null; if (ok) { RolIstemci.gonder("ogren", d.id()); parla = System.currentTimeMillis(); parlayan = d.id(); } else minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, .6f)); return true; }
    @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float d) { extractBlurredBackground(g); g.fillGradient(0, 0, width, height, 0xc80c0e14, 0xec060709); }
    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float dt) {
        Rol r = rol(); if (r == null) { onClose(); return; } super.extractRenderState(g, mx, my, dt); var i = RolVeri.al(minecraft.player).aktif(); int a = 0xff000000 | r.renk; long n = System.currentTimeMillis();
        // sol: karakter
        g.fill(7, 7, 9 + lw, height - 50, 0xff2b2e35); g.fill(8, 8, 8 + lw, height - 51, 0xf0121419); g.fill(8, 8, 8 + lw, 10, a); RolIstemci.yazi(g, r.ad, 14, 15, 1.3f, a, -1); RolIstemci.yazi(g, "Seviye " + i.seviye(), 8 + lw - 6, 17, .85f, 0xffffffff, 1);
        float o = i.seviye() >= RolVeri.MAKS ? 1 : i.xp() / (float) RolVeri.gereken(i.seviye()); g.fill(14, 29, 2 + lw, 32, 0xff2b2e35); g.fill(14, 29, 14 + Math.round((lw - 12) * o), 32, a); RolIstemci.yazi(g, i.seviye() >= RolVeri.MAKS ? "En üst seviye" : i.xp() + " / " + RolVeri.gereken(i.seviye()) + " deneyim", 14, 35, .7f, 0xffa8adb8, -1);
        int kb = height - 50 - 27; Vitrin.ciz(g, null, 1, 9, 42, 7 + lw, kb - 2, Math.min((kb - 44) * .42f, lw * .5f), (8 + lw / 2f - mx) * .35f, 0);
        int u = (lw - 6) / 3; for (int t = 1; t <= 3; t++) { int x = 8 + (t - 1) * (u + 3), q = x + u / 2; boolean uz = mx >= x && mx < x + u && my >= kb && my < height - 28; g.fill(q - 11, kb, q + 11, kb + 21, uz ? 0xff3b3e45 : 0xff1d2026); g.item(new ItemStack(RolMod.SET[r.ordinal()][t - 1][1]), q - 8, kb + 2); if (uz) g.setComponentTooltipForNextFrame(font, List.of(Component.literal(r.setAd(t) + " seti").withStyle(s -> s.withColor(r.renk & 0xffffff)), Component.literal("§74 parça zırh + " + r.silahAd(t)), Component.literal("§7Bedel: §f" + Rol.SET_BEDEL[t]), Component.literal(i.seviye() >= Rol.SET_SEVIYE[t] ? "§aÜretilebilir" : "§cSeviye " + Rol.SET_SEVIYE[t] + " gerekli")), mx, my); }
        // ağaç
        RolIstemci.yazi(g, "YETENEK AĞACI", ax, 10, 1.3f, 0xffffffff, -1); String pu = i.puan() + " puan"; g.fill(ax + aw - font.width(pu) - 12, 7, ax + aw, 22, i.puan() > 0 ? 0xff7a5a12 : 0xff1d2026); RolIstemci.yazi(g, pu, ax + aw - 6, 11, 1, i.puan() > 0 ? 0xffffe07a : 0xffa8adb8, 1);
        g.fill(ax - 1, ay - 1, ax + aw + 1, ay + ah + 1, 0xff2b2e35); g.fillGradient(ax, ay, ax + aw, ay + ah, 0xf0151820, 0xf00d0f13); for (int q = 0; q < 60; q++) { int sx = ax + (q * 7919 % aw), sy = ay + (q * 104729 % ah); int p = (int) (40 + 40 * Math.sin(n / 700.0 + q)); g.fill(sx, sy, sx + 1, sy + 1, p << 24 | 0xffffff); }
        String[] dl = Rol.DAL.get(r); for (int q = 0; q < 3; q++) { int yy = (int) (ay + 6 + ah * (.5 + (q - 1) * .31)); RolIstemci.yazi(g, dl[q], ax + aw * 1.0f / 7 + 3, yy - nb / 2f - 11, .75f, 0xff8a8d96, -1); }
        List<Rol.Dugum> ag = r.agac(); Rol.Dugum bas = r.slot(0), nihai = r.slot(4); int[] B = yer(bas), N = yer(nihai);
        for (Rol.Dugum d : ag) { if (d.dal() > 2) continue; int[] p = yer(d); boolean ac = i.kademe(d.id()) > 0; Rol.Dugum on = null; for (Rol.Dugum e : ag) if (e.dal() == d.dal() && e.sira() == d.sira() - 1) on = e; if (on == null) { int m = (B[0] + p[0]) / 2; cizgi(g, B[0], B[1], m, B[1], ac, a, n); cizgi(g, m, B[1], m, p[1], ac, a, n); cizgi(g, m, p[1], p[0], p[1], ac, a, n); } else { int[] q = yer(on); cizgi(g, q[0], q[1], p[0], p[1], ac, a, n); } if (d.sira() == 4) { int m = (N[0] + p[0]) / 2; boolean z = ac && i.kademe(nihai.id()) > 0; cizgi(g, p[0], p[1], m, p[1], z, 0xffffc24a, n); cizgi(g, m, p[1], m, N[1], z, 0xffffc24a, n); cizgi(g, m, N[1], N[0], N[1], z, 0xffffc24a, n); } }
        Rol.Dugum uz = bul(mx, my); for (Rol.Dugum d : ag) { int[] p = yer(d); int k = i.kademe(d.id()), b = nb / 2 + (d.dal() == 4 ? 4 : 0); boolean alinir = RolVeri.engel(r, i, d) == null, aktif = d.slot() >= 0; int kc = k >= d.kademe() ? 0xffffc24a : k > 0 ? a : alinir ? 0xffe3e6ec : 0xff3b3e45; if (d == uz) kc = 0xffffffff; int X = p[0], Y = p[1];
            if (parlayan.equals(d.id()) && n - parla < 500) { float z = (n - parla) / 500f; int e = b + Math.round(z * 14); g.fill(X - e, Y - e, X + e, Y + e, (int) (120 * (1 - z)) << 24 | r.renk & 0xffffff); }
            if (alinir) { int q = (int) (50 + 40 * Math.sin(n / 250.0)); g.fill(X - b - 3, Y - b - 3, X + b + 3, Y + b + 3, q << 24 | r.renk & 0xffffff); }
            if (aktif) { g.fill(X - b + 3, Y - b - 2, X + b - 3, Y + b + 2, kc); g.fill(X - b - 2, Y - b + 3, X + b + 2, Y + b - 3, kc); g.fill(X - b, Y - b, X + b, Y + b, kc); g.fill(X - b + 2, Y - b + 2, X + b - 2, Y + b - 2, k > 0 ? 0xff2a2416 : 0xff17191e); } else { g.fill(X - b, Y - b, X + b, Y + b, kc); g.fill(X - b + 1, Y - b + 1, X + b - 1, Y + b - 1, k > 0 ? 0xff20242c : 0xff17191e); }
            float s = (2 * b - 6) / 16f; if (s > 1.4f) s = 1.4f; var z = g.pose(); z.pushMatrix(); z.translate(X - 8 * s, Y - 8 * s); z.scale(s, s); g.item(RolIstemci.simge(d.simge()), 0, 0); z.popMatrix(); g.nextStratum(); if (k == 0 && !alinir) g.fill(X - b + 1, Y - b + 1, X + b - 1, Y + b - 1, 0x9017191e);
            if (d.kademe() > 1) for (int q = 0; q < d.kademe(); q++) { int w = 5, xx = X - d.kademe() * w / 2 + q * w; g.fill(xx, Y + b + 1, xx + w - 1, Y + b + 4, q < k ? 0xffffc24a : 0xff3b3e45); } if (aktif) RolIstemci.yazi(g, RolIstemci.tus(d.slot()), X + b + 1, Y + b - 5, .75f, 0xffffffff, 1); }
        // açıklama
        if (uz != null) sec = uz; Rol.Dugum d = sec != null && ag.contains(sec) ? sec : bas; int k = i.kademe(d.id()); g.fill(ax - 1, dy - 1, ax + aw + 1, height - 7, 0xff2b2e35); g.fill(ax, dy, ax + aw, height - 8, 0xf0121419); g.item(RolIstemci.simge(d.simge()), ax + 6, dy + 6);
        RolIstemci.yazi(g, d.ad(), ax + 28, dy + 5, 1, d.dal() == 4 ? 0xffffc24a : a, -1); String t = (d.slot() >= 0 ? "Aktif · tuş " + RolIstemci.tus(d.slot()) + " · bekleme " + d.bekleme() + " sn" : "Pasif") + (d.kademe() > 1 ? " · kademe " + k + "/" + d.kademe() : ""); RolIstemci.yazi(g, t, ax + 32 + font.width(d.ad()), dy + 6, .75f, 0xffa8adb8, -1);
        int yy = dy + 16; for (FormattedCharSequence l : font.split(Component.literal(d.aciklama()), Math.round((aw - 36) / .8f))) { var p = g.pose(); p.pushMatrix(); p.translate(ax + 28, yy); p.scale(.8f, .8f); g.text(font, l, 0, 0, 0xffe3e6ec, false); p.popMatrix(); yy += 8; } String en = RolVeri.engel(r, i, d); RolIstemci.yazi(g, en == null ? "Öğrenmek için tıkla" : en, ax + aw - 6, dy + 6, .8f, en == null ? 0xff8df07f : en.equals("Tamamlandı") ? 0xffffc24a : 0xffe08a6a, 1);
    }
    private static void cizgi(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, boolean ac, int c, long n) { int a = Math.min(x0, x1), b = Math.max(x0, x1), u = Math.min(y0, y1), v = Math.max(y0, y1); g.fill(a - 1, u - 1, b + 1, v + 1, ac ? c : 0xff2f323a); if (ac) { int L = (b - a) + (v - u); if (L < 4) return; int o = (int) (n / 14 % (L + 20)); int px = x0 + (int) Math.signum(x1 - x0) * Math.min(o, b - a), py = y0 + (int) Math.signum(y1 - y0) * Math.min(o, v - u); if (o < L) g.fill(px - 1, py - 1, px + 2, py + 2, 0xffffffff); } }
}

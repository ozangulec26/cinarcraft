package com.dortlu.rol;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

/** Tuşlar, yetenek çubuğu, ekranlar ve çizimler. */
public class RolIstemci implements ClientModInitializer {
    static final KeyMapping[] TUS = new KeyMapping[5]; static KeyMapping AGAC; static final long[] BITIS = new long[5]; static final int[] TOPLAM = {1, 1, 1, 1, 1}; private static long atla; private static int atlaSv; private static int bekleyen = -1; private static boolean ayar;
    @Override public void onInitializeClient() {
        ZirhCiz.kaydet();
        for (Yoldas.Tur t : Yoldas.Tur.values()) EntityRendererRegistry.register(t.tip, c -> new SekilCiz<Yoldas>(c, t.id, t.en * .6f, t == Yoldas.Tur.KEMIKDEV ? 1.5f : t == Yoldas.Tur.MUHAFIZ ? 1.04f : t == Yoldas.Tur.PERI ? .8f : .94f, t == Yoldas.Tur.PERI, false, t == Yoldas.Tur.KEMIKDEV));
        var k = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("modsoforosbular", "rol")); int[] h = {InputConstants.KEY_Z, InputConstants.KEY_X, InputConstants.KEY_C, InputConstants.KEY_V, InputConstants.KEY_R};
        for (int i = 0; i < 5; i++) TUS[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.modsoforosbular.guc" + (i + 1), h[i], k)); AGAC = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.modsoforosbular.agac", InputConstants.KEY_P, k));
        ClientPlayNetworking.registerGlobalReceiver(RolPaket.Durum.TYPE, (q, c) -> { if (q.slot() == -1) bekleyen = 5; else if (q.slot() == -2) { atla = System.currentTimeMillis(); atlaSv = q.kalan(); } else if (q.slot() < 5) { TOPLAM[q.slot()] = Math.max(1, q.toplam()); BITIS[q.slot()] = System.currentTimeMillis() + q.kalan() * 50L; } });
        ClientPlayConnectionEvents.DISCONNECT.register((a, b) -> { java.util.Arrays.fill(BITIS, 0); bekleyen = -1; });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (!ayar) { ayar = true; bos("iris.keybind.reload", InputConstants.KEY_R); bos("key.socialInteractions", InputConstants.KEY_P); KeyMapping.resetMapping(); }
            if (mc.player == null) return; if (bekleyen > 0 && mc.gui.screen() == null && !cinarmenu.Giris.aktif() && --bekleyen == 0) { bekleyen = -1; mc.gui.setScreen(new RolEkrani()); }
            for (int i = 0; i < 5; i++) while (TUS[i].consumeClick()) if (RolVeri.rol(mc.player) != null) gonder("guc", "" + i); while (AGAC.consumeClick()) ac(mc);
        });
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Identifier.fromNamespaceAndPath("modsoforosbular", "rol"), (g, d) -> hud(g));
        ScreenEvents.AFTER_INIT.register((mc, s, w, y) -> { if (s instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen) Screens.getWidgets(s).add(new cinarmenu.Dugme(w / 2 - 88, y / 2 + 86, 176, 18, "Rol ve Yetenek Ağacı (P)", 0, -1, () -> ac(mc))); });
    }
    private static void bos(String ad, int tus) { KeyMapping k = KeyMapping.get(ad); if (k != null && k.matches(new net.minecraft.client.input.KeyEvent(tus, 0, 0))) k.setKey(InputConstants.UNKNOWN); }
    static void ac(Minecraft mc) { mc.gui.setScreen(RolVeri.rol(mc.player) == null ? new RolEkrani() : new AgacEkrani()); }
    static void gonder(String a, String b) { if (ClientPlayNetworking.canSend(RolPaket.Istek.TYPE)) ClientPlayNetworking.send(new RolPaket.Istek(a, b)); }
    static ItemStack simge(String ad) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.withDefaultNamespace(ad))); }
    static String tus(int i) { String s = TUS[i].getTranslatedKeyMessage().getString(); return s.length() > 3 ? s.substring(0, 3) : s.toUpperCase(java.util.Locale.of("tr")); }
    static void yazi(GuiGraphicsExtractor g, String s, float x, float y, float k, int c, int hiza) { Font f = Minecraft.getInstance().font; var p = g.pose(); p.pushMatrix(); p.translate(x - (hiza == 0 ? f.width(s) * k / 2 : hiza > 0 ? f.width(s) * k : 0), y); p.scale(k, k); g.text(f, s, 0, 0, c, true); p.popMatrix(); }
    private static void hud(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance(); Player p = mc.player; Rol r = p == null || p.isSpectator() ? null : RolVeri.rol(p); if (r == null) return; var i = RolVeri.al(p).aktif(); int b = 20, x = g.guiWidth() - b - 5, y = g.guiHeight() - 5 * (b + 2) - 16; long n = System.currentTimeMillis();
        for (int s = 0; s < 5; s++) {
            Rol.Dugum d = r.slot(s); boolean var = i.kademe(d.id()) > 0; int yy = y + s * (b + 2); boolean ulti = s == 4; g.fill(x - 1, yy - 1, x + b + 1, yy + b + 1, var ? ulti ? 0xffffc24a : r.renk : 0xff2b2e35); g.fill(x, yy, x + b, yy + b, 0xd0101216); var it = simge(d.simge()); g.item(it, x + 2, yy + 2);
            if (!var) { g.nextStratum(); g.fill(x, yy, x + b, yy + b, 0xb0101216); continue; } long kal = BITIS[s] - n; g.nextStratum(); if (kal > 0) { float o = Math.min(1, kal / (TOPLAM[s] * 50f)); g.fill(x, yy + b - Math.round(b * o), x + b, yy + b, 0xb0060709); yazi(g, "" + (kal + 999) / 1000, x + b / 2f, yy + 6, 1, 0xffffffff, 0); } yazi(g, tus(s), x - 4, yy + 6, .8f, kal > 0 ? 0xff8a8d96 : 0xffffffff, 1);
        }
        int yy = y + 5 * (b + 2) + 1; float o = i.seviye() >= RolVeri.MAKS ? 1 : i.xp() / (float) RolVeri.gereken(i.seviye()); yazi(g, r.ad + " " + i.seviye(), x + b, yy, .8f, 0xffffffff, 1); g.fill(x - 30, yy + 8, x + b, yy + 10, 0xff101216); g.fill(x - 30, yy + 8, x - 30 + Math.round((b + 30) * o), yy + 10, r.renk); if (i.puan() > 0 && r.agac().stream().anyMatch(q -> RolVeri.engel(r, i, q) == null) && (n / 600) % 2 == 0) yazi(g, "P: +" + i.puan() + " puan", x + b, y - 11, .8f, 0xffffe07a, 1);
        long a = n - atla; if (a < 3500) { int al = a < 200 ? (int) (a * 255 / 200) : a > 2800 ? (int) Math.max(8, 255 - (a - 2800) * 255 / 700) : 255; al = Math.max(8, al); float k = 2 + (a < 250 ? (250 - a) / 250f : 0); yazi(g, "SEVİYE " + atlaSv, g.guiWidth() / 2f, g.guiHeight() * .24f, k, al << 24 | r.renk & 0xffffff, 0); yazi(g, "Yeni yetenek puanı: " + AGAC.getTranslatedKeyMessage().getString().toUpperCase() + " tuşuna bas", g.guiWidth() / 2f, g.guiHeight() * .24f + 21, .9f, al << 24 | 0xffffff, 0); }
    }
}

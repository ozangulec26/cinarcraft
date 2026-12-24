package com.dortlu.takim;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
/** Taraf seçme ekranının istemci tarafı. */
public class TarafIstemci implements ClientModInitializer {
    private static final TakimPaket.Durum BOS = new TakimPaket.Durum("", "", "", "", false); static TakimPaket.Durum durum = BOS; private static boolean ac;
    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(TakimPaket.Durum.TYPE, (p, c) -> { durum = p; if (p.ac()) ac = true; });
        ClientPlayConnectionEvents.DISCONNECT.register((a, b) -> { durum = BOS; ac = false; });
        var tur = net.minecraft.client.KeyMapping.Category.register(net.minecraft.resources.Identifier.parse("modsoforosbular:kisayollar"));
        var menu = net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper.registerKeyMapping(new net.minecraft.client.KeyMapping("key.modsoforosbular.manhunt", com.mojang.blaze3d.platform.InputConstants.Type.KEYBOARD, com.mojang.blaze3d.platform.InputConstants.KEY_M, tur));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (menu.consumeClick()) menu(mc); if (ac && mc.player != null && mc.gui.screen() == null && !cinarmenu.Giris.aktif()) { ac = false; mc.gui.setScreen(new TarafEkrani()); } });
        ScreenEvents.AFTER_INIT.register((mc, s, w, y) -> { if (s instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen) Screens.getWidgets(s).add(new cinarmenu.Dugme(w / 2 - 88, y / 2 + 86, 176, 18, "Tarafını Seç", 0, -1, () -> { s.onClose(); gonder("ac"); })); });
    }
    /** M: oyun menüsü; ölüyken (izleyici) taraf ekranı */
    static void menu(Minecraft mc) { if (mc.player == null) return; if (mc.player.isSpectator()) gonder("ac"); else mc.player.connection.sendCommand("manhunt"); }
    static void gonder(String s) { if (ClientPlayNetworking.canSend(TakimPaket.Sec.TYPE)) ClientPlayNetworking.send(new TakimPaket.Sec(s)); }
    static String uyeler(Taraf t) { return switch (t) { case SALDIRAN -> durum.saldiran(); case OLU -> durum.olu(); case KACAN -> durum.kacan(); }; }
    static int sayi(Taraf t) { String s = uyeler(t); return s.isEmpty() ? 0 : s.split(",").length; }
    static void yazi(GuiGraphicsExtractor g, String s, float x, float y, float k, int c, int hiza) { Font f = Minecraft.getInstance().font; var p = g.pose(); p.pushMatrix(); p.translate(x - (hiza == 0 ? f.width(s) * k / 2 : hiza > 0 ? f.width(s) * k : 0), y); p.scale(k, k); g.text(f, s, 0, 0, c, true); p.popMatrix(); }
}

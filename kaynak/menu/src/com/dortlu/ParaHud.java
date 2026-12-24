package com.dortlu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/** İstemci: parayı XP barının hemen üstüne, normal küçük yazıyla çizer. */
public class ParaHud implements ClientModInitializer {
    static volatile String metin = null;
    static volatile long zaman = 0;

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(ParaPayload.TYPE, (p, ctx) -> { metin = p.metin(); zaman = System.currentTimeMillis(); });
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Identifier.fromNamespaceAndPath("modsoforosbular", "para_hud"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            String m = metin;
            if (m == null || mc.player == null || System.currentTimeMillis() - zaman > 3000) return;
            int w = mc.font.width(m);
            int x = g.guiWidth() / 2 - w / 2;
            int y;
            if (cinarmenu.Zindan.acik()) { g.text(mc.font, m, x, g.guiHeight() - 76, 0xFFFFFFFF, true); return; }
            if (mc.player.isCreative() || mc.player.isSpectator()) {
                y = g.guiHeight() - 22 - 11;            // hotbar'ın hemen üstü (yaratıcıda XP/can barı yok)
            } else {
                y = g.guiHeight() - 39 - 11;            // can barının üstü
                if (mc.player.getArmorValue() > 0) y -= 10; // zırh satırı varsa onun üstü
            }
            g.text(mc.font, m, x, y, 0xFFFFFFFF, true);
        });
    }
}

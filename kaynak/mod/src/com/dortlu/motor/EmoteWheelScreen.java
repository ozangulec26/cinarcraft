package com.dortlu.motor;

import com.dortlu.emote.EmotePlayback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Text-only selection for the CraftRise BOBJ dance clips. */
public final class EmoteWheelScreen extends Screen {
    static final String[] DANCES = {"boneless", "dab", "default", "disco_fever", "electro_shuffle", "floss", "free_flow", "fresh", "gangnam_style", "get_funky", "hype", "orange_justice", "shimmer", "squat_kick", "star_power", "take_the_l"};
    static final String[] SOUNDS = {"boneless", "dab", "default", "disco_fever", "electro_shuffle", "floss", "free_flow", "fresh", "gangnamstyle", "get_funky", "hype", "orangejustice", "shimmer", "squat_kick", "star_power", "takethel"};
    private final KeyMapping key;
    private int hovered = -1;
    private final long opened = System.nanoTime();

    EmoteWheelScreen(KeyMapping key) {
        super(Component.literal("Emote"));
        this.key = key;
    }

    @Override public boolean isPauseScreen() { return false; }

    private int pick(double mx, double my) {
        for (int slot = 0; slot < DANCES.length; slot++) {
            int x = width / 2 + (slot % 2 == 0 ? -100 : 100);
            int y = height / 2 + (slot / 2 - 4) * 24 + 12;
            if (Math.abs(mx - x) <= 85 && Math.abs(my - y) <= 11) return slot;
        }
        return -1;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
        hovered = pick(mx, my);
        for (int slot = 0; slot < DANCES.length; slot++) {
            int x = width / 2 + (slot % 2 == 0 ? -100 : 100);
            int y = height / 2 + (slot / 2 - 4) * 24 + 12;
            g.centeredText(font, DANCES[slot].replace('_', ' '), x, y - 4,
                    slot == hovered ? 0xFFFFFF55 : 0xFFFFFFFF);
        }
    }

    private void play() {
        Minecraft mc = Minecraft.getInstance();
        int i = hovered;
        onClose();
        if (i >= 0 && mc.player != null) EmotePlayback.play(i);
        else EmotePlayback.stop();
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        hovered = pick(e.x(), e.y());
        play();
        return true;
    }

    @Override public boolean keyReleased(KeyEvent e) {
        if (key.matches(e)) {
            // basılı tutup bırakınca üstündeki emote oynar; kısa basışta liste açık kalır
            if (hovered >= 0) play(); else if (System.nanoTime() - opened > 300_000_000L) onClose();
            return true;
        }
        return super.keyReleased(e);
    }
}

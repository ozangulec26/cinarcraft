package com.dortlu.emote;
import com.runefist.isocraft.camera.IsoCamera;
import java.lang.reflect.Field;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
/** İzometrik kamerayla konuşur: açık mı, kapat/aç, kamera değişimini F5 sanmasın. */
final class IsoKopru {
    private static final boolean VAR = FabricLoader.getInstance().isModLoaded("isocraft");
    private static Field son;
    private IsoKopru() {}
    private static final class Iso {
        static boolean enabled() { var c = IsoCamera.controller(); return c != null && c.isEnabled(); }
        static void enable(boolean on) { var c = IsoCamera.controller(); if (c != null) c.setEnabled(on); }
    }
    static boolean enabled() { return VAR && Iso.enabled(); }
    static void enable(boolean on) { if (VAR) Iso.enable(on); }
    static void sync() {
        if (!VAR) return;
        try {
            if (son == null) { son = Class.forName("com.runefist.isocraft.client.IsocraftClient").getDeclaredField("cinar$lastCam"); son.setAccessible(true); }
            son.set(null, Minecraft.getInstance().options.getCameraType());
        } catch (ReflectiveOperationException e) { org.slf4j.LoggerFactory.getLogger("cinarmenu").warn("Kamera eşitlenemedi: {}", e.toString()); }
    }
}

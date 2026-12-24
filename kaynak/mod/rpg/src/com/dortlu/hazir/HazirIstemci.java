package com.dortlu.hazir;

import com.dortlu.gorunum.GorunumEkrani;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** "Özelleştir" ekranına hazır skin / pelerin kutucukları ve Görünüm / Karakter Editörü düğmeleri ekler. */
public class HazirIstemci {
    public static final String[] PELERIN = {"Kral", "Gece", "Ateş", "Buz", "Orman", "Okyanus", "Gökkuşağı", "Altın", "Ejderha", "Galaksi", "Türk Bayrağı", "Satranç"};
    static final Identifier[] SKIN_TEX = new Identifier[Tarif.HEPSI.size()];
    static final Identifier[] PELERIN_TEX = new Identifier[PELERIN.length];
    static boolean hazir = false;

    static String dosyaAdi(String ad) {
        return ad.toLowerCase(java.util.Locale.ROOT).replace("ş", "s").replace("ı", "i").replace("ğ", "g").replace("ü", "u").replace("ö", "o").replace("ç", "c").replace("i̇", "i").replace(" ", "_");
    }

    /** Dokuyu (yeniden) kaydet. */
    public static void dokuKaydet(Identifier id, byte[] png) {
        try {
            NativeImage img = NativeImage.read(png);
            Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, img));
        } catch (Exception e) { e.printStackTrace(); }
    }

    static void dokulariHazirla() {
        if (hazir) return;
        hazir = true;
        for (int i = 0; i < Tarif.HEPSI.size(); i++) {
            SKIN_TEX[i] = Identifier.fromNamespaceAndPath("modsoforosbular", "hazir/skin_" + i);
            dokuKaydet(SKIN_TEX[i], SkinUretici.png(SkinUretici.uret(Tarif.HEPSI.get(i), i * 7L + 1), 64, 64));
        }
        for (int i = 0; i < PELERIN.length; i++)
            PELERIN_TEX[i] = Identifier.fromNamespaceAndPath("modsoforosbular", "textures/pelerin/" + dosyaAdi(PELERIN[i]) + ".png");
    }

    // ---------- uygula (mevcut skin sistemine) ----------
    public static String skinUygula(byte[] png) { return dosyaUygula(png, false); }

    static String dosyaUygula(byte[] png, boolean pelerin) {
        try {
            Path gecici = Files.createTempFile("orosbular_", ".png");
            Files.write(gecici, png);
            String sonuc = com.dortlu.Skins.importImage(gecici, pelerin);
            Files.deleteIfExists(gecici);
            com.dortlu.Skins.changed();
            com.dortlu.Skins.sendMine();
            return sonuc;
        } catch (Exception e) { return "Hata: " + e.getMessage(); }
    }

    static byte[] kaynakOku(Identifier id) {
        try (var in = Minecraft.getInstance().getResourceManager().open(id)) { return in.readAllBytes(); }
        catch (Exception e) { return null; }
    }

    // ---------- kutucuk ----------
    static class Kutucuk extends AbstractWidget {
        final Identifier tex; final boolean pelerin; final Runnable tik;
        Kutucuk(int w, int h, Identifier tex, boolean pelerin, String ad, Runnable tik) {
            super(0, 0, w, h, Component.literal(ad));
            this.tex = tex; this.pelerin = pelerin; this.tik = tik;
            setTooltip(Tooltip.create(Component.literal(ad)));
        }
        @Override protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mx, int my, float d) {
            int x = getX(), y = getY();
            g.fill(x, y, x + width, y + height, isHovered() ? 0xC0FFFFFF : 0x90000000);
            g.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xC0202028);
            if (pelerin) {
                g.blit(RenderPipelines.GUI_TEXTURED, tex, x + 2, y + 2, 1, 1, width - 4, height - 4, 10, 16, 64, 32);
            } else {
                int s = (width - 4) / 8; // ölçek: kafa 8px → 8*s
                int bx = x + (width - 8 * s) / 2, by = y + 2;
                g.blit(RenderPipelines.GUI_TEXTURED, tex, bx, by, 8, 8, 8 * s, 8 * s, 8, 8, 64, 64);
                g.blit(RenderPipelines.GUI_TEXTURED, tex, bx, by, 40, 8, 8 * s, 8 * s, 8, 8, 64, 64);
                int gy = by + 8 * s, gh = Math.min(height - 4 - 8 * s, 12 * s);
                g.blit(RenderPipelines.GUI_TEXTURED, tex, bx, gy, 20, 20, 8 * s, gh, 8, gh / s, 64, 64);
                g.blit(RenderPipelines.GUI_TEXTURED, tex, bx, gy, 20, 36, 8 * s, gh, 8, gh / s, 64, 64);
            }
        }
        @Override public void onClick(MouseButtonEvent e, boolean cift) { tik.run(); }
        @Override protected void updateWidgetNarration(NarrationElementOutput n) {}
    }

    static final class Isaret {} // eklediklerimizi tanımak için
    static final Object ISARET = new Isaret();

    static List<AbstractWidget> bizimkiler(Screen s) {
        List<AbstractWidget> l = new ArrayList<>();
        for (AbstractWidget w : Screens.getWidgets(s)) if (w instanceof Kutucuk || DUGMELER.contains(w)) l.add(w);
        return l;
    }

    static final java.util.Set<AbstractWidget> DUGMELER = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
    static Button dugme(String yazi, Button.OnPress p) { Button b = Button.builder(Component.literal(yazi), p).bounds(0, 0, 10, 20).build(); DUGMELER.add(b); return b; }

    static AbstractWidget bul(Screen s, String parca) {
        for (AbstractWidget w : Screens.getWidgets(s)) if (!(w instanceof Kutucuk) && !DUGMELER.contains(w) && w.getMessage().getString().contains(parca)) return w;
        return null;
    }

    public static void kaydet() {
        ScreenEvents.AFTER_INIT.register((mc, ekran, w, h) -> {
            if (!(ekran instanceof com.dortlu.SkinScreen)) return;
            dokulariHazirla();
            ScreenEvents.afterTick(ekran).register(HazirIstemci::duzenle);
            duzenle(ekran);
        });
    }

    static boolean SKIN_DUGMESI(AbstractWidget w) { return DUGMELER.contains(w) && w.getMessage().getString().startsWith("Karakterini"); }

    static void mcaEditorAc() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) { return; }
        java.util.UUID u = mc.player.getUUID();
    }

    /** Her tikte: hangi sekme açık, bizim widget'lar yerinde mi? */
    static void duzenle(Screen ekran) {
        Minecraft mc = Minecraft.getInstance();
        List<AbstractWidget> var = bizimkiler(ekran);
        if (var.isEmpty()) {
            List<AbstractWidget> liste = Screens.getWidgets(ekran);
            for (int i = 0; i < PELERIN.length; i++) {
                final int n = i;
                liste.add(new Kutucuk(20, 32, PELERIN_TEX[i], true, PELERIN[i] + " pelerini (tıkla: tak)", () -> {
                    byte[] b = kaynakOku(PELERIN_TEX[n]);
                    String s = b == null ? "dosya bulunamadı" : dosyaUygula(b, true);
                    if (mc.player != null) mc.player.sendSystemMessage(Component.literal("Pelerin: " + PELERIN[n] + " — " + (s == null ? "takıldı, herkes görüyor!" : s)));
                }));
            }
            liste.add(dugme("Aksesuarlar", b -> mc.setScreenAndShow(new GorunumEkrani(ekran))));
            var = bizimkiler(ekran);
        }
        AbstractWidget etiket64 = bul(ekran, "64x64"), etiket32 = bul(ekran, "64x32"), geri = bul(ekran, "Geri");
        boolean skinSekme = etiket64 != null, pelerinSekme = !skinSekme && etiket32 != null;
        AbstractWidget ciz = bul(ekran, "Çiz"), sil = bul(ekran, "Sil");
        // Skin ekleme (Çiz / Yükle / Sil / Model) açık kalır: ana menüde de çalışır.
        int x0 = ciz != null ? ciz.getX() : ekran.width / 2 - 60;
        int sagKenar = sil != null ? sil.getX() + sil.getWidth() : Math.min(ekran.width - 8, x0 + 300);
        int alanGen = Math.max(200, sagKenar - x0);
        int y0 = pelerinSekme ? etiket32.getY() + 14 : (ciz != null ? ciz.getY() : ekran.height / 2);
        int pl = 0;
        for (AbstractWidget w : var) {
            if (w instanceof Kutucuk k) {
                k.visible = pelerinSekme;
                int ps = Math.max(1, Math.min(12, alanGen / 22));
                k.setPosition(x0 + (pl % ps) * 22, y0 + (pl / ps) * 34); pl++;
            } else if (SKIN_DUGMESI(w) && w instanceof Button b) {
                b.visible = skinSekme;
                boolean dunyada = mc.player != null && mc.level != null;
                b.active = dunyada;
                b.setMessage(Component.literal(dunyada ? "Karakterini Oluştur (cinsiyet, saç, kıyafet, beden)" : "Karakterini Oluştur (oyun içinde açılır)"));
                b.setWidth(sagKenar - x0); b.setHeight(20);
                int altY = etiket64 != null ? etiket64.getY() + 14 : y0 + 60;
                b.setPosition(x0, altY);
            } else if (w instanceof Button b) { // Aksesuarlar: Geri'nin sağında, ekrandan taşmadan
                int gx = geri != null ? geri.getX() + geri.getWidth() + 6 : ekran.width - 160;
                int gy = geri != null ? geri.getY() : ekran.height - 28;
                b.setWidth(Math.max(80, Math.min(150, ekran.width - gx - 8)));
                b.setPosition(gx, gy);
            }
        }
    }
}

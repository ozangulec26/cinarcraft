package com.dortlu.gorunum;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** İstemci: ayarları dosyada tutar, sunucuya gönderir, herkesinkini çizer. */
public class GorunumIstemci implements ClientModInitializer {
    public static final Map<UUID, Ayar> AYARLAR = new ConcurrentHashMap<>();
    public static Ayar KENDI = new Ayar();
    public static Ayar ONIZLEME = null; // ana menü önizlemesi için (şimdilik kullanılmıyor)

    static Path dosya() { return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("dortlu_gorunum.txt"); }

    static void yukle() {
        try { KENDI = Ayar.oku(Files.readString(dosya(), StandardCharsets.UTF_8)); } catch (Exception e) { KENDI = new Ayar(); }
        // Vücut/saç/göz artık MCA editöründe: eski ayarları sıfırla, sadece aksesuarlar kalsın
        KENDI.gogus = 0; KENDI.sacStil = 0; KENDI.gozRenk = -1; KENDI.boy = 100; KENDI.kilo = 100;
    }

    public static void kaydetVeGonder() {
        try { Files.createDirectories(dosya().getParent()); Files.writeString(dosya(), KENDI.yaz(), StandardCharsets.UTF_8); } catch (Exception ignored) {}
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            AYARLAR.put(mc.player.getUUID(), Ayar.oku(KENDI.yaz())); // anında kendimizde görünsün
            if (ClientPlayNetworking.canSend(GorunumPayload.TYPE)) ClientPlayNetworking.send(new GorunumPayload("", KENDI.yaz()));
        }
    }

    @Override
    public void onInitializeClient() {
        yukle();
        ClientPlayNetworking.registerGlobalReceiver(GorunumPayload.TYPE, (p, ctx) -> {
            try { AYARLAR.put(UUID.fromString(p.uuid()), Ayar.oku(p.ayar())); } catch (Exception ignored) {}
        });
        ClientPlayNetworking.registerGlobalReceiver(EkranAcPayload.TYPE, (p, ctx) -> ctx.client().setScreenAndShow(new com.dortlu.SkinScreen(null)));
        ClientPlayConnectionEvents.JOIN.register((h, sender, mc) -> mc.execute(GorunumIstemci::kaydetVeGonder));
        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> AYARLAR.clear());

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(Efektler::tik);
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof AvatarRenderer<?> ar) helper.register(new GorunumKatman((AvatarRenderer) ar));
        });
    }
}

package com.dortlu;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import org.slf4j.*;
import java.util.function.Consumer;
/** RPG sürümünün arayüz çekirdeği: skin ve arkadaş ekranları, dünyayı paylaşma. */
public class DortluMod implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("modsoforosbular");
    public static volatile String myAddress; private static volatile int openedPort = -1; public static volatile Consumer<String> statusSink = s -> { };
    @Override public void onInitializeClient() {
        DortluConfig.get(); InviteNet.startListener(); Skins.init(); LanWatcher.start();
        ScreenEvents.AFTER_INIT.register((mc, s, w, h) -> { if (!(s instanceof TitleScreen)) return; var l = Screens.getWidgets(s);
            l.add(Button.builder(Component.literal("✎"), b -> mc.gui.setScreen(new SkinScreen(s))).bounds(0, 0, 20, 20).build()); l.add(Button.builder(Component.literal("☺"), b -> mc.gui.setScreen(new FriendsScreen(s))).bounds(0, 0, 20, 20).build()); });
        ServerPlayConnectionEvents.JOIN.register((h, g, srv) -> { String ad = h.player.getGameProfile().name(); if (!ad.equalsIgnoreCase(Minecraft.getInstance().getUser().getName()) && !DortluConfig.get().isAllowed(ad)) h.disconnect(Component.literal("Bu dünyaya sadece arkadaş listesindekiler girebilir.")); });
        ServerLifecycleEvents.SERVER_STOPPING.register(srv -> { myAddress = null; int p = openedPort; openedPort = -1; if (p > 0) new Thread(() -> Upnp.closePort(p), "cinar-upnp-kapat").start(); });
    }
    public static void openWorld(Minecraft mc, int port, Consumer<String> d) {
        var s = mc.getSingleplayerServer(); if (s == null) { d.accept("Önce kendi tek oyunculu dünyana gir."); return; } if (s.isPublished()) { d.accept("Dünya zaten açık: " + myAddress); return; }
        statusSink = d; if (!s.publishServer(MinecraftServer.MultiplayerScope.LAN, false, port)) d.accept("Dünya açılamadı (port " + port + ").");
    }
    public static void onPublished(int port) {
        Minecraft mc = Minecraft.getInstance(); statusSink.accept("Dünya açıldı. Aynı ağdakiler listede görecek; modemde port açılıyor...");
        new Thread(() -> { boolean ok = Upnp.discover() && Upnp.openPort(port); String ip = ok ? Upnp.externalIp() : null; if (ok) openedPort = port; if (ip == null) ip = Upnp.publicIpFallback(); String son = ip;
            mc.execute(() -> { if (son != null) myAddress = son + ":" + port; statusSink.accept(son == null ? "Dış IP bulunamadı (aynı ağdakiler yine de girebilir)." : ok ? "Adresin: " + myAddress : "Adresin: " + myAddress + " • " + port + " portunu modemden açman gerekebilir."); }); }, "cinar-upnp").start();
    }
}

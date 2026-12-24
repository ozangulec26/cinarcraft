package com.dortlu.takim;
import com.dortlu.*;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import java.lang.reflect.Field;
import java.util.*;
/** Manhunt'ın karakter ekranı: Saldıran, Ölü, Kaçan. */
public class TakimSecim implements ModInitializer {
    private static final int LIMIT = 3; private static final Map<UUID, Integer> BEKLE = new HashMap<>(); private static final Map<UUID, Yer> ONCEKI = new HashMap<>(); private static Field calisan;
    private record Yer(ServerLevel l, Vec3 v) { }
    @Override public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(TakimPaket.Sec.TYPE, TakimPaket.Sec.CODEC); PayloadTypeRegistry.clientboundPlay().register(TakimPaket.Durum.TYPE, TakimPaket.Durum.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(TakimPaket.Sec.TYPE, (p, c) -> { if (p.taraf().equals("ac")) gonder(c.player(), true); else sec(c.player(), p.taraf()); });
        ServerPlayConnectionEvents.JOIN.register((h, s, srv) -> { if (taraf(h.player).isEmpty()) BEKLE.put(h.player.getUUID(), 50); });
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (!BEKLE.isEmpty()) BEKLE.entrySet().removeIf(e -> { if (e.getValue() > 0) { e.setValue(e.getValue() - 1); return false; } ServerPlayer p = s.getPlayerList().getPlayer(e.getKey()); if (p != null) gonder(p, true); return true; }); });
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> { BEKLE.clear(); ONCEKI.clear(); });
        CommandRegistrationCallback.EVENT.register((d, r, e) -> d.register(Commands.literal("taraf").executes(c -> { gonder(c.getSource().getPlayerOrException(), true); return 1; })));
    }
    static boolean oyunda() { try { if (calisan == null) { calisan = Manhunt.class.getDeclaredField("running"); calisan.setAccessible(true); } return calisan.getBoolean(null); } catch (ReflectiveOperationException e) { return false; } }
    static String taraf(ServerPlayer p) { UUID u = p.getUUID(); return p.isSpectator() ? "olu" : ManhuntMenu.avcilar().contains(u) ? "saldiran" : ManhuntMenu.kacanlar().contains(u) ? "kacan" : ""; }
    static void gonder(ServerPlayer p, boolean ac) {
        if (!ServerPlayNetworking.canSend(p, TakimPaket.Durum.TYPE)) return; StringJoiner a = new StringJoiner(","), o = new StringJoiner(","), k = new StringJoiner(",");
        for (ServerPlayer q : p.level().getServer().getPlayerList().getPlayers()) { String ad = q.getName().getString(); switch (taraf(q)) { case "saldiran" -> a.add(ad); case "kacan" -> k.add(ad); case "olu" -> o.add(ad); default -> { } } }
        ServerPlayNetworking.send(p, new TakimPaket.Durum(taraf(p), a.toString(), o.toString(), k.toString(), ac));
    }
    private static void uyar(ServerPlayer p, String s) { p.sendSystemMessage(Component.literal(s).withStyle(ChatFormatting.RED), false); }
    static void sec(ServerPlayer p, String t) {
        String eski = taraf(p); if (t.equals(eski) || !List.of("saldiran", "olu", "kacan").contains(t)) return; UUID u = p.getUUID(); MinecraftServer s = p.level().getServer();
        if (oyunda() && !eski.isEmpty()) { uyar(p, "Oyun sürerken taraf değiştirilemez."); return; }
        if (t.equals("kacan") && ManhuntMenu.kacanlar().size() >= LIMIT) { uyar(p, "Kaçan takımı dolu! (" + LIMIT + "/" + LIMIT + ")"); return; }
        ManhuntMenu.avcilar().remove(u); ManhuntMenu.kacanlar().remove(u);
        if (t.equals("olu")) { ONCEKI.put(u, new Yer(p.level(), p.position())); p.setGameMode(GameType.SPECTATOR); }
        else { if (p.isSpectator()) { Yer y = ONCEKI.remove(u); if (y != null && y.l == p.level()) p.teleportTo(y.v.x, y.v.y, y.v.z); p.setGameMode(GameType.SURVIVAL); } (t.equals("saldiran") ? ManhuntMenu.avcilar() : ManhuntMenu.kacanlar()).add(u); }
        s.getPlayerList().broadcastSystemMessage(Component.literal(p.getName().getString() + " → " + (t.equals("saldiran") ? "SALDIRAN" : t.equals("kacan") ? "KAÇAN" : "ÖLÜ")).withStyle(t.equals("saldiran") ? ChatFormatting.RED : t.equals("kacan") ? ChatFormatting.GREEN : ChatFormatting.AQUA), false);
        p.level().playSound(null, p.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 1, 1.2f); for (ServerPlayer q : s.getPlayerList().getPlayers()) gonder(q, false);
    }
}

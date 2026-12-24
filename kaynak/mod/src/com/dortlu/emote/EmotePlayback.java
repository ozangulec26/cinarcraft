package com.dortlu.emote;

import com.dortlu.content.ModContent;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.EntityBoundSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Client emotes keyed by player identity; only the local player controls the camera. */
public final class EmotePlayback {
    private static final String[] DANCES = {"boneless", "dab", "default", "disco_fever", "electro_shuffle", "floss", "free_flow", "fresh", "gangnam_style", "get_funky", "hype", "orange_justice", "shimmer", "squat_kick", "star_power", "take_the_l"};
    private static final String[] SOUNDS = {"boneless", "dab", "default", "disco_fever", "electro_shuffle", "floss", "free_flow", "fresh", "gangnamstyle", "get_funky", "hype", "orangejustice", "shimmer", "squat_kick", "star_power", "takethel"};
    private record Playing(BobjAnimations.Clip clip, int entityId, Object level, Vec3 origin, long started, SoundInstance sound, boolean[] heard) {}
    private static final Map<UUID, Playing> active = new HashMap<>();
    private static Map<String, BobjAnimations.Clip> clips;
    private static long ticks;
    private static CameraType previousCamera;
    private static boolean isoBefore;
    private EmotePlayback() {}

    /** Dans boyunca kamera hep önde: izometrik kamera araya girmez. */
    private static void front(Minecraft mc) {
        if (IsoKopru.enabled()) IsoKopru.enable(false);
        if (mc.options.getCameraType() != CameraType.THIRD_PERSON_FRONT) mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        IsoKopru.sync();
    }
    /** Dans bitince eski kameraya döner; bu dönüş F5 sayılmaz. */
    private static void restore(Minecraft mc) {
        if (previousCamera == null) return;
        mc.options.setCameraType(isoBefore ? CameraType.FIRST_PERSON : previousCamera);
        previousCamera = null;
        if (isoBefore) { isoBefore = false; IsoKopru.enable(true); }
        IsoKopru.sync();
    }

    private static void load() {
        if (clips != null) return;
        try (InputStream in = EmotePlayback.class.getResourceAsStream("/assets/modsoforosbular/emotes/animasyonlar/emoticons/models/entity/actions.bobj")) {
            if (in == null) throw new IllegalStateException("Missing actions.bobj");
            clips = BobjAnimations.read(in);
        } catch (Exception ex) { throw new IllegalStateException("Could not read CraftRise BOBJ emotes", ex); }
    }

    public static void tick() {
        ticks++;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) { clear(); return; }
        for (UUID id : new java.util.ArrayList<>(active.keySet())) {
            Playing state = active.get(id);
            Entity entity = mc.level.getEntity(state.entityId());
            boolean playing = mc.getSoundManager().isActive(state.sound());
            if (playing) state.heard()[0] = true;
            if (entity == null || !entity.getUUID().equals(id) || state.level() != mc.level || !entity.isAlive() ||
                entity.isPassenger() || entity.position().distanceToSqr(state.origin()) > 0.02 ||
                ticks - state.started() > 20 * 120 ||
                (!playing && ticks - state.started() > (state.heard()[0] ? 5 : 300))) {
                if (id.equals(mc.player.getUUID())) stop(); else remove(id);
            }
        }
        if (previousCamera != null && active.containsKey(mc.player.getUUID())) front(mc);
    }

    public static void play(int dance) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || dance < 0 || dance >= DANCES.length) return;
        remove(mc.player.getUUID());
        if (previousCamera == null) { previousCamera = mc.options.getCameraType(); isoBefore = false; }
        if (IsoKopru.enabled()) { isoBefore = true; IsoKopru.enable(false); }
        front(mc);
        start(mc.player, dance, true);
        if (ClientPlayNetworking.canSend(EmoteSignal.TYPE))
            ClientPlayNetworking.send(new EmoteSignal(mc.player.getUUID(), dance));
    }

    public static void receive(EmoteSignal signal) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || signal.player().equals(mc.player.getUUID())) return;
        remove(signal.player());
        if (signal.dance() < 0 || signal.dance() >= DANCES.length) return;
        for (net.minecraft.world.entity.player.Player player : mc.level.players())
            if (player.getUUID().equals(signal.player())) { start(player, signal.dance(), false); break; }
    }

    private static void start(Entity entity, int dance, boolean local) {
        load();
        BobjAnimations.Clip clip = clips.get("emote_" + DANCES[dance]);
        if (clip == null) return;
        SoundEvent event = SoundEvent.createVariableRangeEvent(ModContent.id("emote." + SOUNDS[dance]));
        SoundInstance sound = local ? SimpleSoundInstance.forUI(event, 1.0f) :
            new EntityBoundSoundInstance(event, SoundSource.PLAYERS, 1.0f, 1.0f, entity, 0L);
        active.put(entity.getUUID(), new Playing(clip, entity.getId(), entity.level(), entity.position(), ticks, sound, new boolean[1]));
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    public static void stop() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            remove(mc.player.getUUID());
            if (ClientPlayNetworking.canSend(EmoteSignal.TYPE))
                ClientPlayNetworking.send(new EmoteSignal(mc.player.getUUID(), EmoteSignal.STOP));
        }
        restore(mc);
    }

    private static void remove(UUID id) {
        Playing state = active.remove(id);
        if (state != null) Minecraft.getInstance().getSoundManager().stop(state.sound());
    }

    public static void clear() {
        for (UUID id : new java.util.ArrayList<>(active.keySet())) remove(id);
        restore(Minecraft.getInstance());
    }

    public static BobjAnimations.Clip activeClipFor(int id) {
        for (Playing state : active.values()) if (state.entityId() == id) return state.clip();
        return null;
    }
    public static double frameFor(int id, float partialTick) {
        for (Playing state : active.values()) if (state.entityId() == id && state.clip().lastFrame() > 0)
            return (ticks - state.started() + partialTick) % state.clip().lastFrame();
        return 0;
    }
}

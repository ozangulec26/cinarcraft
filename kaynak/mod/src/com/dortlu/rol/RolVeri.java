package com.dortlu.rol;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;
import java.util.*;

/** Oyuncunun rolü ve her rol için ayrı ilerlemesi. Kaydedilir, ölünce silinmez, herkese eşitlenir. */
public record RolVeri(String rol, Map<String, Ilerleme> ilerleme) {
    public record Ilerleme(int xp, int seviye, int sayac, Map<String, Integer> dugum) {
        static final Codec<Ilerleme> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("xp").forGetter(Ilerleme::xp), Codec.INT.fieldOf("seviye").forGetter(Ilerleme::seviye),
            Codec.INT.optionalFieldOf("sayac", 0).forGetter(Ilerleme::sayac), Codec.unboundedMap(Codec.STRING, Codec.INT).fieldOf("dugum").forGetter(Ilerleme::dugum)).apply(i, Ilerleme::new));
        static final Ilerleme BOS = new Ilerleme(0, 1, 0, Map.of());
        public int harcanan() { int t = 0; for (int v : dugum.values()) t += v; return t; }
        public int puan() { return seviye - 1 + 1 - harcanan(); }
        public int kademe(String id) { return dugum.getOrDefault(id, 0); }
    }
    static final Codec<RolVeri> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("rol").forGetter(RolVeri::rol), Codec.unboundedMap(Codec.STRING, Ilerleme.CODEC).fieldOf("ilerleme").forGetter(RolVeri::ilerleme)).apply(i, RolVeri::new));
    public static final RolVeri BOS = new RolVeri("", Map.of());
    public static AttachmentType<RolVeri> TIP;
    static void kaydet() {
        TIP = AttachmentRegistry.<RolVeri>create(com.dortlu.content.ModContent.id("rol"), b -> b.persistent(CODEC).copyOnDeath().syncWith(ByteBufCodecs.fromCodecWithRegistries(CODEC), AttachmentSyncPredicate.all()));
    }
    public static RolVeri al(Player p) { return ((AttachmentTarget) p).getAttachedOrElse(TIP, BOS); }
    public static Rol rol(Player p) { return Rol.bul(al(p).rol); }
    public Ilerleme aktif() { return ilerleme.getOrDefault(rol, Ilerleme.BOS); }
    public static int kademe(Player p, String id) { return al(p).aktif().kademe(id); }
    public static int seviye(Player p) { return al(p).aktif().seviye; }
    static void yaz(Player p, Ilerleme i) { RolVeri v = al(p); var m = new HashMap<>(v.ilerleme); m.put(v.rol, i); ((AttachmentTarget) p).setAttached(TIP, new RolVeri(v.rol, Map.copyOf(m))); }
    static void rolSec(Player p, Rol r) { RolVeri v = al(p); var m = new HashMap<>(v.ilerleme); m.putIfAbsent(r.id, new Ilerleme(0, 1, 0, Map.of(r.slot(0).id(), 1))); ((AttachmentTarget) p).setAttached(TIP, new RolVeri(r.id, Map.copyOf(m))); }
    public static final int MAKS = 40;
    public static int gereken(int seviye) { return 14 + seviye * 9; }
    /** öğrenilebilir mi? null: evet, yoksa sebep */
    public static String engel(Rol r, Ilerleme i, Rol.Dugum d) {
        int k = i.kademe(d.id()); if (k >= d.kademe()) return "Tamamlandı";
        if (d.dal() == 4) { if (i.harcanan() < Rol.NIHAI_PUAN) return "Önce ağaca " + Rol.NIHAI_PUAN + " puan harca (" + i.harcanan() + ")"; }
        else if (d.dal() < 3 && d.sira() > 0) for (Rol.Dugum o : r.agac()) if (o.dal() == d.dal() && o.sira() == d.sira() - 1 && i.kademe(o.id()) == 0) return "Önce: " + o.ad();
        if (i.puan() < 1) return "Yetenek puanın yok";
        return null;
    }
}

package com.dortlu.rol;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.function.IntPredicate;

/** Aktif yetenekler, büyüler ve bunların görsel efektleri (hepsi sunucuda çalışır, herkes görür). */
public final class Guc {
    private Guc() { }
    static final List<IntPredicate> ISLER = new ArrayList<>(), YENI = new ArrayList<>(); private static final Map<IntPredicate, int[]> YAS = new IdentityHashMap<>();
    /** her tick çağrılır; yaş alır, false dönünce biter */
    static void is(IntPredicate p) { YENI.add(p); }
    static void tick() { for (var y : YENI) { ISLER.add(y); YAS.put(y, new int[1]); } YENI.clear(); ISLER.removeIf(p -> { boolean dur; try { dur = !p.test(YAS.get(p)[0]++); } catch (RuntimeException e) { dur = true; } if (dur) YAS.remove(p); return dur; }); }
    static void temizle() { ISLER.clear(); YENI.clear(); YAS.clear(); BEKLE.clear(); }
    static final Map<UUID, long[]> BEKLE = new HashMap<>();

    // ---- yardımcılar
    static boolean dusman(Player p, Entity e) {
        if (!(e instanceof LivingEntity x) || !x.isAlive() || x instanceof Player || x instanceof Yoldas || x.isPermanentlyInvulnerable()) return false;
        if (x instanceof OwnableEntity o && o.getOwner() instanceof Player) return false;
        return x instanceof Enemy || x instanceof Mob m && m.getTarget() instanceof Player || p.getLastHurtMob() == x && p.tickCount - p.getLastHurtMobTimestamp() < 200;
    }
    static List<LivingEntity> dusmanlar(Player p, Vec3 m, double r) { return p.level().getEntitiesOfClass(LivingEntity.class, new AABB(m, m).inflate(r), e -> e.position().distanceToSqr(m) < (r + e.getBbWidth()) * (r + e.getBbWidth()) && dusman(p, e)); }
    static List<ServerPlayer> dostlar(ServerPlayer p, double r) { List<ServerPlayer> l = new ArrayList<>(); for (ServerPlayer o : p.level().players()) if (!o.isSpectator() && o.isAlive() && o.distanceToSqr(p) < r * r) l.add(o); return l; }
    static void ses(ServerLevel l, Vec3 v, SoundEvent s, float g, float t) { l.playSound(null, v.x, v.y, v.z, s, SoundSource.PLAYERS, g, t); }
    static void toz(ServerLevel l, int renk, float b, double x, double y, double z, int n, double y1) { l.sendParticles(new DustParticleOptions(renk, b), true, false, x, y, z, n, y1, y1, y1, 0); }
    static void p(ServerLevel l, ParticleOptions t, Vec3 v, int n, double yay, double hiz) { l.sendParticles(t, true, false, v.x, v.y, v.z, n, yay, yay, yay, hiz); }
    static void halka(ServerLevel l, Vec3 m, double r, int renk, float b) { int n = (int) Math.max(12, r * 9); for (int i = 0; i < n; i++) { double a = i * 2 * Math.PI / n; toz(l, renk, b, m.x + Math.cos(a) * r, m.y + .15, m.z + Math.sin(a) * r, 1, .03); } }
    static void mesaj(ServerPlayer p, String s) { p.sendSystemMessage(Component.literal(s), true); }
    static void it(LivingEntity e, Vec3 m, double g, double yuk) { Vec3 v = e.position().subtract(m).multiply(1, 0, 1); v = v.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : v.normalize(); double k = 1 - e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE); e.setDeltaMovement(v.x * g * k, yuk * k + .05, v.z * g * k); e.syncVelocity = true; }
    static void hiz(ServerPlayer p, Vec3 v) { p.setDeltaMovement(v); p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(p)); }
    static Vec3 yanYer(ServerPlayer p, double r) { ServerLevel l = p.level(); for (int i = 0; i < 12; i++) { double a = p.getRandom().nextDouble() * Math.PI * 2; for (int dy = 2; dy >= -3; dy--) { BlockPos q = BlockPos.containing(p.getX() + Math.cos(a) * r, p.getY() + dy, p.getZ() + Math.sin(a) * r); if (l.getBlockState(q).getCollisionShape(l, q).isEmpty() && l.getBlockState(q.above()).getCollisionShape(l, q.above()).isEmpty() && !l.getBlockState(q.below()).getCollisionShape(l, q.below()).isEmpty()) return new Vec3(q.getX() + .5, q.getY(), q.getZ() + .5); } } return p.position(); }
    static Vec3 bak(ServerPlayer p, double m) { Vec3 a = p.getEyePosition(), b = a.add(p.getLookAngle().scale(m)); var h = p.level().clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)); Vec3 s = h.getLocation(); LivingEntity e = bakilan(p, a, s, 1.2); return e != null ? e.position() : s; }
    static LivingEntity bakilan(Player p, Vec3 a, Vec3 b, double tol) { LivingEntity r = null; double en = 1e9; for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(tol + 1), x -> dusman(p, x))) { var h = e.getBoundingBox().inflate(tol * .5).clip(a, b); if (h.isPresent()) { double d = h.get().distanceToSqr(a); if (d < en) { en = d; r = e; } } } return r; }
    static int k(Player p, String id) { return RolVeri.kademe(p, id); }
    static float sv(Player p) { return RolVeri.seviye(p); }
    static float buyuCarpan(Player p) { return (1 + .12f * k(p, "b_guc")) * (1 + .15f * k(p, "d_kutsal")) * (1 + sv(p) * .025f) * (RolMod.tamSet(p) ? 1.15f : 1); }
    /** yetenek hasarı: dokunulmazlık süresini yok sayar ki seri vuruşlar işlesin */
    static boolean vur(ServerPlayer p, LivingEntity e, float h, boolean buyu) { ServerLevel l = p.level(); e.setInvulnerableTime(0); DamageSource s = buyu ? l.damageSources().indirectMagic(p, p) : l.damageSources().playerAttack(p); boolean ok = e.hurtServer(l, s, h); if (ok && buyu) { p.setLastHurtMob(e); int kor = k(p, "b_kor"); if (kor > 0) e.igniteForSeconds(3 * kor); } return ok; }
    static void iyilestir(ServerPlayer kaynak, LivingEntity h, float m) {
        m *= 1 + .15f * k(kaynak, "d_el"); float o = h.getHealth(); h.heal(m); float f = h.getHealth() - o; ServerLevel l = kaynak.level(); if (f > 0) l.sendParticles(ParticleTypes.HEART, h.getX(), h.getY() + h.getBbHeight() + .2, h.getZ(), 1, .3, .1, .3, 0);
        int ar = k(kaynak, "d_arinma"); if (ar > 0 && m >= 2) for (var e : new ArrayList<>(h.getActiveEffects())) if (!e.getEffect().value().isBeneficial() && ar-- > 0) h.removeEffect(e.getEffect());
        if (f > 0 && RolVeri.rol(kaynak) == Rol.DESTEKCI) RolMod.sifaVerdi(kaynak, f);
    }

    // ---- büyü mermileri
    enum Buyu { ARKAN(0xb060ff, 0xe6c8ff), ISIK(0xffe07a, 0xfffbe0), ATES(0xff7a1c, 0xffd060); final int a, b; Buyu(int a, int b) { this.a = a; this.b = b; } }
    static void mermi(ServerPlayer p, Vec3 bas, Vec3 yon, Buyu t, float hasar, double menzil) {
        ServerLevel l = p.level(); Vec3[] k = {bas}; double adim = t == Buyu.ATES ? 1.1 : 1.5; Vec3 yan = yon.cross(new Vec3(0, 1, 0)).normalize(), ust = yan.cross(yon).normalize();
        is(yas -> {
            if (!p.isAlive() || p.level() != l || yas * adim > menzil) return false; Vec3 a = k[0], b = a.add(yon.scale(adim)); var bh = l.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)); boolean duvar = bh.getType() != HitResult.Type.MISS; if (duvar) b = bh.getLocation();
            for (int i = 0; i < 4; i++) { Vec3 q = a.lerp(b, i / 4d); double w = (yas * 4 + i) * .7, r = t == Buyu.ATES ? .22 : .16; toz(l, t.a, t == Buyu.ATES ? 1.9f : 1.2f, q.x + (yan.x * Math.cos(w) + ust.x * Math.sin(w)) * r, q.y + ust.y * Math.sin(w) * r, q.z + (yan.z * Math.cos(w) + ust.z * Math.sin(w)) * r, 1, 0); toz(l, t.b, .9f, q.x, q.y, q.z, 1, .02); }
            if (t == Buyu.ATES) { p(l, ParticleTypes.FLAME, b, 4, .12, .01); p(l, ParticleTypes.SMOKE, a, 1, .05, .01); }
            LivingEntity h = bakilan(p, a, b.add(yon.scale(.3)), .7);
            if (t == Buyu.ISIK && h == null) for (ServerPlayer d : l.players()) if (d != p && !d.isSpectator() && d.getBoundingBox().inflate(.5).clip(a, b).isPresent()) { iyilestir(p, d, hasar * .8f); p(l, ParticleTypes.END_ROD, d.position().add(0, 1, 0), 10, .3, .05); ses(l, d.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.4f); return false; }
            if (h == null && !duvar) { k[0] = b; return true; }
            if (t == Buyu.ATES) { patla(p, b, 3.2 + .4 * RolVeri.kademe(p, "b_patlama"), hasar, true); return false; }
            if (h != null) { float c = t == Buyu.ISIK && h.is(EntityTypeTags.UNDEAD) ? 2 : 1; vur(p, h, hasar * c, true); if (t == Buyu.ISIK && RolVeri.kademe(p, "d_zincir") > 0) h.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 5)); }
            p(l, t == Buyu.ISIK ? ParticleTypes.END_ROD : ParticleTypes.WITCH, b, 12, .15, .08); toz(l, t.b, 1.6f, b.x, b.y, b.z, 10, .25); ses(l, b, t == Buyu.ISIK ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.ILLUSIONER_CAST_SPELL, .8f, 1.5f); return false;
        });
    }
    static void patla(ServerPlayer p, Vec3 m, double r, float hasar, boolean yak) {
        ServerLevel l = p.level(); l.sendParticles(ParticleTypes.EXPLOSION, true, false, m.x, m.y + .4, m.z, r > 4 ? 6 : 1, r * .3, r * .15, r * .3, 0); p(l, ParticleTypes.FLAME, m.add(0, .5, 0), (int) (r * 14), r * .22, .12); p(l, ParticleTypes.LAVA, m.add(0, .4, 0), (int) (r * 4), r * .15, 0); halka(l, m, r, 0xff8a2a, 1.8f); ses(l, m, SoundEvents.GENERIC_EXPLODE.value(), r > 4 ? 2 : 1, r > 4 ? .6f : 1.2f);
        for (LivingEntity e : dusmanlar(p, m, r)) { double d = Math.sqrt(e.position().distanceToSqr(m)); vur(p, e, (float) (hasar * (1 - .4 * Math.min(1, d / r))), true); if (yak) e.igniteForSeconds(4); it(e, m, .5 + r * .08, .3 + r * .03); }
    }
    static void ok(ServerPlayer p, Vec3 bas, Vec3 yon, float hiz, double hasar, boolean simsek) {
        ServerLevel l = p.level(); Arrow o = new Arrow(l, p, new ItemStack(Items.ARROW), new ItemStack(Items.BOW)); o.setPos(bas.x, bas.y, bas.z); o.shoot(yon.x, yon.y, yon.z, hiz, .4f); o.setBaseDamage(hasar); o.pickup = AbstractArrow.Pickup.CREATIVE_ONLY; o.setCritArrow(true); o.addTag("cinar_ruhok"); l.addFreshEntity(o);
        is(y -> { if (!o.isAlive() || y > 60) { if (o.isAlive()) o.discard(); return false; } if (o.getDeltaMovement().lengthSqr() > .05) toz(l, simsek ? 0x7fe8ff : 0xc8ff9a, .8f, o.getX(), o.getY(), o.getZ(), 1, 0); return true; });
    }

    // ---- aktif yetenekler
    static void kullan(ServerPlayer p, int slot) {
        Rol r = RolVeri.rol(p); if (r == null || !p.isAlive() || p.isSpectator() || slot < 0 || slot > 4) return; Rol.Dugum d = r.slot(slot);
        if (k(p, d.id()) < 1) { mesaj(p, "§7" + d.ad() + " henüz öğrenilmedi §8(P: yetenek ağacı)"); return; }
        long[] b = BEKLE.computeIfAbsent(p.getUUID(), x -> new long[8]); long n = p.level().getServer().getTickCount(); if (b[slot] > n && !p.isCreative()) { mesaj(p, "§7" + d.ad() + ": " + (b[slot] - n + 19) / 20 + " sn"); return; }
        if (!uygula(p, r, d.id())) return; int t = Math.round(d.bekleme() * 20 * (1 - .08f * k(p, "b_akis"))); b[slot] = n + t; net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p, new RolPaket.Durum(slot, p.isCreative() ? 10 : t, p.isCreative() ? 10 : t));
        p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, SwingAnim(), true);
    }
    private static net.minecraft.world.item.component.SwingAnimation SwingAnim() { return net.minecraft.world.item.component.SwingAnimation.DEFAULT; }
    private static float silah(ServerPlayer p) { return (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE); }
    private static boolean uygula(ServerPlayer p, Rol rol, String id) {
        ServerLevel l = p.level(); Vec3 m = p.position(), bak = p.getLookAngle(), goz = p.getEyePosition(); var rs = p.getRandom();
        switch (id) {
            case "s_kasirga" -> {
                ses(l, m, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f, .8f);
                is(y -> { if (!p.isAlive() || p.level() != l) return false; Vec3 c = p.position(); for (int i = 0; i < 10; i++) { double a = y * .95 + i * .095, q = 3.1; toz(l, i > 6 ? 0xffffff : 0xff6a4a, 1.5f - i * .05f, c.x + Math.cos(a) * q, c.y + 1 + Math.sin(a * .5) * .2, c.z + Math.sin(a) * q, 1, .02); toz(l, 0xffc08a, 1f, c.x - Math.cos(a) * 2.4, c.y + .8, c.z - Math.sin(a) * 2.4, 1, .02); }
                    if (y % 6 == 0) { p(l, ParticleTypes.SWEEP_ATTACK, c.add(0, 1, 0), 3, 1.4, 0); ses(l, c, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1 + y * .02f); for (LivingEntity e : dusmanlar(p, c, 3.8)) { vur(p, e, silah(p) * .75f, false); it(e, c, .45, .18); } } return y < 18; });
            }
            case "s_atilis" -> {
                Vec3 v = bak.multiply(1, 0, 1).normalize(); hiz(p, v.scale(1.9).add(0, .25, 0)); ses(l, m, SoundEvents.TRIDENT_RIPTIDE_1.value(), 1, 1); Set<Integer> vurulan = new HashSet<>();
                is(y -> { Vec3 c = p.position(); p(l, ParticleTypes.CLOUD, c.add(0, .2, 0), 3, .2, .02); toz(l, 0xff5a3a, 1.8f, c.x, c.y + 1, c.z, 8, .3); p.resetFallDistance(); for (LivingEntity e : dusmanlar(p, c, 2.2)) if (vurulan.add(e.getId())) { vur(p, e, silah(p) * 1.3f, false); it(e, c, .9, .4); p(l, ParticleTypes.CRIT, e.position().add(0, 1, 0), 12, .3, .3); ses(l, c, SoundEvents.PLAYER_ATTACK_CRIT, 1, 1); } return y < 11; });
            }
            case "s_meydan" -> {
                ses(l, m, SoundEvents.RAVAGER_ROAR, 1.2f, 1.1f); is(y -> { halka(l, p.position(), 1 + y * 1.4, 0xffb03a, 1.7f); return y < 8; });
                for (LivingEntity e : dusmanlar(p, m, 13)) { if (e instanceof Mob b) { b.setTarget(p); b.setLastHurtByMob(p); } e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 0)); e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0)); }
                p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 1)); p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 2));
            }
            case "s_sancak" -> { for (Yoldas y : Yoldas.hepsi(p, Yoldas.Tur.SANCAK)) y.discard(); Yoldas.cagir(p, Yoldas.Tur.SANCAK, onYer(p), 60, 0, 300); ses(l, m, SoundEvents.RAID_HORN.value(), 2, 1); halka(l, m, 4, 0xff5a3a, 1.8f); }
            case "s_titan" -> {
                hiz(p, new Vec3(bak.x * .5, 1.25, bak.z * .5)); ses(l, m, SoundEvents.RAVAGER_ROAR, 1.5f, .7f); p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 220, 1)); p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 220, 1)); RolMod.boy(p, 1.35, 220);
                is(y -> { p.resetFallDistance(); toz(l, 0xff8a2a, 2.2f, p.getX(), p.getY() + .4, p.getZ(), 6, .4); if (y == 13) hiz(p, new Vec3(p.getLookAngle().x * .4, -2.2, p.getLookAngle().z * .4)); if (y < 14 || !p.onGround() && y < 60) return true; if (y >= 60) return false;
                    Vec3 c = p.position(); for (LivingEntity e : dusmanlar(p, c, 8)) { vur(p, e, 14 + sv(p) * .5f, false); it(e, c, 1.1, .85); } l.sendParticles(ParticleTypes.EXPLOSION, true, false, c.x, c.y + .5, c.z, 8, 2, .3, 2, 0); ses(l, c, SoundEvents.GENERIC_EXPLODE.value(), 2, .7f); ses(l, c, SoundEvents.MACE_SMASH_GROUND_HEAVY, 2, .7f); var zemin = l.getBlockState(p.blockPosition().below()); if (zemin.isAir()) zemin = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(); var bp = new BlockParticleOption(ParticleTypes.BLOCK, zemin);
                    is(z -> { double q = 1 + z * 1.0; int n = (int) (q * 7); for (int i = 0; i < n; i++) { double a = i * 2 * Math.PI / n; l.sendParticles(bp, true, false, c.x + Math.cos(a) * q, c.y + .3, c.z + Math.sin(a) * q, 3, .15, .25, .15, .2); if (i % 2 == 0) toz(l, 0xff7a1c, 2f, c.x + Math.cos(a) * q, c.y + .3, c.z + Math.sin(a) * q, 1, .1); } return z < 8; }); return false; });
            }
            case "o_uclu" -> { ses(l, m, SoundEvents.ARROW_SHOOT, 1, 1.2f); for (int i = -2; i <= 2; i++) ok(p, goz.add(bak.scale(.6)).add(0, -.1, 0), bak.yRot((float) Math.toRadians(i * 6)), 3, 2.1, false); }
            case "o_delici" -> {
                Vec3 s = l.clip(new ClipContext(goz, goz.add(bak.scale(48)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getLocation(); double u = s.distanceTo(goz); Vec3 bas = goz.add(0, -.25, 0); ses(l, m, SoundEvents.WARDEN_SONIC_BOOM, .7f, 1.8f);
                for (double d = 1; d < u; d += .3) { Vec3 q = bas.add(bak.scale(d)); double w = d * 2.2; toz(l, 0xeaffff, 1.4f, q.x, q.y, q.z, 1, 0); if (d % .6 < .3) toz(l, 0x59f0ff, 1.1f, q.x + Math.cos(w) * .3, q.y + Math.sin(w) * .3, q.z + Math.sin(w) * .2, 1, 0); }
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(goz, s).inflate(1.5), x -> dusman(p, x))) if (e.getBoundingBox().inflate(.6).clip(goz, s).isPresent()) { vur(p, e, (11 + sv(p) * .4f) * okCarpan(p), false); p(l, ParticleTypes.END_ROD, e.getBoundingBox().getCenter(), 14, .2, .15); e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0)); }
            }
            case "o_yagmur" -> { Vec3 h = bak(p, 40); ses(l, h, SoundEvents.ARROW_SHOOT, 1.5f, .7f); is(y -> { if (p.level() != l) return false; if (y % 5 == 0) halka(l, h, 4.5, 0x9aff7a, 1.3f); if (y > 8) for (int i = 0; i < 2; i++) { double a = rs.nextDouble() * 6.283, q = Math.sqrt(rs.nextDouble()) * 4.3; ok(p, h.add(Math.cos(a) * q, tavan(l, h, 15), Math.sin(a) * q), new Vec3(0, -1, 0), 2.2f, 2.2, false); } return y < 68; }); }
            case "o_takla" -> { hiz(p, bak.multiply(-1.25, 0, -1.25).add(0, .55, 0)); p(l, ParticleTypes.GUST, m.add(0, .6, 0), 1, 0, 0); p(l, ParticleTypes.CLOUD, m.add(0, .4, 0), 24, .4, .06); ses(l, m, SoundEvents.WIND_CHARGE_BURST.value(), 1, 1.1f); p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, false, false)); p.addEffect(new MobEffectInstance(MobEffects.SPEED, 80, 2, false, false)); for (LivingEntity e : dusmanlar(p, m, 4)) it(e, m, .9, .3); for (LivingEntity e : dusmanlar(p, m, 24)) if (e instanceof Mob b && b.getTarget() == p) b.setTarget(null); is(y -> { p.resetFallDistance(); return y < 25; }); }
            case "o_firtina" -> { ses(l, m, SoundEvents.TRIDENT_THUNDER.value(), 2, .8f); is(y -> { if (!p.isAlive() || p.level() != l) return false; Vec3 c = p.position(); if (y % 4 == 0) for (int i = 0; i < 14; i++) { double a = i * .449 + y * .05; toz(l, 0x3a6a9a, 3f, c.x + Math.cos(a) * 6, c.y + 9 + Math.sin(a * 3) * .4, c.z + Math.sin(a) * 6, 1, .5); toz(l, 0x59f0ff, 1.4f, c.x + Math.cos(a) * 15, c.y + .3, c.z + Math.sin(a) * 15, 1, .1); }
                    if (y % 8 == 0) { var hs = dusmanlar(p, c, 16); Collections.shuffle(hs); int n = 0; for (LivingEntity e : hs) { if (n++ >= 4) break; Vec3 t = e.position(); double th = tavan(l, t, 12); for (double q = 0; q < th; q += .5) toz(l, q % 1 < .5 ? 0xeaffff : 0x59d8ff, 1.3f, t.x + (rs.nextDouble() - .5) * .35, t.y + q, t.z + (rs.nextDouble() - .5) * .35, 1, 0); p(l, ParticleTypes.ELECTRIC_SPARK, t.add(0, .8, 0), 16, .3, .3); ses(l, t, SoundEvents.TRIDENT_HIT, 1, 1.4f); vur(p, e, (6 + sv(p) * .2f) * okCarpan(p), false); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 2)); } } return y < 200; }); }
            case "b_ates" -> { ses(l, m, SoundEvents.BLAZE_SHOOT, 1, .9f); mermi(p, goz.add(bak.scale(.8)).add(0, -.2, 0), bak, Buyu.ATES, 8 * buyuCarpan(p), 40); }
            case "b_dirilis" -> { ses(l, m, SoundEvents.EVOKER_PREPARE_SUMMON, 1, 1); for (Yoldas y : Yoldas.hepsi(p, Yoldas.Tur.ISKELET)) { y.heal(100); p(l, ParticleTypes.SOUL_FIRE_FLAME, y.position().add(0, 1, 0), 10, .3, .03); } for (Yoldas y : Yoldas.hepsi(p, Yoldas.Tur.KEMIKDEV)) y.heal(40); for (int i = 0; i < 2; i++) RolMod.iskelet(p, yanYer(p, 2.2)); }
            case "b_simsek" -> {
                Vec3 s = goz.add(bak.scale(26)); LivingEntity h = bakilan(p, goz, s, 2.2); if (h == null) for (LivingEntity e : dusmanlar(p, m, 12)) if (h == null || e.distanceToSqr(p) < h.distanceToSqr(p)) h = e; if (h == null) { mesaj(p, "§7Yakında düşman yok"); return false; }
                ses(l, m, SoundEvents.LIGHTNING_BOLT_IMPACT, 1, 1.5f); Set<Integer> v = new HashSet<>(); Vec3 on = goz.add(bak.scale(.7)).add(0, -.3, 0); float g = 9 * buyuCarpan(p); for (int i = 0; i < 6 && h != null; i++) { Vec3 c = h.getBoundingBox().getCenter(); simsek(l, on, c, rs); vur(p, h, g, true); g *= .85f; v.add(h.getId()); on = c; LivingEntity y = null; for (LivingEntity e : dusmanlar(p, h.position(), 7)) if (!v.contains(e.getId()) && (y == null || e.distanceToSqr(h) < y.distanceToSqr(h))) y = e; h = y; }
            }
            case "b_buz" -> { ses(l, m, SoundEvents.PLAYER_HURT_FREEZE, 1.2f, .7f); ses(l, m, SoundEvents.GLASS_BREAK, 1, .6f); is(y -> { double q = 1 + y * .9; halka(l, m, q, 0x9fe8ff, 2f); int n = (int) (q * 4); for (int i = 0; i < n; i++) { double a = i * 2 * Math.PI / n + y; p(l, ParticleTypes.SNOWFLAKE, m.add(Math.cos(a) * q, .3, Math.sin(a) * q), 2, .15, .05); } return y < 8; }); for (LivingEntity e : dusmanlar(p, m, 8)) { vur(p, e, 4 * buyuCarpan(p), true); e.clearFire(); e.setTicksFrozen(300); e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 80, 9)); e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 2)); is(y -> { if (!e.isAlive()) return false; e.setDeltaMovement(0, Math.min(0, e.getDeltaMovement().y), 0); if (y % 4 == 0) for (int i = 0; i < 6; i++) toz(l, 0xc8f4ff, 1.8f, e.getX() + (rs.nextDouble() - .5) * e.getBbWidth() * 1.4, e.getY() + rs.nextDouble() * e.getBbHeight(), e.getZ() + (rs.nextDouble() - .5) * e.getBbWidth() * 1.4, 1, 0); return y < 80; }); } }
            case "b_meteor" -> meteor(p, bak(p, 48));
            case "d_dalga" -> { ses(l, m, SoundEvents.BEACON_ACTIVATE, 1, 1.6f); is(y -> { halka(l, m, 1 + y * 1.1, y % 2 == 0 ? 0x9dff8a : 0xfff0a0, 1.6f); return y < 8; }); for (ServerPlayer d : dostlar(p, 9)) { iyilestir(p, d, 6 + sv(p) * .1f); p(l, ParticleTypes.HAPPY_VILLAGER, d.position().add(0, 1, 0), 14, .4, .1); } for (Entity e : l.getEntities(p, p.getBoundingBox().inflate(9))) if (e instanceof Yoldas y) y.heal(8); }
            case "d_kalkan" -> { ses(l, m, SoundEvents.SHIELD_BLOCK.value(), 1, 1.5f); for (ServerPlayer d : dostlar(p, 12)) { d.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, 3)); d.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 160, 0)); is(y -> { double a = y * .4; for (int i = 0; i < 6; i++) { double b = a + i * 1.047, h = (y * .07 + i * .3) % 2; toz(l, 0xffe07a, 1.2f, d.getX() + Math.cos(b) * .9, d.getY() + h, d.getZ() + Math.sin(b) * .9, 1, 0); } return y < 30; }); } }
            case "d_totem" -> { for (Yoldas y : Yoldas.hepsi(p, Yoldas.Tur.TOTEM)) y.discard(); Yoldas.cagir(p, Yoldas.Tur.TOTEM, onYer(p), 60, 0, 240 + 80 * k(p, "d_saglam")); ses(l, m, SoundEvents.TOTEM_USE, .7f, 1.3f); }
            case "d_mars" -> { for (int i = 0; i < 5; i++) { int q = i; is(y -> { if (y == q * 4) { ses(l, p.position(), SoundEvents.NOTE_BLOCK_BELL.value(), 1.5f, new float[]{.8f, 1f, 1.2f, 1.33f, 1.6f}[q]); l.sendParticles(ParticleTypes.NOTE, p.getX(), p.getY() + 2.2, p.getZ(), 4, .6, .3, .6, 1); } return y < 20; }); } for (ServerPlayer d : dostlar(p, 16)) { d.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 240, 1)); d.addEffect(new MobEffectInstance(MobEffects.SPEED, 240, 1)); d.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 240, 1)); } }
            case "d_lutuf" -> { ses(l, m, SoundEvents.BEACON_POWER_SELECT, 2, 1.2f); is(y -> { if (!p.isAlive() || p.level() != l) return false; Vec3 c = p.position(); for (int i = 0; i < 8; i++) { double a = rs.nextDouble() * 6.283, q = Math.sqrt(rs.nextDouble()) * 13; l.sendParticles(ParticleTypes.END_ROD, true, false, c.x + Math.cos(a) * q, c.y + 4 + rs.nextDouble() * 6, c.z + Math.sin(a) * q, 0, 0, -1, 0, .35); } if (y % 5 == 0) halka(l, c, 14, 0xffe07a, 1.6f);
                    if (y % 20 == 0) { for (ServerPlayer d : dostlar(p, 14)) { iyilestir(p, d, 2.5f); d.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 40, 1, true, false)); d.clearFire(); } for (LivingEntity e : dusmanlar(p, c, 14)) { vur(p, e, 3 * buyuCarpan(p) * (e.is(EntityTypeTags.UNDEAD) ? 2 : 1), true); Vec3 t = e.position(); for (double q = 0; q < 6; q += .4) toz(l, 0xfff6c0, 1.5f, t.x, t.y + q, t.z, 1, .05); } ses(l, c, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 1); } return y < 200; }); }
            default -> { return false; }
        }
        return true;
    }
    static float okCarpan(Player p) { return (1.15f + .08f * k(p, "o_goz")) * (1 + sv(p) * .015f) * (RolMod.tamSet(p) ? 1.12f : 1); }
    private static double tavan(ServerLevel l, Vec3 v, double m) { var h = l.clip(new ClipContext(v.add(0, 2, 0), v.add(0, m, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())); return h.getLocation().y - v.y - .5; }
    private static Vec3 onYer(ServerPlayer p) { Vec3 v = p.position().add(p.getLookAngle().multiply(1, 0, 1).normalize().scale(1.8)); ServerLevel l = p.level(); for (int dy = 2; dy > -4; dy--) { BlockPos q = BlockPos.containing(v.x, v.y + dy, v.z); if (l.getBlockState(q).getCollisionShape(l, q).isEmpty() && !l.getBlockState(q.below()).getCollisionShape(l, q.below()).isEmpty()) return new Vec3(v.x, q.getY(), v.z); } return p.position(); }
    static void simsek(ServerLevel l, Vec3 a, Vec3 b, net.minecraft.util.RandomSource r) { double u = a.distanceTo(b); int n = Math.max(3, (int) (u * 1.4)); Vec3 on = a; for (int i = 1; i <= n; i++) { Vec3 q = a.lerp(b, i / (double) n); if (i < n) q = q.add((r.nextDouble() - .5) * .9, (r.nextDouble() - .5) * .9, (r.nextDouble() - .5) * .9); for (double t = 0; t < 1; t += .2) { Vec3 w = on.lerp(q, t); toz(l, 0xe8f6ff, 1.1f, w.x, w.y, w.z, 1, 0); toz(l, 0x6aa8ff, 1.7f, w.x, w.y, w.z, 1, .04); } on = q; } p(l, ParticleTypes.ELECTRIC_SPARK, b, 14, .3, .3); }
    private static int metNo;
    static void meteor(ServerPlayer p, Vec3 h) {
        ServerLevel l = p.level(); String et = "cinar_met" + (++metNo); var srv = l.getServer(); var ks = srv.createCommandSourceStack().withLevel(l).withSuppressedOutput(); double yuk = 34; Vec3 bas = h.add(-16, yuk, -10); ses(l, h, SoundEvents.WITHER_SPAWN, .8f, .6f); var rs = p.getRandom();
        String[] blok = {"crying_obsidian", "magma_block", "obsidian", "magma_block", "blackstone", "crying_obsidian", "magma_block"}; List<Entity> par = new ArrayList<>();
        for (int i = 0; i < blok.length; i++) { double o = i == 0 ? 0 : 1.1; float b = i == 0 ? 3f : 1.7f; srv.getCommands().performPrefixedCommand(ks, String.format(Locale.ROOT, "summon block_display %.2f %.2f %.2f {Tags:[\"%s\"],teleport_duration:2,view_range:4f,brightness:{sky:15,block:15},block_state:{Name:\"minecraft:%s\"},transformation:{left_rotation:[%.3ff,%.3ff,%.3ff,%.3ff],right_rotation:[0f,0f,0f,1f],scale:[%.2ff,%.2ff,%.2ff],translation:[%.2ff,%.2ff,%.2ff]}}", bas.x, bas.y, bas.z, et, blok[i], .2 * i, .13 * i, .1, .9, b, b, b, -b / 2 + (i % 3 - 1) * o, -b / 2 + ((i / 2) % 3 - 1) * o, -b / 2 + ((i / 3) % 3 - 1) * o)); }
        for (Entity e : l.getAllEntities()) if (e.entityTags().contains(et)) par.add(e);
        int sure = 34; is(y -> { double t = Math.min(1, y / (double) sure); t = t * t; Vec3 c = bas.lerp(h, t); for (Entity e : par) e.teleportTo(c.x, c.y, c.z); p(l, ParticleTypes.FLAME, c, 24, 1.1, .05); p(l, ParticleTypes.LARGE_SMOKE, c, 10, 1, .02); toz(l, 0xff6a1c, 4f, c.x, c.y, c.z, 12, 1.2); toz(l, 0x9a3aff, 3f, c.x, c.y, c.z, 6, 1.4); if (y % 3 == 0) halka(l, h, 6.5 - t * 3, 0xff3a1c, 1.8f); if (y % 6 == 0) ses(l, c, SoundEvents.BLAZE_SHOOT, 2, .5f);
            if (y < sure) return true; for (Entity e : par) e.discard(); patla(p, h, 7.5, 24 * buyuCarpan(p), true); l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, true, false, h.x, h.y + 1, h.z, 2, 1, .3, 1, 0); ses(l, h, SoundEvents.GENERIC_EXPLODE.value(), 4, .5f); is(z -> { halka(l, h, 1 + z * .9, 0xb060ff, 2.4f); p(l, ParticleTypes.LAVA, h.add(0, .3, 0), 5, 2.5, 0); if (z % 10 == 0) for (LivingEntity e : dusmanlar(p, h, 5)) vur(p, e, 3 * buyuCarpan(p), true); return z < 40; }); return false; });
    }
}

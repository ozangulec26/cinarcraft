package com.dortlu.rol;

import net.minecraft.core.particles.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.*;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Rollerin çağırdığı yoldaşlar: iskelet, kemik dev, ruh muhafız, ruh kurdu, ışık perisi; ayrıca sancak ve totem. Hepsinin kendi canı vardır. */
public class Yoldas extends PathfinderMob {
    public enum Tur {
        ISKELET("yoldas_iskelet", "İskelet", .6f, 1.95f, 20, 4, .30), KEMIKDEV("yoldas_kemikdev", "Kemik Dev", 1.1f, 3.0f, 90, 11, .25), MUHAFIZ("yoldas_muhafiz", "Ruh Muhafız", .7f, 2.1f, 60, 8, .29),
        KURT("yoldas_kurt", "Ruh Kurdu", .9f, 1.1f, 30, 6, .38), PERI("yoldas_peri", "Işık Perisi", .5f, .8f, 20, 3, .3), SANCAK("yoldas_sancak", "Savaş Sancağı", .6f, 3f, 60, 0, 0), TOTEM("yoldas_totem", "Şifa Totemi", .9f, 2.2f, 60, 0, 0);
        public final String id, ad; final float en, boy; final double can, hasar, hiz; public EntityType<Yoldas> tip;
        Tur(String i, String a, float e, float b, double c, double h, double v) { id = i; ad = a; en = e; boy = b; can = c; hasar = h; hiz = v; }
        boolean sabit() { return this == SANCAK || this == TOTEM; }
    }
    final Tur tur; private UUID sahip; private int omur = -1, yetim, guc; private Vec3 yer; private float gorunenCan = -1;
    public Yoldas(EntityType<? extends Yoldas> t, Level l) {
        super(t, l); Tur u = Tur.ISKELET; for (Tur x : Tur.values()) if (x.tip == t) u = x; tur = u;
        if (tur == Tur.PERI) setNoGravity(true);
        setPersistenceRequired(); hedefler();
    }
    static AttributeSupplier.Builder ozellik(Tur t) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, t.can).add(Attributes.ATTACK_DAMAGE, t.hasar).add(Attributes.MOVEMENT_SPEED, t.hiz).add(Attributes.FOLLOW_RANGE, 28).add(Attributes.STEP_HEIGHT, 1.1)
            .add(Attributes.ARMOR, t == Tur.KEMIKDEV || t == Tur.MUHAFIZ ? 10 : 3).add(Attributes.KNOCKBACK_RESISTANCE, t.sabit() ? 1 : t == Tur.KEMIKDEV ? .8 : .2);
    }
    /** çağırma: canı ve hasarı rolün ağacına göre artar */
    static Yoldas cagir(ServerPlayer p, Tur t, Vec3 yer, double can, double hasar, int omur) {
        ServerLevel l = p.level(); Yoldas y = new Yoldas(t.tip, l); y.sahip = p.getUUID(); y.omur = omur;
        y.getAttribute(Attributes.MAX_HEALTH).setBaseValue(can); y.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(hasar); y.setHealth((float) can);
        y.snapTo(yer.x, yer.y, yer.z, p.getYRot(), 0); y.yBodyRot = y.yHeadRot = p.getYRot(); y.yer = yer; l.addFreshEntity(y); y.adYaz(); return y;
    }
    public UUID sahipId() { return sahip; }
    public ServerPlayer sahip() { return sahip != null && level() instanceof ServerLevel l && l.getServer().getPlayerList().getPlayer(sahip) instanceof ServerPlayer p ? p : null; }
    static List<Yoldas> hepsi(ServerPlayer p, Tur t) { List<Yoldas> r = new ArrayList<>(); for (Entity e : p.level().getAllEntities()) if (e instanceof Yoldas y && y.tur == t && p.getUUID().equals(y.sahip) && y.isAlive()) r.add(y); return r; }
    private void adYaz() {
        gorunenCan = getHealth(); if (tur.sabit()) { setCustomName(Component.literal("§e" + tur.ad)); setCustomNameVisible(false); return; }
        int n = 10, d = Math.max(0, Math.round(n * getHealth() / getMaxHealth())); String c = d > 6 ? "§a" : d > 3 ? "§e" : "§c";
        setCustomName(Component.literal("§f" + tur.ad + " " + c + "|".repeat(d) + "§8" + "|".repeat(n - d) + " §7" + (int) Math.ceil(getHealth()))); setCustomNameVisible(getHealth() < getMaxHealth());
    }
    private void hedefler() {
        if (level().isClientSide() || tur.sabit() || tur == Tur.PERI) return;
        goalSelector.addGoal(0, new FloatGoal(this)); goalSelector.addGoal(2, new MeleeAttackGoal(this, tur == Tur.KURT ? 1.25 : 1.15, true)); goalSelector.addGoal(4, new Izle(this)); goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8)); goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }
    static class Izle extends Goal {
        final Yoldas y; int s; Izle(Yoldas y) { this.y = y; setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { var p = y.sahip(); return p != null && p.level() == y.level() && y.getTarget() == null && y.distanceToSqr(p) > 30; }
        @Override public boolean canContinueToUse() { var p = y.sahip(); return p != null && y.getTarget() == null && y.distanceToSqr(p) > 14 + y.getId() % 5 * 4 && !y.getNavigation().isDone(); }
        @Override public void start() { s = 0; } @Override public void stop() { y.getNavigation().stop(); }
        @Override public void tick() { var p = y.sahip(); if (p == null) return; y.getLookControl().setLookAt(p, 10, 30); if (--s <= 0) { s = 10; y.getNavigation().moveTo(p, 1.25); } }
    }
    @Override public boolean canAttack(LivingEntity e) { ServerPlayer p = sahip(); return p != null && Guc.dusman(p, e) && super.canAttack(e); }
    @Override public void aiStep() {
        super.aiStep();
        if (!(level() instanceof ServerLevel l)) { return; }
        if (gorunenCan != getHealth()) adYaz();
        ServerPlayer p = sahip();
        if (p == null || p.isSpectator() || !p.isAlive()) { if (++yetim > (p == null ? 200 : 100)) kaybol(l); return; } yetim = 0;
        if (omur > 0 && --omur == 0) { kaybol(l); return; }
        if (tur.sabit()) { setDeltaMovement(0, Math.min(0, getDeltaMovement().y), 0); alan(l, p); return; }
        if (p.level() != l || distanceToSqr(p) > 900) { if (p.level() == l) { Vec3 v = Guc.yanYer(p, 2); teleportTo(v.x, v.y, v.z); getNavigation().stop(); setTarget(null); } else kaybol(l); return; }
        if (tickCount % 8 == 0) hedefSec(l, p);
        if (tur == Tur.PERI) peri(l, p);
        else if (tickCount % 12 == 0) {
            ParticleOptions t = switch (tur) { case ISKELET, KEMIKDEV -> new DustParticleOptions(0x4dff9a, .7f); default -> new DustParticleOptions(0x7fd4ff, .8f); };
            l.sendParticles(t, getX(), getY() + getBbHeight() * .6, getZ(), 1, .25, .4, .25, 0);
        }
        if (tickCount % 100 == 0 && getTarget() == null) heal(1);
    }
    private void hedefSec(ServerLevel l, ServerPlayer p) {
        LivingEntity h = getTarget(); if (h != null && (!h.isAlive() || h.distanceToSqr(p) > 800 || !Guc.dusman(p, h))) { setTarget(null); h = null; }
        LivingEntity a = p.getLastHurtMob(); if (a != null && a.isAlive() && p.tickCount - p.getLastHurtMobTimestamp() < 100 && Guc.dusman(p, a) && a.distanceToSqr(p) < 600) { setTarget(a); return; }
        if (h != null) return; a = p.getLastHurtByMob(); if (a != null && a.isAlive() && Guc.dusman(p, a) && a.distanceToSqr(p) < 600) { setTarget(a); return; }
        double en = 196; for (LivingEntity e : Guc.dusmanlar(p, position(), 12)) { double d = e.distanceToSqr(this); if (d < en && hasLineOfSight(e)) { en = d; h = e; } } if (h != null) setTarget(h);
    }
    private void peri(ServerLevel l, ServerPlayer p) {
        double a = tickCount * .05 + getId(); Vec3 g = p.position().add(Math.cos(a) * 1.3, 1.9 + Math.sin(tickCount * .11) * .2, Math.sin(a) * 1.3); LivingEntity h = getTarget();
        setDeltaMovement(getDeltaMovement().scale(.6).add(g.subtract(position()).scale(.12))); Vec3 b = h != null ? h.position().subtract(position()) : p.getLookAngle(); setYRot((float) Math.toDegrees(Math.atan2(-b.x, b.z))); yBodyRot = yHeadRot = getYRot();
        if (tickCount % 3 == 0) l.sendParticles(new DustParticleOptions(0xfff0a0, .6f), getX(), getY() + .3, getZ(), 1, .1, .1, .1, 0);
        boolean cok = RolVeri.kademe(p, "d_peri") > 0; if (h != null && tickCount % 30 == 0 && hasLineOfSight(h)) { Guc.mermi(p, getEyePosition(), h.getBoundingBox().getCenter().subtract(getEyePosition()).normalize(), Guc.Buyu.ISIK, (float) getAttributeValue(Attributes.ATTACK_DAMAGE), 20); swing(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true); }
        if (tickCount % (cok ? 60 : 100) == 0) Guc.iyilestir(p, p, cok ? 2 : 1);
    }
    private void alan(ServerLevel l, ServerPlayer p) {
        int r = 9; if (tickCount % 4 == 0) for (int i = 0; i < 6; i++) { double a = (tickCount * .04) + i * Math.PI / 3; l.sendParticles(new DustParticleOptions(tur == Tur.SANCAK ? 0xff5a3a : 0x7dff8a, 1.1f), getX() + Math.cos(a) * r, getY() + .2, getZ() + Math.sin(a) * r, 1, 0, .05, 0, 0); }
        if (tickCount % 20 != 0) return;
        for (Player d : l.players()) if (d.distanceToSqr(this) < r * r && !d.isSpectator()) {
            if (tur == Tur.SANCAK) { d.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 45, 0, true, true)); d.addEffect(new MobEffectInstance(MobEffects.SPEED, 45, 0, true, true)); d.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 45, 0, true, true)); }
            else if (d instanceof ServerPlayer s) Guc.iyilestir(p, s, 1.5f);
        }
        if (tur == Tur.TOTEM) { for (LivingEntity e : Guc.dusmanlar(p, position(), r)) e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 45, 1)); for (Entity e : l.getEntities(this, getBoundingBox().inflate(r))) if (e instanceof Yoldas y && !y.tur.sabit()) y.heal(2); l.playSound(null, blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, .6f, 1.2f); }
    }
    void kaybol(ServerLevel l) { l.sendParticles(ParticleTypes.SOUL, getX(), getY() + 1, getZ(), 14, .3, .6, .3, .03); l.playSound(null, blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 1, 1); discard(); }
    @Override public boolean doHurtTarget(ServerLevel l, Entity e) {
        boolean ok = super.doHurtTarget(l, e); if (ok && e instanceof LivingEntity h) { if (tur == Tur.KEMIKDEV) { Vec3 v = h.position().subtract(position()).normalize(); h.push(v.x * .9, .35, v.z * .9); l.sendParticles(ParticleTypes.CRIT, h.getX(), h.getY() + 1, h.getZ(), 14, .4, .4, .4, .2); } if (tur == Tur.KURT) h.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1)); } return ok;
    }
    @Override public boolean hurtServer(ServerLevel l, DamageSource s, float f) { if (s.getEntity() instanceof Player || s.getEntity() instanceof Yoldas) return false; if (tur.sabit() || tur == Tur.PERI && s.getEntity() == null) return false; return super.hurtServer(l, s, f); }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDropLoot(ServerLevel l) { return false; }
    @Override public boolean isPushable() { return !tur.sabit(); }
    @Override public boolean causeFallDamage(double a, float b, DamageSource c) { return false; }
    @Override protected SoundEvent getAmbientSound() { return switch (tur) { case ISKELET, KEMIKDEV -> SoundEvents.SKELETON_AMBIENT; default -> null; }; }
    @Override protected SoundEvent getHurtSound(DamageSource d) { return tur == Tur.ISKELET || tur == Tur.KEMIKDEV ? SoundEvents.SKELETON_HURT : SoundEvents.AMETHYST_BLOCK_HIT; }
    @Override protected SoundEvent getDeathSound() { return tur == Tur.ISKELET || tur == Tur.KEMIKDEV ? SoundEvents.SKELETON_DEATH : SoundEvents.SOUL_ESCAPE.value(); }
    @Override protected void addAdditionalSaveData(ValueOutput o) { super.addAdditionalSaveData(o); if (sahip != null) o.putString("sahip", sahip.toString()); o.putInt("omur", omur); }
    @Override protected void readAdditionalSaveData(ValueInput i) { super.readAdditionalSaveData(i); String s = i.getStringOr("sahip", ""); if (!s.isEmpty()) sahip = UUID.fromString(s); omur = i.getIntOr("omur", -1); }
}

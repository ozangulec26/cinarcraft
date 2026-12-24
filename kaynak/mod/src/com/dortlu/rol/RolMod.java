package com.dortlu.rol;

import com.dortlu.content.ModContent;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.equipment.*;
import net.minecraft.world.phys.Vec3;
import java.util.*;

import static com.dortlu.content.ModContent.id;

/** Rol sistemi: kayıtlar, deneyim, pasif yetenekler, eşyalar. */
public class RolMod implements ModInitializer {
    /** [rol][kademe-1][kask, göğüslük, pantolon, bot, silah] */
    public static final Item[][][] SET = new Item[4][3][5];
    private static final int[][][] ZIRH = {{{2, 5, 6, 2}, {3, 6, 8, 3}, {4, 7, 9, 4}}, {{2, 3, 5, 1}, {2, 5, 6, 3}, {3, 6, 8, 3}}, {{1, 3, 4, 1}, {2, 4, 5, 2}, {3, 6, 7, 3}}, {{2, 3, 4, 1}, {2, 5, 6, 2}, {3, 6, 8, 3}}}; // kask, pantolon, göğüs, bot
    private static final String[] PARCA = {"kask", "gogusluk", "pantolon", "botlar"};
    static final Map<Integer, Long> ISARET = new HashMap<>(); static final Map<UUID, Long> NEFES = new HashMap<>(), ADIM = new HashMap<>();
    private static final Map<UUID, Float> SIFA = new HashMap<>();

    @Override public void onInitialize() {
        RolVeri.kaydet(); esyalar();
        for (Yoldas.Tur t : Yoldas.Tur.values()) {
            ResourceKey<EntityType<?>> k = ResourceKey.create(Registries.ENTITY_TYPE, id(t.id));
            t.tip = Registry.register(BuiltInRegistries.ENTITY_TYPE, k, EntityType.Builder.<Yoldas>of(Yoldas::new, MobCategory.MISC).sized(t.en, t.boy).clientTrackingRange(10).build(k));
            FabricDefaultAttributeRegistry.register(t.tip, Yoldas.ozellik(t));
        }
        PayloadTypeRegistry.serverboundPlay().register(RolPaket.Istek.TYPE, RolPaket.Istek.CODEC); PayloadTypeRegistry.clientboundPlay().register(RolPaket.Durum.TYPE, RolPaket.Durum.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(RolPaket.Istek.TYPE, (q, c) -> istek(c.player(), q.is(), q.deger()));
        ServerPlayConnectionEvents.JOIN.register((h, s, srv) -> { ServerPlayer p = h.player; if (RolVeri.rol(p) == null) Guc.is(y -> { if (y < 50) return true; if (p.connection != null && !p.hasDisconnected()) ServerPlayNetworking.send(p, new RolPaket.Durum(-1, 0, 0)); return false; }); });
        ServerTickEvents.END_SERVER_TICK.register(this::tick); ServerLifecycleEvents.SERVER_STOPPED.register(s -> { Guc.temizle(); ISARET.clear(); NEFES.clear(); ADIM.clear(); });
        ServerLivingEntityEvents.AFTER_DAMAGE.register(RolMod::hasarSonrasi); ServerLivingEntityEvents.AFTER_DEATH.register(RolMod::olum); ServerLivingEntityEvents.ALLOW_DEATH.register(RolMod::olebilir);
        UseItemCallback.EVENT.register((p, w, h) -> { ItemStack st = p.getItemInHand(h); int[] k = silahMi(st); if (k == null || k[0] < 2) return InteractionResult.PASS; if (p.getCooldowns().isOnCooldown(st)) return InteractionResult.FAIL; if (w.isClientSide()) return InteractionResult.SUCCESS; asa((ServerPlayer) p, st, k[0], k[1]); return InteractionResult.SUCCESS; });
        CommandRegistrationCallback.EVENT.register((d, r, e) -> d.register(Commands.literal("rol").executes(c -> { ServerPlayNetworking.send(c.getSource().getPlayerOrException(), new RolPaket.Durum(-1, 0, 0)); return 1; })
            .then(Commands.literal("xp").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("n", IntegerArgumentType.integer(1, 100000)).executes(c -> { xpVer(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "n")); return 1; })))
            .then(Commands.literal("sec").then(Commands.argument("r", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(c -> { istek(c.getSource().getPlayerOrException(), "sec", com.mojang.brigadier.arguments.StringArgumentType.getString(c, "r")); return 1; })))
            .then(Commands.literal("guc").then(Commands.argument("n", IntegerArgumentType.integer(1, 5)).executes(c -> { Guc.kullan(c.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(c, "n") - 1); return 1; })))
            .then(Commands.literal("hepsi").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).executes(c -> { ServerPlayer p = c.getSource().getPlayerOrException(); Rol q = RolVeri.rol(p); if (q == null) return 0; Map<String, Integer> m = new HashMap<>(); for (Rol.Dugum x : q.agac()) m.put(x.id(), x.kademe()); RolVeri.yaz(p, new RolVeri.Ilerleme(0, RolVeri.MAKS, 0, Map.copyOf(m))); for (int t = 1; t <= 3; t++) kusan(p, q, t); return 1; }))));
    }

    // ---- eşyalar
    private static Item.Properties lore(Item.Properties p, Rol r, int t, String... s) { List<Component> l = new ArrayList<>(); l.add(Component.literal(r.ad + " • " + r.setAd(t)).withStyle(x -> x.withColor(r.renk & 0xffffff).withItalic(false))); for (String a : s) l.add(Component.literal(a).withStyle(x -> x.withColor(ChatFormatting.GRAY).withItalic(false))); return p.component(DataComponents.LORE, new ItemLore(l)); }
    private static void esyalar() {
        String[] bonus = {"4 parça: +4 can, +%15 yakın hasar", "4 parça: +%12 ok hasarı, +%8 hız", "4 parça: +%15 büyü gücü, +1 iskelet", "4 parça: +%15 ışık gücü, sürekli yenilenme"};
        String[] kul = {"Yakın dövüş silahı", "Yay: çek ve bırak", "Sağ tık: büyü okur", "Sağ tık: dostu iyileştirir, düşmanı yakar"};
        for (Rol r : Rol.values()) for (int t = 1; t <= 3; t++) {
            int[] z = ZIRH[r.ordinal()][t - 1]; TagKey<Item> tamir = t == 1 ? (r == Rol.SAVASCI ? ItemTags.REPAIRS_IRON_ARMOR : ItemTags.REPAIRS_LEATHER_ARMOR) : t == 2 ? ItemTags.REPAIRS_DIAMOND_ARMOR : ItemTags.REPAIRS_NETHERITE_ARMOR; Rarity n = t == 1 ? Rarity.UNCOMMON : t == 2 ? Rarity.RARE : Rarity.EPIC;
            ArmorMaterial m = new ArmorMaterial(new int[]{22, 34, 45}[t - 1], Map.of(ArmorType.HELMET, z[0], ArmorType.LEGGINGS, z[1], ArmorType.CHESTPLATE, z[2], ArmorType.BOOTS, z[3], ArmorType.BODY, z[2]), 15 + t * 2, r == Rol.SAVASCI ? SoundEvents.ARMOR_EQUIP_NETHERITE : SoundEvents.ARMOR_EQUIP_LEATHER, t == 1 ? 0 : t == 2 ? 2 : 3.5f, r == Rol.SAVASCI ? .05f * t : 0, tamir, ResourceKey.create(EquipmentAssets.ROOT_ID, id("gokcelik")));
            ArmorType[] tip = {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS}; Item[] s = SET[r.ordinal()][t - 1];
            for (int i = 0; i < 4; i++) { Item.Properties p = lore(new Item.Properties().humanoidArmor(m, tip[i]).rarity(n), r, t, bonus[r.ordinal()]); if (t == 3) p = p.fireResistant(); s[i] = ModContent.item(r.id + "_" + PARCA[i] + t, p); }
            ToolMaterial a = t == 1 ? ToolMaterial.IRON : t == 2 ? ToolMaterial.DIAMOND : ToolMaterial.NETHERITE; Item.Properties p = lore(new Item.Properties().rarity(n), r, t, kul[r.ordinal()]); String ad = r.id + "_silah" + t;
            s[4] = switch (r) { case SAVASCI -> ModContent.item(ad, p.sword(a, t == 2 ? 6 : t == 3 ? 6 : 3.5f, t == 2 ? -2.9f : t == 3 ? -2.6f : -2.4f)); case OKCU -> ModContent.item(ad, Yay::new, p.durability(400 * t + 200).enchantable(12 + t)); default -> ModContent.item(ad, p.sword(a, 1.5f, -2.6f)); };
        }
    }
    public static class Yay extends BowItem { public Yay(Item.Properties p) { super(p); } }
    public static int[] silahMi(ItemStack s) { if (!s.isEmpty()) for (int r = 0; r < 4; r++) for (int t = 0; t < 3; t++) if (s.is(SET[r][t][4])) return new int[]{r, t + 1}; return null; }
    private static final EquipmentSlot[] YUVA = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public static boolean tamSet(Player p) { Rol r = RolVeri.rol(p); if (r == null) return false; for (int t = 0; t < 3; t++) { boolean ok = true; for (int i = 0; i < 4 && ok; i++) ok = p.getItemBySlot(YUVA[i]).is(SET[r.ordinal()][t][i]); if (ok) return true; } return false; }
    static void kusan(ServerPlayer p, Rol r, int t) {
        for (int i = 0; i < 5; i++) { ItemStack y = new ItemStack(SET[r.ordinal()][t - 1][i]); if (i < 4) { ItemStack e = p.getItemBySlot(YUVA[i]); p.setItemSlot(YUVA[i], y); y = e; } if (!y.isEmpty() && !p.getInventory().add(y)) p.spawnAtLocation(p.level(), y); }
        if (r == Rol.OKCU && t == 1) { ItemStack ok = new ItemStack(Items.ARROW, 64); if (!p.getInventory().add(ok)) p.spawnAtLocation(p.level(), ok); }
        p.level().playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_NETHERITE.value(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1);
    }
    private static final Object[][] BEDEL = {{Items.LEATHER, 8, Items.IRON_INGOT, 4}, {Items.IRON_INGOT, 16, Items.GOLD_INGOT, 8, Items.DIAMOND, 4}, {Items.DIAMOND, 8, Items.NETHERITE_INGOT, 2, Items.EMERALD, 4}};
    private static void ekipman(ServerPlayer p, Rol r, int t) {
        if (t < 1 || t > 3) return; if (RolVeri.seviye(p) < Rol.SET_SEVIYE[t] && !p.isCreative()) { Guc.mesaj(p, "§cSeviye " + Rol.SET_SEVIYE[t] + " gerekli"); return; }
        Object[] b = BEDEL[t - 1]; if (!p.isCreative()) { for (int i = 0; i < b.length; i += 2) if (p.getInventory().countItem((Item) b[i]) < (int) b[i + 1]) { Guc.mesaj(p, "§cGerekli: " + Rol.SET_BEDEL[t]); return; } for (int i = 0; i < b.length; i += 2) { Item q = (Item) b[i]; int kal = (int) b[i + 1]; for (int j = 0; j < p.getInventory().getContainerSize() && kal > 0; j++) { ItemStack x = p.getInventory().getItem(j); if (x.is(q)) { int a = Math.min(kal, x.getCount()); x.shrink(a); kal -= a; } } } }
        kusan(p, r, t); Guc.p(p.level(), ParticleTypes.TOTEM_OF_UNDYING, p.position().add(0, 1, 0), 40, .5, .3);
    }
    private static void asa(ServerPlayer p, ItemStack st, int r, int t) {
        Vec3 b = p.getLookAngle(), g = p.getEyePosition().add(b.scale(.9)).add(b.cross(new Vec3(0, 1, 0)).normalize().scale(.3)).add(0, -.25, 0); boolean kendi = RolVeri.rol(p) != null && RolVeri.rol(p).ordinal() == r; float c = kendi ? Guc.buyuCarpan(p) : .6f;
        if (r == 2) { Guc.mermi(p, g, b, Guc.Buyu.ARKAN, (3 + t * 1.6f) * c, 34); Guc.ses(p.level(), g, SoundEvents.ILLUSIONER_CAST_SPELL, .7f, 1.4f); } else { Guc.mermi(p, g, b, Guc.Buyu.ISIK, (2 + t * 1.3f) * c, 30); Guc.ses(p.level(), g, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.2f); }
        p.getCooldowns().addCooldown(st, 14 - t); if (p.getRandom().nextInt(4) == 0 && !p.isCreative()) st.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
    }

    // ---- istekler
    static void istek(ServerPlayer p, String is, String deger) {
        if (is.equals("sec")) {
            Rol r = Rol.bul(deger); if (r == null || r == RolVeri.rol(p)) return; boolean ilk = !RolVeri.al(p).ilerleme().containsKey(r.id); for (Yoldas.Tur t : Yoldas.Tur.values()) for (Yoldas y : Yoldas.hepsi(p, t)) y.kaybol(p.level()); RolVeri.rolSec(p, r); if (ilk) kusan(p, r, 1); ozellikler(p); p.setHealth(p.getMaxHealth());
            ServerLevel l = p.level(); Guc.halka(l, p.position(), 2, r.renk, 2); Guc.toz(l, r.renk, 2, p.getX(), p.getY() + 1, p.getZ(), 60, .7); Guc.ses(l, p.position(), SoundEvents.TOTEM_USE, .7f, 1.2f);
            l.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§7" + p.getName().getString() + " artık bir ").append(Component.literal(r.ad).withStyle(s -> s.withColor(r.renk & 0xffffff).withBold(true))), false); return;
        }
        Rol r = RolVeri.rol(p); if (r == null) return; RolVeri.Ilerleme i = RolVeri.al(p).aktif();
        switch (is) {
            case "guc" -> { try { Guc.kullan(p, Integer.parseInt(deger)); } catch (NumberFormatException e) { } }
            case "ogren" -> { Rol.Dugum d = Rol.dugum(deger); if (d == null || !r.agac().contains(d) || RolVeri.engel(r, i, d) != null) return; var m = new HashMap<>(i.dugum()); m.merge(d.id(), 1, Integer::sum); RolVeri.yaz(p, new RolVeri.Ilerleme(i.xp(), i.seviye(), i.sayac(), Map.copyOf(m))); ozellikler(p); Guc.ses(p.level(), p.position(), SoundEvents.ENCHANTMENT_TABLE_USE, 1, 1.2f); }
            case "sifirla" -> { if (!p.isCreative()) { if (p.experienceLevel < 3) { Guc.mesaj(p, "§cAğacı sıfırlamak 3 deneyim seviyesi ister"); return; } p.giveExperienceLevels(-3); } RolVeri.yaz(p, new RolVeri.Ilerleme(i.xp(), i.seviye(), i.sayac(), Map.of(r.slot(0).id(), 1))); ozellikler(p); }
            case "ekipman" -> { try { ekipman(p, r, Integer.parseInt(deger)); } catch (NumberFormatException e) { } }
        }
    }

    // ---- deneyim
    static void xpVer(ServerPlayer p, int n) {
        Rol r = RolVeri.rol(p); if (r == null || n <= 0) return; RolVeri.Ilerleme i = RolVeri.al(p).aktif(); if (i.seviye() >= RolVeri.MAKS) return; int xp = i.xp() + Math.round(n * (1 + .15f * Guc.k(p, "s_ganimet"))), sv = i.seviye(); boolean at = false;
        while (sv < RolVeri.MAKS && xp >= RolVeri.gereken(sv)) { xp -= RolVeri.gereken(sv); sv++; at = true; } if (sv >= RolVeri.MAKS) xp = 0; RolVeri.yaz(p, new RolVeri.Ilerleme(xp, sv, i.sayac(), i.dugum()));
        if (at) { ServerPlayNetworking.send(p, new RolPaket.Durum(-2, sv, 0)); ServerLevel l = p.level(); Guc.ses(l, p.position(), SoundEvents.PLAYER_LEVELUP, 1, .8f); Guc.toz(l, r.renk, 1.8f, p.getX(), p.getY() + 1, p.getZ(), 50, .6); }
    }
    private static int say(ServerPlayer p, int ek) { RolVeri.Ilerleme i = RolVeri.al(p).aktif(); int s = i.sayac() + ek; RolVeri.yaz(p, new RolVeri.Ilerleme(i.xp(), i.seviye(), s, i.dugum())); return s; }
    static void sifaVerdi(ServerPlayer p, float f) {
        float t = SIFA.merge(p.getUUID(), f, Float::sum); if (t < 5) return; SIFA.put(p.getUUID(), 0f); xpVer(p, 2); int maks = Guc.k(p, "d_peri") > 0 ? 2 : 1; List<Yoldas> l = Yoldas.hepsi(p, Yoldas.Tur.PERI); if (l.size() >= maks) return; if (say(p, 1) >= 4) { say(p, -4); Yoldas.cagir(p, Yoldas.Tur.PERI, p.position().add(0, 2, 0), 20 + Guc.sv(p) * .5, 3 + Guc.sv(p) * .1, -1); Guc.p(p.level(), ParticleTypes.END_ROD, p.position().add(0, 2, 0), 30, .3, .1); Guc.mesaj(p, "§eBir Işık Perisi geldi!"); }
    }
    static void iskelet(ServerPlayer p, Vec3 v) {
        int maks = 4 + Guc.k(p, "b_ordu") + (tamSet(p) ? 1 : 0); List<Yoldas> l = Yoldas.hepsi(p, Yoldas.Tur.ISKELET); if (l.size() >= maks) { Yoldas z = l.getFirst(); for (Yoldas y : l) if (y.getHealth() < z.getHealth()) z = y; z.discard(); }
        Yoldas.cagir(p, Yoldas.Tur.ISKELET, v, 20 + 8 * Guc.k(p, "b_kemik") + Guc.sv(p) * .5, 4 + 2 * Guc.k(p, "b_celik") + Guc.sv(p) * .1, -1); ServerLevel w = p.level(); Guc.p(w, ParticleTypes.SOUL_FIRE_FLAME, v.add(0, .3, 0), 24, .3, .05); Guc.p(w, ParticleTypes.SOUL, v.add(0, .6, 0), 8, .3, .04); Guc.halka(w, v, 1.1, 0x4dff9a, 1.4f); Guc.ses(w, v, SoundEvents.SOUL_ESCAPE.value(), 1.4f, .8f);
    }
    private static void olum(LivingEntity e, DamageSource s) {
        ISARET.remove(e.getId()); if (!(e.level() instanceof ServerLevel l) || e instanceof Player || e instanceof Yoldas) return; ServerPlayer p = s.getEntity() instanceof ServerPlayer q ? q : s.getEntity() instanceof Yoldas y ? y.sahip() : null; if (p == null) return;
        int n = e instanceof Enemy ? Math.max(3, Math.round(e.getMaxHealth() / 4)) : 1; xpVer(p, Math.min(n, 150)); for (ServerPlayer d : Guc.dostlar(p, 28)) if (d != p) xpVer(d, Math.max(1, Math.min(n, 150) * (RolVeri.rol(d) == Rol.DESTEKCI ? 3 : 2) / 4));
        Rol r = RolVeri.rol(p); if (r == null) return; Vec3 v = e.position();
        switch (r) {
            case SAVASCI -> {
                int kan = Guc.k(p, "s_kan"); if (kan > 0) p.heal(2 * kan); int na = Guc.k(p, "s_nara"); if (na > 0) for (ServerPlayer d : Guc.dostlar(p, 12)) d.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 80 * na, 0));
                if (e instanceof Enemy) { int g = Guc.k(p, "s_ganimet"); if (g > 0 && p.getRandom().nextFloat() < .06f * g) e.spawnAtLocation(l, new ItemStack(p.getRandom().nextInt(3) == 0 ? Items.EMERALD : Items.GOLD_INGOT)); boolean ye = Guc.k(p, "s_yemin") > 0; int ger = ye ? 5 : 8; if (say(p, 1) >= ger) { say(p, -ger); if (Yoldas.hepsi(p, Yoldas.Tur.MUHAFIZ).size() < (ye ? 2 : 1)) { Yoldas.cagir(p, Yoldas.Tur.MUHAFIZ, v, 50 + Guc.sv(p), 7 + Guc.sv(p) * .15, 20 * 60); ruh(l, v); Guc.mesaj(p, "§bDüşen bir silahdaşın yanına döndü!"); } } }
            }
            case OKCU -> {
                if (e instanceof Enemy) { boolean su = Guc.k(p, "o_suru") > 0; int ger = su ? 4 : 6; if (say(p, 1) >= ger) { say(p, -ger); if (Yoldas.hepsi(p, Yoldas.Tur.KURT).size() < (su ? 3 : 1)) { Yoldas.cagir(p, Yoldas.Tur.KURT, Guc.yanYer(p, 2), 28 + Guc.sv(p) * .7, 5 + Guc.sv(p) * .12, 20 * 180); ruh(l, p.position()); Guc.ses(l, p.position(), SoundEvents.WOLF_SOUNDS.values().iterator().next().adultSounds().growlSound().value(), 1.5f, .8f); Guc.mesaj(p, "§bRuh Kurdu yanına geldi!"); } } }
                if (Guc.k(p, "o_zincir") > 0 && s.getDirectEntity() instanceof AbstractArrow a && !a.entityTags().contains("cinar_seken")) { int c = 0; for (LivingEntity h : Guc.dusmanlar(p, v, 12)) { if (c++ >= 3) break; Vec3 b = v.add(0, 1.2, 0); Guc.ok(p, b, h.getBoundingBox().getCenter().subtract(b).normalize(), 2.4f, 2, true); } }
            }
            case BUYUCU -> {
                int ru = Guc.k(p, "b_ruh"); if (ru > 0) p.heal(1.5f * ru); Vec3 y = l.getBlockState(net.minecraft.core.BlockPos.containing(v)).getCollisionShape(l, net.minecraft.core.BlockPos.containing(v)).isEmpty() ? v : Guc.yanYer(p, 2); iskelet(p, y);
                if (Guc.k(p, "b_dev") > 0 && say(p, 1) >= 8) { say(p, -8); if (Yoldas.hepsi(p, Yoldas.Tur.KEMIKDEV).isEmpty()) { Yoldas.cagir(p, Yoldas.Tur.KEMIKDEV, y, 90 + Guc.sv(p) * 2, 10 + Guc.sv(p) * .25, -1); Guc.halka(l, y, 2, 0x4dff9a, 2); Guc.ses(l, y, SoundEvents.WITHER_SKELETON_DEATH, 1.5f, .6f); Guc.mesaj(p, "§aKemik Dev mezarından kalktı!"); } }
                if (Guc.k(p, "b_patlama") > 0 && s.is(DamageTypeTags.WITCH_RESISTANT_TO)) Guc.is(t -> { if (t < 3) return true; Guc.patla(p, v, 3, 5 * Guc.buyuCarpan(p), true); return false; });
            }
            case DESTEKCI -> { if (e instanceof Enemy) sifaVerdi(p, 3); }
        }
    }
    private static void ruh(ServerLevel l, Vec3 v) { Guc.p(l, ParticleTypes.SOUL_FIRE_FLAME, v.add(0, .5, 0), 30, .4, .06); Guc.halka(l, v, 1.4, 0x7fd4ff, 1.8f); Guc.ses(l, v, SoundEvents.SOUL_ESCAPE.value(), 2, .7f); }

    // ---- hasar
    /** mixin'den çağrılır; negatif dönerse saldırı boşa gider */
    public static float hasar(LivingEntity k, ServerLevel l, DamageSource s, float f) {
        Entity d = s.getDirectEntity(); long n = l.getGameTime();
        if (s.getEntity() instanceof ServerPlayer p && k != p) {
            Rol r = RolVeri.rol(p); boolean ok = d instanceof AbstractArrow, yakin = d == p && s.is(DamageTypeTags.IS_PLAYER_ATTACK);
            if (r == Rol.SAVASCI && yakin) { f *= 1.1f * (1 + .07f * Guc.k(p, "s_celik")) * (1 + .01f * Guc.sv(p)) * (tamSet(p) ? 1.15f : 1); if (k.getHealth() < k.getMaxHealth() * .35f) f *= 1 + .15f * Guc.k(p, "s_cellat"); }
            if (r == Rol.OKCU && ok) { f *= Guc.okCarpan(p); if (k.distanceToSqr(p) > 144) f *= 1 + .1f * Guc.k(p, "o_menzil"); if (p.getRandom().nextFloat() < .08f * Guc.k(p, "o_zayif")) { f *= 2; Guc.p(l, ParticleTypes.ENCHANTED_HIT, k.getBoundingBox().getCenter(), 20, .3, .4); Guc.ses(l, k.position(), SoundEvents.PLAYER_ATTACK_CRIT, 1.5f, 1.2f); } }
            Long i = ISARET.get(k.getId()); if (i != null) { if (i > n) f *= 1.2f; else ISARET.remove(k.getId()); }
            f *= 1 + .05f * enYuksek(p, "d_cesaret");
        }
        if (k instanceof ServerPlayer p && !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            Rol r = RolVeri.rol(p);
            if (r == Rol.OKCU) { if (s.is(DamageTypeTags.IS_FALL)) { int c = Guc.k(p, "o_kedi"); if (c >= 3) return -1; f *= .5f - .17f * c; } else if (s.getEntity() instanceof LivingEntity && p.getRandom().nextFloat() < .07f * Guc.k(p, "o_kacis")) { Guc.p(l, ParticleTypes.CLOUD, p.position().add(0, 1, 0), 12, .3, .06); Guc.ses(l, p.position(), SoundEvents.PLAYER_ATTACK_NODAMAGE, 1, 1.6f); Guc.mesaj(p, "§fKaçındın!"); return -1; } }
            if (r == Rol.SAVASCI) f *= 1 - .05f * Guc.k(p, "s_sarsilmaz"); if (r == Rol.BUYUCU) f *= 1 - .06f * Guc.k(p, "b_kalkan"); f *= 1 - .05f * enYuksek(p, "d_kader");
        }
        return f;
    }
    /** yakındaki destekçilerin en yüksek kademesi */
    private static int enYuksek(ServerPlayer p, String id) { int e = 0; for (ServerPlayer d : p.level().players()) if (RolVeri.rol(d) == Rol.DESTEKCI && !d.isSpectator() && d.distanceToSqr(p) < 196) e = Math.max(e, Guc.k(d, id)); return e; }
    private static void hasarSonrasi(LivingEntity k, DamageSource s, float t, float alinan, boolean blok) {
        if (!(k.level() instanceof ServerLevel l)) return; long n = l.getGameTime();
        if (s.getEntity() instanceof ServerPlayer p && RolVeri.rol(p) == Rol.OKCU && s.getDirectEntity() instanceof AbstractArrow && k != p) {
            int z = Guc.k(p, "o_zehir"), b = Guc.k(p, "o_buz"), pt = Guc.k(p, "o_patlar"); if (z > 0) k.addEffect(new MobEffectInstance(MobEffects.POISON, 40 * z, 1)); if (b > 0) { k.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30 * b, 2)); k.setTicksFrozen(Math.min(200, k.getTicksFrozen() + 60 * b)); Guc.p(l, ParticleTypes.SNOWFLAKE, k.position().add(0, 1, 0), 10, .3, .05); }
            if (Guc.k(p, "o_isaret") > 0) { ISARET.put(k.getId(), n + 160); k.addEffect(new MobEffectInstance(MobEffects.GLOWING, 160, 0)); } if (pt > 0 && p.getRandom().nextFloat() < .08f * pt) { Vec3 v = k.position(); Guc.is(y -> { if (y < 1) return true; Guc.patla(p, v, 3, 6 * Guc.okCarpan(p), false); return false; }); }
        }
        if (k instanceof ServerPlayer p && alinan > 0 && p.isAlive()) {
            Rol r = RolVeri.rol(p); LivingEntity sal = s.getDirectEntity() instanceof LivingEntity x && x != p ? x : null;
            if (r == Rol.SAVASCI) { int di = Guc.k(p, "s_diken"); if (di > 0 && sal != null && !s.is(DamageTypeTags.AVOIDS_GUARDIAN_THORNS)) sal.hurtServer(l, l.damageSources().thorns(p), Math.max(.5f, t * .12f * di)); if (Guc.k(p, "s_cilgin") > 0 && p.getHealth() < p.getMaxHealth() * .35f) { p.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 120, 1)); p.addEffect(new MobEffectInstance(MobEffects.HASTE, 120, 2)); Guc.toz(l, 0xff3a2a, 1.6f, p.getX(), p.getY() + 1, p.getZ(), 16, .4); } }
            if (r == Rol.BUYUCU) { if (sal != null && Guc.k(p, "b_buzderi") > 0) sal.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1)); if (Guc.k(p, "b_adim") > 0 && p.getHealth() < p.getMaxHealth() * .3f && ADIM.getOrDefault(p.getUUID(), 0L) < n) { ADIM.put(p.getUUID(), n + 1200); Vec3 v = Guc.yanYer(p, 9); Guc.p(l, ParticleTypes.REVERSE_PORTAL, p.position().add(0, 1, 0), 50, .4, .2); p.teleportTo(v.x, v.y, v.z); Guc.p(l, ParticleTypes.PORTAL, v.add(0, 1, 0), 50, .4, .3); Guc.ses(l, v, SoundEvents.ENDERMAN_TELEPORT, 1, 1.2f); Guc.mesaj(p, "§5Boyut Adımı!"); } }
        }
    }
    private static boolean olebilir(LivingEntity e, DamageSource s, float f) {
        if (!(e instanceof ServerPlayer p) || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return true; ServerLevel l = p.level(); long n = l.getGameTime();
        if (RolVeri.rol(p) == Rol.SAVASCI && Guc.k(p, "s_nefes") > 0 && NEFES.getOrDefault(p.getUUID(), 0L) < n) { NEFES.put(p.getUUID(), n + 3600); kurtar(p, "§6Son Nefes: ayaktasın!"); return false; }
        for (ServerPlayer d : l.players()) if (d != p && RolVeri.rol(d) == Rol.DESTEKCI && Guc.k(d, "d_melek") > 0 && d.isAlive() && d.distanceToSqr(p) < 400 && NEFES.getOrDefault(d.getUUID(), 0L) < n) { NEFES.put(d.getUUID(), n + 3600); kurtar(p, "§e" + d.getName().getString() + " seni kurtardı!"); Guc.mesaj(d, "§eMelek Dokunuşu: " + p.getName().getString() + " kurtuldu!"); return false; }
        return true;
    }
    private static void kurtar(ServerPlayer p, String m) { p.setHealth(Math.max(4, p.getMaxHealth() * .35f)); p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1)); p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 80, 2)); Guc.p(p.level(), ParticleTypes.TOTEM_OF_UNDYING, p.position().add(0, 1, 0), 60, .4, .4); Guc.ses(p.level(), p.position(), SoundEvents.TOTEM_USE, 1, 1); Guc.mesaj(p, m); }

    // ---- sürekli etkiler
    private void tick(MinecraftServer s) {
        Guc.tick(); int t = s.getTickCount(); if (t % 20 != 0) return;
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            ozellikler(p); Rol r = RolVeri.rol(p); if (r == null || !p.isAlive() || p.isSpectator()) continue; boolean set = tamSet(p);
            if (r == Rol.DESTEKCI) { int a = Guc.k(p, "d_aura"), b = Guc.k(p, "d_bereket"); if (t % (a > 0 ? 80 : 160) == 0) for (ServerPlayer d : Guc.dostlar(p, 9)) if (d.getHealth() < d.getMaxHealth()) Guc.iyilestir(p, d, Math.max(1, a)); if (b > 0 && t % (400 - 80 * b) == 0) for (ServerPlayer d : Guc.dostlar(p, 10)) d.getFoodData().eat(1, .4f); if (set && t % 60 == 0 && p.getHealth() < p.getMaxHealth()) p.heal(1); }
            if (r == Rol.BUYUCU && set && t % 40 == 0) Guc.toz(p.level(), 0xb060ff, .9f, p.getX(), p.getY() + .1, p.getZ(), 3, .35);
        }
        if (t % 1200 == 0) ISARET.values().removeIf(x -> x < s.overworld().getGameTime());
    }
    private static final Map<UUID, Long> BOY = new HashMap<>();
    static void boy(ServerPlayer p, double k, int sure) { AttributeInstance a = p.getAttribute(Attributes.SCALE); Identifier i = id("rol_boy"); a.addOrUpdateTransientModifier(new AttributeModifier(i, k - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); Guc.is(y -> { if (y < sure) return true; AttributeInstance b = p.getAttribute(Attributes.SCALE); if (b != null) b.removeModifier(i); return false; }); }
    private static void oz(ServerPlayer p, Holder<Attribute> h, String ad, double v, AttributeModifier.Operation o) { AttributeInstance a = p.getAttribute(h); if (a == null) return; Identifier i = id("rol_" + ad); if (Math.abs(v) < 1e-6) { if (a.hasModifier(i)) a.removeModifier(i); return; } AttributeModifier e = a.getModifier(i); if (e == null || Math.abs(e.amount() - v) > 1e-6) a.addOrUpdateTransientModifier(new AttributeModifier(i, v, o)); }
    static void ozellikler(ServerPlayer p) {
        Rol r = RolVeri.rol(p); double can = 0, zirh = 0, hiz = 0, sav = 0, kac = r == null ? 0 : Math.floor(Guc.sv(p) / 10) * 2; boolean set = tamSet(p);
        if (r != null) switch (r) {
            case SAVASCI -> { can = 8 + 2 * Guc.k(p, "s_deri") + (set ? 4 : 0); zirh = 2; hiz = -.04 + .04 * Guc.k(p, "s_sefer"); sav = Math.min(1, .1 + .2 * Guc.k(p, "s_sarsilmaz")); }
            case OKCU -> { can = -2; hiz = .08 + .04 * Guc.k(p, "o_adim") + (set ? .08 : 0); }
            case BUYUCU -> { can = -4; zirh = 2 * Guc.k(p, "b_buzderi"); }
            case DESTEKCI -> can = 2;
        }
        hiz += .03 * enYuksek(p, "d_tempo");
        oz(p, Attributes.MAX_HEALTH, "can", can + kac, AttributeModifier.Operation.ADD_VALUE); oz(p, Attributes.ARMOR, "zirh", zirh, AttributeModifier.Operation.ADD_VALUE); oz(p, Attributes.MOVEMENT_SPEED, "hiz", hiz, AttributeModifier.Operation.ADD_MULTIPLIED_BASE); oz(p, Attributes.KNOCKBACK_RESISTANCE, "savrulma", sav, AttributeModifier.Operation.ADD_VALUE);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }
}

package com.dortlu;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.Filterable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.Level;

import java.util.*;
import java.util.function.Predicate;

/** Manhunt görevleri: kolay ve zor görevler, tamamlayana altın. /manhunt menüsündeki kitaptan okunur. */
public class Gorevler implements ModInitializer {
    record Gorev(String id, String ad, String aciklama, boolean zor, Predicate<ServerPlayer> kosul) {}
    static final int KOLAY_ODUL = 30, ZOR_ODUL = 30; // kategorideki görevlerin HEPSİ bitince
    static final String KITAP_AD = "Görev Kitabı";

    static boolean var(ServerPlayer p, Item i) {
        for (int s = 0; s < p.getInventory().getContainerSize(); s++) if (p.getInventory().getItem(s).is(i)) return true;
        return false;
    }
    static boolean boyut(ServerPlayer p, String ns, String ad) { return p.level().dimension().identifier().equals(Identifier.fromNamespaceAndPath(ns, ad)); }

    static final List<Gorev> LISTE = List.of(
        new Gorev("demir", "Demir Çağı", "Bir demir külçesi elde et", false, p -> var(p, Items.IRON_INGOT)),
        new Gorev("ekmek", "Ekmek Parası", "Bir ekmek elde et", false, p -> var(p, Items.BREAD)),
        new Gorev("kalkan", "Kalkanlı", "Bir kalkan elde et", false, p -> var(p, Items.SHIELD)),
        new Gorev("kova", "Kovacı", "Su kovası doldur", false, p -> var(p, Items.WATER_BUCKET)),
        new Gorev("inci", "İnci Avcısı", "Bir ender incisi elde et", false, p -> var(p, Items.ENDER_PEARL)),
        new Gorev("nether", "Sıcak Ayaklar", "Nether'e gir", false, p -> p.level().dimension() == Level.NETHER),
        new Gorev("elmas", "Elmas Kafa", "Bir elmas bul", true, p -> var(p, Items.DIAMOND)),
        new Gorev("blaze", "Blaze Avcısı", "Bir blaze çubuğu elde et", true, p -> var(p, Items.BLAZE_ROD)),
        new Gorev("goz", "Ender Gözü", "Bir ender gözü yap", true, p -> var(p, Items.ENDER_EYE)),
        new Gorev("zirh", "Demir Adam", "Aynı anda 4 parça zırh giy", true, p -> {
            for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
                if (p.getItemBySlot(s).isEmpty()) return false;
            return true; }),
        new Gorev("end", "Son Durak", "End'e gir", true, p -> p.level().dimension() == Level.END),
        new Gorev("rakip", "Rakip Avı", "Rakip takımdan birini öldür", true, p -> false)
    );
    static final Map<UUID, Set<String>> BITEN = new HashMap<>();

    public static void sifirla() { BITEN.clear(); }

    static boolean oyuncu(ServerPlayer p) { return ManhuntMenu.avcilar().contains(p.getUUID()) || ManhuntMenu.kacanlar().contains(p.getUUID()); }

    static void tamamla(ServerPlayer p, Gorev g) {
        Set<String> b = BITEN.computeIfAbsent(p.getUUID(), k -> new HashSet<>());
        if (!b.add(g.id())) return;
        long toplam = LISTE.stream().filter(x -> x.zor() == g.zor()).count();
        long biten = LISTE.stream().filter(x -> x.zor() == g.zor() && b.contains(x.id())).count();
        p.sendSystemMessage(Component.literal("✔ Görev tamamlandı: ").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
            .append(Component.literal(g.ad() + (g.zor() ? " (Zor " : " (Kolay ") + biten + "/" + toplam + ")").withStyle(g.zor() ? ChatFormatting.GOLD : ChatFormatting.YELLOW)), false);
        if (biten == toplam) {
            int odul = g.zor() ? ZOR_ODUL : KOLAY_ODUL;
            Market.ekle(p, odul, (g.zor() ? "Tüm zor" : "Tüm kolay") + " görevler");
            p.sendSystemMessage(Component.literal("★ " + (g.zor() ? "Bütün ZOR" : "Bütün KOLAY") + " görevleri bitirdin! +" + odul + " altın").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        }
        ManhuntMenu.ses(p, SoundEvents.PLAYER_LEVELUP, 1.4f);
        kitabiGuncelle(p);
    }

    @Override public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register((MinecraftServer s) -> {
            if (s.getTickCount() % 20 != 0) return;
            for (ServerPlayer p : s.getPlayerList().getPlayers()) {
                if (!oyuncu(p)) continue;
                Set<String> b = BITEN.getOrDefault(p.getUUID(), Set.of());
                for (Gorev g : LISTE) if (!b.contains(g.id()) && g.kosul().test(p)) tamamla(p, g);
            }
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((olen, kaynak) -> {
            if (!(olen instanceof ServerPlayer o) || !(kaynak.getEntity() instanceof ServerPlayer k) || o == k) return;
            boolean rakip = (ManhuntMenu.avcilar().contains(k.getUUID()) && ManhuntMenu.kacanlar().contains(o.getUUID()))
                         || (ManhuntMenu.kacanlar().contains(k.getUUID()) && ManhuntMenu.avcilar().contains(o.getUUID()));
            if (rakip) for (Gorev g : LISTE) if (g.id().equals("rakip")) tamamla(k, g);
        });
    }

    // ---------- kitap ----------
    static ItemStack kitap(ServerPlayer p) {
        Set<String> b = BITEN.getOrDefault(p.getUUID(), Set.of());
        List<Filterable<Component>> sayfalar = new ArrayList<>();
        for (boolean zor : new boolean[]{false, true}) {
            MutableComponent s = Component.literal(zor ? "ZOR GÖREVLER\n" : "KOLAY GÖREVLER\n").withStyle(zor ? ChatFormatting.DARK_RED : ChatFormatting.DARK_GREEN, ChatFormatting.BOLD)
                .append(Component.literal("Hepsini bitir: " + (zor ? ZOR_ODUL : KOLAY_ODUL) + " altın\n\n").withStyle(ChatFormatting.GOLD).withStyle(st -> st.withBold(false)));
            for (Gorev g : LISTE) if (g.zor() == zor) {
                boolean ok = b.contains(g.id());
                s.append(Component.literal(ok ? "✔ " : "✘ ").withStyle(st -> st.withBold(false).withColor(ok ? ChatFormatting.DARK_GREEN : ChatFormatting.DARK_RED)))
                 .append(Component.literal(g.ad() + "\n").withStyle(st -> st.withBold(false).withColor(ChatFormatting.BLACK).withStrikethrough(ok)))
                 .append(Component.literal("  " + g.aciklama() + "\n").withStyle(st -> st.withBold(false).withColor(ChatFormatting.DARK_GRAY)));
            }
            sayfalar.add(Filterable.passThrough(s));
        }
        int bitti = b.size();
        sayfalar.add(Filterable.passThrough(Component.literal("İLERLEME\n\n").withStyle(ChatFormatting.DARK_BLUE, ChatFormatting.BOLD)
            .append(Component.literal(bitti + " / " + LISTE.size() + " görev tamam\n\n").withStyle(st -> st.withBold(false).withColor(ChatFormatting.BLACK)))
            .append(Component.literal("Görevler oyun başlayınca sıfırlanır. Bir kategorideki bütün görevleri bitirince 30 altın kazanırsın.").withStyle(st -> st.withBold(false).withColor(ChatFormatting.DARK_GRAY)))));
        ItemStack k = new ItemStack(Items.WRITTEN_BOOK);
        k.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough(KITAP_AD), "Manhunt", 0, sayfalar, true));
        return k;
    }
    static boolean gorevKitabi(ItemStack s) {
        if (!s.is(Items.WRITTEN_BOOK)) return false;
        WrittenBookContent c = s.get(DataComponents.WRITTEN_BOOK_CONTENT);
        return c != null && KITAP_AD.equals(c.title().raw());
    }
    static void kitabiGuncelle(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (gorevKitabi(p.getInventory().getItem(i))) p.getInventory().setItem(i, kitap(p));
    }
    public static void kitapAc(ServerPlayer p) {
        p.closeContainer();
        ItemStack yeni = kitap(p);
        ItemStack el = p.getMainHandItem();
        if (el.isEmpty() || gorevKitabi(el)) {
            p.setItemInHand(InteractionHand.MAIN_HAND, yeni);
            p.openItemGui(yeni, InteractionHand.MAIN_HAND);
            return;
        }
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (gorevKitabi(p.getInventory().getItem(i))) { p.getInventory().setItem(i, yeni); yeni = null; break; }
        if (yeni != null) p.getInventory().add(yeni);
        p.sendSystemMessage(Component.literal("Görev Kitabı envanterinde. Eline alıp sağ tıkla (ya da elin boşken menüden tekrar aç).").withStyle(ChatFormatting.YELLOW), false);
    }
}

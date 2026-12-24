package com.dortlu.content;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.world.item.*;
import java.util.*;
import java.util.function.Function;
/** RPG sürümünün eşya kaydı. */
public final class ModContent {
    public static final List<Item> TAB_ITEMS = new ArrayList<>();
    private ModContent() { }
    public static Identifier id(String s) { return Identifier.fromNamespaceAndPath("modsoforosbular", s); }
    public static Item item(String ad, Item.Properties p) { return item(ad, Item::new, p); }
    public static Item item(String ad, Function<Item.Properties, Item> f, Item.Properties p) { ResourceKey<Item> k = ResourceKey.create(Registries.ITEM, id(ad)); Item i = Registry.register(BuiltInRegistries.ITEM, k, f.apply(p.setId(k))); TAB_ITEMS.add(i); return i; }
    public static void sekme() {
        ResourceKey<CreativeModeTab> k = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("rpg"));
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, k, FabricCreativeModeTab.builder().title(Component.literal("ÇınarCraft RPG")).icon(() -> new ItemStack(TAB_ITEMS.get(4))).build());
        net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents.modifyOutputEvent(k).register(o -> { for (Item i : TAB_ITEMS) o.accept(new ItemStack(i)); });
    }
}

package com.dortlu;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.item.alchemy.*;
import static net.minecraft.world.item.Items.*;
import static com.dortlu.ManhuntMenu.*;
final class ChestLoot {
 record Gift(Item item,int count){}
 private static Gift g(Item i,int n){return new Gift(i,n);}
 private static Gift g(Item i){return g(i,1);}
 static final Gift[][] standard={
  {g(IRON_INGOT,5),g(GOLD_INGOT,4),g(COPPER_INGOT,12),g(COAL,16),g(LAPIS_LAZULI,18),g(REDSTONE,24),g(EMERALD,5),g(QUARTZ,16),g(AMETHYST_SHARD,12),g(COOKED_BEEF,8),g(COOKED_CHICKEN,10),g(BAKED_POTATO,14),g(PUMPKIN_PIE,8),g(BREAD,12),g(COOKED_SALMON,10),g(SUGAR_CANE,16),g(LEATHER,8),g(STRING,12),g(BOOK,6),g(PAPER,24),g(GUNPOWDER,8),g(FLINT,8),g(FEATHER,12),g(OAK_LOG,12),g(SPRUCE_LOG,12),g(STONE_BRICKS,48),g(GLASS,32),g(OBSIDIAN,4),g(SCAFFOLDING,24),g(HAY_BLOCK,6),g(SAND,32),g(NETHERRACK,48),g(SOUL_SAND,12),g(GLOWSTONE,8),g(MOSS_BLOCK,16),g(TORCH,32),g(LADDER,24),g(CHEST,4),g(FURNACE,3),g(BUCKET),g(FLINT_AND_STEEL),g(SHEARS),g(FISHING_ROD),g(COMPASS),g(IRON_SHOVEL),g(ARROW,24),g(RAIL,20),g(BONE_MEAL,24),g(LEAD,2),g(BUNDLE),g(LEATHER_BOOTS),g(LEATHER_HELMET),g(LEATHER_LEGGINGS),g(LEATHER_CHESTPLATE)},
  {g(IRON_BLOCK,2),g(GOLD_BLOCK),g(EMERALD_BLOCK),g(DIAMOND,2),g(REDSTONE_BLOCK,4),g(LAPIS_BLOCK,4),g(CRYING_OBSIDIAN,6),g(BLACKSTONE,48),g(BOOKSHELF,5),g(PISTON,5),g(STICKY_PISTON,3),g(ANVIL),g(BREWING_STAND),g(BLAST_FURNACE),g(HOPPER,3),g(SMOKER),g(OBSIDIAN,12),g(WATER_BUCKET),g(LAVA_BUCKET),g(POWDER_SNOW_BUCKET),g(IRON_PICKAXE),g(IRON_AXE),g(IRON_SWORD),g(IRON_HELMET),g(IRON_CHESTPLATE),g(IRON_LEGGINGS),g(IRON_BOOTS),g(CHAINMAIL_CHESTPLATE),g(BOW),g(CROSSBOW),g(SHIELD),g(SADDLE),g(SPYGLASS),g(GOLDEN_CARROT,12),g(GOLDEN_APPLE),g(ENDER_PEARL,2),g(BLAZE_ROD,3),g(NETHER_WART,8),g(SLIME_BALL,8),g(EXPERIENCE_BOTTLE,16),g(FIREWORK_ROCKET,16),g(WIND_CHARGE,8),g(SPECTRAL_ARROW,16),g(COBWEB,5),g(TNT,4),g(NAUTILUS_SHELL,2)},
  {g(DIAMOND,6),g(DIAMOND_AXE),g(DIAMOND_PICKAXE),g(DIAMOND_SWORD),g(DIAMOND_SHOVEL),g(DIAMOND_BOOTS),g(DIAMOND_HELMET),g(DIAMOND_LEGGINGS),g(ANCIENT_DEBRIS,2),g(NETHERITE_SCRAP,2),g(ENDER_CHEST),g(SHULKER_BOX),g(ENCHANTING_TABLE),g(ENCHANTED_BOOK),g(GOLDEN_APPLE,4),g(BREEZE_ROD,4),g(HEART_OF_THE_SEA),g(TRIDENT),g(ENCHANTED_BOOK)},
  {g(ENCHANTED_GOLDEN_APPLE),g(TOTEM_OF_UNDYING),g(DIAMOND_CHESTPLATE),g(NETHERITE_INGOT),g(NETHERITE_PICKAXE),g(NETHERITE_BOOTS),g(NETHERITE_SWORD),g(NETHERITE_AXE),g(MACE),g(ELYTRA),g(BEACON),g(NETHER_STAR),g(DIAMOND_BLOCK)}
 };
 /** Kaçan: hareket ve saklanma ağırlıklı. */
 static final Gift[][] runner={
  {g(ENDER_PEARL,2),g(GOLDEN_CARROT,8),g(WIND_CHARGE,6),g(FIREWORK_ROCKET,8),g(OBSIDIAN,6),g(IRON_INGOT,8)},
  {g(ENDER_PEARL,4),g(GOLDEN_APPLE,2),g(DIAMOND_BOOTS),g(DIAMOND_PICKAXE),g(DIAMOND_HELMET),g(BLAZE_ROD,4),g(WIND_CHARGE,16)},
  {g(ENDER_PEARL,8),g(ENDER_EYE,3),g(GOLDEN_APPLE,4),g(DIAMOND,8),g(DIAMOND_CHESTPLATE),g(BREEZE_ROD,6)},
  {g(ELYTRA),g(TOTEM_OF_UNDYING),g(ENCHANTED_GOLDEN_APPLE),g(NETHERITE_INGOT)}
 };
 /** Saldıran: silah ve takip ağırlıklı. */
 static final Gift[][] hunter={
  {g(IRON_INGOT,10),g(ARROW,32),g(COBWEB,6),g(TNT,4),g(GOLDEN_CARROT,8),g(SPECTRAL_ARROW,16)},
  {g(DIAMOND_AXE),g(DIAMOND_SWORD),g(DIAMOND_LEGGINGS),g(DIAMOND_HELMET),g(ENDER_PEARL,3),g(GOLDEN_APPLE,2)},
  {g(DIAMOND_CHESTPLATE),g(TRIDENT),g(DIAMOND,8),g(NETHERITE_SCRAP,3),g(GOLDEN_APPLE,4),g(ENDER_PEARL,6)},
  {g(NETHERITE_SWORD),g(MACE),g(NETHERITE_AXE),g(ENCHANTED_GOLDEN_APPLE)}
 };
 static ItemStack book(ServerPlayer player,int tier){
  var all=player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
  var list=all.listElements().filter(h->h.key().identifier().getNamespace().equals("minecraft")&&!h.key().identifier().getPath().endsWith("curse"))
   .filter(h->tier>=2||!Set.of("mending","wind_burst","silk_touch","fortune","infinity","swift_sneak","soul_speed","looting","frost_walker").contains(h.key().identifier().getPath())).toList();
  var ench=list.get(RNG.nextInt(list.size()));
  var stack=new ItemStack(ENCHANTED_BOOK);
  stack.enchant(ench,tier>=2?ench.value().getMaxLevel():Math.min(ench.value().getMaxLevel(),1+RNG.nextInt(2)));
  return stack;
 }
 static ItemStack potion(){
  var opts=List.of(Potions.SWIFTNESS,Potions.FIRE_RESISTANCE,Potions.SLOW_FALLING,Potions.NIGHT_VISION,Potions.STRENGTH,Potions.REGENERATION,Potions.HEALING,Potions.WATER_BREATHING,Potions.LEAPING,Potions.INVISIBILITY);
  var s=new ItemStack(POTION);s.set(DataComponents.POTION_CONTENTS,new PotionContents(opts.get(RNG.nextInt(opts.size()))));return s;
 }
 static Odul roll(ServerPlayer player,int type,int[] odds){
  int roll=RNG.nextInt(100),tier=0;
  while(roll>=odds[tier])roll-=odds[tier++];
  Gift[] pool=(type==1?runner:type==2?hunter:standard)[tier];
  Gift gift=pool[RNG.nextInt(pool.length)];
  var s=new ItemStack(gift.item(),Math.min(gift.count(),gift.item().getDefaultMaxStackSize()));
  if(type==0||type==3){
   int special=RNG.nextInt(100);
   if(gift.item()==ENCHANTED_BOOK||tier==1&&special<18||tier==2&&special<19)s=book(player,tier);
   else if(tier==1&&special<32)s=potion();
   else if(tier==1&&special<46)s=new ItemStack(type==0?WIND_CHARGE:SPECTRAL_ARROW,type==0?10:24);
   else if(tier==2&&special<36){
    s=new ItemStack(type==0?DIAMOND_BOOTS:BOW);
    s.enchant(player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(type==0?Enchantments.FEATHER_FALLING:Enchantments.POWER),3);
   }
  }
  return new Odul(Nadirlik.values()[tier],s);
 }
}

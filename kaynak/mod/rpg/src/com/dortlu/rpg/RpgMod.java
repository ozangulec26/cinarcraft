package com.dortlu.rpg;
import com.dortlu.content.ModContent;
import com.dortlu.gorunum.GorunumSunucu;
import net.fabricmc.api.ModInitializer;
/** ÇınarCraft - RPG: rol sistemi ve ortak arayüz. */
public class RpgMod implements ModInitializer { @Override public void onInitialize() { GorunumSunucu.kaydet(); ModContent.sekme(); } }

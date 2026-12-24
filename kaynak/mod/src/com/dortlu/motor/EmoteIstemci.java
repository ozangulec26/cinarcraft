package com.dortlu.motor;
import com.dortlu.emote.EmotePlayback;
import com.dortlu.emote.EmoteSignal;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
/** Emote tuşu (varsayılan B) ve çarkı; her iki sürümde de emote oynatır. */
public class EmoteIstemci implements ClientModInitializer {
 public static KeyMapping TUS;
 @Override public void onInitializeClient(){
  KeyMapping.Category cat;
  try{ cat=KeyMapping.Category.register(Identifier.fromNamespaceAndPath("modsoforosbular","kisayollar")); }
  catch(IllegalArgumentException e){ cat=KeyMapping.Category.register(Identifier.fromNamespaceAndPath("modsoforosbular","emote")); }
  TUS=KeyMappingHelper.registerKeyMapping(new KeyMapping("key.modsoforosbular.emote",InputConstants.Type.KEYBOARD,5,cat));
  ClientPlayNetworking.registerGlobalReceiver(EmoteSignal.TYPE,(p,ctx)->EmotePlayback.receive(p));
  ClientPlayConnectionEvents.DISCONNECT.register((h,mc)->EmotePlayback.clear());
  ClientTickEvents.END_CLIENT_TICK.register(mc->{ EmotePlayback.tick();
   while(TUS.consumeClick()) if(mc.player!=null && mc.gui.screen()==null && !cinarmenu.Giris.aktif()) mc.gui.setScreen(new EmoteWheelScreen(TUS)); });
 }
}

package com.dortlu.emote;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
/** Emote sunucusu: işaret alışverişi ve yayını. İki sürümde de çalışır. */
public class EmoteMod implements ModInitializer {
 @Override public void onInitialize(){
  PayloadTypeRegistry.serverboundPlay().register(EmoteSignal.TYPE, EmoteSignal.CODEC);
  PayloadTypeRegistry.clientboundPlay().register(EmoteSignal.TYPE, EmoteSignal.CODEC);
  EmoteServer.init();
 }
}

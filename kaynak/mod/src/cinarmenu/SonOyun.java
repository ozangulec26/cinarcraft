package cinarmenu;
import cinarmenu.sahne.Yonetmen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.HttpUtil;
import net.minecraft.world.level.storage.LevelSummary;
/** "Son Oyunu Aç": en son girilen dünyayı açar ve hemen çevrimiçi yapar (adresi e4mc verir). */
public final class SonOyun {
 private static boolean paylas;private static int say;
 private SonOyun(){}
 static void kur(){SifreEkrani.kur();cinarmenu.sahne.SonYer.kur();ClientTickEvents.END_CLIENT_TICK.register(mc->{
  if(!paylas)return;var s=mc.getSingleplayerServer();if(s==null||mc.player==null){if(mc.gui.screen() instanceof TitleScreen&&!Yonetmen.BEN.mesgul()&&++say>200)paylas=false;return;}
  if(s.isPublished()){paylas=false;return;}if(++say<40)return;paylas=false;
  if(!s.publishServer(MinecraftServer.MultiplayerScope.LAN,s.getWorldData().isAllowCommands(),HttpUtil.getAvailablePort()))mc.player.sendSystemMessage(Component.literal("Dünya çevrimiçi yapılamadı. Esc menüsünden LAN'a açmayı dene.").withStyle(ChatFormatting.RED));});}
 static void ac(Minecraft mc,Screen ust,Runnable gizle){
  gizle.run();var y=Yonetmen.BEN;boolean harita=y.sonYereDal();if(!harita)y.uzayaCik();y.sonra(60f,()->{}); // dünya listesi okunurken düğmeler geri gelmesin
  try{mc.getLevelSource().loadLevelSummaries(mc.getLevelSource().findLevelCandidates()).thenAcceptAsync(l->{
    LevelSummary son=null;for(LevelSummary w:l)if(!w.isDisabled()&&w.primaryActionActive()&&(son==null||w.getLastPlayed()>son.getLastPlayed()))son=w;LevelSummary w=son;
    y.sonra(harita?3.0f:1.6f,()->{if(w==null){mc.gui.setScreen(new UzayEkrani(ust,true));return;}paylas=true;say=0;mc.createWorldOpenFlows().openWorld(w.getLevelId(),()->{paylas=false;mc.gui.setScreen(new TitleScreen());});});},mc)
   .exceptionally(e->{mc.execute(()->mc.gui.setScreen(new UzayEkrani(ust,true)));return null;});
  }catch(Exception e){mc.gui.setScreen(new UzayEkrani(ust,true));}
 }
}

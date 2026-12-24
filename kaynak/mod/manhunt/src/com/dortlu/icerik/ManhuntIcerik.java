package com.dortlu.icerik;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
/** Manhunt sürümü: marketteki Korkut! için gereken Herobrine; cennet, gezegen ve ek maden yok. */
public class ManhuntIcerik implements ModInitializer {
    @Override public void onInitialize() {
        Herobrine.kaydet();
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % 5 == 0) Herobrine.tick(s); });
    }
}

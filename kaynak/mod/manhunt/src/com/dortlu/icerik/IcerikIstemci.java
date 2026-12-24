package com.dortlu.icerik;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.resources.Identifier;

public class IcerikIstemci implements ClientModInitializer {
    static final java.util.Map<Object, Boolean> INSANLAR = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    public static boolean insanMi(Object s) { return INSANLAR.containsKey(s); }
    static class Ciz extends EndermanRenderer {
        final Identifier doku;
        Ciz(EntityRendererProvider.Context c, String ad) { super(c); doku = Identifier.fromNamespaceAndPath("modsoforosbular", "textures/entity/" + ad + ".png"); }
        @Override public Identifier getTextureLocation(EndermanRenderState s) { return doku; }
    }
    /** İnsan görünümlü cennet halkı: oyuncu skini dokuları, varlığa göre değişen çeşit. */
    static class InsanCiz extends net.minecraft.client.renderer.entity.ZombieRenderer {
        final Identifier[] dokular;
        final java.util.Map<net.minecraft.client.renderer.entity.state.ZombieRenderState, Integer> cesit = new java.util.WeakHashMap<>();
        InsanCiz(EntityRendererProvider.Context c, String... adlar) {
            super(c, net.minecraft.client.model.geom.ModelLayers.PLAYER, net.minecraft.client.model.geom.ModelLayers.PLAYER, net.minecraft.client.model.geom.ModelLayers.PLAYER_ARMOR, net.minecraft.client.model.geom.ModelLayers.PLAYER_ARMOR); dokular = new Identifier[adlar.length];
            for (int i = 0; i < adlar.length; i++) dokular[i] = Identifier.fromNamespaceAndPath("modsoforosbular", "textures/entity/cennet/" + adlar[i] + ".png");
        }
        @Override public void extractRenderState(net.minecraft.world.entity.monster.zombie.Zombie e, net.minecraft.client.renderer.entity.state.ZombieRenderState s, float t) {
            super.extractRenderState(e, s, t); cesit.put(s, Math.floorMod(e.getUUID().hashCode(), dokular.length)); INSANLAR.put(s, Boolean.TRUE);
        }
        @Override public Identifier getTextureLocation(net.minecraft.client.renderer.entity.state.ZombieRenderState s) { return dokular[cesit.getOrDefault(s, 0)]; }
    }
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Override public void onInitializeClient() {
        EntityRendererRegistry.register(Herobrine.TUR, (EntityRendererProvider) c -> new InsanCiz(c, "herobrine"));
    }
}

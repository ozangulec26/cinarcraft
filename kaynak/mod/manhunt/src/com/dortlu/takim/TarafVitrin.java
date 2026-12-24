package com.dortlu.takim;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.item.*;
import org.joml.*;
import java.lang.Math;

/** Ekranlarda oyuncuyu istenen rol zırhıyla 3B gösterir. */
final class TarafVitrin {
    private TarafVitrin() { }
    static void ciz(GuiGraphicsExtractor g, Taraf r, int x0, int y0, int x1, int y1, float boy, float aci, float vurus) {
        Minecraft mc = Minecraft.getInstance(); if (mc.player == null || !(mc.getEntityRenderDispatcher().extractEntity(mc.player, 1) instanceof AvatarRenderState s)) return;
        if (r != null) { Item[] z = switch (r) { case SALDIRAN -> new Item[]{Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.NETHERITE_BOOTS, Items.DIAMOND_AXE}; case KACAN -> new Item[]{Items.LEATHER_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.GOLDEN_BOOTS, Items.ENDER_PEARL}; default -> new Item[]{Items.AIR, Items.AIR, Items.AIR, Items.AIR, Items.SOUL_LANTERN}; }; s.headEquipment = new ItemStack(z[0]); s.chestEquipment = new ItemStack(z[1]); s.legsEquipment = new ItemStack(z[2]); s.feetEquipment = new ItemStack(z[3]); ItemStack w = new ItemStack(z[4]); s.rightHandItemStack = w; s.leftHandItemStack = ItemStack.EMPTY; s.leftHandItemState.clear(); s.rightArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.ITEM; s.leftArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.EMPTY; mc.getItemModelResolver().updateForLiving(s.rightHandItemState, w, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, mc.player); }
        s.bodyRot = 180 + aci; s.yRot = -aci * .35f; s.xRot = 0; s.isCrouching = false; s.isUsingItem = false; s.isPassenger = false; s.walkAnimationSpeed = 0; s.nameTag = null; s.swingAnimation = vurus; s.isInvisible = false; s.isInvisibleToPlayer = false; s.isFallFlying = false; s.isSpectator = false; s.swimAmount = 0; s.isVisuallySwimming = false; s.deathTime = 0; s.hasRedOverlay = false; s.capeLean = 0; s.showCape = r == null && s.showCape; s.scale = 1; s.boundingBoxHeight = 1.8f; s.outlineColor = 0;
        if (r == Taraf.OLU) { s.isInvisible = true; s.isInvisibleToPlayer = false; s.leftArmPose = net.minecraft.client.model.HumanoidModel.ArmPose.EMPTY; int k = Math.round((float) Math.sin(System.nanoTime() / 6e8) * boy * .05f + boy * .12f); y0 -= k; y1 -= k; }
        g.entity(s, boy, new Vector3f(0, 1.02f, 0), new Quaternionf().rotateZ((float) Math.PI).rotateX(-.09f), null, x0, y0, x1, y1);
    }
}

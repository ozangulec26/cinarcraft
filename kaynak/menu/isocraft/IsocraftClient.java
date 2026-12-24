/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants
 *  com.mojang.blaze3d.platform.Window
 *  com.mojang.brigadier.builder.LiteralArgumentBuilder
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommands
 *  net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback
 *  net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.minecraft.client.Camera
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.Identifier
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector4f
 */
package com.runefist.isocraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.runefist.isocraft.Isocraft;
import com.runefist.isocraft.camera.CameraController;
import com.runefist.isocraft.camera.IsoCamera;
import com.runefist.isocraft.client.IsoConfigScreen;
import com.runefist.isocraft.client.IsoDioramaShot;
import com.runefist.isocraft.client.IsoGifRecorder;
import com.runefist.isocraft.client.IsoHints;
import com.runefist.isocraft.compat.IsoCompat;
import com.runefist.isocraft.config.ConfigManager;
import com.runefist.isocraft.config.IsoConfigs;
import com.runefist.isocraft.input.IsoArrowIndicator;
import com.runefist.isocraft.input.IsoClickToMove;
import com.runefist.isocraft.input.IsoContextCursor;
import com.runefist.isocraft.input.IsoKeybinds;
import com.runefist.isocraft.input.IsoTargeting;
import com.runefist.isocraft.input.VerticalInteractionMode;
import com.runefist.isocraft.menu.IsoBubbles;
import com.runefist.isocraft.occlusion.FloorSnapshot;
import com.runefist.isocraft.occlusion.IsoOcclusion;
import com.runefist.isocraft.occlusion.Occluder;
import com.runefist.isocraft.occlusion.RevealSnapshot;
import com.runefist.isocraft.render.IsoBridgeGhost;
import com.runefist.isocraft.render.IsoDamageNumbers;
import com.runefist.isocraft.render.IsoFloorAccessIndicator;
import com.runefist.isocraft.render.IsoGhostRenderer;
import com.runefist.isocraft.render.IsoLootBeams;
import com.runefist.isocraft.render.IsoNameplates;
import com.runefist.isocraft.render.IsoThreatPing;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector4f;

@Environment(value=EnvType.CLIENT)
public final class IsocraftClient
implements ClientModInitializer {
    static net.minecraft.client.CameraType cinar$lastCam;
    public static boolean cinar$follow;
    public static int cinar$mode;
    static boolean cinar$midWas;

    public void onInitializeClient() {
        ConfigManager config = ConfigManager.createDefault();
        config.load();
        IsoConfigs.init(config);
        IsoCompat.logSummary();
        CameraController controller = new CameraController(config);
        IsoCamera.init(controller);
        IsoKeybinds keys = new IsoKeybinds();
        net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry.addLast(net.minecraft.resources.Identifier.fromNamespaceAndPath("isocraft", "cinar_edge_arrows"), (g, delta) -> IsocraftClient.cinar$edge(g, controller));
        ClientLifecycleEvents.CLIENT_STARTED.register(keys::migrateLegacyDefaults);
        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            boolean shiftHeld = InputConstants.isKeyDown(225) || InputConstants.isKeyDown(229);
            IsoTargeting.setVerticalInteractionMode(VerticalInteractionMode.fromChord(controller.inputActive() && keys.interactAbove.isDown(), shiftHeld));
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            IsoBubbles.tickPendingClose(client);
            while (keys.toggle.consumeClick()) {
                controller.toggle();
                IsocraftClient.cinar$setMode(controller.isEnabled() ? 3 : 0);
                if (controller.isEnabled()) controller.cinarZindan();
            }
            net.minecraft.client.CameraType now = client.options.getCameraType();
            if (IsocraftClient.cinar$lastCam != null && now != IsocraftClient.cinar$lastCam && client.gui.screen() == null) {
                if (controller.isEnabled()) {
                    IsocraftClient.cinar$setMode(0);
                    controller.setEnabled(false);
                    client.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                    now = net.minecraft.client.CameraType.FIRST_PERSON;
                } else if (IsocraftClient.cinar$lastCam == net.minecraft.client.CameraType.THIRD_PERSON_FRONT && now == net.minecraft.client.CameraType.FIRST_PERSON) {
                    IsocraftClient.cinar$setMode(3);
                    controller.setEnabled(true);
                    controller.cinarZindan();
                    if (client.player != null) controller.cinarSetYaw(Math.round((client.player.getYRot() - 45.0) / 90.0) * 90.0 + 45.0);
                    now = client.options.getCameraType();
                }
            }
            // kolay mod: orta tuşa tıkla = kamera 90 derece döner
            boolean mid = client.mouseHandler.isMiddlePressed();
            if (IsocraftClient.cinar$mode == 3 && controller.isEnabled() && mid && !IsocraftClient.cinar$midWas && client.gui.screen() == null) {
                controller.cinarSetYaw(controller.currentYaw() + 90.0);
            }
            IsocraftClient.cinar$midWas = mid;
            com.runefist.isocraft.cinar.CinarCut.tick(client);
            IsocraftClient.cinar$lastCam = now;
            while (keys.follow.consumeClick()) {
                ;
            }
            if (IsocraftClient.cinar$follow && controller.isEnabled() && client.player != null && !client.options.keyAttack.isDown() && !client.options.keyUse.isDown() && !client.player.isUsingItem()) {
                net.minecraft.world.phys.Vec3 mv = client.player.getDeltaMovement();
                if (mv.x * mv.x + mv.z * mv.z > 0.0025) controller.followTowards(client.player.getYRot(), 0.35);
            }
            while (keys.zoomIn.consumeClick()) {
                controller.adjustZoom(-1.0);
            }
            while (keys.zoomOut.consumeClick()) {
                controller.adjustZoom(1.0);
            }
            boolean clockwiseTap = false;
            while (keys.rotateCw.consumeClick()) {
                clockwiseTap = true;
            }
            boolean counterClockwiseTap = false;
            while (keys.rotateCcw.consumeClick()) {
                counterClockwiseTap = true;
            }
            boolean rotationInputActive = controller.inputActive();
            boolean clockwise = rotationInputActive && (keys.rotateCw.isDown() || clockwiseTap);
            boolean counterClockwise = rotationInputActive && (keys.rotateCcw.isDown() || counterClockwiseTap);
            controller.setRotationInput((clockwise ? 1 : 0) - (counterClockwise ? 1 : 0));
            while (keys.pitchUp.consumeClick()) {
                controller.adjustPitch(5.0);
            }
            while (keys.pitchDown.consumeClick()) {
                controller.adjustPitch(-5.0);
            }
            while (keys.debugOcclusion.consumeClick()) {
                IsoOcclusion.toggleDebug();
            }
            while (keys.aimIndicator.consumeClick()) {
                IsoArrowIndicator.toggle();
            }
            while (keys.settings.consumeClick()) {
                if (client.gui.screen() != null) continue;
                // config screen not ported
            }
            while (keys.diorama.consumeClick()) {
                IsoDioramaShot.trigger(client);
            }
            while (keys.dioramaGif.consumeClick()) {
                IsoGifRecorder.trigger(client);
            }
            IsoDioramaShot.tick(client);
            IsoGifRecorder.tick(client);
            controller.tickFluidSafety(client);
            IsoOcclusion.producer().tick();
            IsoDamageNumbers.tick(client);
        });
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"aim_arc"), (drawContext, tickCounter) -> {
            if (!Minecraft.getInstance().gui.hud.isHidden()) {
                IsoArrowIndicator.render(drawContext);
            }
        });
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"nameplates"), (drawContext, tickCounter) -> {
            if (!Minecraft.getInstance().gui.hud.isHidden()) {
                IsoNameplates.render(drawContext);
            }
        });
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"damage_numbers"), (drawContext, tickCounter) -> {
            if (!Minecraft.getInstance().gui.hud.isHidden()) {
                IsoDamageNumbers.render(drawContext);
            }
        });
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"loot_beams"), (drawContext, tickCounter) -> {
            if (!Minecraft.getInstance().gui.hud.isHidden()) {
                IsoLootBeams.render(drawContext);
            }
        });
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"threat_ping"), (drawContext, tickCounter) -> {
            if (!Minecraft.getInstance().gui.hud.isHidden()) {
                IsoThreatPing.render(drawContext, Minecraft.getInstance());
            }
        });
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"walk_marker"), (drawContext, tickCounter) -> {
            if (!Minecraft.getInstance().gui.hud.isHidden()) {
                IsoClickToMove.render(drawContext, Minecraft.getInstance());
            }
        });
        IsoGhostRenderer.register();
        IsoBridgeGhost.register();
        IsoHints.init(keys);
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"hints"), (drawContext, tickCounter) -> IsoHints.render(drawContext, Minecraft.getInstance()));
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"floor_access"), (drawContext, tickCounter) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!mc.gui.hud.isHidden()) {
                IsoFloorAccessIndicator.render(drawContext, mc);
            }
        });
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"context_cursor"), (drawContext, tickCounter) -> {
            if (!controller.inputActive() || !controller.cursor().isInitialized() || Minecraft.getInstance().gui.hud.isHidden()) {
                return;
            }
            IsoContextCursor.render(drawContext, controller);
        });
        HudElementRegistry.addLast((Identifier)Identifier.fromNamespaceAndPath((String)"isocraft", (String)"occluder_debug"), (drawContext, tickCounter) -> {
            if (!IsoOcclusion.debugEnabled() || !controller.isEnabled()) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.gameRenderer == null) {
                return;
            }
            Camera cam = mc.gameRenderer.mainCamera();
            if (cam == null) {
                return;
            }
            RevealSnapshot snap = IsoOcclusion.producer().snapshot();
            Window w = mc.getWindow();
            int sw = w.getGuiScaledWidth();
            int sh = w.getGuiScaledHeight();
            float aspect = (float)w.getWidth() / (float)w.getHeight();
            float fov = controller.effectiveProjectionFov(((Integer)mc.options.fov().get()).floatValue());
            Matrix4f vp = new Matrix4f().perspective((float)Math.toRadians(fov), aspect, 0.05f, 2048.0f);
            vp.mul((Matrix4fc)new Matrix4f().rotation((Quaternionfc)cam.rotation().conjugate(new Quaternionf())));
            Vec3 camPos = cam.position();
            for (Occluder o : snap.occluders()) {
                Vector4f clip = vp.transform(new Vector4f((float)(o.x() - camPos.x), (float)(o.y() - camPos.y), (float)(o.z() - camPos.z), 1.0f));
                if (clip.w <= 0.05f) continue;
                float ndcX = clip.x / clip.w;
                float ndcY = clip.y / clip.w;
                if (ndcX < -1.1f || ndcX > 1.1f || ndcY < -1.1f || ndcY > 1.1f) continue;
                int px = Math.round((ndcX * 0.5f + 0.5f) * (float)sw);
                int py = Math.round((1.0f - (ndcY * 0.5f + 0.5f)) * (float)sh);
                drawContext.fill(px - 3, py - 3, px + 4, py + 4, o.category().colorWithAlpha(o.weight()));
            }
            FloorSnapshot floor = snap.floor();
            String floorState = "";
            if (config.current().reveal().floorAwarenessOn() && snap.enclosed()) {
                floorState = floor.levelKnown() ? "  [floor " + floor.level().current() + "/" + floor.level().total() + "]" : (floor.active() ? "  [floor active]" : "  [floor:none]");
            }
            drawContext.text(mc.font, (Component)Component.literal((String)("Isocraft occluders: " + snap.occluders().size() + (snap.indoors() ? "  [indoors]" : "") + (snap.mask().enclosed() ? "  [room]" : "") + floorState + (String)(snap.hidden().isEmpty() ? "" : "  carve=" + snap.hidden().size()))), 4, 4, -1);
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)ClientCommands.literal((String)"isocraft").then(ClientCommands.literal((String)"reload").executes(ctx -> {
            config.reload();
            controller.resetToConfig();
            ((FabricClientCommandSource)ctx.getSource()).sendFeedback((Component)Component.literal((String)"Isocraft config reloaded."));
            return 1;
        }))).then(ClientCommands.literal((String)"toggle").executes(ctx -> {
            controller.toggle();
            return 1;
        }))));
        Isocraft.LOGGER.info("Isocraft client ready (toggle: F8).");
    }

    public static void cinar$setMode(int m) {
        cinar$mode = m;
        cinar$setFollow(m == 1);
        Minecraft mc = Minecraft.getInstance();
        String[] names = {"", "İzometrik 1: Takip", "İzometrik 2: Sabit", "Zindan kamerası  •  orta tuş: 90° çevir  •  kendine tıkla: altını kaz"};
        if (m > 0 && mc.player != null) mc.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(names[m]));
    }

    public static boolean cinar$screenMove() { return cinar$mode == 1 || cinar$mode == 3; }

    public static void cinar$setFollow(boolean on) {
        cinar$follow = on;
        com.runefist.isocraft.camera.CameraController.cinarFollow = on;
    }

    public static void cinar$toggleFollow() {
        cinar$setFollow(!cinar$follow);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.player.sendOverlayMessage(net.minecraft.network.chat.Component.literal(cinar$follow ? "Kamera: oyuncuyu takip ediyor" : "Kamera: sabit"));
    }

    /** CinarCraft: middle mouse / R3 held turns the character a full 360 degrees. */
    public static void cinar$turnPlayer(double degrees) {
        Minecraft mc = Minecraft.getInstance();
        com.runefist.isocraft.camera.CameraController cc = com.runefist.isocraft.camera.IsoCamera.controller();
        if (cc != null && cc.isEnabled()) {
            // camera and character turn together, so W keeps pointing where the camera looks
            cc.orbit(degrees);
        }
        if (mc.player == null || degrees == 0.0) return;
        mc.player.turn(degrees / 0.15, 0.0);
    }

    private static long cinar$lastEdgeNanos;

    /** CinarCraft: pushing the cursor against the left/right screen edge turns the camera; small arrows show the edges. */
    static void cinar$edge(net.minecraft.client.gui.GuiGraphicsExtractor g, com.runefist.isocraft.camera.CameraController c) {
        Minecraft mc = Minecraft.getInstance();
        long now = System.nanoTime();
        double dt = cinar$lastEdgeNanos == 0L ? 0.0 : Math.min(0.1, (now - cinar$lastEdgeNanos) / 1.0E9);
        cinar$lastEdgeNanos = now;
        if (c == null || !c.inputActive() || mc.player == null || mc.gui.screen() != null || cinar$mode == 3) return;
        int w = g.guiWidth(), h = g.guiHeight();
        double cx = c.cursor().x(), cy = c.cursor().y();
        int dir = cx <= 3.0 ? -1 : (cx >= w - 3.0 ? 1 : 0);
        int vdir = cy <= 3.0 ? -1 : (cy >= h - 3.0 ? 1 : 0);
        if (dt > 0) {
            if (dir != 0) cinar$turnPlayer(dir * 70.0 * dt);
            if (vdir != 0) c.cinarAddPitch(vdir * 40.0 * dt);
        }
        int y = h / 2, x = w / 2;
        cinar$arrow(g, 3, y, -1, dir == -1);
        cinar$arrow(g, w - 4, y, 1, dir == 1);
        cinar$varrow(g, x, 3, -1, vdir == -1);
        cinar$varrow(g, x, h - 4, 1, vdir == 1);
    }

    private static void cinar$varrow(net.minecraft.client.gui.GuiGraphicsExtractor g, int x, int tipY, int side, boolean on) {
        int col = on ? 0xFFFFFFFF : 0x90FFFFFF;
        for (int i = 0; i < 6; i++) {
            int y = tipY - side * i;
            g.fill(x - i, Math.min(y, y + side), x + i + 1, Math.max(y, y + side), col);
        }
    }

    private static void cinar$arrow(net.minecraft.client.gui.GuiGraphicsExtractor g, int tipX, int y, int side, boolean on) {
        int col = on ? 0xFFFFFFFF : 0x90FFFFFF;
        for (int i = 0; i < 6; i++) {
            int x = tipX - side * i;
            g.fill(Math.min(x, x + side), y - i, Math.max(x, x + side), y + i + 1, col);
        }
    }
}

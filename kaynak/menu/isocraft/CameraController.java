/*
 * Decompiled with CFR 0.2.2 (FabricMC 7c48b8c4).
 * 
 * Could not load the following classes:
 *  net.fabricmc.api.EnvType
 *  net.fabricmc.api.Environment
 *  net.minecraft.client.Camera
 *  net.minecraft.client.CameraType
 *  net.minecraft.client.Minecraft
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.BlockPos$MutableBlockPos
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.runefist.isocraft.camera;

import com.runefist.isocraft.camera.CameraMotionGate;
import com.runefist.isocraft.camera.CameraMotionProgress;
import com.runefist.isocraft.camera.CameraMotionTrajectory;
import com.runefist.isocraft.camera.CameraOwnershipPolicy;
import com.runefist.isocraft.camera.CameraProjectionLease;
import com.runefist.isocraft.camera.CameraStagePlanner;
import com.runefist.isocraft.camera.CameraState;
import com.runefist.isocraft.camera.CameraTargetConvergence;
import com.runefist.isocraft.camera.CameraTransitionPath;
import com.runefist.isocraft.camera.CameraTurnIntent;
import com.runefist.isocraft.camera.CameraTurnPresentation;
import com.runefist.isocraft.camera.FluidClearanceCache;
import com.runefist.isocraft.camera.FluidSafeCameraPose;
import com.runefist.isocraft.camera.IsoShake;
import com.runefist.isocraft.camera.ProjectionFov;
import com.runefist.isocraft.camera.RevealHandshakeStrength;
import com.runefist.isocraft.config.CameraConfig;
import com.runefist.isocraft.config.ConfigManager;
import com.runefist.isocraft.input.IsoCursor;
import com.runefist.isocraft.util.Easing;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@Environment(value=EnvType.CLIENT)
public final class CameraController {
    private final ConfigManager config;
    private final CameraMotionGate motionGate = new CameraMotionGate();
    private boolean enabled;
    private boolean initialized;
    private double targetYaw;
    private double targetPitch;
    private double targetZoom;
    private double settledYaw;
    private double settledPitch;
    private double settledZoom;
    private double curYaw;
    private double curPitch;
    private double curZoom;
    private double transition;
    private double transitionT;
    private float observedVanillaProjectionFov = Float.NaN;
    private double observedProjectionAspect = Double.NaN;
    private CameraProjectionLease.Basis authorizedProjectionLease;
    private double motionStartYaw;
    private double motionStartPitch;
    private double motionStartZoom;
    private double motionStartTransitionT;
    private double motionTargetYaw;
    private double motionTargetPitch;
    private double motionTargetZoom;
    private double motionProgress;
    private double motionWheelInputZoom;
    private double liveWheelZoomOffset;
    private FluidSafeCameraPose.SafetyTier motionFluidSafetyTier = FluidSafeCameraPose.SafetyTier.BUFFERED;
    private FluidSafeCameraPose.SafetyTier settledFluidSafetyTier = FluidSafeCameraPose.SafetyTier.BUFFERED;
    private Vec3 motionStartEye;
    private Vec3 motionTrajectoryAnchor = Vec3.ZERO;
    private Vec3 motionFocusEye = Vec3.ZERO;
    private float motionStartCameraYaw;
    private float motionStartCameraPitch;
    private Vec3 motionStartPan = Vec3.ZERO;
    private Vec3 motionTargetPan = Vec3.ZERO;
    private Vec3 appliedPan = Vec3.ZERO;
    private double queuedTurnYaw = Double.NaN;
    private boolean turnBurstPending;
    private boolean turnInputThisTick;
    private int turnBurstQuietTicks;
    private int turnBurstAgeTicks;
    private int rotationInputDirection;
    private Vec3 preparationHeldEye;
    private float preparationHeldYaw;
    private float preparationHeldPitch;
    private Entity lastRenderedFocus;
    private Vec3 lastRenderedFocusAnchor;
    private Level fluidFallbackWorld;
    private long fluidFallbackCell = Long.MIN_VALUE;
    private long fluidFallbackSignature;
    private long motionFluidProofAnchorCell = Long.MIN_VALUE;
    private Level motionFluidProofWorld;
    private long lastMotionFluidProofTick = Long.MIN_VALUE;
    private Level motionBufferAttemptWorld;
    private long motionBufferAttemptAnchorCell = Long.MIN_VALUE;
    private long motionBufferAttemptSignature;
    private long lastNanos;
    private CameraType savedPerspective;
    private boolean perspectiveActive;
    private static final double FACING_HALF_LIFE = 0.06;
    private static final double CURSOR_PAN = 2.5;
    private static final double PAN_FOLLOWUP_EPSILON_SQUARED = 1.0E-4;
    private static final double MOTION_IDENTITY_EPSILON = 1.0E-6;
    private static final int TURN_BURST_QUIET_TICKS = 1;
    private static final int TURN_BURST_MAX_TICKS = 10;
    private static final double FULLY_ISO_TRANSITION = 0.9999;
    private static final double ORDINARY_WHEEL_ZOOM_MAX_HALF_LIFE = 0.04;
    private static final double ORDINARY_WHEEL_ZOOM_SNAP_EPSILON_BLOCKS = 0.01;
    private static final double HELD_ROTATION_MAX_FRAME_SECONDS = 0.1;
    private static final double PURE_ZOOM_START_EYE_TOLERANCE_SQUARED = 0.0625;
    private static final double COMPACT_ZOOM_MAX_ANGLE_DEGREES = 4.0;
    private static final double FLIGHT_YAW_HALF_LIFE = 0.25;
    private static final double FLIGHT_PITCH_HALF_LIFE = 0.18;
    private static final float PREPARATION_REVEAL_TRANSITION = 0.02f;
    private static final double FLUID_ROUTE_SAMPLE_STEP = 0.5;
    private static final int FLUID_CLEARANCE_RADIUS = 2;
    private static final int FLUID_REPLAN_WARNING_RADIUS = 3;
    private static final int FLUID_REPLAN_MAX_TICK_GAP = 10;
    private static final boolean SUSPEND_WHILE_GLIDING = false;
    private final IsoCursor cursor = new IsoCursor();
    private double faceYaw;
    private double facePitch;
    private boolean faceInit;
    private double flightYaw;
    private double flightPitch;
    private boolean flightInit;

    static MotionZoomChannels motionZoomChannels(double currentZoom, double requestedZoom, double startTransition) {
        if (!(Double.isFinite(currentZoom) && Double.isFinite(requestedZoom) && Double.isFinite(startTransition))) {
            throw new IllegalArgumentException("camera motion zoom channels");
        }
        if (CameraController.fullyDetached(startTransition)) {
            return new MotionZoomChannels(currentZoom, currentZoom);
        }
        return new MotionZoomChannels(requestedZoom, requestedZoom);
    }

    public CameraController(ConfigManager config) {
        this.config = config;
    }

    private static final CameraConfig CINAR_ZINDAN = new CameraConfig(45.0, 50.0, 25.0, 30.0, 0.10, 0.20, 1.0, 90.0, 5.0, 10.0, 60.0, 35.0, 70.0, 5.0, 30.0, 64.0, 1.0, Boolean.FALSE);
    private CameraConfig cfg() {
        return CINAR_ZINDAN;
    }
    /** CinarCraft: Zindan görünümü: dik açı, yakın ve hafif perspektifli. */
    public void cinarZindan() {
        this.ensureInitialized();
        this.targetZoom = 25.0;
        this.cinarAddPitch(50.0 - this.curPitch);
    }

    public void toggle() {
        this.setEnabled(!this.enabled);
    }

    public void setEnabled(boolean on) {
        if (on == this.enabled) {
            return;
        }
        this.enabled = on;
        this.clearTurnBurst();
        this.queuedTurnYaw = Double.NaN;
        if (on) {
            this.ensureInitialized();
            Minecraft mc = Minecraft.getInstance();
            if (!this.perspectiveActive && mc != null && mc.options != null) {
                this.savedPerspective = mc.options.getCameraType();
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                this.perspectiveActive = true;
            }
            if (mc != null && mc.getWindow() != null) {
                this.cursor.center(mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight());
            }
            this.appliedPan = this.cursorPanOffset(this.targetYaw);
            this.faceInit = false;
            this.requestCameraMotion();
        } else {
            this.motionGate.cancel();
            this.authorizedProjectionLease = null;
            this.preparationHeldEye = null;
        }
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public boolean ownsPhysicalLens() {
        return CameraOwnershipPolicy.ownsPhysicalLens(this.enabled, this.transition, this.perspectiveActive);
    }

    public static volatile boolean cinarFollow;

    public boolean inputActive() {
        if (!this.enabled) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.gui.screen() == null && mc.player != null && mc.level != null;
    }

    public void tickFluidSafety(Minecraft mc) {
        if (mc == null || mc.level == null || mc.player == null || !this.enabled) {
            return;
        }
        if (this.motionGate.active()) {
            this.tickActiveMotionFluidSafety(mc);
        }
    }

    private void tickActiveMotionFluidSafety(Minecraft mc) {
        boolean probeDue;
        MotionRequest request = this.motionRequest();
        if (request == null) {
            return;
        }
        if (CameraController.fixedAxisMotion(request)) {
            return;
        }
        if (mc.player.isUnderWater()) {
            return;
        }
        Vec3 anchor = request.trajectoryAnchor();
        long anchorCell = CameraController.blockCell(anchor);
        long tick = mc.level.getGameTime();
        boolean worldChanged = this.motionFluidProofWorld != mc.level;
        boolean anchorCellChanged = anchorCell != this.motionFluidProofAnchorCell;
        boolean periodicDue = this.lastMotionFluidProofTick == Long.MIN_VALUE || tick - this.lastMotionFluidProofTick >= 10L;
        boolean bl = probeDue = worldChanged || anchorCellChanged || periodicDue;
        if (!probeDue) {
            return;
        }
        Vec3 endpoint = this.motionEyeAt(request, 1.0);
        long endpointCell = CameraController.blockCell(endpoint);
        long signature = CameraController.fluidNeighborhoodSignature((Level)mc.level, endpoint, 3);
        boolean fallbackEnvironmentUnchanged = this.fluidFallbackWorld == mc.level && this.fluidFallbackCell == endpointCell && this.fluidFallbackSignature == signature;
        boolean bufferAttemptUnchanged = this.motionBufferAttemptWorld == mc.level && this.motionBufferAttemptAnchorCell == anchorCell && this.motionBufferAttemptSignature == signature;
        boolean suppressRetry = FluidSafeCameraPose.shouldSuppressRetry(this.motionFluidSafetyTier, fallbackEnvironmentUnchanged);
        if (!FluidSafeCameraPose.shouldRevalidateActiveMotion(this.enabled, true, false, probeDue, probeDue, suppressRetry)) {
            this.motionFluidProofWorld = mc.level;
            this.motionFluidProofAnchorCell = anchorCell;
            this.lastMotionFluidProofTick = tick;
            return;
        }
        FluidSafeCameraPose.SafetyTier translatedTier = this.fluidSafetyTierForRequest((Level)mc.level, request, this.motionProgress, CameraController.fluidProbe((Level)mc.level));
        boolean supersede = FluidSafeCameraPose.shouldSupersedeTranslatedMotion(this.motionFluidSafetyTier, translatedTier, fallbackEnvironmentUnchanged, bufferAttemptUnchanged);
        if (!supersede) {
            this.motionFluidSafetyTier = translatedTier;
            this.motionFluidProofWorld = mc.level;
            this.motionFluidProofAnchorCell = anchorCell;
            this.lastMotionFluidProofTick = tick;
            this.recordFluidFallback((Level)mc.level, endpoint, translatedTier);
            return;
        }
        this.requestCameraMotion(this.motionTargetYaw);
        if (translatedTier == FluidSafeCameraPose.SafetyTier.HARD) {
            this.motionBufferAttemptWorld = mc.level;
            this.motionBufferAttemptAnchorCell = anchorCell;
            this.motionBufferAttemptSignature = signature;
        }
    }

    private boolean isGliding() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.player != null && mc.player.isFallFlying();
    }

    public IsoCursor cursor() {
        return this.cursor;
    }

    public double currentYaw() {
        return this.curYaw;
    }

    public double cursorSensitivity() {
        return CameraController.resolvedCursorSensitivity(this.cfg().cursorSensitivity());
    }

    public double cursorInputSensitivity() {
        return CameraController.resolvedCursorInputSensitivity(this.cfg().cursorSensitivity());
    }

    public boolean movementFacingOn() {
        return this.cfg().movementFacingOn();
    }

    static double resolvedCursorSensitivity(double configured) {
        return Double.isFinite(configured) && configured >= 0.0 ? configured : 1.0;
    }

    static double resolvedCursorInputSensitivity(double configured) {
        double resolved = CameraController.resolvedCursorSensitivity(configured);
        return resolved > 0.0 ? resolved : 1.0;
    }

    public float[] smoothFacing(double targetYawDeg, double targetPitchDeg) {
        if (!this.faceInit) {
            this.faceYaw = targetYawDeg;
            this.facePitch = targetPitchDeg;
            this.faceInit = true;
        } else {
            double dt = 0.05;
            this.faceYaw = Easing.expDecayAngle(this.faceYaw, targetYawDeg, 0.06, dt);
            this.facePitch = Easing.expDecay(this.facePitch, targetPitchDeg, 0.06, dt);
        }
        return new float[]{(float)this.faceYaw, (float)this.facePitch};
    }

    public float[] smoothFlight(double targetYawDeg, double targetPitchDeg) {
        if (!this.flightInit) {
            this.flightYaw = targetYawDeg;
            this.flightPitch = targetPitchDeg;
            this.flightInit = true;
        } else {
            double dt = 0.05;
            this.flightYaw = Easing.expDecayAngle(this.flightYaw, targetYawDeg, 0.25, dt);
            this.flightPitch = Easing.expDecay(this.flightPitch, targetPitchDeg, 0.18, dt);
        }
        return new float[]{(float)this.flightYaw, (float)this.flightPitch};
    }

    public void resetFlight() {
        this.flightInit = false;
    }

    public void resetFacing() {
        this.faceInit = false;
    }

    /** CinarCraft: put the camera yaw at an exact value without the smoothing pulling it back. */
    public void cinarSetYaw(double yaw) {
        if (!this.enabled || !Double.isFinite(yaw)) {
            return;
        }
        this.ensureInitialized();
        if (this.motionGate.active()) {
            this.abandonMotionForDirectRotation();
        }
        this.targetYaw = this.curYaw = this.settledYaw = this.motionTargetYaw = yaw;
    }

    /** 0 at normal iso zoom, 1 when zoomed in to over-the-shoulder distance. */
    public double cinarCloseness() {
        return Easing.clamp((12.0 - this.curZoom) / 9.0, 0.0, 1.0);
    }

    public double cinarPitch() {
        return this.curPitch;
    }

    /** CinarCraft: tilt the camera up/down directly. */
    public void cinarAddPitch(double degrees) {
        if (!this.enabled || !Double.isFinite(degrees)) {
            return;
        }
        this.ensureInitialized();
        if (this.motionGate.active()) {
            this.abandonMotionForDirectRotation();
        }
        double p = CameraController.clampPitch(this.curPitch + degrees, this.cfg());
        this.targetPitch = this.curPitch = this.settledPitch = p;
    }

    public void orbit(double degrees) {
        this.cinarSetYaw(this.curYaw + degrees);
    }

    /** CinarCraft: follow mode sets only the goal; computeState eases curYaw toward it every frame. */
    public void followTowards(double yaw, double factor) {
        if (!this.enabled || !Double.isFinite(yaw)) {
            return;
        }
        this.ensureInitialized();
        if (this.motionGate.active()) {
            return;
        }
        double goal = this.curYaw + Easing.wrapDegrees(yaw - this.curYaw);
        this.targetYaw = this.settledYaw = this.motionTargetYaw = goal;
    }

    public void rotate(int quarterTurns) {
        this.ensureInitialized();
        double delta = (double)quarterTurns * Math.max(1.0, this.cfg().rotateStepDegrees());
        if (!Double.isFinite(delta) || Math.abs(delta) <= 1.0E-6) {
            return;
        }
        if (!this.enabled) {
            this.targetYaw += delta;
            return;
        }
        this.targetYaw = CameraTurnIntent.latestTarget(this.curYaw, this.targetYaw, delta);
        this.turnBurstPending = true;
        this.turnInputThisTick = true;
    }

    public void setRotationInput(int direction) {
        boolean wasDirect = this.directRotationActive();
        int n = this.rotationInputDirection = this.enabled ? Integer.compare(direction, 0) : 0;
        if (this.directRotationActive() && this.motionGate.active()) {
            this.abandonMotionForDirectRotation();
        } else if (wasDirect && this.rotationInputDirection == 0) {
            this.resumePitchAfterDirectRotation();
        }
    }

    public boolean directRotationActive() {
        return this.enabled && this.rotationInputDirection != 0 && CameraController.fullyDetached(this.transitionT);
    }

    public void tickTurnIntent() {
        double requested;
        if (!this.turnBurstPending) {
            this.turnInputThisTick = false;
            return;
        }
        if (!this.enabled) {
            this.clearTurnBurst();
            return;
        }
        ++this.turnBurstAgeTicks;
        this.turnBurstQuietTicks = this.turnInputThisTick ? 0 : ++this.turnBurstQuietTicks;
        this.turnInputThisTick = false;
        if (this.turnBurstQuietTicks < 1 && this.turnBurstAgeTicks < 10) {
            return;
        }
        this.clearTurnBurst();
        this.targetYaw = requested = CameraTurnIntent.nearestEquivalent(this.curYaw, this.targetYaw);
        if (this.motionGate.active()) {
            this.queuedTurnYaw = requested;
            return;
        }
        this.queuedTurnYaw = Double.NaN;
        if (Math.abs(Easing.wrapDegrees(requested - this.curYaw)) <= 1.0E-6) {
            return;
        }
        this.requestCameraMotion(requested);
    }

    public void adjustZoom(double steps) {
        this.ensureInitialized();
        double next = CameraController.clampZoom(this.targetZoom + steps * this.cfg().zoomStep() * Easing.clamp(this.targetZoom / 24.0, 0.2, 1.0), this.cfg());
        if (next != this.targetZoom) {
            this.targetZoom = next;
        }
    }

    public void adjustPitch(double deltaDegrees) {
        this.ensureInitialized();
        double next = CameraController.clampPitch(this.targetPitch + deltaDegrees, this.cfg());
        if (next != this.targetPitch) {
            this.targetPitch = next;
            if (this.enabled) {
                if (this.directRotationActive()) {
                    this.settledPitch = this.curPitch;
                } else {
                    this.requestCameraMotion(this.targetYaw);
                }
            }
        }
    }

    public void resetToConfig() {
        this.clearTurnBurst();
        this.queuedTurnYaw = Double.NaN;
        if (!this.initialized) {
            this.ensureInitialized();
            if (this.enabled) {
                this.requestCameraMotion();
            }
            return;
        }
        CameraConfig c = this.cfg();
        this.targetYaw = c.yaw();
        this.targetPitch = CameraController.clampPitch(c.pitch(), c);
        this.targetZoom = CameraController.clampZoom(c.zoom(), c);
        if (this.enabled) {
            this.requestCameraMotion();
        } else {
            double physicalZoom = this.requestedPhysicalZoom(c);
            this.curYaw = this.targetYaw;
            this.curPitch = this.targetPitch;
            this.curZoom = physicalZoom;
            this.settledYaw = this.targetYaw;
            this.settledPitch = this.targetPitch;
            this.settledZoom = physicalZoom;
        }
    }

    public float transition() {
        return (float)this.transition;
    }

    public float revealTransition() {
        return RevealHandshakeStrength.resolve(this.enabled, this.motionGate.active(), (float)this.transition, 0.02f);
    }

    public float isoFov() {
        CameraConfig c = this.cfg();
        return (float)Easing.clamp(c.fov(), CameraController.safe(c.minFov(), 1.0), CameraController.safe(c.maxFov(), 179.0));
    }

    public float resolveRenderedFov(float vanillaFov, boolean changingFov) {
        if (changingFov && Float.isFinite(vanillaFov)) {
            this.observedVanillaProjectionFov = vanillaFov;
            this.observedProjectionAspect = CameraController.currentFramebufferAspect(this.observedProjectionAspect);
        }
        float desired = ProjectionFov.blend(vanillaFov, this.isoFov(), this.transition());
        if (!this.motionGate.active() || this.authorizedProjectionLease == null) {
            return desired;
        }
        double aspect = CameraController.currentFramebufferAspect(this.authorizedProjectionLease.aspect());
        return CameraProjectionLease.clampRenderedFov(desired, aspect, this.authorizedProjectionLease, this.transition());
    }

    public float effectiveProjectionFov(float fallbackVanillaFov) {
        return this.effectiveProjectionFov(fallbackVanillaFov, this.transition());
    }

    public float effectiveProjectionFov(float fallbackVanillaFov, float sampleTransition) {
        float vanillaFov = Float.isFinite(this.observedVanillaProjectionFov) ? this.observedVanillaProjectionFov : fallbackVanillaFov;
        float desired = ProjectionFov.blend(vanillaFov, this.isoFov(), sampleTransition);
        if (!this.motionGate.active() || this.authorizedProjectionLease == null) {
            return desired;
        }
        return CameraProjectionLease.clampRenderedFov(desired, CameraController.currentFramebufferAspect(this.authorizedProjectionLease.aspect()), this.authorizedProjectionLease, sampleTransition);
    }

    public CameraProjectionLease.Basis projectionBasis(float fallbackVanillaFov, double aspect) {
        float vanillaFov = Float.isFinite(this.observedVanillaProjectionFov) ? this.observedVanillaProjectionFov : fallbackVanillaFov;
        return new CameraProjectionLease.Basis(vanillaFov, this.isoFov(), aspect);
    }

    public CameraProjectionLease.Basis authorizedProjectionBasis() {
        return this.authorizedProjectionLease;
    }

    public double requiredFarPlane() {
        return Math.max(this.curZoom, this.targetZoom) + Math.max(0.0, this.cfg().farPlaneMargin());
    }

    public DollyAxis dollyAxis(Entity focus) {
        if (focus == null) {
            throw new IllegalArgumentException("camera dolly focus");
        }
        this.ensureInitialized();
        CameraConfig c = this.cfg();
        Vec3 anchor = focus.getPosition(1.0f).add(0.0, c.anchorHeight(), 0.0).add(this.appliedPan);
        Vec3 direction = CameraController.forward(this.curYaw, this.curPitch);
        return new DollyAxis(anchor.subtract(direction.scale(CameraController.clampZoom(c.minZoom(), c))), anchor.subtract(direction.scale(CameraController.clampZoom(c.maxZoom(), c))));
    }

    public DollyAxis dollyAxis(MotionRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("camera dolly request");
        }
        CameraConfig c = this.cfg();
        Vec3 anchor = request.trajectoryAnchor().add(request.targetPan());
        Vec3 direction = CameraController.forward(request.targetYaw(), request.targetPitch());
        return new DollyAxis(anchor.subtract(direction.scale(CameraController.clampZoom(c.minZoom(), c))), anchor.subtract(direction.scale(CameraController.clampZoom(c.maxZoom(), c))));
    }

    public double maximumZoom() {
        return CameraController.clampZoom(this.cfg().maxZoom(), this.cfg());
    }

    public MotionRequest motionRequest() {
        if (!this.motionGate.active()) {
            return null;
        }
        return this.currentMotionParameters(this.motionGate.revision());
    }

    public boolean motionAwaitingPreparation(long revision) {
        return this.motionGate.revision() == revision && this.motionGate.awaitingPreparation();
    }

    public boolean authorizeMotionStage(long revision, int stage, double fraction) {
        return this.motionGate.authorizeThrough(revision, stage, fraction);
    }

    public boolean authorizeMotionStage(long revision, int stage, double fraction, CameraProjectionLease.Basis projectionLease) {
        if (projectionLease == null || !this.motionGate.authorizeThrough(revision, stage, fraction)) {
            return false;
        }
        if (stage == 1) {
            this.authorizedProjectionLease = projectionLease;
        }
        return true;
    }

    public void resetMotionProjectionLease() {
        if (!this.motionGate.active()) {
            this.authorizedProjectionLease = null;
        } else if (this.authorizedProjectionLease == null) {
            this.seedCurrentProjectionLease();
        }
    }

    public boolean motionTargetReached(long revision) {
        return this.motionGate.revision() == revision && this.motionGate.targetReached();
    }

    public boolean turnBurstPending() {
        return this.turnBurstPending;
    }

    public boolean hasQueuedTurnSuccessor(long revision) {
        if (!(this.enabled && this.motionGate.revision() == revision && this.motionGate.targetReached() && Double.isFinite(this.queuedTurnYaw))) {
            return false;
        }
        double successor = CameraTurnIntent.nearestEquivalent(this.motionTargetYaw, this.queuedTurnYaw);
        return Math.abs(Easing.wrapDegrees(successor - this.motionTargetYaw)) > 1.0E-6;
    }

    public boolean chainQueuedTurn(long revision) {
        if (!this.hasQueuedTurnSuccessor(revision) || !this.finishMotion(revision)) {
            return false;
        }
        return this.motionGate.active();
    }

    public boolean finishMotion(long revision) {
        Minecraft mc = Minecraft.getInstance();
        boolean finished = this.motionGate.finish(revision);
        if (finished) {
            this.settledYaw = this.motionTargetYaw;
            this.settledPitch = this.motionTargetPitch;
            this.settledZoom = this.curZoom;
            this.settledFluidSafetyTier = this.motionFluidSafetyTier;
            this.appliedPan = this.motionTargetPan;
            this.preparationHeldEye = null;
            if (mc != null && mc.level != null && mc.player != null) {
                this.recordFluidFallback((Level)mc.level, this.settledEye((Entity)mc.player), this.settledFluidSafetyTier);
            }
            double queuedYaw = this.queuedTurnYaw;
            this.queuedTurnYaw = Double.NaN;
            if (this.enabled && Double.isFinite(queuedYaw)) {
                this.targetYaw = CameraTurnIntent.nearestEquivalent(this.settledYaw, queuedYaw);
                if (Math.abs(Easing.wrapDegrees(this.targetYaw - this.settledYaw)) > 1.0E-6) {
                    this.requestCameraMotion(this.targetYaw);
                }
            }
            Vec3 livePan = this.cursorPanOffset(this.settledYaw);
            if (!this.motionGate.active() && this.enabled && livePan.distanceToSqr(this.appliedPan) > 1.0E-4) {
                this.requestCameraMotion(this.settledYaw);
            }
            if (!this.motionGate.active()) {
                this.authorizedProjectionLease = null;
            }
        }
        return finished;
    }

    public MotionRequest reprepareMotion(long revision) {
        if (!this.enabled || !this.motionGate.active() || this.motionGate.revision() != revision) {
            return null;
        }
        this.requestCameraMotion(this.motionTargetYaw);
        return this.motionRequest();
    }

    public Vec3 motionOrbitAnchor(Entity focus) {
        CameraConfig c = this.cfg();
        return focus.getPosition(1.0f).add(0.0, c.anchorHeight(), 0.0);
    }

    public Vec3 motionTargetEye(Entity focus) {
        MotionRequest request = this.motionRequest();
        if (request != null) {
            CameraConfig c = this.cfg();
            Vec3 liveAnchor = focus.getPosition(1.0f).add(0.0, c.anchorHeight(), 0.0);
            return CameraController.followFocus(this.motionEyeAt(request, 1.0), request.trajectoryAnchor(), liveAnchor);
        }
        CameraConfig c = this.cfg();
        Vec3 anchor = focus.getPosition(1.0f).add(0.0, c.anchorHeight(), 0.0).add(this.cursorPanOffset(this.settledYaw));
        return anchor.subtract(CameraController.forward(this.settledYaw, this.settledPitch).scale(this.settledZoom));
    }

    public List<MotionSample> motionSamples(MotionRequest request, double maxSegmentBlocks) {
        if (request == null || !Double.isFinite(maxSegmentBlocks) || maxSegmentBlocks <= 0.0) {
            return List.of();
        }
        double yawDelta = Math.abs(Easing.wrapDegrees(request.targetYaw() - request.startYaw()));
        double pitchDelta = Math.abs(request.targetPitch() - request.startPitch());
        double zoomDelta = Math.abs(request.targetZoom() - request.startZoom());
        int steps = Math.max(1, Math.max((int)Math.ceil(Math.max(yawDelta, pitchDelta) / 10.0), (int)Math.ceil(zoomDelta / 3.0)));
        CameraMotionTrajectory.Request trajectory = this.trajectoryRequest(request);
        CameraTransitionPath.Point anchor = CameraController.point(request.trajectoryAnchor());
        List<CameraStagePlanner.Stage> planned = CameraStagePlanner.plan(fraction -> CameraMotionTrajectory.at(trajectory, anchor, fraction).eye(), steps, maxSegmentBlocks, 512);
        ArrayList<MotionSample> samples = new ArrayList<MotionSample>(planned.size());
        for (CameraStagePlanner.Stage stage : planned) {
            samples.add(this.motionSampleAt(trajectory, anchor, stage.index(), stage.fraction()));
        }
        return List.copyOf(samples);
    }

    public List<MotionSample> presentationMotionSamples(MotionRequest request, double maxSegmentBlocks) {
        if (request == null || !Double.isFinite(maxSegmentBlocks) || maxSegmentBlocks <= 0.0) {
            return List.of();
        }
        if (CameraController.compactDetachedZoom(request)) {
            return List.of(this.motionSampleAt(request, 0.0), this.motionSampleAt(request, 1.0));
        }
        return this.motionSamples(request, maxSegmentBlocks);
    }

    public static boolean compactDetachedZoom(MotionRequest request) {
        if (request == null || request.startPan() == null || request.targetPan() == null) {
            return false;
        }
        Vec3 canonicalStartEye = request.trajectoryAnchor().add(request.startPan()).subtract(CameraController.forward(request.startYaw(), request.startPitch()).scale(request.startZoom()));
        boolean startsOnCanonicalRay = request.startEye() == null || request.startEye().distanceToSqr(canonicalStartEye) <= 0.0625;
        return startsOnCanonicalRay && Math.abs(request.startTransitionT() - 1.0) <= 1.0E-6 && Math.abs(request.targetTransitionT() - 1.0) <= 1.0E-6 && Math.abs(Easing.wrapDegrees(request.targetYaw() - request.startYaw())) <= 4.0 && Math.abs(request.targetPitch() - request.startPitch()) <= 4.0 && Math.abs(request.targetZoom() - request.startZoom()) > 1.0E-6 && request.startPan().distanceToSqr(request.targetPan()) <= 1.0E-12;
    }

    public static boolean pureDetachedZoom(MotionRequest request) {
        return CameraController.compactDetachedZoom(request) && Math.abs(Easing.wrapDegrees(request.targetYaw() - request.startYaw())) <= 1.0E-6 && Math.abs(request.targetPitch() - request.startPitch()) <= 1.0E-6;
    }

    static boolean fixedAxisMotion(MotionRequest request) {
        return request != null && request.startPan() != null && request.targetPan() != null && Math.abs(Easing.wrapDegrees(request.targetYaw() - request.startYaw())) <= 1.0E-6 && Math.abs(request.targetPitch() - request.startPitch()) <= 1.0E-6 && request.startPan().distanceToSqr(request.targetPan()) <= 1.0E-12;
    }

    public MotionSample motionSampleAt(MotionRequest request, double fraction) {
        if (request == null || !Double.isFinite(fraction)) {
            throw new IllegalArgumentException("camera motion sample");
        }
        return this.motionSampleAt(this.trajectoryRequest(request), CameraController.point(request.trajectoryAnchor()), -1, fraction);
    }

    private MotionSample motionSampleAt(CameraMotionTrajectory.Request trajectory, CameraTransitionPath.Point anchor, int stage, double fraction) {
        CameraMotionTrajectory.State state = CameraMotionTrajectory.at(trajectory, anchor, fraction);
        CameraTransitionPath.Point point = state.eye();
        return new MotionSample(stage, fraction, new Vec3(point.x(), point.y(), point.z()), state.cameraYaw(), state.cameraPitch(), state.easedTransition());
    }

    public Vec3 motionEyeAt(MotionRequest request, double fraction) {
        if (request == null) {
            throw new IllegalArgumentException("camera motion eye");
        }
        CameraTransitionPath.Point anchor = CameraController.point(request.trajectoryAnchor());
        CameraMotionTrajectory.State state = CameraMotionTrajectory.at(this.trajectoryRequest(request), anchor, fraction);
        return CameraController.vec(state.eye());
    }

    private CameraMotionTrajectory.Request trajectoryRequest(MotionRequest request) {
        return new CameraMotionTrajectory.Request(new CameraTransitionPath.Orbit(request.startYaw(), request.startPitch(), request.startZoom()), new CameraTransitionPath.Orbit(request.targetYaw(), request.targetPitch(), request.targetZoom()), request.startTransitionT(), request.targetTransitionT(), request.startEye() == null ? null : CameraController.point(request.startEye()), request.startCameraYaw(), request.startCameraPitch(), CameraController.point(request.startPan()), CameraController.point(request.targetPan()));
    }

    private static CameraTransitionPath.Point point(Vec3 value) {
        return new CameraTransitionPath.Point(value.x, value.y, value.z);
    }

    private static Vec3 vec(CameraTransitionPath.Point value) {
        return new Vec3(value.x(), value.y(), value.z());
    }

    public CameraState computeState(Camera camera, Entity focus, float tickProgress) {
        double pitch;
        double yaw;
        Vec3 pos;
        CameraMotionTrajectory.State stagedTarget;
        double grantedFraction;
        long now = System.nanoTime();
        double dt = this.lastNanos == 0L ? 0.0 : (double)(now - this.lastNanos) / 1.0E9;
        this.lastNanos = now;
        dt = Easing.clamp(dt, 0.0, 0.25);
        CameraConfig c = this.cfg();
        double transHalf = Math.max(0.01, c.transitionHalfLife());
        double smoothHalf = Math.max(0.01, c.smoothingHalfLife());
        Vec3 liveFocusAnchor = focus == null ? null : focus.getPosition(tickProgress).add(0.0, c.anchorHeight(), 0.0);
        this.lastRenderedFocus = focus;
        this.lastRenderedFocusAnchor = liveFocusAnchor;
        boolean active = this.enabled;
        double inDuration = Easing.clamp(transHalf * 10.0, 0.6, 3.0);
        double outDuration = inDuration * 0.6;
        double d = grantedFraction = this.motionGate.active() ? this.motionGate.grantedFraction() : 1.0;
        if (!active) {
            this.transitionT = Easing.clamp(this.transitionT - dt / outDuration, 0.0, 1.0);
        } else if (this.motionGate.moving()) {
            MotionRequest progressingRequest = this.motionRequest();
            this.motionProgress = CameraTurnPresentation.isBatchedDetachedTurn(progressingRequest) ? CameraMotionProgress.snapToPresentedCeiling(this.motionProgress, grantedFraction) : CameraMotionProgress.advance(this.motionProgress, grantedFraction, dt, this.motionStartTransitionT, inDuration, smoothHalf);
            this.transitionT = Easing.lerp(this.motionProgress, this.motionStartTransitionT, 1.0);
        } else if (!this.motionGate.active()) {
            this.transitionT = Math.min(1.0, this.transitionT + dt / inDuration);
        }
        this.transition = CameraController.smoothStep(this.transitionT);
        if (!active && this.transition < 0.002) {
            this.transition = 0.0;
            if (!this.enabled && this.perspectiveActive) {
                Minecraft mc = Minecraft.getInstance();
                if (mc != null && mc.options != null && this.savedPerspective != null) {
                    mc.options.setCameraType(this.savedPerspective);
                }
                this.perspectiveActive = false;
            }
            return null;
        }
        if (focus == null) {
            return null;
        }
        this.ensureInitialized();
        if (active && this.rotationInputDirection != 0 && CameraController.fullyDetached(this.transitionT)) {
            if (this.motionGate.active()) {
                this.abandonMotionForDirectRotation();
            }
            this.targetYaw = this.curYaw = CameraController.advanceHeldRotation(this.curYaw, this.rotationInputDirection, c.rotateStepDegrees(), dt);
            this.settledYaw = this.curYaw;
            this.motionTargetYaw = this.curYaw;
            this.appliedPan = this.cursorPanOffset(this.curYaw);
        }
        if (active && this.motionGate.active()) {
            this.liveWheelZoomOffset = CameraController.advanceStagedWheelZoomOffset(this.liveWheelZoomOffset, this.targetZoom, this.motionWheelInputZoom, smoothHalf, dt, false);
        }
        if (active && this.motionGate.awaitingPreparation() && this.preparationHeldEye != null) {
            Vec3 heldEye = CameraController.followFocus(this.preparationHeldEye, this.motionTrajectoryAnchor, liveFocusAnchor);
            double dollyBlend = CameraController.liveWheelDollyBlend(this.motionStartTransitionT, 0.0);
            if (dollyBlend > 0.0) {
                this.curZoom = CameraController.stagedWheelZoom(this.motionStartZoom, this.liveWheelZoomOffset, c);
                heldEye = CameraController.applyLiveWheelDolly(heldEye, this.preparationHeldYaw, this.preparationHeldPitch, this.curZoom - this.motionStartZoom, dollyBlend);
            }
            return new CameraState(heldEye, this.preparationHeldYaw, this.preparationHeldPitch);
        }
        MotionRequest stagedRequest = active ? this.motionRequest() : null;
        CameraMotionTrajectory.State stagedState = null;
        if (stagedRequest != null) {
            stagedState = CameraMotionTrajectory.at(this.trajectoryRequest(stagedRequest), CameraController.point(stagedRequest.trajectoryAnchor()), this.motionProgress);
            this.curYaw = stagedState.orbit().yaw();
            this.curPitch = stagedState.orbit().pitch();
            this.curZoom = CameraController.stagedWheelZoom(stagedState.orbit().zoom(), this.liveWheelZoomOffset, c);
            this.transitionT = stagedState.rawTransition();
            this.transition = stagedState.easedTransition();
            this.appliedPan = CameraController.vec(stagedState.pan());
        } else {
            this.curYaw = Easing.expDecayAngle(this.curYaw, this.settledYaw, cinarFollow ? Math.max(smoothHalf, 0.35) : smoothHalf, dt);
            this.curPitch = Easing.expDecay(this.curPitch, this.settledPitch, smoothHalf, dt);
            this.curZoom = CameraController.advanceOrdinaryWheelZoom(this.curZoom, this.targetZoom, smoothHalf, dt);
            this.settledZoom = this.targetZoom;
        }
        CameraMotionTrajectory.State state = stagedTarget = stagedState == null ? null : CameraMotionTrajectory.at(this.trajectoryRequest(stagedRequest), CameraController.point(stagedRequest.trajectoryAnchor()), 1.0);
        if (active && this.motionGate.moving() && grantedFraction >= 0.999999999 && CameraController.stagedTrajectoryReached(stagedState, stagedTarget)) {
            this.motionProgress = 1.0;
            stagedState = stagedTarget;
            this.curYaw = stagedState.orbit().yaw();
            this.curPitch = stagedState.orbit().pitch();
            this.curZoom = CameraController.stagedWheelZoom(stagedState.orbit().zoom(), this.liveWheelZoomOffset, c);
            this.transitionT = stagedState.rawTransition();
            this.transition = stagedState.easedTransition();
            this.appliedPan = CameraController.vec(stagedState.pan());
            this.motionGate.markTargetReached(this.motionGate.revision());
        }
        Vec3 forward = CameraController.forward(this.curYaw, this.curPitch);
        double t = this.transition;
        if (active && stagedState != null) {
            Vec3 stagedEye = CameraController.followFocus(CameraController.vec(stagedState.eye()), stagedRequest.trajectoryAnchor(), liveFocusAnchor);
            pos = CameraController.applyLiveWheelDolly(stagedEye, stagedState.cameraYaw(), stagedState.cameraPitch(), this.curZoom - stagedState.orbit().zoom(), CameraController.liveWheelDollyBlend(this.motionStartTransitionT, stagedState.localTransition()));
            yaw = stagedState.cameraYaw();
            pitch = stagedState.cameraPitch();
        } else if (active) {
            // CinarCraft: zooming in all the way slides the camera down behind the character
            double k = this.cinarCloseness();
            double bp = this.curPitch + (12.0 - this.curPitch) * k;
            Vec3 fwd2 = CameraController.forward(this.curYaw, bp);
            this.appliedPan = this.cursorPanOffset(this.curYaw).scale(1.0 - k);
            pos = liveFocusAnchor.add(this.appliedPan).add(0.0, 0.6 * k, 0.0).subtract(fwd2.scale(this.curZoom));
            yaw = this.curYaw;
            pitch = bp;
        } else {
            this.appliedPan = this.cursorPanOffset(this.curYaw);
            Vec3 isoEye = liveFocusAnchor.add(this.appliedPan).subtract(forward.scale(this.curZoom));
            pos = CameraController.lerp(camera.position(), isoEye, t);
            yaw = (double)camera.yRot() + Easing.wrapDegrees(this.curYaw - (double)camera.yRot()) * t;
            pitch = Easing.lerp(t, (double)camera.xRot(), this.curPitch);
        }
        pos = IsoShake.apply(pos, forward, (float)t);
        return new CameraState(pos, (float)yaw, (float)pitch);
    }

    private void ensureInitialized() {
        if (this.initialized) {
            return;
        }
        CameraConfig c = this.cfg();
        this.targetYaw = c.yaw();
        this.targetPitch = CameraController.clampPitch(c.pitch(), c);
        this.targetZoom = CameraController.clampZoom(c.zoom(), c);
        double physicalZoom = this.requestedPhysicalZoom(c);
        this.curYaw = this.targetYaw;
        this.curPitch = this.targetPitch;
        this.curZoom = physicalZoom;
        this.settledYaw = this.targetYaw;
        this.settledPitch = this.targetPitch;
        this.settledZoom = physicalZoom;
        this.motionTargetYaw = this.targetYaw;
        this.motionTargetPitch = this.targetPitch;
        this.motionTargetZoom = physicalZoom;
        this.motionWheelInputZoom = this.targetZoom;
        this.liveWheelZoomOffset = 0.0;
        this.motionStartPan = this.appliedPan = this.cursorPanOffset(this.targetYaw);
        this.motionTargetPan = this.appliedPan;
        this.motionProgress = 1.0;
        this.initialized = true;
    }

    private void clearTurnBurst() {
        this.turnBurstPending = false;
        this.turnInputThisTick = false;
        this.turnBurstQuietTicks = 0;
        this.turnBurstAgeTicks = 0;
    }

    private void abandonMotionForDirectRotation() {
        this.motionGate.cancel();
        this.authorizedProjectionLease = null;
        this.preparationHeldEye = null;
        this.queuedTurnYaw = Double.NaN;
        this.clearTurnBurst();
        this.settledYaw = this.curYaw;
        this.settledPitch = this.curPitch;
        this.settledZoom = this.curZoom;
        this.targetYaw = this.curYaw;
        this.motionTargetYaw = this.curYaw;
        this.motionTargetPitch = this.curPitch;
        this.motionTargetZoom = this.curZoom;
        this.motionWheelInputZoom = this.targetZoom;
        this.liveWheelZoomOffset = 0.0;
        this.motionProgress = 1.0;
    }

    private void resumePitchAfterDirectRotation() {
        if (!this.enabled || this.motionGate.active() || !CameraController.fullyDetached(this.transitionT)) {
            return;
        }
        CameraConfig c = this.cfg();
        this.targetPitch = CameraController.clampPitch(this.targetPitch, c);
        if (Math.abs(this.targetPitch - this.curPitch) > 1.0E-6) {
            this.requestCameraMotion(this.curYaw);
        } else {
            this.settledPitch = this.curPitch;
        }
    }

    private void requestCameraMotion() {
        this.requestCameraMotion(this.targetYaw);
    }

    private void requestCameraMotion(double requestedYaw) {
        Camera liveCamera;
        this.clearMotionBufferAttempt();
        CameraConfig c = this.cfg();
        this.motionStartYaw = this.curYaw;
        this.motionStartPitch = this.curPitch;
        this.motionStartZoom = this.curZoom;
        this.motionStartTransitionT = this.transitionT;
        MotionZoomChannels zoomChannels = CameraController.motionZoomChannels(this.motionStartZoom, this.requestedPhysicalZoom(c), this.motionStartTransitionT);
        this.motionWheelInputZoom = zoomChannels.wheelInputZoom();
        this.liveWheelZoomOffset = 0.0;
        this.motionStartPan = this.appliedPan;
        this.motionProgress = 0.0;
        this.motionStartEye = null;
        this.preparationHeldEye = null;
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.player != null) {
            Vec3 tickAnchor = this.motionOrbitAnchor((Entity)mc.player);
            boolean hasMatchingRenderedAnchor = this.lastRenderedFocus == mc.player && this.lastRenderedFocusAnchor != null;
            this.motionTrajectoryAnchor = hasMatchingRenderedAnchor ? this.lastRenderedFocusAnchor : tickAnchor;
            this.motionFocusEye = mc.player.getEyePosition().add(this.motionTrajectoryAnchor.subtract(tickAnchor));
        }
        Camera camera = liveCamera = mc != null && mc.gameRenderer != null ? mc.gameRenderer.mainCamera() : null;
        if (liveCamera != null) {
            this.preparationHeldEye = liveCamera.position();
            this.preparationHeldYaw = liveCamera.yRot();
            this.preparationHeldPitch = liveCamera.xRot();
            this.motionStartEye = this.preparationHeldEye;
            this.motionStartCameraYaw = this.preparationHeldYaw;
            this.motionStartCameraPitch = this.preparationHeldPitch;
        }
        FluidSafeCameraPose.Pose requested = new FluidSafeCameraPose.Pose(requestedYaw, CameraController.clampPitch(this.targetPitch, c), zoomChannels.trajectoryTargetZoom());
        Vec3 requestedPan = this.cursorPanOffset(requested.yaw());
        boolean fixedAxisIntent = Math.abs(Easing.wrapDegrees(requested.yaw() - this.motionStartYaw)) <= 1.0E-6 && Math.abs(requested.pitch() - this.motionStartPitch) <= 1.0E-6 && this.motionStartPan.distanceToSqr(requestedPan) <= 1.0E-12;
        FluidSafeCameraPose.Resolution resolution = new FluidSafeCameraPose.Resolution(requested, FluidSafeCameraPose.SafetyTier.BUFFERED);
        Vec3 proofAnchor = null;
        if (!fixedAxisIntent && mc != null && mc.level != null && mc.player != null && !mc.player.isUnderWater()) {
            proofAnchor = this.motionTrajectoryAnchor;
            CameraTransitionPath.Point trajectoryAnchor = CameraController.point(proofAnchor);
            Vec3 focusEye = this.motionFocusEye;
            FluidClearanceCache probe = CameraController.fluidProbe((Level)mc.level);
            HashMap candidateSafety = new HashMap();
            resolution = FluidSafeCameraPose.resolveWithStatus(requested, CameraController.safe(c.minPitch(), 1.0), CameraController.safe(c.maxPitch(), 89.0), CameraController.safe(c.minZoom(), 1.0), candidate -> candidateSafety.computeIfAbsent(candidate, pose -> this.fluidSafetyTierForMotionCandidate((Level)mc.level, focusEye, trajectoryAnchor, (FluidSafeCameraPose.Pose)pose, probe)) == FluidSafeCameraPose.SafetyTier.BUFFERED, candidate -> candidateSafety.computeIfAbsent(candidate, pose -> this.fluidSafetyTierForMotionCandidate((Level)mc.level, focusEye, trajectoryAnchor, (FluidSafeCameraPose.Pose)pose, probe)) != FluidSafeCameraPose.SafetyTier.UNPROVEN);
        }
        FluidSafeCameraPose.Pose resolved = resolution.pose();
        this.motionTargetYaw = resolved.yaw();
        this.motionTargetPitch = resolved.pitch();
        this.motionTargetZoom = resolved.zoom();
        this.motionTargetPan = fixedAxisIntent ? requestedPan : this.cursorPanOffset(resolved.yaw());
        this.motionFluidSafetyTier = resolution.tier();
        this.motionFluidProofWorld = mc == null ? null : mc.level;
        this.motionFluidProofAnchorCell = proofAnchor == null ? Long.MIN_VALUE : CameraController.blockCell(proofAnchor);
        long l = this.lastMotionFluidProofTick = mc != null && mc.level != null ? mc.level.getGameTime() : Long.MIN_VALUE;
        if (mc != null && mc.level != null && mc.player != null) {
            MotionRequest resolvedRequest = this.currentMotionParameters(0L);
            this.recordFluidFallback((Level)mc.level, this.motionEyeAt(resolvedRequest, 1.0), this.motionFluidSafetyTier);
        }
        this.motionGate.request();
        if (this.authorizedProjectionLease == null) {
            this.seedCurrentProjectionLease();
        }
    }

    private void seedCurrentProjectionLease() {
        Minecraft mc = Minecraft.getInstance();
        float fallback = mc != null && mc.options != null ? ((Integer)mc.options.fov().get()).floatValue() : 70.0f;
        double aspect = Double.isFinite(this.observedProjectionAspect) && this.observedProjectionAspect > 0.0 ? this.observedProjectionAspect : CameraController.currentFramebufferAspect(1.7777777777777777);
        this.authorizedProjectionLease = this.projectionBasis(fallback, aspect);
    }

    private static double currentFramebufferAspect(double fallback) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.getWindow() != null && mc.getWindow().getWidth() > 0 && mc.getWindow().getHeight() > 0) {
            return (double)mc.getWindow().getWidth() / (double)mc.getWindow().getHeight();
        }
        return Double.isFinite(fallback) && fallback > 0.0 ? fallback : 1.7777777777777777;
    }

    private void clearMotionBufferAttempt() {
        this.motionBufferAttemptWorld = null;
        this.motionBufferAttemptAnchorCell = Long.MIN_VALUE;
        this.motionBufferAttemptSignature = 0L;
    }

    private MotionRequest currentMotionParameters(long revision) {
        return new MotionRequest(revision, this.motionStartYaw, this.motionStartPitch, this.motionStartZoom, this.motionStartTransitionT, this.motionTargetYaw, this.motionTargetPitch, this.motionTargetZoom, 1.0, this.motionTrajectoryAnchor, this.motionFocusEye, this.motionStartEye, this.motionStartCameraYaw, this.motionStartCameraPitch, this.motionStartPan, this.motionTargetPan);
    }

    private FluidSafeCameraPose.SafetyTier fluidSafetyTierForMotionCandidate(Level world, Vec3 focusEye, CameraTransitionPath.Point anchor, FluidSafeCameraPose.Pose candidate, FluidClearanceCache probe) {
        MotionRequest request = new MotionRequest(0L, this.motionStartYaw, this.motionStartPitch, this.motionStartZoom, this.motionStartTransitionT, candidate.yaw(), candidate.pitch(), candidate.zoom(), 1.0, CameraController.vec(anchor), focusEye, this.motionStartEye, this.motionStartCameraYaw, this.motionStartCameraPitch, this.motionStartPan, this.cursorPanOffset(candidate.yaw()));
        return this.fluidSafetyTierForRequest(world, request, 0.0, probe);
    }

    private FluidSafeCameraPose.SafetyTier fluidSafetyTierForRequest(Level world, MotionRequest request, double startProgress, FluidClearanceCache probe) {
        FluidSafeCameraPose.LeadingPrefixState[] prefix;
        if (world == null || request == null || probe == null || !Double.isFinite(startProgress)) {
            return FluidSafeCameraPose.SafetyTier.UNPROVEN;
        }
        Vec3 focusEye = request.focusEye();
        CameraTransitionPath.Point anchor = CameraController.point(request.trajectoryAnchor());
        double start = Easing.clamp(startProgress, 0.0, 1.0);
        CameraMotionTrajectory.Request trajectory = this.trajectoryRequest(request);
        CameraMotionTrajectory.State endpointState = CameraMotionTrajectory.at(trajectory, anchor, 1.0);
        CameraTransitionPath.Point endpoint = endpointState.eye();
        boolean bufferedEndpoint = probe.isClear(endpoint.x(), endpoint.y(), endpoint.z(), 3);
        if (!bufferedEndpoint && !probe.isClear(endpoint.x(), endpoint.y(), endpoint.z(), 2)) {
            return FluidSafeCameraPose.SafetyTier.UNPROVEN;
        }
        double remaining = 1.0 - start;
        CameraStagePlanner.Trajectory suffix = localProgress -> CameraMotionTrajectory.at(trajectory, anchor, Easing.lerp(localProgress, start, 1.0)).eye();
        int initialSteps = Math.max(1, Math.max((int)Math.ceil(Math.max(Math.abs(Easing.wrapDegrees(request.targetYaw() - request.startYaw())), Math.abs(request.targetPitch() - request.startPitch())) * remaining / 10.0), (int)Math.ceil(Math.abs(request.targetZoom() - request.startZoom()) * remaining / 3.0)));
        final FluidSafeCameraPose.LeadingPrefixState[] prefixArr = new FluidSafeCameraPose.LeadingPrefixState[]{FluidSafeCameraPose.LeadingPrefixState.initial()};
        boolean routeClear = CameraStagePlanner.allSamplesMatch(suffix, initialSteps, 0.5, 512, (arg_0, arg_1, arg_2) -> CameraController.lambda$fluidSafetyTierForRequest$6(focusEye, prefixArr, probe, arg_0, arg_1, arg_2));
        if (!routeClear) {
            return FluidSafeCameraPose.SafetyTier.UNPROVEN;
        }
        return bufferedEndpoint ? FluidSafeCameraPose.SafetyTier.BUFFERED : FluidSafeCameraPose.SafetyTier.HARD;
    }

    private static FluidClearanceCache fluidProbe(Level world) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        return new FluidClearanceCache((x, y, z) -> {
            pos.set(x, y, z);
            return !world.getFluidState((BlockPos)pos).isEmpty();
        });
    }

    private void recordFluidFallback(Level world, Vec3 endpoint, FluidSafeCameraPose.SafetyTier tier) {
        if (tier == FluidSafeCameraPose.SafetyTier.BUFFERED || world == null || endpoint == null) {
            this.fluidFallbackWorld = null;
            this.fluidFallbackCell = Long.MIN_VALUE;
            this.fluidFallbackSignature = 0L;
            return;
        }
        this.fluidFallbackWorld = world;
        this.fluidFallbackCell = CameraController.blockCell(endpoint);
        this.fluidFallbackSignature = CameraController.fluidNeighborhoodSignature(world, endpoint, 3);
    }

    private static long blockCell(Vec3 point) {
        return BlockPos.asLong((int)Mth.floor((double)point.x), (int)Mth.floor((double)point.y), (int)Mth.floor((double)point.z));
    }

    private Vec3 settledEye(Entity focus) {
        return this.motionOrbitAnchor(focus).add(this.appliedPan).subtract(CameraController.forward(this.settledYaw, this.settledPitch).scale(this.settledZoom));
    }

    private static long fluidNeighborhoodSignature(Level world, Vec3 eye, int radius) {
        int cx = Mth.floor((double)eye.x);
        int cy = Mth.floor((double)eye.y);
        int cz = Mth.floor((double)eye.z);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int radiusSquared = radius * radius;
        long signature = -7046029254386353131L;
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dy = -radius; dy <= radius; ++dy) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    if (dx * dx + dy * dy + dz * dz > radiusSquared) continue;
                    pos.set(cx + dx, cy + dy, cz + dz);
                    if (world.getFluidState((BlockPos)pos).isEmpty()) continue;
                    long packed = pos.asLong();
                    signature ^= packed + -7046029254386353131L + (signature << 6) + (signature >>> 2);
                }
            }
        }
        return signature;
    }

    private Vec3 cursorPanOffset(double yawDegrees) {
        if (this.cursorSensitivity() <= 0.0 || !this.cursor.isInitialized()) {
            return Vec3.ZERO;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getWindow() == null) {
            return Vec3.ZERO;
        }
        double sw = mc.getWindow().getGuiScaledWidth();
        double sh = mc.getWindow().getGuiScaledHeight();
        double nx = 2.0 * this.cursor.x() / sw - 1.0;
        double ny = 1.0 - 2.0 * this.cursor.y() / sh;
        double yr = Math.toRadians(yawDegrees);
        double fX = -Math.sin(yr);
        double fZ = Math.cos(yr);
        double rX = -Math.cos(yr);
        double rZ = -Math.sin(yr);
        double panX = rX * nx * 2.5 + fX * ny * 2.5;
        double panZ = rZ * nx * 2.5 + fZ * ny * 2.5;
        return new Vec3(panX, 0.0, panZ);
    }

    static double maximumCursorPanRadiusBlocks() {
        return 2.5 * Math.sqrt(2.0);
    }

    private static Vec3 forward(double yawDeg, double pitchDeg) {
        double yaw = Math.toRadians(yawDeg);
        double pitch = Math.toRadians(pitchDeg);
        double cosP = Math.cos(pitch);
        return new Vec3(-Math.sin(yaw) * cosP, -Math.sin(pitch), Math.cos(yaw) * cosP);
    }

    private static Vec3 lerp(Vec3 a, Vec3 b, double t) {
        return new Vec3(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t, a.z + (b.z - a.z) * t);
    }

    static Vec3 followFocus(Vec3 stagedEye, Vec3 capturedAnchor, Vec3 liveAnchor) {
        if (stagedEye == null || capturedAnchor == null || liveAnchor == null) {
            throw new IllegalArgumentException("camera focus tracking");
        }
        return stagedEye.add(liveAnchor.subtract(capturedAnchor));
    }

    private static double smoothStep(double value) {
        double t = Easing.clamp(value, 0.0, 1.0);
        return t * t * (3.0 - 2.0 * t);
    }

    private static double clampPitch(double p, CameraConfig c) {
        return Easing.clamp(p, CameraController.safe(c.minPitch(), 1.0), CameraController.safe(c.maxPitch(), 89.0));
    }

    private static double clampZoom(double z, CameraConfig c) {
        return Easing.clamp(z, Math.min(3.0, CameraController.safe(c.minZoom(), 1.0)), CameraController.safe(c.maxZoom(), 256.0));
    }

    static double advanceOrdinaryWheelZoom(double current, double target, double configuredHalfLife, double dt) {
        double halfLife = Math.min(configuredHalfLife, 0.04);
        double next = Easing.expDecay(current, target, halfLife, dt);
        return Math.abs(target - next) <= 0.01 ? target : next;
    }

    static double advanceHeldRotation(double yaw, int direction, double configuredDegreesPerSecond, double dt) {
        if (!Double.isFinite(yaw) || !Double.isFinite(dt) || dt <= 0.0 || direction == 0) {
            return yaw;
        }
        double speed = Double.isFinite(configuredDegreesPerSecond) && configuredDegreesPerSecond > 0.0 ? configuredDegreesPerSecond : 90.0;
        return Easing.wrapDegrees(yaw + (double)Integer.compare(direction, 0) * speed * Math.min(dt, 0.1));
    }

    static double advanceStagedWheelZoomOffset(double currentOffset, double targetZoom, double requestInputZoom, double configuredHalfLife, double dt, boolean fullDollyLeasePresented) {
        if (!fullDollyLeasePresented) {
            return currentOffset;
        }
        return CameraController.advanceOrdinaryWheelZoom(currentOffset, targetZoom - requestInputZoom, configuredHalfLife, dt);
    }

    private static double stagedWheelZoom(double stagedZoom, double liveOffset, CameraConfig c) {
        return CameraController.stagedWheelZoom(stagedZoom, liveOffset, CameraController.safe(c.minZoom(), 1.0), CameraController.safe(c.maxZoom(), 256.0));
    }

    static double stagedWheelZoom(double stagedZoom, double liveOffset, double minZoom, double maxZoom) {
        return Easing.clamp(stagedZoom + liveOffset, minZoom, maxZoom);
    }

    static Vec3 applyLiveWheelDolly(Vec3 stagedEye, double cameraYaw, double cameraPitch, double zoomDelta, double dollyBlend) {
        if (!(stagedEye != null && Double.isFinite(cameraYaw) && Double.isFinite(cameraPitch) && Double.isFinite(zoomDelta) && Double.isFinite(dollyBlend))) {
            throw new IllegalArgumentException("live wheel dolly");
        }
        return stagedEye.subtract(CameraController.forward(cameraYaw, cameraPitch).scale(zoomDelta * Easing.clamp(dollyBlend, 0.0, 1.0)));
    }

    static double liveWheelDollyBlend(double startTransition, double localTransition) {
        if (!Double.isFinite(startTransition) || !Double.isFinite(localTransition)) {
            throw new IllegalArgumentException("live wheel dolly blend");
        }
        return CameraController.fullyDetached(startTransition) ? 1.0 : Easing.clamp(localTransition, 0.0, 1.0);
    }

    private static boolean fullyDetached(double transitionValue) {
        return transitionValue >= 0.9999;
    }

    static boolean stagedTrajectoryReached(CameraMotionTrajectory.State staged, CameraMotionTrajectory.State target) {
        return staged != null && target != null && CameraTargetConvergence.reached(staged.orbit().yaw(), target.orbit().yaw(), staged.orbit().pitch(), target.orbit().pitch(), staged.orbit().zoom(), target.orbit().zoom(), staged.rawTransition(), target.rawTransition()) && CameraMotionTrajectory.eyeReached(staged, target, 0.02);
    }

    private double requestedPhysicalZoom(CameraConfig c) {
        return CameraController.clampZoom(this.targetZoom, c);
    }

    private static double safe(double v, double fallback) {
        return v > 0.0 ? v : fallback;
    }

    private static /* synthetic */ boolean lambda$fluidSafetyTierForRequest$6(Vec3 focusEye, FluidSafeCameraPose.LeadingPrefixState[] prefix, FluidClearanceCache probe, int index, double fraction, CameraTransitionPath.Point sample) {
        double dx = sample.x() - focusEye.x;
        double dy = sample.y() - focusEye.y;
        double dz = sample.z() - focusEye.z;
        prefix[0] = prefix[0].advance(dx * dx + dy * dy + dz * dz);
        FluidSafeCameraPose.RouteClearance clearance = prefix[0].clearance();
        return !clearance.requiresProbe() || probe.isClear(sample.x(), sample.y(), sample.z(), clearance.radius());
    }

    @Environment(value=EnvType.CLIENT)
    record MotionZoomChannels(double trajectoryTargetZoom, double wheelInputZoom) {
    }

    @Environment(value=EnvType.CLIENT)
    public record MotionRequest(long revision, double startYaw, double startPitch, double startZoom, double startTransitionT, double targetYaw, double targetPitch, double targetZoom, double targetTransitionT, Vec3 trajectoryAnchor, Vec3 focusEye, Vec3 startEye, float startCameraYaw, float startCameraPitch, Vec3 startPan, Vec3 targetPan) {
        public MotionRequest {
            if (trajectoryAnchor == null || focusEye == null) {
                throw new IllegalArgumentException("camera motion anchor");
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record DollyAxis(Vec3 nearEye, Vec3 farEye) {
        public DollyAxis {
            if (nearEye == null || farEye == null) {
                throw new IllegalArgumentException("camera dolly axis");
            }
        }
    }

    @Environment(value=EnvType.CLIENT)
    public record MotionSample(int stage, double fraction, Vec3 eye, double cameraYaw, double cameraPitch, double transition) {
    }
}


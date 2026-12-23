package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.client.ui.anim.Easing;
import dev.rilith.swinginglanterns.client.ui.anim.Tween;
import dev.rilith.swinginglanterns.client.ui.state.UiStateStore;
import dev.rilith.swinginglanterns.client.ui.theme.Theme;
import dev.rilith.swinginglanterns.client.util.AddonSwingMath;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.client.util.LanternPhaseOffset;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.config.option.ConfigField;
import dev.rilith.swinginglanterns.config.option.ConfigFields;
import dev.rilith.swinginglanterns.physics.PreviewPhysicsWorld;
import java.util.List;
import java.util.Map;

public final class PreviewScene {
   public static final int NIGHT_TINT = -9207629;
   public static final float LANTERN_BODY_LIFT = 0.03125F;
   public static final double GUST_IMPULSE = 0.035;
   public static final double BLAST_SPEED = 1.46;
   public static final double BLAST_REACH = 2.5;
   public static final float BLAST_DROP = 3.0F;
   public static final float BLAST_LEFT = 1.5F;
   public static final float MIN_HIT_RADIUS_PX = 7.0F;
   static final float DEMO_OUTLINE_PAD = 1.1F;
   private static final float CHAIN_LINK_LENGTH = 1.0F;
   public static final float CLICK_FORWARD_SHARE = 0.35F;
   private static final float BEAM_TAU_MS = 60.0F;
   private static final float HOVER_BLEND_MS = 250.0F;
   private static final float NIGHT_FADE_MS = 600.0F;
   static final float LANTERN_HALF_WIDTH = 0.1875F;
   static final float BELL_HALF_WIDTH = 0.25F;
   static final float SIGN_HALF_WIDTH = 0.4375F;
   static final float CHAIN_HALF_WIDTH = 0.09375F;
   static final float CUSTOM_HALF_WIDTH = 0.5F;
   static final float SWAY_ROOM_PER_BLOCK = 0.1F;
   static final float CHAIN_SWAY_ROOM_PER_BLOCK = 0.28F;
   static final float SIGN_SWAY_ROOM_PER_BLOCK = 0.05F;
   static final float BODY_HALF_DEPTH = 0.25F;
   static final float BEAM_HALF_DEPTH = 0.5F;
   static final float BEAM_OVERHANG = 0.35F;
   static final float BEAM_FRAME_GAP_PX = 2.0F;
   static final float HOOK_GAP = 0.35F;
   static final float HOOK_HALF_WIDTH = 0.2F;
   public static final float SIGN_TEXT_MAX_LINE_PX = 52.0F;
   public static final float SIGN_TEXT_MAX_SCALE = 1.5F;
   static final float SIGN_TEXT_CENTRE_X = 0.5F;
   static final float SIGN_TEXT_CENTRE_Y = 0.375F;
   static final float SIGN_TEXT_CENTRE_Z = 0.5F;
   private final PreviewBodies.Source source;
   private final PreviewWind wind = new PreviewWind();
   private final PreviewCamera camera = new PreviewCamera();
   private final KinematicDynamics kinematic = new KinematicDynamics();
   private PreviewDynamics physics;
   private PreviewDynamics active;
   private final PreviewFrame.Health health = new PreviewFrame.Health();
   private PreviewFrame front;
   private PreviewFrame back;
   private final PreviewBody[] bodies = new PreviewBody[6];
   private Map<PreviewBlock, Object> states = Map.of();
   private PreviewCapabilities capabilities = PreviewCapabilities.NONE;
   private String signText = "";
   private int signTextWidth;
   private String demoModId;
   private UiStateStore.Sky sky = UiStateStore.Sky.CLEAR;
   private boolean night;
   private boolean roof;
   private String focusTypeId;
   private boolean hookWanted;
   private float fitInsetBottom;
   private boolean probed;
   private boolean probeAgain;
   private int probedSettingsVersion;
   private int probedTypeCount = -1;
   private List<SwingingType<?>> watched = List.of();
   private boolean[] watchedOn = new boolean[0];
   private int hiddenTypes;
   private boolean officialMissing;
   private double timeTicks;
   private long nowMs;
   private boolean firstUpdate = true;
   private float beamX0 = -1.0F;
   private float beamX1 = 1.0F;
   private final Tween nightBlend = new Tween(0.0F);
   private final Tween hoverBlend = new Tween(1.0F);
   private final LanternConfig hoverFrom = new LanternConfig();
   private final LanternConfig hoverTo = new LanternConfig();
   private boolean hoverFromLive = true;
   private boolean hoverToLive = true;
   private final LanternConfig blended = new LanternConfig();
   private final LanternConfig defaults = new LanternConfig();
   private LanternConfig lastConfig = this.defaults;
   private float hookSceneX;
   private float hookX;
   private float hookY;
   private boolean hookVisible;
   private boolean signFallback;
   private float signFallbackX;
   private float signFallbackY;
   private float signFallbackSize;
   private boolean addonsStill;
   private float blastScreenX;
   private float blastScreenY;
   private float blastScreenReach;
   private final float[] segment = new float[6];
   private final float[] work = new float[16];
   private final double[] hingePush = new double[2];
   private float nearestX;

   public PreviewScene() {
      this(PreviewBodies.LIVE);
   }

   public PreviewScene(PreviewBodies.Source source) {
      this.source = source;
      this.front = new PreviewFrame(this.health);
      this.back = new PreviewFrame(this.health);
      this.active = this.kinematic;
   }

   public void setStates(Map<PreviewBlock, Object> states) {
      Map<PreviewBlock, Object> next = states != null ? states : Map.of();
      if (next != this.states) {
         this.states = next;
         this.probeAgain = true;
      }
   }

   public void setCapabilities(PreviewCapabilities capabilities) {
      PreviewCapabilities next = PreviewCapabilities.orNone(capabilities);
      if (!next.equals(this.capabilities)) {
         this.capabilities = next;
         this.probeAgain = true;
      }
   }

   public PreviewCapabilities capabilities() {
      return this.capabilities;
   }

   public void setSignText(String text) {
      this.setSignText(text, 0);
   }

   public void setSignText(String text, int widthPx) {
      this.signText = text != null ? text : "";
      this.signTextWidth = Math.max(0, widthPx);
   }

   public float signTextScale() {
      return this.signTextOwnPart() && this.signTextWidth > 0 && !this.signText.isEmpty() ? Math.max(1.0F, Math.min(1.5F, 52.0F / this.signTextWidth)) : 1.0F;
   }

   private boolean signTextOwnPart() {
      return this.capabilities.signBoardModel() || this.signTextApart();
   }

   private boolean signTextApart() {
      return !this.capabilities.signBoardModel() && this.capabilities.signText() && !this.health.failed(PreviewBlock.SIGN_TEXT);
   }

   public void setDemo(String modId) {
      if (modId == null ? this.demoModId != null : !modId.equals(this.demoModId)) {
         this.demoModId = modId;
         this.probeAgain = true;
      }
   }

   public String demoModId() {
      return this.demoModId;
   }

   public void setEnvironment(UiStateStore.Sky sky, boolean night, boolean roof) {
      this.sky = sky != null ? sky : UiStateStore.Sky.CLEAR;
      this.night = night;
      this.roof = roof;
   }

   public void setFocusType(String typeId) {
      this.focusTypeId = typeId;
   }

   public void setFitInsetBottom(float px) {
      this.fitInsetBottom = px > 0.0F ? px : 0.0F;
   }

   public void setHookWanted(boolean wanted) {
      this.hookWanted = wanted;
   }

   public void setHoverConfig(LanternConfig config, boolean instant) {
      if (config == null ? !this.hoverToLive : this.hoverToLive || !this.hoverTo.contentEquals(config)) {
         boolean landed = !this.hoverBlend.running(this.nowMs);
         if (landed && this.hoverToLive) {
            this.hoverFromLive = true;
         } else {
            this.hoverFrom.copyFrom(landed ? this.hoverTo : this.lastConfig);
            this.hoverFromLive = false;
         }

         this.hoverToLive = config == null;
         if (config != null) {
            this.hoverTo.copyFrom(config);
         }

         if (instant) {
            this.hoverBlend.snap(1.0F);
         } else {
            this.hoverBlend.start(0.0F, 1.0F, this.nowMs, 250.0F, Easing.LINEAR);
         }
      }
   }

   public boolean hoverPreviewing() {
      return !this.hoverToLive;
   }

   public void slowTick() {
      int count = this.source.registeredTypes().size();
      if (count != this.probedTypeCount) {
         this.probeAgain = true;
      }
   }

   public void update(LanternConfig config, float dtMs, long nowMs, int x0, int y0, int x1, int y1, boolean reducedMotion, boolean ambient) {
      this.nowMs = nowMs;
      LanternConfig live = config != null ? config : this.defaults;
      LanternConfig cfg = this.effective(live, nowMs);
      this.lastConfig = cfg;
      this.chooseBackend(cfg);
      if (!this.probed || this.probeAgain || this.source.settingsVersion() != this.probedSettingsVersion || this.switchesMoved()) {
         this.probe();
      }

      float step = reducedMotion ? 10000.0F : Math.max(0.0F, dtMs);
      this.timeTicks = this.timeTicks + Math.max(0.0F, dtMs) / 50.0;
      this.nightBlend.retarget(this.night ? 1.0F : 0.0F, nowMs, reducedMotion ? 0.0F : 600.0F, Easing.LINEAR);
      this.wind.update(cfg, this.sky, this.night, this.roof, this.timeTicks);
      boolean stillAddons = false;
      this.addonsStill = false;

      for (int i = 0; i < this.bodies.length; i++) {
         PreviewBody body = this.bodies[i];
         if (body != null) {
            body.presence.step(step);
            if (!body.wanted && body.presence.settled() && body.presence.value() <= 0.001F) {
               this.kinematic.clearBody(i);
               if (this.physics != null) {
                  this.physics.clearBody(i);
               }

               this.bodies[i] = null;
            } else {
               LanternBodyProfile profile = body.profile;
               boolean lanternPath = swaysLikeALantern(body.kind());
               this.wind
                  .sway(
                     body.sway,
                     cfg,
                     this.timeTicks,
                     body.links,
                     profile.windResponse(),
                     lanternPath ? 1.0 : profile.timeScale(),
                     body.phaseOffset(),
                     this.active.windSuppression(i),
                     profile.twist(),
                     lanternPath
                  );
               if (!lanternPath && stillAddons) {
                  this.addonsStill = true;
                  this.active.setWind(i, 0.0F, 0.0F);
                  body.twistRadians = 0.0F;
               } else {
                  this.active.setWind(i, body.sway.tiltX, body.sway.tiltZ);
                  body.twistRadians = (float)Math.toRadians(body.sway.twistDegrees);
               }
            }
         }
      }

      this.active.advance(this.timeTicks, cfg);
      int width = Math.max(1, x1 - x0);
      int height = Math.max(1, y1 - y0);
      float inset = Math.max(0.0F, Math.min(this.fitInsetBottom, height * 0.25F));
      int fitHeight = Math.max(1, Math.round(height - inset));
      this.layOutBeam(step, reducedMotion, width, fitHeight);
      this.camera.update(nowMs, Math.max(0.0F, dtMs), width, fitHeight, (x0 + x1) * 0.5F, (y0 + y1) * 0.5F - inset * 0.5F, ambient);
      this.writeFrame(x0, y0, x1, y1);
      this.firstUpdate = false;
   }

   public PreviewFrame frame() {
      return this.front;
   }

   public PreviewFrame.Health health() {
      return this.health;
   }

   static boolean swaysLikeALantern(PreviewBody.Kind kind) {
      return kind == PreviewBody.Kind.LANTERN || kind == PreviewBody.Kind.CHAIN;
   }

   private LanternConfig effective(LanternConfig live, long now) {
      LanternConfig target = this.hoverToLive ? live : this.hoverTo;
      float t = this.hoverBlend.value(now);
      if (t >= 1.0F) {
         return target;
      }

      LanternConfig from = this.hoverFromLive ? live : this.hoverFrom;
      this.blended.copyFrom(t < 0.5F ? from : target);
      List<ConfigField> fields = ConfigFields.ALL;
      int i = 0;

      for (int n = fields.size(); i < n; i++) {
         ConfigField field = fields.get(i);
         if (field.kind() == ConfigField.Kind.FLOAT && field.gate() == ConfigField.Gate.NONE) {
            float a = field.getNumber(from);
            field.setNumber(this.blended, a + (field.getNumber(target) - a) * t);
         }
      }

      return this.blended;
   }

   private void chooseBackend(LanternConfig cfg) {
      boolean wantPhysics = cfg.physicsEnabled;
      if (wantPhysics && this.physics == null) {
         this.physics = new PreviewPhysicsWorld();
      }

      PreviewDynamics next = wantPhysics && this.physics != null ? this.physics : this.kinematic;
      if (next != this.active) {
         this.active = next;
         this.active.reset();

         for (int i = 0; i < this.bodies.length; i++) {
            PreviewBody body = this.bodies[i];
            if (body != null) {
               this.active.setBody(i, body.profile, body.links, body.kind() == PreviewBody.Kind.LANTERN);
            }
         }
      }
   }

   private boolean switchesMoved() {
      for (int i = 0; i < this.watchedOn.length; i++) {
         if (this.source.switchedOn(this.watched.get(i)) != this.watchedOn[i]) {
            return true;
         }
      }

      return false;
   }

   private void probe() {
      boolean first = !this.probed;
      this.probed = true;
      this.probeAgain = false;
      this.probedSettingsVersion = this.source.settingsVersion();
      this.probedTypeCount = this.source.registeredTypes().size();
      PreviewBodies.Result result = PreviewBodies.resolve(this.source, this.states, this.capabilities.signBoardModel(), this.demoModId);
      this.watched = result.watched();
      this.watchedOn = result.watchedOn();
      this.hiddenTypes = result.hiddenTypes();
      this.officialMissing = result.officialMissing();

      for (PreviewBody body : this.bodies) {
         if (body != null) {
            body.wanted = false;
         }
      }

      for (PreviewBodies.Spec spec : result.specs()) {
         PreviewBody body = this.find(spec);
         if (body == null) {
            int index = this.freeIndex();
            if (index < 0) {
               continue;
            }

            body = new PreviewBody(spec.kind(), spec.slot(), index, LanternPhaseOffset.forPosition(spec.slot() * 3, 64, 7));
            this.bodies[index] = body;
            body.presence.snap(!first && spec.kind() != PreviewBody.Kind.LANTERN ? 0.0F : 1.0F);
         }

         body.wanted = true;
         body.presence.setTarget(1.0F);
         body.profile = spec.profile();
         body.links = spec.links();
         body.typeId = spec.typeId();
         body.modId = spec.modId();
         body.demo = spec.demo();
         body.customState = spec.customState();
         boolean lantern = spec.kind() == PreviewBody.Kind.LANTERN;
         this.kinematic.setBody(body.dynamicsIndex(), spec.profile(), spec.links(), lantern);
         if (this.physics != null) {
            this.physics.setBody(body.dynamicsIndex(), spec.profile(), spec.links(), lantern);
         }
      }

      for (PreviewBody body : this.bodies) {
         if (body != null && !body.wanted) {
            body.presence.setTarget(0.0F);
         }
      }
   }

   private PreviewBody find(PreviewBodies.Spec spec) {
      for (PreviewBody body : this.bodies) {
         if (body != null
            && body.kind() == spec.kind()
            && body.slot() == spec.slot()
            && body.demo == spec.demo()
            && (spec.typeId() == null ? body.typeId == null : spec.typeId().equals(body.typeId))) {
            return body;
         }
      }

      return null;
   }

   private int freeIndex() {
      for (int i = 0; i < this.bodies.length; i++) {
         if (this.bodies[i] == null) {
            return i;
         }
      }

      return -1;
   }

   private void layOutBeam(float step, boolean reducedMotion, int width, int height) {
      float reachX0 = Float.POSITIVE_INFINITY;
      float reachX1 = Float.NEGATIVE_INFINITY;
      int maxDepth = 1;

      for (PreviewBody body : this.bodies) {
         if (body != null && body.wanted) {
            int depth = body.links + 1;
            float x = (float)(body.slot() * 1.1);
            float half = halfWidth(body.kind()) + swayRoom(body.kind()) * depth;
            reachX0 = Math.min(reachX0, x - half);
            reachX1 = Math.max(reachX1, x + half);
            maxDepth = Math.max(maxDepth, depth);
         }
      }

      if (reachX0 > reachX1) {
         reachX0 = -0.1875F;
         reachX1 = 0.1875F;
      }

      this.hookVisible = this.hookWanted;
      float hook = reachX1 + 0.35F;
      if (this.hookVisible) {
         reachX1 = hook + 0.2F;
      }

      this.camera.setFitBox(reachX0, -maxDepth, -0.25F, reachX1, 1.0F, 0.25F, this.nowMs, this.firstUpdate || reducedMotion);
      float overhang = Math.max(0.0F, Math.min(0.35F, this.camera.spareAlongX(width, height, 0.5F, 2.0F)));
      float targetX0 = reachX0 - overhang;
      float targetX1 = reachX1 + overhang;
      if (!this.firstUpdate && !reducedMotion) {
         this.beamX0 = Easing.approach(this.beamX0, targetX0, step, 60.0F);
         this.beamX1 = Easing.approach(this.beamX1, targetX1, step, 60.0F);
      } else {
         this.beamX0 = targetX0;
         this.beamX1 = targetX1;
      }

      PreviewBody focused = this.focusTypeId != null ? this.bodyOfType(this.focusTypeId) : null;
      if (focused != null) {
         float depth = focused.links + 1;
         this.camera.focusOn((float)(focused.slot() * 1.1), -depth * 0.5F, 0.0F, this.nowMs, reducedMotion);
      } else {
         this.camera.clearFocus(this.nowMs, reducedMotion);
      }

      this.hookSceneX = hook;
   }

   static float swayRoom(PreviewBody.Kind kind) {
      return switch (kind) {
         case CHAIN -> 0.28F;
         case SIGN -> 0.05F;
         default -> 0.1F;
      };
   }

   static float halfWidth(PreviewBody.Kind kind) {
      return switch (kind) {
         case CHAIN -> 0.09375F;
         case SIGN -> 0.4375F;
         case LANTERN -> 0.1875F;
         case BELL -> 0.25F;
         default -> 0.5F;
      };
   }

   private PreviewBody bodyOfType(String typeId) {
      for (PreviewBody body : this.bodies) {
         if (body != null && body.wanted && typeId.equals(body.typeId)) {
            return body;
         }
      }

      return null;
   }

   private void writeFrame(int x0, int y0, int x1, int y1) {
      PreviewFrame frame = this.back;
      float[] view = this.camera.view();
      frame.begin(x0, y0, x1, y1, this.camera.scale(), this.camera.originX(), this.camera.originY(), view, this.signText);
      float night = this.nightBlend.value(this.nowMs);
      int tint = night > 0.0F ? Theme.lerpArgb(-1, -9207629, night) : -1;
      int light = this.capabilities.nightLight() && night >= 0.5F ? 112 : 15728880;
      int bodyParts = 0;

      for (PreviewBody body : this.bodies) {
         if (body != null) {
            bodyParts += this.partsOf(body);
         }
      }

      float span = Math.max(0.5F, this.beamX1 - this.beamX0);
      int beamBlocks = Math.max(1, Math.min(Math.round(span), 20 - bodyParts));
      if (!this.health.failed(PreviewBlock.BEAM)) {
         float blockWidth = span / beamBlocks;

         for (int i = 0; i < beamBlocks; i++) {
            int at = frame.add(PreviewBlock.BEAM, light, tint, null);
            if (at < 0) {
               break;
            }

            float[] poses = frame.poses();
            PreviewMath.copy(view, 0, poses, at);
            PreviewMath.translate(poses, at, this.beamX0 + i * blockWidth, 0.0F, -0.5F);
            PreviewMath.scale(poses, at, blockWidth, 1.0F, 1.0F);
         }
      }

      this.signFallback = false;

      for (PreviewBody body : this.bodies) {
         if (body != null) {
            this.writeBody(frame, body, light, tint);
         }
      }

      if (this.hookVisible) {
         this.hookX = this.camera.screenX(this.hookSceneX, 0.0F, 0.0F);
         this.hookY = this.camera.screenY(this.hookSceneX, 0.0F, 0.0F);
      }

      PreviewFrame done = this.back;
      this.back = this.front;
      this.front = done;
   }

   private int partsOf(PreviewBody body) {
      switch (body.kind()) {
         case CHAIN:
         case LANTERN:
            return body.links + 1;
         case SIGN:
            boolean board = this.signBoardDrawn();
            boolean renderer = this.signRendererShown(board);
            return (board ? 1 : 0) + (renderer ? 1 : 0) + (renderer && this.signTextApart() ? 1 : 0);
         case BELL:
            return 1 + (this.bellBodyDrawn() ? 1 : 0);
         default:
            return 1 + body.links;
      }
   }

   private boolean bellBodyDrawn() {
      return this.capabilities.blockEntityParts() && !this.health.failed(PreviewBlock.BELL_BODY);
   }

   private boolean signRendererDrawn() {
      return this.capabilities.signBoardModel()
         ? this.capabilities.signText() && !this.health.failed(PreviewBlock.SIGN_BER)
         : this.capabilities.blockEntityParts() && !this.health.failed(PreviewBlock.SIGN_BER);
   }

   private boolean signBoardDrawn() {
      return this.capabilities.signBoardModel() && !this.health.failed(PreviewBlock.SIGN_BOARD);
   }

   private boolean signRendererShown(boolean board) {
      return this.signRendererDrawn() && (board || !this.capabilities.signBoardModel());
   }

   private void writeBody(PreviewFrame frame, PreviewBody body, int light, int tint) {
      int index = body.dynamicsIndex();
      LanternBodyProfile profile = body.profile;
      int links = body.links;
      float slotX = (float)(body.slot() * 1.1);
      float blockX = slotX - 0.5F;
      float blockY = -(links + 1);
      float blockZ = -0.5F;
      body.lift = (1.0F - Math.max(0.0F, Math.min(1.0F, body.presence.value()))) * (links + 1);
      body.pivotX = blockX + (float)profile.pivotOffsetX();
      body.pivotY = blockY + links + (float)profile.pivotOffsetY() + body.lift;
      body.pivotZ = blockZ + (float)profile.pivotOffsetZ();
      int count = Math.min(this.active.segmentCount(index), 8);
      body.segmentCount = count;

      for (int s = 0; s < count; s++) {
         this.active.segment(index, s, this.segment);
         System.arraycopy(this.segment, 0, body.segments, s * 6, 6);
      }

      body.shown = false;
      body.screenPathPoints = 0;
      if (count != 0) {
         PreviewBlock linkBlock = PreviewBlock.CHAIN_LINK;
         boolean linksOk = !this.health.failed(linkBlock);
         int bodySegment = count - 1;

         for (int s = 0; s < bodySegment; s++) {
            if (linksOk) {
               this.addHung(frame, linkBlock, body, s, 0.5F, 1.0F, 0.5F, 0.0F, light, tint, null);
            }
         }

         int at = bodySegment * 6;
         float startX = body.pivotX + body.segments[at];
         float startY = body.pivotY + body.segments[at + 1];
         float startZ = body.pivotZ + body.segments[at + 2];
         float dirX = body.segments[at + 3];
         float dirY = body.segments[at + 4];
         float dirZ = body.segments[at + 5];
         float suspension = (float)Math.max(0.05, Math.min(2.0, profile.suspensionLength()));
         body.centreX = startX + dirX * suspension;
         body.centreY = startY + dirY * suspension;
         body.centreZ = startZ + dirZ * suspension;
         float ownPivotX = (float)profile.pivotOffsetX();
         float ownPivotY = (float)profile.ownPivotOffsetY();
         float ownPivotZ = (float)profile.pivotOffsetZ();
         float twist = body.twistRadians;
         switch (body.kind()) {
            case CHAIN:
               if (linksOk) {
                  this.addHung(frame, linkBlock, body, bodySegment, 0.5F, 1.0F, 0.5F, twist, light, tint, null);
               }

               body.shown = linksOk;
               break;
            case SIGN:
               boolean board = this.signBoardDrawn();
               if (board) {
                  this.addHung(frame, PreviewBlock.SIGN_BOARD, body, bodySegment, ownPivotX, ownPivotY, ownPivotZ, twist, light, tint, null);
               }

               boolean renderer = this.signRendererShown(board);
               if (renderer) {
                  int rendererAt = this.addHung(frame, PreviewBlock.SIGN_BER, body, bodySegment, ownPivotX, ownPivotY, ownPivotZ, twist, light, tint, null);
                  int textAt = this.capabilities.signBoardModel() ? rendererAt : -1;
                  if (rendererAt >= 0 && this.signTextApart()) {
                     textAt = this.addHung(frame, PreviewBlock.SIGN_TEXT, body, bodySegment, ownPivotX, ownPivotY, ownPivotZ, twist, light, tint, null);
                     frame.setSignTextApart(textAt >= 0);
                  }

                  float k = this.signTextScale();
                  if (textAt >= 0 && k != 1.0F) {
                     float[] poses = frame.poses();
                     PreviewMath.translate(poses, textAt, 0.5F, 0.375F, 0.5F);
                     PreviewMath.scale(poses, textAt, k, k, 1.0F);
                     PreviewMath.translate(poses, textAt, -0.5F, -0.375F, -0.5F);
                  }
               }

               boolean boardShown = board || renderer && !this.capabilities.signBoardModel();
               if (!boardShown) {
                  this.signFallback = true;
                  this.signFallbackX = this.camera.screenX(body.centreX, body.centreY, body.centreZ);
                  this.signFallbackY = this.camera.screenY(body.centreX, body.centreY, body.centreZ);
                  this.signFallbackSize = this.camera.scale() * 0.8F;
               }

               body.shown = true;
               break;
            case LANTERN:
               if (!this.health.failed(PreviewBlock.LANTERN)) {
                  this.addHung(frame, PreviewBlock.LANTERN, body, bodySegment, ownPivotX, ownPivotY - 0.03125F, ownPivotZ, twist, 15728880, -1, null);
               }

               body.shown = linksOk || !this.health.failed(PreviewBlock.LANTERN);
               break;
            case BELL:
               if (!this.health.failed(PreviewBlock.BELL_FRAME) && blockY + body.lift + 1.0F <= 1.001F) {
                  int frameAt = frame.add(PreviewBlock.BELL_FRAME, light, tint, null);
                  if (frameAt >= 0) {
                     float[] poses = frame.poses();
                     PreviewMath.copy(this.camera.view(), 0, poses, frameAt);
                     PreviewMath.translate(poses, frameAt, blockX, blockY + body.lift, blockZ);
                  }
               }

               if (this.bellBodyDrawn()) {
                  this.addHung(frame, PreviewBlock.BELL_BODY, body, bodySegment, ownPivotX, ownPivotY, ownPivotZ, twist, light, tint, null);
               }

               body.shown = this.bellBodyDrawn();
               break;
            default:
               if (!this.health.failed(PreviewBlock.CUSTOM)) {
                  this.addHung(frame, PreviewBlock.CUSTOM, body, bodySegment, ownPivotX, ownPivotY, ownPivotZ, twist, light, tint, body.customState);
               }

               body.shown = !this.health.failed(PreviewBlock.CUSTOM);
         }

         body.screenX = this.camera.screenX(body.centreX, body.centreY, body.centreZ);
         body.screenY = this.camera.screenY(body.centreX, body.centreY, body.centreZ);
         body.screenDepth = this.camera.depth(body.centreX, body.centreY, body.centreZ);
         float reach = (float)(profile.capsuleRadius() + profile.capsuleHalfLength());
         body.screenRadius = Math.max(7.0F, reach * this.camera.scale() * 1.1F);
         float pad = body.screenRadius * 1.1F;
         body.outlineLeft = body.screenX - pad;
         body.outlineTop = body.screenY - pad;
         body.outlineRight = body.screenX + pad;
         body.outlineBottom = body.screenY + pad;
         if (body.kind() == PreviewBody.Kind.CHAIN) {
            this.layOutChainPath(body, bodySegment, startX, startY, startZ, dirX, dirY, dirZ);
         }
      }
   }

   private void layOutChainPath(PreviewBody body, int bodySegment, float startX, float startY, float startZ, float dirX, float dirY, float dirZ) {
      float[] path = body.screenPath;
      int points = 0;

      for (int s = 0; s <= bodySegment && points < 8; s++) {
         int at = s * 6;
         float x = body.pivotX + body.segments[at];
         float y = body.pivotY + body.segments[at + 1];
         float z = body.pivotZ + body.segments[at + 2];
         path[points * 2] = this.camera.screenX(x, y, z);
         path[points * 2 + 1] = this.camera.screenY(x, y, z);
         points++;
      }

      path[points * 2] = this.camera.screenX(startX + dirX * 1.0F, startY + dirY * 1.0F, startZ + dirZ * 1.0F);
      path[points * 2 + 1] = this.camera.screenY(startX + dirX * 1.0F, startY + dirY * 1.0F, startZ + dirZ * 1.0F);
      body.screenPathPoints = ++points;
      float radius = Math.max(7.0F, (float)body.profile.capsuleRadius() * this.camera.scale() * 1.1F);
      body.screenPathRadius = radius;
      float pad = radius * 1.1F;
      float left = Float.MAX_VALUE;
      float top = Float.MAX_VALUE;
      float right = -Float.MAX_VALUE;
      float bottom = -Float.MAX_VALUE;

      for (int p = 0; p < points; p++) {
         left = Math.min(left, path[p * 2]);
         right = Math.max(right, path[p * 2]);
         top = Math.min(top, path[p * 2 + 1]);
         bottom = Math.max(bottom, path[p * 2 + 1]);
      }

      body.outlineLeft = left - pad;
      body.outlineTop = top - pad;
      body.outlineRight = right + pad;
      body.outlineBottom = bottom + pad;
   }

   private float hitDistanceSq(PreviewBody body, double x, double y) {
      if (body.screenPathPoints < 2) {
         this.nearestX = body.screenX;
         float dx = (float)(x - body.screenX);
         float dy = (float)(y - body.screenY);
         return dx * dx + dy * dy;
      }

      float best = Float.MAX_VALUE;
      float[] path = body.screenPath;

      for (int p = 0; p + 1 < body.screenPathPoints; p++) {
         float ax = path[p * 2];
         float ay = path[p * 2 + 1];
         float ex = path[p * 2 + 2] - ax;
         float ey = path[p * 2 + 3] - ay;
         float length = ex * ex + ey * ey;
         float t = length > 1.0E-6F ? (float)(((x - ax) * ex + (y - ay) * ey) / length) : 0.0F;
         t = Math.max(0.0F, Math.min(1.0F, t));
         float px = ax + ex * t;
         float py = ay + ey * t;
         float dx = (float)(x - px);
         float dy = (float)(y - py);
         float d = dx * dx + dy * dy;
         if (d < best) {
            best = d;
            this.nearestX = px;
         }
      }

      return best;
   }

   private static float hitRadius(PreviewBody body) {
      return body.screenPathPoints >= 2 ? body.screenPathRadius : body.screenRadius;
   }

   private int addHung(
      PreviewFrame frame,
      PreviewBlock part,
      PreviewBody body,
      int s,
      float ownPivotX,
      float ownPivotY,
      float ownPivotZ,
      float twist,
      int light,
      int tint,
      Object customState
   ) {
      int at = s * 6;
      float startX = body.pivotX + body.segments[at];
      float startY = body.pivotY + body.segments[at + 1];
      float startZ = body.pivotZ + body.segments[at + 2];
      if (startY > 1.001F) {
         return -1;
      }

      float[] pose = this.work;
      PreviewMath.copy(this.camera.view(), 0, pose, 0);
      PreviewMath.translate(pose, 0, startX, startY, startZ);
      PreviewMath.rotateDownTo(pose, 0, body.segments[at + 3], body.segments[at + 4], body.segments[at + 5]);
      if (twist != 0.0F) {
         PreviewMath.rotateY(pose, 0, twist);
      }

      PreviewMath.translate(pose, 0, -ownPivotX, -ownPivotY, -ownPivotZ);
      if (!PreviewMath.isFinite(pose, 0)) {
         return -1;
      }

      int offset = frame.add(part, light, tint, customState);
      if (offset >= 0) {
         PreviewMath.copy(pose, 0, frame.poses(), offset);
      }

      return offset;
   }

   public boolean simulates() {
      return this.active.simulates();
   }

   public PreviewBody bodyAt(double x, double y) {
      PreviewBody best = null;

      for (PreviewBody body : this.bodies) {
         if (body != null && body.pushable()) {
            float radius = hitRadius(body);
            if (this.hitDistanceSq(body, x, y) <= radius * radius && (best == null || body.screenDepth < best.screenDepth)) {
               best = body;
            }
         }
      }

      return best;
   }

   public boolean push(PreviewBody body, double clickX, double clickY, LanternConfig config) {
      if (body != null && body.pushable()) {
         this.hitDistanceSq(body, clickX, clickY);
         float radius = hitRadius(body);
         float off = radius > 0.0F ? (float)((clickX - this.nearestX) / radius) : 0.0F;
         return this.pushAway(body, off, config);
      } else {
         return false;
      }
   }

   public boolean testPush(LanternConfig config) {
      PreviewBody lantern = this.lantern();
      return lantern == null ? false : this.pushAway(lantern, 0.0F, config);
   }

   private boolean pushAway(PreviewBody body, float off, LanternConfig config) {
      float side = off > 0.0F ? -1.0F : 1.0F;
      float dirX = this.camera.rightX() * side + this.camera.forwardX() * 0.35F;
      float dirZ = this.camera.rightZ() * side + this.camera.forwardZ() * 0.35F;
      LanternBodyProfile profile = body.profile;
      if (profile != null && profile.hinged()) {
         AddonSwingMath.acrossHinge(dirX, dirZ, profile.hingeX(), profile.hingeZ(), this.hingePush);
         dirX = (float)this.hingePush[0];
         dirZ = (float)this.hingePush[1];
      }

      float length = (float)Math.sqrt(dirX * dirX + dirZ * dirZ);
      return !(length > 1.0E-6F) ? false : this.active.hit(body.dynamicsIndex(), dirX / length, 0.0, dirZ / length, config != null ? config : this.lastConfig);
   }

   public void gust() {
      this.wind.gust(this.timeTicks);
      if (this.active.simulates()) {
         for (PreviewBody body : this.bodies) {
            if (body != null && body.pushable()) {
               this.active.gust(body.dynamicsIndex(), this.camera.rightX(), this.camera.rightZ(), 0.035 * body.profile.windResponse());
            }
         }
      }
   }

   public boolean blast(LanternConfig config) {
      LanternConfig cfg = config != null ? config : this.lastConfig;
      if (this.active.simulates() && cfg.physicsExplosionBurstEnabled) {
         float originX = -1.5F * this.camera.rightX();
         float originY = -3.0F;
         float originZ = -1.5F * this.camera.rightZ();
         double speed = 1.46 * clampScale(cfg.physicsExplosionBurstForce);
         double reach = 2.5 * clampScale(cfg.physicsExplosionBurstRadius);

         for (PreviewBody body : this.bodies) {
            if (body != null && body.pushable()) {
               this.active.blast(body.dynamicsIndex(), body.centreX - originX, body.centreY - originY, body.centreZ - originZ, reach, speed);
            }
         }

         this.blastScreenX = this.camera.screenX(originX, originY, originZ);
         this.blastScreenY = this.camera.screenY(originX, originY, originZ);
         this.blastScreenReach = (float)reach * this.camera.scale();
         return true;
      } else {
         return false;
      }
   }

   private static double clampScale(float value) {
      return Float.isFinite(value) ? Math.max(0.0F, Math.min(3.0F, value)) : 1.0;
   }

   public void resetSimulation() {
      this.active.reset();
      this.wind.reset();

      for (PreviewBody body : this.bodies) {
         if (body != null) {
            body.sway.reset();
         }
      }
   }

   public void release() {
      this.front.releaseStates();
      this.back.releaseStates();
   }

   public PreviewCamera camera() {
      return this.camera;
   }

   public PreviewWind wind() {
      return this.wind;
   }

   public LanternConfig config() {
      return this.lastConfig;
   }

   public double timeTicks() {
      return this.timeTicks;
   }

   public float nightAmount() {
      return this.nightBlend.value(this.nowMs);
   }

   public PreviewBody body(int index) {
      return this.bodies[index];
   }

   public PreviewBody lantern() {
      for (PreviewBody body : this.bodies) {
         if (body != null && body.kind() == PreviewBody.Kind.LANTERN) {
            return body;
         }
      }

      return null;
   }

   public PreviewBody body(PreviewBody.Kind kind) {
      for (PreviewBody body : this.bodies) {
         if (body != null && body.kind() == kind) {
            return body;
         }
      }

      return null;
   }

   public PreviewBody demoBody() {
      for (PreviewBody body : this.bodies) {
         if (body != null && body.demo && body.wanted) {
            return body;
         }
      }

      return null;
   }

   public int hiddenTypes() {
      return this.hiddenTypes;
   }

   public boolean officialMissing() {
      return this.officialMissing;
   }

   public boolean hookVisible() {
      return this.hookVisible;
   }

   public float hookScreenX() {
      return this.hookX;
   }

   public float hookScreenY() {
      return this.hookY;
   }

   public boolean signFallback() {
      return this.signFallback;
   }

   public float signFallbackX() {
      return this.signFallbackX;
   }

   public float signFallbackY() {
      return this.signFallbackY;
   }

   public float signFallbackSize() {
      return this.signFallbackSize;
   }

   public boolean addonsStill() {
      return this.addonsStill;
   }

   public float blastScreenX() {
      return this.blastScreenX;
   }

   public float blastScreenY() {
      return this.blastScreenY;
   }

   public float blastScreenReach() {
      return this.blastScreenReach;
   }
}

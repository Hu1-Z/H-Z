package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.client.ui.state.UiStateStore;
import dev.rilith.swinginglanterns.config.LanternConfig;

public final class PreviewWind {
   public static final float BASE_PHASE_SPEED = 0.1F;
   public static final float RAIN_WEATHER_BOOST = 0.6F;
   public static final float NIGHT_WIND_BOOST = 1.1F;
   public static final float WEATHER_SPEED_MULTIPLIER = 0.35F;
   public static final float THUNDER_SPEED_MULTIPLIER = 2.0F;
   public static final float MAX_PRECIPITATION_BOOST = 2.2F;
   public static final float MAX_WEATHER_BOOST = 3.0F;
   public static final float MAX_ROTATION_MULTIPLIER = 2.0F;
   public static final float MAX_DIRECTIONAL_LEAN = 2.0F;
   public static final float HIT_WIND_BLEND_MIN = 0.12F;
   public static final float HIT_WIND_BLEND_APPLY_RATE_PER_TICK = 0.16F;
   public static final float HIT_WIND_BLEND_RELEASE_RATE_PER_TICK = 0.025F;
   public static final double MAX_STEP_TICKS = 10.0;
   public static final double PHASE_WRAP_RANGE = 125.66370614359172;
   public static final float WIND_DIR_X = 0.6F;
   public static final float WIND_DIR_Z = -0.4F;
   public static final float GUST_PEAK = 2.2F;
   public static final float GUST_RISE_MS = 250.0F;
   public static final float GUST_DECAY_MS = 1150.0F;
   private boolean initialised;
   private double lastTicks;
   private float exposure;
   private float exposureStart;
   private float exposureTarget;
   private double exposureStartTicks;
   private float dirX;
   private float dirZ;
   private float dirStartX;
   private float dirStartZ;
   private float dirTargetX;
   private float dirTargetZ;
   private double dirStartTicks;
   private float lean;
   private float leanStart;
   private float leanTarget;
   private double leanStartTicks;
   private float speedMultiplier;
   private float speedStart;
   private float speedTarget;
   private double speedStartTicks;
   private float weatherBoost = 1.0F;
   private boolean rainActive;
   private boolean snowActive;
   private boolean thunderActive;
   private boolean outdoors = true;
   private double gustStartMs = Double.NaN;
   private float gust = 1.0F;

   public void reset() {
      this.initialised = false;
      this.gustStartMs = Double.NaN;
      this.gust = 1.0F;
   }

   public void update(LanternConfig cfg, UiStateStore.Sky sky, boolean night, boolean roof, double timeTicks) {
      UiStateStore.Sky weather = sky != null ? sky : UiStateStore.Sky.CLEAR;
      boolean open = !roof;
      boolean applyIndoorSettings = cfg.windMoveIndoors && roof;
      float targetExposure = open ? 1.0F : (cfg.windMoveIndoors ? clamp(cfg.windIndoorIntensity, 0.0F, 2.0F) : 0.0F);
      float targetDirX = open ? 0.6F : 0.0F;
      float targetDirZ = open ? -0.4F : 0.0F;
      boolean rain = weather != UiStateStore.Sky.CLEAR;
      boolean snow = weather == UiStateStore.Sky.SNOW;
      float rainGradient = rain ? 1.0F : 0.0F;
      float thunderGradient = weather == UiStateStore.Sky.STORM ? 1.0F : 0.0F;
      boolean thunder = thunderGradient > 0.0F;
      boolean precipitation = rain || thunder || snow;
      LanternConfig.WeatherEffectMode mode = cfg.weatherEffectMode != null ? cfg.weatherEffectMode : LanternConfig.WeatherEffectMode.OUTDOOR_ONLY;
      boolean weatherApplies = mode != LanternConfig.WeatherEffectMode.OFF && (open || applyIndoorSettings && cfg.windWeatherBoostIndoors);
      float targetBoost = 1.0F;
      if (weatherApplies && precipitation) {
         targetBoost = precipitationBoost(rainGradient, thunderGradient, snow, clamp(cfg.windSnowBoost, 0.0F, 0.6F));
      }

      if (cfg.windNightBoost && night) {
         targetBoost *= 1.1F;
      }

      targetBoost = clamp(targetBoost, 1.0F, 3.0F);
      float targetSpeed = targetSpeedMultiplier(targetBoost, weatherApplies, thunder);
      if (applyIndoorSettings) {
         targetSpeed *= clamp(cfg.windIndoorSpeed, 0.0F, 2.0F);
      }

      float targetLean = !weatherApplies || !open || snow || !rain && !thunder ? 0.0F : 1.0F;
      if (!this.initialised) {
         this.initialised = true;
         this.lastTicks = timeTicks;
         this.exposure = this.exposureStart = this.exposureTarget = targetExposure;
         this.exposureStartTicks = timeTicks;
         this.dirX = this.dirStartX = this.dirTargetX = targetDirX;
         this.dirZ = this.dirStartZ = this.dirTargetZ = targetDirZ;
         this.dirStartTicks = timeTicks;
         this.lean = this.leanStart = this.leanTarget = targetLean;
         this.leanStartTicks = timeTicks;
         this.speedMultiplier = this.speedStart = this.speedTarget = targetSpeed;
         this.speedStartTicks = timeTicks;
         this.weatherBoost = targetBoost;
      }

      if (snow) {
         this.leanStart = this.leanTarget = this.lean = 0.0F;
         this.leanStartTicks = timeTicks;
      }

      if (Math.abs(targetExposure - this.exposureTarget) > 1.0E-4F) {
         this.exposureStart = this.exposure;
         this.exposureTarget = targetExposure;
         this.exposureStartTicks = timeTicks;
      }

      if (Math.abs(targetDirX - this.dirTargetX) > 1.0E-4F || Math.abs(targetDirZ - this.dirTargetZ) > 1.0E-4F) {
         this.dirStartX = this.dirX;
         this.dirStartZ = this.dirZ;
         this.dirTargetX = targetDirX;
         this.dirTargetZ = targetDirZ;
         this.dirStartTicks = timeTicks;
      }

      if (!snow && Math.abs(targetLean - this.leanTarget) > 1.0E-4F) {
         this.leanStart = this.lean;
         this.leanTarget = targetLean;
         this.leanStartTicks = timeTicks;
      }

      if (Math.abs(targetSpeed - this.speedTarget) > 1.0E-4F) {
         this.speedStart = this.speedMultiplier;
         this.speedTarget = targetSpeed;
         this.speedStartTicks = timeTicks;
      }

      double deltaTicks = clampStep(timeTicks - this.lastTicks);
      this.lastTicks = timeTicks;
      float transitionTicks = clamp(cfg.windExposureTransitionSeconds, 0.0F, 10.0F) * 20.0F;
      float next = lerp(progress(timeTicks, this.exposureStartTicks, transitionTicks), this.exposureStart, this.exposureTarget);
      if (targetExposure == 0.0F && next < 0.001F) {
         next = 0.0F;
      }

      this.exposure = next;
      float dirProgress = progress(timeTicks, this.dirStartTicks, transitionTicks);
      this.dirX = clamp(lerp(dirProgress, this.dirStartX, this.dirTargetX), -1.0F, 1.0F);
      this.dirZ = clamp(lerp(dirProgress, this.dirStartZ, this.dirTargetZ), -1.0F, 1.0F);
      this.lean = snow ? 0.0F : clamp(lerp(progress(timeTicks, this.leanStartTicks, transitionTicks), this.leanStart, this.leanTarget), 0.0F, 1.0F);
      this.speedMultiplier = lerp(progress(timeTicks, this.speedStartTicks, transitionTicks), this.speedStart, this.speedTarget);
      float current = clamp(this.weatherBoost, 1.0F, 3.0F);
      float smoothing = clamp(cfg.windSmoothing, 0.0F, 1.0F);
      float alpha = smoothing <= 0.0F ? 1.0F : (float)(1.0 - Math.pow(1.0 - smoothing, deltaTicks));
      float nextBoost = alpha >= 1.0F ? targetBoost : lerp(alpha, current, targetBoost);
      if (targetBoost == 1.0F && Math.abs(nextBoost - 1.0F) < 0.01F) {
         nextBoost = 1.0F;
      }

      this.weatherBoost = nextBoost;
      this.rainActive = rain;
      this.snowActive = snow;
      this.thunderActive = thunder;
      this.outdoors = open;
      this.gust = this.gustAt(timeTicks * 50.0);
   }

   public void gust(double timeTicks) {
      this.gustStartMs = timeTicks * 50.0;
   }

   public float gustMultiplier() {
      return this.gust;
   }

   private float gustAt(double nowMs) {
      if (Double.isNaN(this.gustStartMs)) {
         return 1.0F;
      }

      double t = nowMs - this.gustStartMs;
      if (!(t < 0.0) && !(t >= 1400.0)) {
         float shape;
         if (t < 250.0) {
            float u = (float)(t / 250.0);
            shape = u * u * (3.0F - 2.0F * u);
         } else {
            float u = (float)((t - 250.0) / 1150.0);
            float down = 1.0F - u;
            shape = down * down * (3.0F - 2.0F * down);
         }

         return 1.0F + 1.2F * shape;
      } else {
         if (t >= 1400.0) {
            this.gustStartMs = Double.NaN;
         }

         return 1.0F;
      }
   }

   public void sway(
      PreviewWind.Sway sway,
      LanternConfig cfg,
      double timeTicks,
      int links,
      double windResponse,
      double timeScale,
      float phaseOffset,
      float windSuppression,
      double twist,
      boolean lantern
   ) {
      float effectiveSpeed = this.speedMultiplier * chainSpeedScale(links) * (float)timeScale;
      double baseSpeed = Math.max(0.0F, cfg.speed);
      if (Double.isNaN(sway.lastTicks)) {
         sway.lastTicks = timeTicks;
         sway.phase = 0.0;
      } else {
         double delta = timeTicks - sway.lastTicks;
         sway.lastTicks = timeTicks;
         if (delta > 0.0) {
            delta = Math.min(delta, 10.0);
            sway.phase = wrapPhase(sway.phase + delta * baseSpeed * Math.max(0.0F, effectiveSpeed) * 0.1F);
         }
      }

      float blend = updateWindBlend(sway, timeTicks, lerp(clamp(windSuppression, 0.0F, 1.0F), 1.0F, 0.12F));
      float angle = (float)sway.phase + phaseOffset;
      float windFactor = this.exposure * this.weatherBoost * (float)windResponse * this.gust;
      float tiltX = (float)Math.sin(angle) * cfg.amplitudeX * windFactor;
      float tiltZ = (float)Math.cos(angle * 0.85F + 1.2F) * cfg.amplitudeZ * windFactor;
      float dirStrength = clamp((Math.abs(this.dirX) + Math.abs(this.dirZ)) * 0.5F, 0.0F, 1.0F);
      float leanScale = clamp(cfg.windDirectionalLean, 0.0F, 2.0F) * this.lean * chainLeanScale(links);
      if (this.lean > 0.0F && dirStrength > 0.0F) {
         tiltX += this.dirZ * cfg.amplitudeX * windFactor * leanScale * dirStrength;
         tiltZ -= this.dirX * cfg.amplitudeZ * windFactor * leanScale * dirStrength;
      }

      float chainFactor = chainSwingScale(links);
      if (links > 0) {
         float scale = chainTiltScale(links, cfg.amplitudeX, cfg.amplitudeZ, windFactor, leanScale, dirStrength) * chainFactor;
         tiltX *= scale;
         tiltZ *= scale;
      }

      tiltX *= blend;
      tiltZ *= blend;
      float rotation = windFactor * clamp(cfg.windRotationMultiplier, 0.0F, 2.0F) * blend;
      sway.tiltX = tiltX;
      sway.tiltZ = tiltZ;
      if (lantern) {
         sway.yawDegrees = (float)Math.sin(angle * 0.5F + 0.8F) * cfg.yawAmplitude * rotation * Math.max(0.7F, chainFactor);
         sway.spinDegrees = (float)Math.sin(angle * 1.2F + 2.0F) * cfg.spinAmplitude * rotation * Math.max(0.6F, chainFactor);
         sway.twistDegrees = sway.yawDegrees + sway.spinDegrees;
      } else {
         sway.yawDegrees = 0.0F;
         sway.spinDegrees = 0.0F;
         sway.twistDegrees = twist > 0.0
            ? ((float)Math.sin(angle * 0.5F + 0.8F) * cfg.yawAmplitude + (float)Math.sin(angle * 1.2F + 2.0F) * cfg.spinAmplitude) * rotation * (float)twist
            : 0.0F;
      }

      sway.windFactor = windFactor;
   }

   private static float updateWindBlend(PreviewWind.Sway sway, double timeTicks, float target) {
      float clampedTarget = clamp(target, 0.12F, 1.0F);
      if (Double.isNaN(sway.lastBlendTicks)) {
         sway.lastBlendTicks = timeTicks;
         sway.windBlend = clampedTarget;
         return clampedTarget;
      } else {
         double delta = clampStep(timeTicks - sway.lastBlendTicks);
         sway.lastBlendTicks = timeTicks;
         float current = clamp(sway.windBlend, 0.12F, 1.0F);
         if (!(Math.abs(clampedTarget - current) <= 1.0E-4F) && !(delta <= 0.0)) {
            float rate = clampedTarget < current ? 0.16F : 0.025F;
            float step = rate * (float)delta;
            sway.windBlend = clampedTarget < current ? Math.max(clampedTarget, current - step) : Math.min(clampedTarget, current + step);
            return sway.windBlend;
         } else {
            sway.windBlend = clampedTarget;
            return clampedTarget;
         }
      }
   }

   public float exposure() {
      return this.exposure;
   }

   public float weatherBoost() {
      return this.weatherBoost;
   }

   public float speedMultiplier() {
      return this.speedMultiplier;
   }

   public float leanFactor() {
      return this.lean;
   }

   public float windDirX() {
      return this.dirX;
   }

   public float windDirZ() {
      return this.dirZ;
   }

   public boolean rainActive() {
      return this.rainActive;
   }

   public boolean snowActive() {
      return this.snowActive;
   }

   public boolean thunderActive() {
      return this.thunderActive;
   }

   public boolean outdoors() {
      return this.outdoors;
   }

   public static float precipitationBoost(float rainGradient, float thunderGradient, boolean snow, float snowBoost) {
      float rainBoost = snow ? clamp(snowBoost, 0.0F, 0.6F) : 0.6F;
      float boost = 1.0F + rainGradient * rainBoost + thunderGradient * 0.6F;
      return clamp(boost, 1.0F, 2.2F);
   }

   public static float targetSpeedMultiplier(float weatherBoost, boolean weatherApplies, boolean thunder) {
      float speed = (float)Math.sqrt(Math.max(1.0F, weatherBoost));
      speed *= 1.0F + Math.max(0.0F, weatherBoost - 1.0F) * 0.35F;
      if (thunder && weatherApplies && weatherBoost > 1.0F) {
         speed = 2.0F;
      }

      return speed;
   }

   public static float chainSwingScale(int links) {
      return links <= 0 ? 1.0F : clamp(1.0F / (1.0F + links * 0.12F), 0.3F, 1.0F);
   }

   public static float chainSpeedScale(int links) {
      if (links <= 0) {
         return 1.0F;
      }

      int capped = Math.min(links, 6);
      return clamp(1.0F / (float)Math.sqrt(1.0F + capped * 0.25F), 0.35F, 1.0F);
   }

   public static float chainLeanScale(int links) {
      return links <= 0 ? 1.0F : clamp(1.0F / (1.0F + links * 0.45F), 0.1F, 1.0F);
   }

   public static float chainTiltScale(int links, float amplitudeX, float amplitudeZ, float windFactor, float leanScale, float dirStrength) {
      if (links > 0 && !(windFactor <= 0.0F)) {
         float limit = chainPreRenderTiltLimit(links);
         float maxLean = clamp(Math.abs(leanScale) * dirStrength, 0.0F, 3.0F);
         float maxTilt = Math.max(amplitudeX * windFactor * (1.0F + maxLean), amplitudeZ * windFactor * (1.0F + maxLean));
         return !(maxTilt <= 0.001F) && !(maxTilt <= limit) ? clamp(limit / maxTilt, 0.05F, 1.0F) : 1.0F;
      } else {
         return 1.0F;
      }
   }

   static float chainRenderedTiltLimit(int links) {
      if (links <= 0) {
         return 34.0F;
      }

      float margin = 0.28125F;
      float effectiveLength = links + 0.5F;
      float limitRad = 2.0F * margin / Math.max(0.1F, effectiveLength);
      return clamp((float)Math.toDegrees(limitRad) * 1.55F, 5.0F, 30.0F);
   }

   static float chainPreRenderTiltLimit(int links) {
      float rendered = chainRenderedTiltLimit(links);
      float preRender = rendered / Math.max(0.001F, chainSwingScale(links));
      return clamp(preRender, rendered, 52.0F);
   }

   static double wrapPhase(double phase) {
      double wrapped = phase % 125.66370614359172;
      double half = Math.PI * 20;
      if (wrapped >= half) {
         wrapped -= 125.66370614359172;
      } else if (wrapped < -half) {
         wrapped += 125.66370614359172;
      }

      return wrapped;
   }

   private static double clampStep(double delta) {
      return delta < 0.0 ? 0.0 : Math.min(delta, 10.0);
   }

   private static float progress(double now, double start, float transitionTicks) {
      return transitionTicks <= 0.0F ? 1.0F : clamp((float)((now - start) / transitionTicks), 0.0F, 1.0F);
   }

   private static float lerp(float t, float a, float b) {
      return a + (b - a) * t;
   }

   private static float clamp(float v, float lo, float hi) {
      return v < lo ? lo : Math.min(v, hi);
   }

   public static final class Sway {
      double phase;
      double lastTicks = Double.NaN;
      double lastBlendTicks = Double.NaN;
      float windBlend = 1.0F;
      public float tiltX;
      public float tiltZ;
      public float yawDegrees;
      public float spinDegrees;
      public float twistDegrees;
      public float windFactor;

      public void reset() {
         this.phase = 0.0;
         this.lastTicks = Double.NaN;
         this.lastBlendTicks = Double.NaN;
         this.windBlend = 1.0F;
         this.tiltX = this.tiltZ = this.yawDegrees = this.spinDegrees = this.twistDegrees = this.windFactor = 0.0F;
      }

      public double phase() {
         return this.phase;
      }

      public float windBlend() {
         return this.windBlend;
      }
   }
}

package com.macatmovie.livingwind.server;

import com.macatmovie.livingwind.compat.SeasonalWindCompat;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.BeyondEndWindCompat;
import com.macatmovie.livingwind.wind.GustPulse;
import com.macatmovie.livingwind.wind.WeatherWindProfiles;
import com.macatmovie.livingwind.wind.WindDimensionSettings;
import com.macatmovie.livingwind.wind.WindMath;
import com.macatmovie.livingwind.wind.WindSnapshot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.world.level.storage.ServerLevelData;

public final class WindSavedData extends SavedData {
   private static final String DATA_NAME = "livingwind_wind";
   private float baseStrength = 0.12F;
   private float targetBaseStrength = 0.18F;
   private float baseDirection = 0.0F;
   private float targetDirection = 0.0F;
   private float turbulence = 0.28F;
   private float targetTurbulence = 0.28F;
   private float directionInstability = 0.25F;
   private float targetDirectionInstability = 0.25F;
   private float phaseA = 0.0F;
   private float phaseB = 1.0F;
   private long nextTargetTick = 0L;
   private long nextGustCheckTick = 0L;
   private long gustStartTick = -1L;
   private long gustEndTick = -1L;
   private float gustMagnitude = 0.0F;
   private float gustDirectionOffset = 0.0F;
   private int gustShape = 0;
   private float gustAttackFraction = 0.25F;
   private float gustReleaseFraction = 0.35F;
   private final List<GustPulse> overlappingGusts = new ArrayList<>();
   private int clusterGustsRemaining = 0;
   private long nextClusterGustTick = -1L;
   private long clusterEndTick = -1L;
   private long clusterCooldownUntilTick = 0L;
   private long profileDay = Long.MIN_VALUE;
   private float dailyBaseOffset = 0.0F;
   private float nightMultiplier = 0.68F;
   private boolean dayHasWindyPeriod = false;
   private int windyStartDayTick = 0;
   private int windyEndDayTick = 0;
   private float windyBoost = 0.0F;
   private long manualWindyEndTick = -1L;
   private float manualWindyBoost = 0.0F;
   private long forcedStrengthEndTick = -1L;
   private float forcedStrength = 0.0F;
   private boolean stormFrontChecked = false;
   private boolean stormFrontPlanned = false;
   private float stormFrontBoost = 0.0F;
   private float upcomingStormBoost = 0.0F;
   private float activeStormBoost = 0.0F;
   private boolean wasRaining = false;
   private float effectiveStrength = 0.0F;
   private float effectiveDirection = 0.0F;
   private float effectiveGust = 0.0F;
   private boolean effectiveWindyPeriod = false;
   private boolean effectiveStormFront = false;
   private boolean weatherRangesActive = false;
   private float weatherRangePosition = 0.5F;
   private float weatherGlobalRain = 0.0F;
   private float weatherGlobalThunder = 0.0F;

   public static WindSavedData get(ServerLevel level) {
      return (WindSavedData)level.getDataStorage().computeIfAbsent(new Factory(WindSavedData::new, WindSavedData::load), "livingwind_wind");
   }

   public static WindSavedData load(CompoundTag tag, Provider registries) {
      WindSavedData d = new WindSavedData();
      d.baseStrength = tag.getFloat("BaseStrength");
      d.targetBaseStrength = tag.getFloat("TargetBaseStrength");
      d.baseDirection = tag.getFloat("BaseDirection");
      d.targetDirection = tag.getFloat("TargetDirection");
      d.turbulence = tag.getFloat("Turbulence");
      d.targetTurbulence = tag.getFloat("TargetTurbulence");
      d.directionInstability = tag.getFloat("DirectionInstability");
      d.targetDirectionInstability = tag.getFloat("TargetDirectionInstability");
      d.phaseA = tag.getFloat("PhaseA");
      d.phaseB = tag.getFloat("PhaseB");
      d.nextTargetTick = tag.getLong("NextTargetTick");
      d.nextGustCheckTick = tag.getLong("NextGustCheckTick");
      d.gustStartTick = tag.getLong("GustStartTick");
      d.gustEndTick = tag.getLong("GustEndTick");
      d.gustMagnitude = tag.getFloat("GustMagnitude");
      d.gustDirectionOffset = tag.getFloat("GustDirectionOffset");
      d.gustShape = Mth.clamp(tag.getInt("GustShape"), 0, 3);
      d.gustAttackFraction = tag.contains("GustAttackFraction") ? Mth.clamp(tag.getFloat("GustAttackFraction"), 0.01F, 0.85F) : 0.25F;
      d.gustReleaseFraction = tag.contains("GustReleaseFraction") ? Mth.clamp(tag.getFloat("GustReleaseFraction"), 0.01F, 0.85F) : 0.35F;
      d.clusterGustsRemaining = Mth.clamp(tag.getInt("ClusterGustsRemaining"), 0, 4);
      d.nextClusterGustTick = tag.contains("NextClusterGustTick") ? tag.getLong("NextClusterGustTick") : -1L;
      d.clusterEndTick = tag.contains("ClusterEndTick") ? tag.getLong("ClusterEndTick") : -1L;
      d.clusterCooldownUntilTick = tag.getLong("ClusterCooldownUntilTick");
      ListTag tails = tag.getList("OverlappingGusts", 10);

      for (int i = 0; i < Math.min(tails.size(), 5); i++) {
         CompoundTag p = tails.getCompound(i);
         long start = p.getLong("Start");
         long end = p.getLong("End");
         if (end > start) {
            d.overlappingGusts
               .add(
                  new GustPulse(
                     start,
                     end,
                     Mth.clamp(p.getFloat("Magnitude"), 0.0F, 3.0F),
                     p.getFloat("Direction"),
                     Mth.clamp(p.getInt("Shape"), 0, 3),
                     p.getFloat("Attack"),
                     p.getFloat("Release")
                  )
               );
         }
      }

      d.profileDay = tag.getLong("ProfileDay");
      d.dailyBaseOffset = tag.getFloat("DailyBaseOffset");
      d.nightMultiplier = tag.getFloat("NightMultiplier");
      d.dayHasWindyPeriod = tag.getBoolean("HasWindyPeriod");
      d.windyStartDayTick = tag.getInt("WindyStart");
      d.windyEndDayTick = tag.getInt("WindyEnd");
      d.windyBoost = tag.getFloat("WindyBoost");
      d.manualWindyEndTick = tag.contains("ManualWindyEndTick") ? tag.getLong("ManualWindyEndTick") : -1L;
      d.manualWindyBoost = tag.getFloat("ManualWindyBoost");
      d.forcedStrengthEndTick = tag.contains("ForcedStrengthEndTick") ? tag.getLong("ForcedStrengthEndTick") : -1L;
      d.forcedStrength = Mth.clamp(tag.getFloat("ForcedStrength"), 0.0F, 2.5F);
      d.stormFrontChecked = tag.getBoolean("StormFrontChecked");
      d.stormFrontPlanned = tag.getBoolean("StormFrontPlanned");
      d.stormFrontBoost = tag.getFloat("StormFrontBoost");
      d.upcomingStormBoost = tag.getFloat("UpcomingStormBoost");
      d.activeStormBoost = tag.getFloat("ActiveStormBoost");
      d.wasRaining = tag.getBoolean("WasRaining");
      return d;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      tag.putFloat("BaseStrength", this.baseStrength);
      tag.putFloat("TargetBaseStrength", this.targetBaseStrength);
      tag.putFloat("BaseDirection", this.baseDirection);
      tag.putFloat("TargetDirection", this.targetDirection);
      tag.putFloat("Turbulence", this.turbulence);
      tag.putFloat("TargetTurbulence", this.targetTurbulence);
      tag.putFloat("DirectionInstability", this.directionInstability);
      tag.putFloat("TargetDirectionInstability", this.targetDirectionInstability);
      tag.putFloat("PhaseA", this.phaseA);
      tag.putFloat("PhaseB", this.phaseB);
      tag.putLong("NextTargetTick", this.nextTargetTick);
      tag.putLong("NextGustCheckTick", this.nextGustCheckTick);
      tag.putLong("GustStartTick", this.gustStartTick);
      tag.putLong("GustEndTick", this.gustEndTick);
      tag.putFloat("GustMagnitude", this.gustMagnitude);
      tag.putFloat("GustDirectionOffset", this.gustDirectionOffset);
      tag.putInt("GustShape", this.gustShape);
      tag.putFloat("GustAttackFraction", this.gustAttackFraction);
      tag.putFloat("GustReleaseFraction", this.gustReleaseFraction);
      tag.putInt("ClusterGustsRemaining", this.clusterGustsRemaining);
      tag.putLong("NextClusterGustTick", this.nextClusterGustTick);
      tag.putLong("ClusterEndTick", this.clusterEndTick);
      tag.putLong("ClusterCooldownUntilTick", this.clusterCooldownUntilTick);
      ListTag tails = new ListTag();

      for (GustPulse pulse : this.overlappingGusts) {
         CompoundTag p = new CompoundTag();
         p.putLong("Start", pulse.startTick());
         p.putLong("End", pulse.endTick());
         p.putFloat("Magnitude", pulse.magnitude());
         p.putFloat("Direction", pulse.directionOffset());
         p.putInt("Shape", pulse.shape());
         p.putFloat("Attack", pulse.attackFraction());
         p.putFloat("Release", pulse.releaseFraction());
         tails.add(p);
      }

      tag.put("OverlappingGusts", tails);
      tag.putLong("ProfileDay", this.profileDay);
      tag.putFloat("DailyBaseOffset", this.dailyBaseOffset);
      tag.putFloat("NightMultiplier", this.nightMultiplier);
      tag.putBoolean("HasWindyPeriod", this.dayHasWindyPeriod);
      tag.putInt("WindyStart", this.windyStartDayTick);
      tag.putInt("WindyEnd", this.windyEndDayTick);
      tag.putFloat("WindyBoost", this.windyBoost);
      tag.putLong("ManualWindyEndTick", this.manualWindyEndTick);
      tag.putFloat("ManualWindyBoost", this.manualWindyBoost);
      tag.putLong("ForcedStrengthEndTick", this.forcedStrengthEndTick);
      tag.putFloat("ForcedStrength", this.forcedStrength);
      tag.putBoolean("StormFrontChecked", this.stormFrontChecked);
      tag.putBoolean("StormFrontPlanned", this.stormFrontPlanned);
      tag.putFloat("StormFrontBoost", this.stormFrontBoost);
      tag.putFloat("UpcomingStormBoost", this.upcomingStormBoost);
      tag.putFloat("ActiveStormBoost", this.activeStormBoost);
      tag.putBoolean("WasRaining", this.wasRaining);
      return tag;
   }

   public void tick(ServerLevel level) {
      long now = level.getGameTime();
      if (this.forcedStrengthEndTick >= 0L && now >= this.forcedStrengthEndTick) {
         this.forcedStrengthEndTick = -1L;
         this.setDirty();
      }

      boolean forceStrength = this.forcedStrengthEndTick > now;
      RandomSource random = level.getRandom();
      WindDimensionSettings.Mode dimensionMode = WindDimensionSettings.mode(level);
      boolean windDisabled = dimensionMode == WindDimensionSettings.Mode.DISABLED;
      if (windDisabled) {
         this.weatherRangesActive = false;
         this.effectiveStrength = 0.0F;
         this.effectiveGust = 0.0F;
         this.effectiveWindyPeriod = false;
         this.effectiveStormFront = false;
      } else {
         boolean reducedNether = dimensionMode == WindDimensionSettings.Mode.REDUCED_GUSTY;
         boolean weakEnd = dimensionMode == WindDimensionSettings.Mode.VERY_WEAK;
         if (this.profileDay == Long.MIN_VALUE) {
            this.phaseA = random.nextFloat() * (float) (Math.PI * 2);
            this.phaseB = random.nextFloat() * (float) (Math.PI * 2);
            this.baseDirection = this.targetDirection = random.nextFloat() * 360.0F;
         }

         SeasonalWindCompat.Snapshot season = WindConfig.SEASONAL_WIND_ENABLED.get() ? SeasonalWindCompat.snapshot(level) : null;
         double seasonIntensity = (Double)WindConfig.SEASONAL_WIND_INTENSITY.get();
         this.updateDailyProfile(level, random);
         this.updateStormProfile(level, random);
         this.updateStormFront(level, random);
         if (this.manualWindyEndTick > 0L && this.manualWindyEndTick <= now) {
            this.manualWindyEndTick = -1L;
            this.manualWindyBoost = 0.0F;
            this.setDirty();
         }

         boolean manualWindyActive = this.manualWindyEndTick > now;
         this.effectiveWindyPeriod = manualWindyActive || this.isWindyPeriod(level.getDayTime());
         this.effectiveStormFront = this.stormFrontPlanned && this.isPreStormWindow(level);
         if (now >= this.nextTargetTick) {
            this.chooseNewTargets(level, random, now);
         }

         if (!this.overlappingGusts.isEmpty() && this.overlappingGusts.removeIf(p -> now >= p.endTick())) {
            this.setDirty();
         }

         this.maybeStartGust(level, random, now, season, seasonIntensity);
         this.baseStrength = WindMath.approach(this.baseStrength, this.targetBaseStrength, 8.0E-4F + this.turbulence * 0.0012F);
         this.turbulence = WindMath.approach(this.turbulence, this.targetTurbulence, 9.0E-4F);
         this.directionInstability = WindMath.approach(this.directionInstability, this.targetDirectionInstability, 7.0E-4F);
         this.baseDirection = WindMath.approachDegrees(
            this.baseDirection, this.targetDirection, (0.08F + this.directionInstability * 0.18F) * (weakEnd ? 0.07F : 1.0F)
         );
         boolean naturalSky = supportsWeather(level);
         boolean customWeatherRanges = naturalSky && (Boolean)WindConfig.WEATHER_STRENGTH_RANGES_ENABLED.get();
         float nightFactor = naturalSky ? nightFactor(level.getDayTime()) : 0.0F;
         float timeMultiplier = Mth.lerp(nightFactor, 1.0F, this.nightMultiplier);
         float weatherBias = 0.0F;
         float variationScale = 1.0F;
         if (naturalSky && level.isRaining()) {
            weatherBias += ((Double)WindConfig.RAIN_STRENGTH_BONUS.get()).floatValue();
            variationScale += 0.1F;
         }

         if (naturalSky && level.isThundering()) {
            weatherBias += ((Double)WindConfig.THUNDER_STRENGTH_BONUS.get()).floatValue();
            variationScale += 0.18F;
         }

         float seasonalFactor = season == null ? 1.0F : SeasonalWindCompat.backgroundMultiplier(season, seasonIntensity);
         float backgroundWind = Math.max(0.0F, this.baseStrength + this.dailyBaseOffset) * timeMultiplier * seasonalFactor;
         float fluctuation = ((Double)WindConfig.WEATHER_STRENGTH_FLUCTUATION.get()).floatValue();
         if (fluctuation < 1.0F && !customWeatherRanges) {
            float ordinaryMidpoint = (((Double)WindConfig.MIN_BASE_STRENGTH.get()).floatValue() + ((Double)WindConfig.MAX_BASE_STRENGTH.get()).floatValue())
               * 0.5F;
            backgroundWind = Mth.lerp(fluctuation, ordinaryMidpoint * timeMultiplier * seasonalFactor, backgroundWind);
         }

         float naturalWindyBoost = this.isWindyPeriod(level.getDayTime()) ? this.windyBoost : 0.0F;
         float eventBias = Math.max(naturalWindyBoost, manualWindyActive ? this.manualWindyBoost : 0.0F);
         if (this.effectiveStormFront) {
            eventBias += this.stormFrontBoost;
         }

         float livingVariation = (float)Math.sin(now * 0.037 + this.phaseA) * (0.018F + this.turbulence * 0.03F)
            + (float)Math.sin(now * 0.011 + this.phaseB) * (0.025F + this.turbulence * 0.045F);
         this.effectiveGust = weakEnd ? 0.0F : this.currentGust(now);
         this.weatherRangesActive = customWeatherRanges;
         float raw;
         if (this.weatherRangesActive) {
            float ordinaryMidpoint = (((Double)WindConfig.MIN_BASE_STRENGTH.get()).floatValue() + ((Double)WindConfig.MAX_BASE_STRENGTH.get()).floatValue())
               * 0.5F;
            float ordinarySample = backgroundWind + this.activeStormBoost + naturalWindyBoost + livingVariation * variationScale;
            this.weatherRangePosition = WeatherWindProfiles.position(ordinarySample, ordinaryMidpoint, fluctuation);
            this.weatherGlobalRain = Mth.clamp(level.getRainLevel(1.0F), 0.0F, 1.0F);
            this.weatherGlobalThunder = Mth.clamp(level.getThunderLevel(1.0F), 0.0F, 1.0F);
            raw = WeatherWindProfiles.sample(this.weatherRangePosition, this.weatherGlobalRain, this.weatherGlobalThunder);
            if (manualWindyActive) {
               raw += this.manualWindyBoost;
            }

            if (this.effectiveStormFront) {
               raw += this.stormFrontBoost;
            }
         } else {
            raw = backgroundWind + weatherBias + this.activeStormBoost + eventBias;
            raw += livingVariation * variationScale * fluctuation;
         }

         if (reducedNether) {
            raw *= 0.53F;
         }

         if (weakEnd) {
            raw *= 0.08F;
         }

         raw += this.effectiveGust * (reducedNether ? 1.55F : 1.0F);
         float simulatedStrength = Mth.clamp(raw, 0.0F, ((Double)WindConfig.MAX_EFFECTIVE_STRENGTH.get()).floatValue());
         this.effectiveStrength = simulatedStrength * ((Double)WindConfig.GLOBAL_STRENGTH_MULTIPLIER.get()).floatValue();
         float directionWander = (
               (float)Math.sin(now * 0.014 + this.phaseB) * (8.0F + this.directionInstability * 28.0F)
                  + (float)Math.sin(now * 0.0047 + this.phaseA) * (4.0F + this.directionInstability * 18.0F)
            )
            * (weakEnd ? 0.025F : 1.0F);
         float gustDirection = this.effectiveGust > 0.001F ? this.currentGustDirection(now) : 0.0F;
         this.effectiveDirection = WindMath.normalizeDegrees(this.baseDirection + directionWander + gustDirection);
         if (forceStrength) {
            this.effectiveStrength = this.forcedStrength;
            this.effectiveGust = 0.0F;
         }
      }
   }

   public void commandPushStrength(float value, long now) {
      float clamped = Mth.clamp(value, 0.0F, 2.5F);
      this.forcedStrength = clamped;
      this.forcedStrengthEndTick = now + 600L;
      this.baseStrength = clamped;
      this.targetBaseStrength = clamped;
      this.nextTargetTick = now + 600L;
      this.setDirty();
   }

   public void commandPushDirection(float degrees, long now) {
      float normalized = WindMath.normalizeDegrees(degrees);
      this.baseDirection = normalized;
      this.targetDirection = normalized;
      this.nextTargetTick = Math.max(this.nextTargetTick, now + 600L);
      this.setDirty();
   }

   public void commandStartGust(float magnitude, int durationTicks, long now) {
      this.cancelCluster();
      this.overlappingGusts.clear();
      this.gustStartTick = now;
      this.gustEndTick = now + Math.max(20, durationTicks);
      this.gustMagnitude = Mth.clamp(magnitude, 0.0F, 2.0F);
      this.gustDirectionOffset = 0.0F;
      this.gustShape = 0;
      this.gustAttackFraction = 0.25F;
      this.gustReleaseFraction = 0.35F;
      this.nextGustCheckTick = this.gustEndTick + 100L;
      this.setDirty();
   }

   public void commandStartWindyPeriod(float boost, int durationTicks, long now) {
      this.manualWindyBoost = Mth.clamp(boost, 0.0F, 2.0F);
      this.manualWindyEndTick = now + Math.max(20, durationTicks);
      this.setDirty();
   }

   public void commandStopWindyPeriod() {
      this.manualWindyEndTick = -1L;
      this.manualWindyBoost = 0.0F;
      this.dayHasWindyPeriod = false;
      this.windyBoost = 0.0F;
      this.effectiveWindyPeriod = false;
      this.setDirty();
   }

   public void commandReturnToNatural(long now) {
      this.forcedStrengthEndTick = -1L;
      this.manualWindyEndTick = -1L;
      this.manualWindyBoost = 0.0F;
      this.cancelCluster();
      this.overlappingGusts.clear();
      this.gustStartTick = this.gustEndTick = -1L;
      this.gustMagnitude = 0.0F;
      this.gustDirectionOffset = 0.0F;
      this.gustShape = 0;
      this.gustAttackFraction = 0.25F;
      this.gustReleaseFraction = 0.35F;
      this.profileDay = Long.MIN_VALUE;
      this.nextTargetTick = now;
      this.nextGustCheckTick = now + 100L;
      this.setDirty();
   }

   public float commandBaseStrength() {
      return this.baseStrength;
   }

   public float commandTargetBaseStrength() {
      return this.targetBaseStrength;
   }

   public float commandBaseDirection() {
      return this.baseDirection;
   }

   public long commandManualWindyTicksRemaining(long now) {
      return Math.max(0L, this.manualWindyEndTick - now);
   }

   public long commandForcedStrengthTicksRemaining(long now) {
      return Math.max(0L, this.forcedStrengthEndTick - now);
   }

   public float commandForcedStrength() {
      return this.forcedStrength;
   }

   private void chooseNewTargets(ServerLevel level, RandomSource random, long now) {
      float min = ((Double)WindConfig.MIN_BASE_STRENGTH.get()).floatValue();
      float max = Math.max(min, ((Double)WindConfig.MAX_BASE_STRENGTH.get()).floatValue());
      float centeredRandom = (random.nextFloat() + random.nextFloat()) * 0.5F;
      this.targetBaseStrength = Mth.lerp(centeredRandom, min, max);
      float desiredTurbulence = 0.16F + random.nextFloat() * 0.34F;
      if (supportsWeather(level) && level.isRaining()) {
         desiredTurbulence += 0.12F;
      }

      if (supportsWeather(level) && level.isThundering()) {
         desiredTurbulence += 0.18F;
      }

      if (this.effectiveWindyPeriod) {
         desiredTurbulence += 0.1F;
      }

      if (this.effectiveStormFront) {
         desiredTurbulence += 0.12F;
      }

      this.targetTurbulence = Mth.clamp(desiredTurbulence, 0.05F, 0.95F);
      this.targetDirectionInstability = Mth.clamp(0.12F + random.nextFloat() * 0.42F + this.targetTurbulence * 0.16F, 0.05F, 0.9F);
      if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.VERY_WEAK) {
         this.targetTurbulence = Math.min(this.targetTurbulence, 0.1F);
         this.targetDirectionInstability = Math.min(this.targetDirectionInstability, 0.08F);
      }

      float maxTurn = 18.0F + this.targetDirectionInstability * 85.0F;
      float delta = (random.nextFloat() - random.nextFloat()) * maxTurn;
      if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.VERY_WEAK) {
         delta *= 0.1F;
      }

      this.targetDirection = WindDimensionSettings.mode(level) != WindDimensionSettings.Mode.VERY_WEAK && random.nextFloat() < 0.025F
         ? random.nextFloat() * 360.0F
         : WindMath.normalizeDegrees(this.targetDirection + delta);
      int delay = 260 + random.nextInt(501);
      delay = Math.max(120, (int)(delay * (1.1F - this.targetTurbulence * 0.45F)));
      this.nextTargetTick = now + delay;
      this.setDirty();
   }

   private void maybeStartGust(ServerLevel level, RandomSource random, long now, SeasonalWindCompat.Snapshot season, double intensity) {
      if (WindDimensionSettings.mode(level) != WindDimensionSettings.Mode.VERY_WEAK) {
         if (this.clusterGustsRemaining > 0) {
            if (!(Boolean)WindConfig.GUST_CLUSTERS_ENABLED.get()) {
               this.cancelCluster();
               this.setDirty();
            } else {
               if (now >= this.nextClusterGustTick) {
                  this.startNaturalGust(level, random, now, season, intensity);
                  this.clusterGustsRemaining--;
                  if (this.clusterGustsRemaining > 0) {
                     this.scheduleClusterFollower(random, now);
                  } else {
                     this.clusterEndTick = -1L;
                     this.nextClusterGustTick = -1L;
                     this.clusterCooldownUntilTick = now + 2400L + random.nextInt(2401);
                     this.nextGustCheckTick = now + 100L + random.nextInt(181);
                  }

                  this.setDirty();
               }
            }
         } else if (this.gustEndTick <= now && now >= this.nextGustCheckTick) {
            float chance = 0.07F + this.turbulence * 0.16F;
            if (supportsWeather(level) && level.isRaining()) {
               chance += 0.09F;
            }

            if (supportsWeather(level) && level.isThundering()) {
               chance += 0.16F;
            }

            if (this.effectiveWindyPeriod) {
               chance += 0.12F;
            }

            if (this.effectiveStormFront) {
               chance += 0.12F;
            }

            if (WindDimensionSettings.mode(level) == WindDimensionSettings.Mode.REDUCED_GUSTY) {
               chance += 0.13F;
            }

            if (season != null) {
               chance *= SeasonalWindCompat.gustFrequencyMultiplier(season, intensity);
            }

            if (random.nextFloat() < Math.min(0.92F, chance)) {
               this.startNaturalGust(level, random, now, season, intensity);
               if ((Boolean)WindConfig.GUST_CLUSTERS_ENABLED.get() && now >= this.clusterCooldownUntilTick) {
                  float clusterChance;
                  if (supportsWeather(level) && level.isThundering()) {
                     clusterChance = 0.45F;
                  } else if (supportsWeather(level) && level.isRaining()) {
                     clusterChance = 0.35F;
                  } else if (this.effectiveWindyPeriod) {
                     clusterChance = 0.3F;
                  } else {
                     clusterChance = this.baseStrength + this.dailyBaseOffset < 0.16F ? 0.1F : 0.2F;
                  }

                  if (this.effectiveStormFront) {
                     clusterChance += 0.08F;
                  }

                  clusterChance = Math.min(0.95F, clusterChance * ((Double)WindConfig.GUST_CLUSTER_CHANCE_MULTIPLIER.get()).floatValue());
                  if (random.nextFloat() < clusterChance) {
                     this.clusterGustsRemaining = 1 + random.nextInt(4);
                     this.clusterEndTick = now + 400L + random.nextInt(501);
                     this.scheduleClusterFollower(random, now);
                  }
               }
            }

            this.nextGustCheckTick = now + 100L + random.nextInt(181);
            this.setDirty();
         }
      }
   }

   private void scheduleClusterFollower(RandomSource random, long now) {
      long available = Math.max(60L, this.clusterEndTick - now);
      int maximumGap = (int)Math.min(160L, Math.max(60L, available - (this.clusterGustsRemaining - 1L) * 60L));
      this.nextClusterGustTick = now + 60L + random.nextInt(maximumGap - 60 + 1);
   }

   private void cancelCluster() {
      this.clusterGustsRemaining = 0;
      this.nextClusterGustTick = -1L;
      this.clusterEndTick = -1L;
   }

   private void startNaturalGust(ServerLevel level, RandomSource random, long now, SeasonalWindCompat.Snapshot season, double intensity) {
      if (this.gustEndTick > now) {
         this.overlappingGusts
            .add(
               new GustPulse(
                  this.gustStartTick,
                  this.gustEndTick,
                  this.gustMagnitude,
                  this.gustDirectionOffset,
                  this.gustShape,
                  this.gustAttackFraction,
                  this.gustReleaseFraction
               )
            );
      }

      int duration = 90 + random.nextInt(131);
      float gustRoll = random.nextFloat();
      float magnitude = 0.1F + 0.4F * (float)Math.pow(gustRoll, 1.35F - this.turbulence * 0.5F);
      if (supportsWeather(level) && level.isThundering()) {
         magnitude += random.nextFloat() * 0.18F;
      }

      if (random.nextFloat() < 0.035F) {
         magnitude *= 1.6F;
      }

      this.gustStartTick = now;
      this.gustEndTick = now + duration;
      this.gustMagnitude = season == null ? magnitude : magnitude * SeasonalWindCompat.gustIntensityMultiplier(season, intensity);
      this.gustDirectionOffset = (random.nextFloat() - random.nextFloat()) * (12.0F + this.directionInstability * 32.0F);
      float shapeRoll = random.nextFloat();
      if (shapeRoll < 0.4F) {
         this.gustShape = 0;
      } else if (shapeRoll < 0.8F) {
         this.gustShape = 1;
         this.gustAttackFraction = 0.02F + random.nextFloat() * 0.055F;
         this.gustReleaseFraction = 0.3F + random.nextFloat() * 0.3F;
      } else if (shapeRoll < 0.95F) {
         this.gustShape = 2;
         this.gustAttackFraction = 0.3F + random.nextFloat() * 0.3F;
         this.gustReleaseFraction = 0.05F + random.nextFloat() * 0.1F;
      } else {
         this.gustShape = 3;
         this.gustAttackFraction = 0.02F + random.nextFloat() * 0.06F;
         this.gustReleaseFraction = 0.04F + random.nextFloat() * 0.1F;
      }
   }

   private float gustEnvelope(long now) {
      return GustPulse.envelope(now, this.gustStartTick, this.gustEndTick, this.gustShape, this.gustAttackFraction, this.gustReleaseFraction);
   }

   private float currentGust(long now) {
      float head = this.gustMagnitude * this.gustEnvelope(now);
      float strongest = head;
      float total = head;

      for (GustPulse pulse : this.overlappingGusts) {
         float contribution = pulse.contribution(now);
         strongest = Math.max(strongest, contribution);
         total += contribution;
      }

      return GustPulse.blend(strongest, total);
   }

   private float currentGustDirection(long now) {
      float headEnvelope = this.gustEnvelope(now);
      float headContribution = this.gustMagnitude * headEnvelope;
      float weightedDirection = headContribution * this.gustDirectionOffset * headEnvelope;
      float total = headContribution;

      for (GustPulse pulse : this.overlappingGusts) {
         float envelope = pulse.envelope(now);
         float contribution = pulse.magnitude() * envelope;
         weightedDirection += contribution * pulse.directionOffset() * envelope;
         total += contribution;
      }

      return total > 1.0E-5F ? weightedDirection / total : 0.0F;
   }

   private void updateDailyProfile(ServerLevel level, RandomSource random) {
      long day = Math.floorDiv(level.getDayTime(), 24000L);
      if (day != this.profileDay) {
         this.profileDay = day;
         this.dailyBaseOffset = (random.nextFloat() - random.nextFloat()) * 0.045F;
         float profileRoll = random.nextFloat();
         float calmChance = ((Double)WindConfig.CALM_DAY_CHANCE.get()).floatValue();
         float breezyChance = ((Double)WindConfig.BREEZY_DAY_CHANCE.get()).floatValue();
         boolean calmDay = profileRoll < calmChance;
         if (calmDay) {
            this.dailyBaseOffset = this.dailyBaseOffset - (0.17F + random.nextFloat() * 0.16F);
         } else if (profileRoll < Math.min(1.0F, calmChance + breezyChance)) {
            this.dailyBaseOffset = this.dailyBaseOffset + (0.3F + random.nextFloat() * 0.1F);
         } else if (random.nextFloat() < 0.12F) {
            this.dailyBaseOffset = this.dailyBaseOffset + (0.08F + random.nextFloat() * 0.13F);
         }

         float nightRoll = random.nextFloat();
         if (nightRoll < 0.72F) {
            this.nightMultiplier = 0.5F + random.nextFloat() * 0.32F;
         } else if (nightRoll < 0.94F) {
            this.nightMultiplier = 0.86F + random.nextFloat() * 0.3F;
         } else {
            this.nightMultiplier = 1.2F + random.nextFloat() * 0.45F;
         }

         this.dayHasWindyPeriod = !calmDay && random.nextFloat() < (Double)WindConfig.WINDY_PERIOD_CHANCE.get();
         if (this.dayHasWindyPeriod) {
            int minDuration = (Integer)WindConfig.WINDY_PERIOD_MIN_TICKS.get();
            int maxDuration = Math.max(minDuration, (Integer)WindConfig.WINDY_PERIOD_MAX_TICKS.get());
            int duration = minDuration + random.nextInt(maxDuration - minDuration + 1);
            duration = Math.min(duration, 24000);
            this.windyStartDayTick = random.nextInt(24000 - duration + 1);
            this.windyEndDayTick = this.windyStartDayTick + duration;
            this.windyBoost = 0.28F + random.nextFloat() * 0.2F;
            if (random.nextFloat() < 0.09F) {
               this.windyBoost = this.windyBoost + (0.15F + random.nextFloat() * 0.16F);
            }
         } else {
            this.windyStartDayTick = this.windyEndDayTick = 0;
            this.windyBoost = 0.0F;
         }

         this.setDirty();
      }
   }

   private boolean isWindyPeriod(long dayTime) {
      if (!this.dayHasWindyPeriod) {
         return false;
      }

      int t = (int)Math.floorMod(dayTime, 24000L);
      return this.windyStartDayTick <= this.windyEndDayTick
         ? t >= this.windyStartDayTick && t < this.windyEndDayTick
         : t >= this.windyStartDayTick || t < this.windyEndDayTick;
   }

   private void updateStormProfile(ServerLevel level, RandomSource random) {
      if (!supportsWeather(level)) {
         if (this.activeStormBoost != 0.0F || this.stormFrontChecked || this.stormFrontPlanned || this.upcomingStormBoost != 0.0F) {
            this.activeStormBoost = 0.0F;
            this.clearUpcomingStormPlan();
         }

         this.wasRaining = false;
      } else {
         boolean raining = level.isRaining();
         if (raining && !this.wasRaining) {
            if (this.upcomingStormBoost > 0.0F) {
               this.activeStormBoost = this.upcomingStormBoost;
            } else {
               this.activeStormBoost = random.nextFloat() < 0.35F ? 0.04F + random.nextFloat() * 0.1F : 0.0F;
            }

            this.stormFrontChecked = false;
            this.stormFrontPlanned = false;
            this.stormFrontBoost = 0.0F;
            this.upcomingStormBoost = 0.0F;
            this.setDirty();
         } else if (!raining && this.wasRaining) {
            this.activeStormBoost = 0.0F;
            this.stormFrontChecked = false;
            this.stormFrontPlanned = false;
            this.stormFrontBoost = 0.0F;
            this.upcomingStormBoost = 0.0F;
            this.setDirty();
         }

         this.wasRaining = raining;
      }
   }

   private void updateStormFront(ServerLevel level, RandomSource random) {
      if (supportsWeather(level) && level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
         ServerLevelData weather = (ServerLevelData)level.getLevelData();
         int rainTime = weather.getRainTime();
         int lead = (Integer)WindConfig.PRE_STORM_LEAD_TICKS.get();
         if (!level.isRaining()) {
            if (weather.getClearWeatherTime() > 0) {
               this.clearUpcomingStormPlan();
            } else if (rainTime > 0 && rainTime <= lead + 600) {
               if (!this.stormFrontChecked && rainTime <= lead) {
                  this.stormFrontChecked = true;
                  this.stormFrontPlanned = random.nextFloat() < (Double)WindConfig.PRE_STORM_FRONT_CHANCE.get();
                  this.stormFrontBoost = 0.0F;
                  this.upcomingStormBoost = 0.0F;
                  if (this.stormFrontPlanned) {
                     this.upcomingStormBoost = 0.08F + random.nextFloat() * 0.22F;
                     if (random.nextFloat() < 0.12F) {
                        this.upcomingStormBoost = this.upcomingStormBoost + (0.12F + random.nextFloat() * 0.2F);
                     }

                     int thunderTime = weather.getThunderTime();
                     if (thunderTime > 0 && thunderTime <= lead) {
                        this.upcomingStormBoost = this.upcomingStormBoost + (0.06F + random.nextFloat() * 0.1F);
                     }

                     this.stormFrontBoost = this.upcomingStormBoost * (0.55F + random.nextFloat() * 0.3F);
                  }

                  this.setDirty();
               }
            } else {
               if (rainTime > lead + 600) {
                  this.clearUpcomingStormPlan();
               }
            }
         }
      } else {
         this.clearUpcomingStormPlan();
      }
   }

   private void clearUpcomingStormPlan() {
      if (this.stormFrontChecked || this.stormFrontPlanned || this.stormFrontBoost != 0.0F || this.upcomingStormBoost != 0.0F) {
         this.stormFrontChecked = false;
         this.stormFrontPlanned = false;
         this.stormFrontBoost = 0.0F;
         this.upcomingStormBoost = 0.0F;
         this.setDirty();
      }
   }

   private boolean isPreStormWindow(ServerLevel level) {
      if (!supportsWeather(level) || !level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE)) {
         return false;
      }

      if (level.isRaining()) {
         return false;
      }

      ServerLevelData weather = (ServerLevelData)level.getLevelData();
      int rainTime = weather.getRainTime();
      return weather.getClearWeatherTime() <= 0 && rainTime > 0 && rainTime <= (Integer)WindConfig.PRE_STORM_LEAD_TICKS.get();
   }

   private static boolean supportsWeather(ServerLevel level) {
      return BeyondEndWindCompat.scopedEnd(level)
         ? true
         : level.dimension() != Level.NETHER && level.dimension() != Level.END && level.dimensionType().hasSkyLight() && !level.dimensionType().hasCeiling();
   }

   private static float nightFactor(long dayTime) {
      int t = (int)Math.floorMod(dayTime, 24000L);
      if (t < 12000) {
         return 0.0F;
      } else if (t < 14000) {
         return (t - 12000) / 2000.0F;
      } else {
         return t < 22000 ? 1.0F : 1.0F - (t - 22000) / 2000.0F;
      }
   }

   public float localWeatherRangeDifference(float localRain, float localThunder) {
      return !this.weatherRangesActive
         ? 0.0F
         : WeatherWindProfiles.sample(this.weatherRangePosition, localRain, localThunder)
            - WeatherWindProfiles.sample(this.weatherRangePosition, this.weatherGlobalRain, this.weatherGlobalThunder);
   }

   public WindSnapshot snapshot(long gameTime) {
      return new WindSnapshot(
         this.effectiveStrength,
         this.effectiveDirection,
         Mth.clamp(this.turbulence, 0.0F, 1.0F),
         Mth.clamp(this.directionInstability, 0.0F, 1.0F),
         this.effectiveGust,
         this.effectiveWindyPeriod,
         this.effectiveStormFront,
         gameTime
      );
   }
}

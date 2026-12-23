package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.LivingWind;
import com.macatmovie.livingwind.api.ParticleWindApi;
import com.macatmovie.livingwind.client.access.WindParticleAccess;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.WindMath;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ScalableParticleOptionsBase;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public final class ParticleWindFilter {
   private static final ResourceLocation AMBIENT_PIXEL_ID = LivingWind.id("ambient_pixel");
   private static final ResourceLocation WIND_LEAF_ID = LivingWind.id("wind_leaf");
   private static final ResourceLocation WIND_STREAK_ID = LivingWind.id("wind_streak");
   private static final ResourceLocation WIND_NEEDLES_ID = LivingWind.id("wind_needles");
   private static final ResourceLocation WIND_GRASS_ID = LivingWind.id("wind_grass");
   private static final ResourceLocation WIND_PETAL_ID = LivingWind.id("wind_petal");
   private static final ResourceLocation VANILLA_BLOCK_FRAGMENT_ID = ResourceLocation.fromNamespaceAndPath("minecraft", "block");
   private static final TagKey<ParticleType<?>> WIND_IMMUNE_TAG = TagKey.create(Registries.PARTICLE_TYPE, LivingWind.id("wind_immune"));
   private static final ResourceLocation ATMOSPHERICS_STREAK_ID = ResourceLocation.fromNamespaceAndPath("atmospherics", "wind_streak");
   private static final ResourceLocation ATMOSPHERICS_STRONG_STREAK_ID = ResourceLocation.fromNamespaceAndPath("atmospherics", "strong_wind_streak");
   private static final ResourceLocation PRETTY_RAIN_RAIN_ID = ResourceLocation.fromNamespaceAndPath("particlerain", "rain");
   private static final ResourceLocation PRETTY_RAIN_DUST_ID = ResourceLocation.fromNamespaceAndPath("particlerain", "dust");
   private static final ResourceLocation PRETTY_RAIN_DUST_MOTE_ID = ResourceLocation.fromNamespaceAndPath("particlerain", "dust_mote");
   private static final ResourceLocation PRETTY_RAIN_SHRUB_ID = ResourceLocation.fromNamespaceAndPath("particlerain", "shrub");
   private static volatile Set<ResourceLocation> ids = Set.of();
   private static volatile Map<ResourceLocation, Float> responseMultipliers = Map.of();
   private static volatile boolean enabled = true;
   private static volatile float force = 0.12F;
   private static volatile boolean prettyRainCompat = true;
   private static volatile boolean particleRainCompat = true;
   private static volatile boolean biomeParticleWeatherCompat = true;
   private static volatile boolean scorchfulDustCompat = true;
   private static volatile float scorchfulDustMultiplier = 1.0F;
   private static volatile float biomeParticleWeatherMultiplier = 1.0F;
   private static volatile float particleRainWindMultiplier = 0.55F;
   private static volatile float prettyRainWindMultiplier = 0.55F;
   private static final ResourceLocation PARTICULAR_LEAVES_MARKER = ResourceLocation.fromNamespaceAndPath("particular", "oak_leaf");
   private static final ResourceLocation FALLING_LEAVES_PLUS_MARKER = ResourceLocation.fromNamespaceAndPath("fallingleavesplus", "falling_leaves");
   private static volatile ClientWindConfig.FallingLeavesSource fallingLeavesSource = ClientWindConfig.FallingLeavesSource.LIVING_WIND;
   private static volatile ClientWindConfig.EclipticLeavesSource eclipticLeavesSource = ClientWindConfig.EclipticLeavesSource.LIVING_WIND;
   private static volatile ClientWindConfig.FallingLeavesPlusSource fallingLeavesPlusSource = ClientWindConfig.FallingLeavesPlusSource.LIVING_WIND;
   private static volatile boolean fallingLeavesPlusInstalled;
   private static volatile boolean fallingLeavesPlusWindCompat = true;
   private static volatile boolean eclipticLeavesInstalled;
   private static volatile boolean particularInstalled;
   private static volatile boolean particularLeavesCompat = true;
   private static volatile float particularLeafMinDensity = 0.15F;
   private static volatile float particularLeafMaxDensity = 3.0F;
   private static volatile float particularLeafFullWind = 1.2F;
   private static volatile float ambientWindResponseScale = 2.0F;
   private static volatile float ambientLiftMultiplier = 1.0F;
   private static volatile float ambientSwayMultiplier = 1.0F;
   private static final float AMBIENT_RESPONSE_BASELINE = 3.0F;

   private ParticleWindFilter() {
   }

   public static void migrateLegacyStreamsDefaults() {
      if (!(Boolean)ClientWindConfig.STREAMS_REFLOWING_DEFAULTS_MIGRATED.get()) {
         List<String> kept = new ArrayList<>();
         boolean changed = false;

         for (String raw : (List)ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.get()) {
            int eq = raw.lastIndexOf(61);
            if (eq > 0 && BuiltinParticleResponseMultipliers.isLegacyStreamsDefault(raw.substring(0, eq).trim(), raw.substring(eq + 1).trim())) {
               changed = true;
            } else {
               kept.add(raw);
            }
         }

         if (changed) {
            ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.set(kept);
            ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.save();
         }

         ClientWindConfig.STREAMS_REFLOWING_DEFAULTS_MIGRATED.set(true);
         ClientWindConfig.STREAMS_REFLOWING_DEFAULTS_MIGRATED.save();
      }
   }

   public static void refresh() {
      migrateLegacyStreamsDefaults();
      enabled = (Boolean)ClientWindConfig.AFFECT_EXISTING_PARTICLES.get();
      force = ((Double)ClientWindConfig.PARTICLE_WIND_FORCE.get()).floatValue();
      prettyRainCompat = (Boolean)ClientWindConfig.PRETTY_RAIN_COMPAT.get();
      particleRainCompat = (Boolean)ClientWindConfig.PARTICLE_RAIN_COMPAT.get();
      biomeParticleWeatherCompat = (Boolean)ClientWindConfig.BIOME_PARTICLE_WEATHER_COMPAT.get();
      scorchfulDustCompat = (Boolean)ClientWindConfig.SCORCHFUL_DUST_COMPAT.get();
      scorchfulDustMultiplier = ((Double)ClientWindConfig.SCORCHFUL_DUST_MULTIPLIER.get()).floatValue();
      biomeParticleWeatherMultiplier = ((Double)ClientWindConfig.BIOME_PARTICLE_WEATHER_MULTIPLIER.get()).floatValue();
      particleRainWindMultiplier = ((Double)ClientWindConfig.PARTICLE_RAIN_WIND_MULTIPLIER.get()).floatValue();
      prettyRainWindMultiplier = ((Double)ClientWindConfig.PRETTY_RAIN_WIND_MULTIPLIER.get()).floatValue();
      fallingLeavesSource = (ClientWindConfig.FallingLeavesSource)ClientWindConfig.FALLING_LEAVES_SOURCE.get();
      eclipticLeavesSource = (ClientWindConfig.EclipticLeavesSource)ClientWindConfig.ECLIPTIC_LEAVES_SOURCE.get();
      fallingLeavesPlusSource = (ClientWindConfig.FallingLeavesPlusSource)ClientWindConfig.FALLING_LEAVES_PLUS_SOURCE.get();
      fallingLeavesPlusInstalled = BuiltInRegistries.PARTICLE_TYPE.containsKey(FALLING_LEAVES_PLUS_MARKER);
      fallingLeavesPlusWindCompat = (Boolean)ClientWindConfig.FALLING_LEAVES_PLUS_WIND_COMPAT.get();
      eclipticLeavesInstalled = BuiltInRegistries.PARTICLE_TYPE.containsKey(ResourceLocation.parse("eclipticseasons:fallen_leaves"));
      particularInstalled = BuiltInRegistries.PARTICLE_TYPE.containsKey(PARTICULAR_LEAVES_MARKER);
      particularLeavesCompat = (Boolean)ClientWindConfig.PARTICULAR_FALLING_LEAVES_COMPAT.get();
      particularLeafMinDensity = ((Double)ClientWindConfig.PARTICULAR_LEAF_MIN_DENSITY.get()).floatValue();
      particularLeafMaxDensity = ((Double)ClientWindConfig.PARTICULAR_LEAF_MAX_DENSITY.get()).floatValue();
      particularLeafFullWind = ((Double)ClientWindConfig.PARTICULAR_LEAF_FULL_WIND_STRENGTH.get()).floatValue();
      ambientWindResponseScale = ((Double)ClientWindConfig.AMBIENT_WIND_RESPONSE_SCALE.get()).floatValue();
      ambientLiftMultiplier = ((Double)ClientWindConfig.AMBIENT_LIFT_MULTIPLIER.get()).floatValue();
      ambientSwayMultiplier = ((Double)ClientWindConfig.AMBIENT_SWAY_MULTIPLIER.get()).floatValue();
      Set<ResourceLocation> next = new HashSet<>();

      for (String raw : (List)ClientWindConfig.PARTICLE_FILTER.get()) {
         ResourceLocation id = ResourceLocation.tryParse(raw);
         if (id != null) {
            next.add(id);
         }
      }

      Set<String> exceptions = new HashSet<>((Collection<? extends String>)ClientWindConfig.BUILTIN_BLACKLIST_EXCEPTIONS.get());

      for (String raw : BuiltinParticleBlacklist.installedIds()) {
         if (!exceptions.contains(raw)) {
            ResourceLocation id = ResourceLocation.tryParse(raw);
            if (id != null) {
               next.add(id);
            }
         }
      }

      ids = Set.copyOf(next);
      Map<ResourceLocation, Float> nextResponses = new HashMap<>(BuiltinParticleResponseMultipliers.DEFAULTS);

      for (String raw : (List)ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.get()) {
         int eq = raw.lastIndexOf(61);
         if (eq > 0 && eq < raw.length() - 1) {
            ResourceLocation id = ResourceLocation.tryParse(raw.substring(0, eq).trim());
            if (id != null) {
               try {
                  float multiplier = Float.parseFloat(raw.substring(eq + 1).trim());
                  if (Float.isFinite(multiplier)) {
                     nextResponses.put(id, Mth.clamp(multiplier, 0.0F, 10.0F));
                  }
               } catch (NumberFormatException var7) {
               }
            }
         }
      }

      responseMultipliers = Map.copyOf(nextResponses);
   }

   public static boolean controlsDynamicSurroundingsParticleWind() {
      return enabled && ClientWindState.hasServerState();
   }

   public static boolean allowsJneSteering(@Nullable ResourceLocation id, @Nullable Particle particle) {
      return enabled
            && JadensNetherExpansionParticleCompat.isJneAtmosphericParticle(id)
            && !BuiltinParticleClassBlacklist.contains(particle)
            && !ParticleWindApi.isRuntimeImmune(id)
            && !ParticleWindApi.isRuntimeImmune(particle)
            && !isTaggedImmune(id)
         ? passesConfiguredFilter(id)
         : false;
   }

   public static boolean allowsAtmosphericsDustSteering(@Nullable ResourceLocation id, @Nullable Particle particle) {
      return enabled
         && AtmosphericsDustCompat.isDustParticle(id)
         && !BuiltinParticleClassBlacklist.contains(particle)
         && !ParticleWindApi.isRuntimeImmune(id)
         && !ParticleWindApi.isRuntimeImmune(particle)
         && !isTaggedImmune(id)
         && passesConfiguredFilter(id);
   }

   public static boolean allowsBiomeParticleWeatherSteering(@Nullable ResourceLocation id, @Nullable Particle particle) {
      return enabled
         && biomeParticleWeatherCompat
         && ClientWindState.hasServerState()
         && !ClientWindState.dimensionWindDisabled()
         && BiomeParticleWeatherWindCompat.isWeatherParticle(id)
         && particle != null
         && !BuiltinParticleClassBlacklist.contains(particle)
         && !ParticleWindApi.isRuntimeImmune(id)
         && !ParticleWindApi.isRuntimeImmune(particle)
         && !isTaggedImmune(id)
         && passesConfiguredFilter(id);
   }

   public static boolean isScorchfulStormParticleOptions(ParticleOptions options, @Nullable ResourceLocation id) {
      return ScorchfulDustCompat.isSandstormDust(id) && options instanceof ScalableParticleOptionsBase dust && dust.getScale() >= 2.5F;
   }

   public static boolean allowsScorchfulDustSteering(@Nullable ResourceLocation id, @Nullable Particle particle) {
      return enabled
         && scorchfulDustCompat
         && ClientWindState.hasServerState()
         && !ClientWindState.dimensionWindDisabled()
         && ScorchfulDustCompat.isSandstormDust(id)
         && particle != null
         && !BuiltinParticleClassBlacklist.contains(particle)
         && !ParticleWindApi.isRuntimeImmune(id)
         && !ParticleWindApi.isRuntimeImmune(particle)
         && !isTaggedImmune(id)
         && passesConfiguredFilter(id);
   }

   public static float scorchfulDustMultiplier() {
      return scorchfulDustMultiplier;
   }

   public static float biomeParticleWeatherMultiplier() {
      return biomeParticleWeatherMultiplier;
   }

   public static float biomeParticleWeatherParticleResponse(@Nullable ResourceLocation id) {
      return customResponse(id);
   }

   public static float skylandsParticleResponse(@Nullable ResourceLocation id) {
      return customResponse(id);
   }

   public static boolean allowsBeyondWindSteering(@Nullable Particle particle) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("the_beyond", "wind");
      return enabled
         && ClientWindState.hasServerState()
         && !BuiltinParticleClassBlacklist.contains(particle)
         && !ParticleWindApi.isRuntimeImmune(id)
         && !ParticleWindApi.isRuntimeImmune(particle)
         && !isTaggedImmune(id)
         && passesConfiguredFilter(id);
   }

   public static boolean shouldAffect(@Nullable ResourceLocation id, @Nullable Particle particle) {
      if (!enabled) {
         return false;
      } else if (particle instanceof WindParticleAccess access && access.livingwind$isSkylandsSourceAnchored()) {
         return false;
      } else {
         if (BiomeParticleWeatherWindCompat.isWeatherParticle(id)) {
            return false;
         }

         if (ScorchfulDustCompat.isSandstormDust(id)) {
            return false;
         }

         if (id != null && "the_beyond".equals(id.getNamespace()) && "wind".equals(id.getPath())) {
            return false;
         }

         if (JadensNetherExpansionParticleCompat.isJneAtmosphericParticle(id)) {
            return false;
         }

         if (AtmosphericsDustCompat.isDustParticle(id)) {
            return false;
         }

         if (BuiltinParticleClassBlacklist.contains(particle)) {
            return false;
         }

         if (particle != null && particle.getClass().getName().equals("com.leonardoinc22.shortgrass.client.render.GrassBladeParticle")) {
            return false;
         }

         if (particle != null && particle.getClass().getName().startsWith("pigcart.particlerain.particle.")) {
            return false;
         }

         if (id == null && particle instanceof TerrainParticle) {
            id = VANILLA_BLOCK_FRAGMENT_ID;
         }

         if (ParticleWindApi.isRuntimeImmune(id) || ParticleWindApi.isRuntimeImmune(particle) || isTaggedImmune(id)) {
            return false;
         } else if (isAtmosphericsStreak(id)) {
            return false;
         } else {
            return !WIND_STREAK_ID.equals(id)
                  && !AMBIENT_PIXEL_ID.equals(id)
                  && !WIND_LEAF_ID.equals(id)
                  && !WIND_NEEDLES_ID.equals(id)
                  && !WIND_GRASS_ID.equals(id)
                  && !WIND_PETAL_ID.equals(id)
                  && !usesPrettyRainVelocityCompat(id)
                  && !usesPrettyRainDirectionOnlyCompat(id)
               ? passesConfiguredFilter(id)
               : false;
         }
      }
   }

   public static boolean isAtmosphericsStreak(@Nullable ResourceLocation id) {
      return ATMOSPHERICS_STREAK_ID.equals(id) || ATMOSPHERICS_STRONG_STREAK_ID.equals(id);
   }

   public static boolean usesAtmosphericsStreakCompat(@Nullable ResourceLocation id) {
      return enabled && isAtmosphericsStreak(id) && passesConfiguredFilter(id);
   }

   public static boolean usesPrettyRainVelocityCompat(@Nullable ResourceLocation id) {
      return enabled && prettyRainCompat && id != null && passesConfiguredFilter(id)
         ? PRETTY_RAIN_RAIN_ID.equals(id) || PRETTY_RAIN_DUST_ID.equals(id) || PRETTY_RAIN_DUST_MOTE_ID.equals(id)
         : false;
   }

   public static boolean usesLegacyParticleRainSnowCompat(@Nullable ResourceLocation id, @Nullable Particle particle) {
      return enabled
         && particleRainCompat
         && ClientWindState.hasServerState()
         && !ClientWindState.dimensionWindDisabled()
         && id != null
         && "particlerain".equals(id.getNamespace())
         && "snow".equals(id.getPath())
         && particle != null
         && "pigcart.particlerain.particle.SnowParticle".equals(particle.getClass().getName())
         && !BuiltinParticleClassBlacklist.contains(particle)
         && !ParticleWindApi.isRuntimeImmune(id)
         && !ParticleWindApi.isRuntimeImmune(particle)
         && !isTaggedImmune(id)
         && passesConfiguredFilter(id);
   }

   public static double legacyParticleRainSnowVelocityX(double x, double y, double z) {
      float strength = ClientWindState.strengthAt(x, y, z);
      float exposure = ParticleWaterProtection.isSubmerged(x, y, z) ? 0.0F : WindShelter.weatherExposureAt(x, y, z);
      double drift = WindMath.windX(strength, ClientWindState.directionDegrees()) * 0.15 * particleRainWindMultiplier * exposure;
      return cardinalSafe(drift, ClientWindState.directionDegrees(), true);
   }

   public static double legacyParticleRainSnowVelocityZ(double x, double y, double z) {
      float strength = ClientWindState.strengthAt(x, y, z);
      float exposure = ParticleWaterProtection.isSubmerged(x, y, z) ? 0.0F : WindShelter.weatherExposureAt(x, y, z);
      double drift = WindMath.windZ(strength, ClientWindState.directionDegrees()) * 0.15 * particleRainWindMultiplier * exposure;
      return cardinalSafe(drift, ClientWindState.directionDegrees(), false);
   }

   public static boolean isPrettyRainSand(@Nullable ResourceLocation id) {
      return PRETTY_RAIN_DUST_ID.equals(id) || PRETTY_RAIN_DUST_MOTE_ID.equals(id);
   }

   public static boolean usesPrettyRainDirectionOnlyCompat(@Nullable ResourceLocation id) {
      return enabled && prettyRainCompat && id != null && passesConfiguredFilter(id) ? PRETTY_RAIN_SHRUB_ID.equals(id) : false;
   }

   public static void orientPrettyRainDirectionOnly(WindParticleAccess access) {
      if (!ParticleWaterProtection.isSubmerged(access.livingwind$getPositionX(), access.livingwind$getPositionY(), access.livingwind$getPositionZ())
         && !(WindShelter.weatherExposureAt(access.livingwind$getPositionX(), access.livingwind$getPositionY(), access.livingwind$getPositionZ()) <= 0.01F)) {
         double originalX = access.livingwind$getVelocityX();
         double originalZ = access.livingwind$getVelocityZ();
         double speed = Math.hypot(originalX, originalZ);
         if (!(speed < 1.0E-7)) {
            double radians = Math.toRadians(ClientWindState.directionDegrees());
            double x = -Math.sin(radians) * speed;
            double z = Math.cos(radians) * speed;
            double minComponent = Math.min(1.0E-4, speed * 0.001);
            if (Math.abs(x) < minComponent) {
               x = Math.copySign(minComponent, x == 0.0 ? 1.0 : x);
            }

            if (Math.abs(z) < minComponent) {
               z = Math.copySign(minComponent, z == 0.0 ? 1.0 : z);
            }

            double adjusted = Math.hypot(x, z);
            if (adjusted > 1.0E-7) {
               double scale = speed / adjusted;
               x *= scale;
               z *= scale;
            }

            access.livingwind$setHorizontalVelocity(x, z);
         }
      }
   }

   private static boolean isTaggedImmune(@Nullable ResourceLocation id) {
      if (id == null) {
         return false;
      }

      ParticleType<?> type = (ParticleType<?>)BuiltInRegistries.PARTICLE_TYPE.get(id);
      return type != null && BuiltInRegistries.PARTICLE_TYPE.wrapAsHolder(type).is(WIND_IMMUNE_TAG);
   }

   private static boolean passesConfiguredFilter(@Nullable ResourceLocation id) {
      return id == null || !ids.contains(id);
   }

   public static float ambientWindResponseMultiplier() {
      return 3.0F * ambientWindResponseScale;
   }

   public static float ambientWindResponseScale() {
      return ambientWindResponseScale;
   }

   public static float ambientLiftMultiplier() {
      return ambientLiftMultiplier;
   }

   public static float ambientSwayMultiplier() {
      return ambientSwayMultiplier;
   }

   public static boolean drivesOfficialParticleRain() {
      return enabled && particleRainCompat && ClientWindState.hasServerState();
   }

   public static Vector3f officialParticleRainWind(double x, double y, double z) {
      if (ParticleWaterProtection.isSubmerged(x, y, z)) {
         return new Vector3f();
      }

      float exposure = WindShelter.weatherExposureAt(x, y, z);
      float scale = 0.03F * (particleRainWindMultiplier / 0.55F) * exposure;
      return new Vector3f(ClientWindState.altitudeWindX() * scale, 0.0F, ClientWindState.altitudeWindZ() * scale);
   }

   public static double prettyRainVelocityX(double x, double y, double z) {
      float exposure = WindShelter.weatherExposureAt(x, y, z);
      return exposure <= 0.0F
         ? 0.0
         : cardinalSafe(ClientWindState.altitudeWindX() * exposure * prettyRainWindMultiplier, ClientWindState.directionDegrees(), true);
   }

   public static double prettyRainVelocityZ(double x, double y, double z) {
      float exposure = WindShelter.weatherExposureAt(x, y, z);
      return exposure <= 0.0F
         ? 0.0
         : cardinalSafe(ClientWindState.altitudeWindZ() * exposure * prettyRainWindMultiplier, ClientWindState.directionDegrees(), false);
   }

   private static double cardinalSafe(double velocity, float direction, boolean xAxis) {
      if (Math.abs(velocity) >= 1.0E-4) {
         return velocity;
      }

      double radians = Math.toRadians(direction);
      double signSource = xAxis ? -Math.sin(radians) : Math.cos(radians);
      return Math.copySign(1.0E-4, signSource == 0.0 ? 1.0 : signSource);
   }

   public static float offsetX(@Nullable ResourceLocation id, @Nullable Particle particle) {
      id = StreamsReflowingParticleIds.resolve(id, particle);
      float localStrength = particle instanceof WindParticleAccess access
         ? ClientWindState.particleStrengthAt(access.livingwind$getPositionX(), access.livingwind$getPositionZ())
         : ClientWindState.altitudeStrength();
      if (shouldAffect(id, particle) && !(localStrength < 0.001F) && !isSubmerged(particle)) {
         float localExposure = exposure(particle, id);
         return WindMath.windX(localStrength, ClientWindState.directionDegrees())
            * localExposure
            * force
            * response(id)
            * customResponse(id)
            * highWindVisualMultiplier(localStrength);
      } else {
         return 0.0F;
      }
   }

   public static float offsetZ(@Nullable ResourceLocation id, @Nullable Particle particle) {
      id = StreamsReflowingParticleIds.resolve(id, particle);
      float localStrength = particle instanceof WindParticleAccess access
         ? ClientWindState.particleStrengthAt(access.livingwind$getPositionX(), access.livingwind$getPositionZ())
         : ClientWindState.altitudeStrength();
      return shouldAffect(id, particle) && !(localStrength < 0.001F) && !isSubmerged(particle)
         ? WindMath.windZ(localStrength, ClientWindState.directionDegrees())
            * exposure(particle, id)
            * force
            * response(id)
            * customResponse(id)
            * highWindVisualMultiplier(localStrength)
         : 0.0F;
   }

   private static boolean isSubmerged(@Nullable Particle particle) {
      return particle instanceof WindParticleAccess access
         ? ParticleWaterProtection.isSubmerged(access.livingwind$getPositionX(), access.livingwind$getPositionY(), access.livingwind$getPositionZ())
         : false;
   }

   private static float exposure(@Nullable Particle particle, @Nullable ResourceLocation id) {
      if (particle instanceof WindParticleAccess access) {
         double x = access.livingwind$getPositionX();
         double y = access.livingwind$getPositionY();
         double z = access.livingwind$getPositionZ();
         int now = WindShelter.shelterTick();
         float memo = access.livingwind$cachedExposure(now, x, y, z);
         if (!Float.isNaN(memo)) {
            return memo;
         }

         float measured = WindShelter.trackedParticleExposureAt(x, y, z);
         int bx = Mth.floor(x);
         int by = Mth.floor(y);
         int bz = Mth.floor(z);
         if (measured >= 0.0F && measured < 0.2F) {
            access.livingwind$rememberSheltered(now, bx, by, bz);
         }

         float effective = ParticleShelterContinuity.resolve(
            measured,
            now,
            access.livingwind$getLastShelteredTick(),
            bx,
            by,
            bz,
            access.livingwind$getLastShelteredX(),
            access.livingwind$getLastShelteredY(),
            access.livingwind$getLastShelteredZ()
         );
         float visualExposure = access.livingwind$easeExposure(effective, now);
         access.livingwind$storeExposure(now, x, y, z, visualExposure);
         return visualExposure;
      } else {
         return 1.0F;
      }
   }

   private static float highWindVisualMultiplier(float localStrength) {
      float strength = Mth.clamp(localStrength, 0.0F, 1.6F);
      return (0.55F + strength * 0.95F) * WindMath.visualDriftBoost(localStrength);
   }

   private static float response(@Nullable ResourceLocation id) {
      if (id == null) {
         return 0.7F;
      } else {
         String p = id.getPath();
         if (p.contains("smoke") || p.contains("ash") || p.contains("spore") || p.contains("flame") || p.contains("snow") || p.contains("cherry")) {
            return 1.25F;
         } else {
            return !p.equals("block") && !p.contains("dust") && !p.contains("falling") ? 0.7F : 0.95F;
         }
      }
   }

   private static float customResponse(@Nullable ResourceLocation id) {
      return id == null ? 1.0F : responseMultipliers.getOrDefault(id, 1.0F);
   }

   public static boolean shouldSpawnParticularLeaves() {
      return fallingLeavesSource != ClientWindConfig.FallingLeavesSource.LIVING_WIND;
   }

   public static boolean isFallingLeavesPlusParticle(@Nullable ResourceLocation id) {
      if (id != null && "fallingleavesplus".equals(id.getNamespace())) {
         return switch (id.getPath()) {
            case "falling_leaves", "terrain_leaves", "falling_snowflake" -> true;
            default -> false;
         };
      } else {
         return false;
      }
   }

   public static boolean shouldSpawnFallingLeavesPlusLeaves() {
      return !fallingLeavesPlusInstalled || fallingLeavesPlusSource != ClientWindConfig.FallingLeavesPlusSource.LIVING_WIND;
   }

   public static boolean controlsFallingLeavesPlusWind(@Nullable ResourceLocation id, @Nullable Particle particle) {
      return fallingLeavesPlusWindCompat
         && ClientWindState.hasServerState()
         && !ClientWindState.dimensionWindDisabled()
         && isFallingLeavesPlusParticle(id)
         && shouldAffect(id, particle);
   }

   public static boolean shouldSpawnEclipticLeaves() {
      return eclipticLeavesSource != ClientWindConfig.EclipticLeavesSource.LIVING_WIND;
   }

   public static boolean shouldSpawnNativeLeaves() {
      boolean particularAllowsNative = fallingLeavesSource != ClientWindConfig.FallingLeavesSource.PARTICULAR || !particularInstalled;
      boolean eclipticAllowsNative = eclipticLeavesSource != ClientWindConfig.EclipticLeavesSource.ECLIPTIC_SEASONS || !eclipticLeavesInstalled;
      boolean fallingLeavesPlusAllowsNative = fallingLeavesPlusSource != ClientWindConfig.FallingLeavesPlusSource.FALLING_LEAVES_PLUS
         || !fallingLeavesPlusInstalled;
      return particularAllowsNative && eclipticAllowsNative && fallingLeavesPlusAllowsNative;
   }

   public static boolean isParticularLeaf(@Nullable ResourceLocation id) {
      return id != null && "particular".equals(id.getNamespace()) && id.getPath().endsWith("_leaf");
   }

   public static float particularLeafSpawnMultiplier(@Nullable ResourceLocation id) {
      return !isParticularLeaf(id) ? 1.0F : particularLeafSpawnMultiplier();
   }

   public static float particularLeafSpawnMultiplier() {
      if (!shouldSpawnParticularLeaves()) {
         return 0.0F;
      } else if (particularLeavesCompat && ClientWindState.hasServerState()) {
         float full = Math.max(0.1F, particularLeafFullWind);
         float normalized = Mth.clamp(ClientWindState.altitudeStrength() / full, 0.0F, 1.0F);
         float curved = (float)Math.pow(normalized, 1.35);
         float min = Math.max(0.0F, particularLeafMinDensity);
         float max = Math.max(min, particularLeafMaxDensity);
         return Mth.lerp(curved, min, max);
      } else {
         return 1.0F;
      }
   }
}

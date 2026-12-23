package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FluidState;

public final class WindAudioManager {
   private static final int CROSSFADE_TICKS = 50;
   private static final int PLAYBACK_CHECK_INTERVAL_TICKS = 40;
   private static final int PLAYBACK_START_GRACE_TICKS = 20;
   private static final double FLUID_SURFACE_EPSILON = 1.0E-5;
   private static final float INTERNAL_VOLUME_SCALE = 11.34F;
   private static final float SOUND_STRENGTH_MULTIPLIER = 0.5F;
   private static final Random RANDOM = new Random();
   private static final EnumMap<WindAudioManager.Bed, WindAudioManager.Track> TRACKS = new EnumMap<>(WindAudioManager.Bed.class);
   private static final int[] ACCENT_LAST = new int[]{-1, -1, -1, -1};
   private static final List<WindSoundInstance> liveAccents = new ArrayList<>();
   private static long tickCount;
   private static long nextGustTick;
   private static long nextLeavesTick;
   private static long nextMountainGustTick;
   private static long nextForestAccentTick;
   private static float previousGust;
   private static float audioExposure = 1.0F;
   private static boolean audioExposureInitialized;
   private static WindAudioManager.Environment environment = WindAudioManager.Environment.NONE;
   private static boolean nearbyLeaves;
   private static boolean stormy;
   private static BlockPos leafSoundPosition;
   private static Level previousLevel;
   private static boolean fluidAudioMuted;
   private static final float DIRECTIONAL_MAX_GAIN = 0.85F;

   private WindAudioManager() {
   }

   public static void reset() {
      Minecraft mc = Minecraft.getInstance();

      for (WindAudioManager.Track track : TRACKS.values()) {
         if (track.current != null) {
            track.current.stopImmediately();
            mc.getSoundManager().stop(track.current);
         }

         if (track.next != null) {
            track.next.stopImmediately();
            mc.getSoundManager().stop(track.next);
         }

         track.current = track.next = null;
         track.lastIndex = -1;
         track.lastEvent = null;
         track.targetGain = 0.0F;
      }

      for (WindSoundInstance accent : liveAccents) {
         accent.stopImmediately();
         mc.getSoundManager().stop(accent);
      }

      liveAccents.clear();
      previousLevel = null;
      fluidAudioMuted = false;
      nextForestAccentTick = 0L;
      nextMountainGustTick = 0L;
      nextLeavesTick = 0L;
      nextGustTick = 0L;
      tickCount = 0L;
      previousGust = 0.0F;
      audioExposure = 1.0F;
      audioExposureInitialized = false;
      Arrays.fill(ACCENT_LAST, -1);
      nearbyLeaves = false;
      stormy = false;
      leafSoundPosition = null;
      environment = WindAudioManager.Environment.NONE;
   }

   private static boolean areEyesInFluid(ClientLevel level, Player player) {
      double eyeY = player.getEyeY();
      BlockPos eyePos = BlockPos.containing(player.getX(), eyeY, player.getZ());
      FluidState fluid = level.getFluidState(eyePos);
      return !fluid.isEmpty() && eyeY < eyePos.getY() + fluid.getHeight(level, eyePos) - 1.0E-5;
   }

   private static void setFluidAudioMuted(boolean muted) {
      if (fluidAudioMuted != muted) {
         fluidAudioMuted = muted;

         for (WindAudioManager.Track track : TRACKS.values()) {
            if (track.current != null) {
               track.current.setFluidMuted(muted);
            }

            if (track.next != null) {
               track.next.setFluidMuted(muted);
            }
         }

         for (WindSoundInstance accent : liveAccents) {
            accent.setFluidMuted(muted);
         }
      }
   }

   public static void tick(ClientLevel level, Player player) {
      if (previousLevel != level) {
         reset();
         previousLevel = level;
      }

      setFluidAudioMuted(areEyesInFluid(level, player));
      tickCount++;
      liveAccents.removeIf(AbstractTickableSoundInstance::isStopped);
      float direction = ClientWindState.directionDegrees();

      for (WindAudioManager.Track track : TRACKS.values()) {
         if (track.current != null) {
            track.current.updateWindPosition(player.getX(), player.getEyeY(), player.getZ(), direction);
         }

         if (track.next != null) {
            track.next.updateWindPosition(player.getX(), player.getEyeY(), player.getZ(), direction);
         }
      }

      for (WindSoundInstance sound : liveAccents) {
         sound.updateWindPosition(player.getX(), player.getEyeY(), player.getZ(), direction);
      }

      if (tickCount % 40L == 0L) {
         reconcilePlayback(Minecraft.getInstance());
      }

      boolean playOwn = (Boolean)ClientWindConfig.WIND_AUDIO_ENABLED.get()
         && ClientWindConfig.WIND_AUDIO_MODE.get() != ClientWindConfig.WindAudioMode.AMBIENT_SOUNDS
         && ClientWindConfig.DYNAMIC_SURROUNDINGS_WIND_MODE.get() != ClientWindConfig.DynamicSurroundingsWindMode.DYNAMIC_SURROUNDINGS
         && ClientWindConfig.AMBI_WIND_MODE.get() != ClientWindConfig.AmbiWindMode.AMBI
         && ClientWindState.hasServerState();
      float targetExposure = Mth.clamp(ClientWindState.exposure(), 0.0F, 1.0F);
      if (!audioExposureInitialized) {
         audioExposure = targetExposure;
         audioExposureInitialized = true;
      } else {
         audioExposure = Mth.lerp(0.12F, audioExposure, targetExposure);
      }

      float indoorVolume = Mth.lerp(1.0F - audioExposure, ((Double)ClientWindConfig.INDOOR_AUDIO_ATTENUATION.get()).floatValue(), 1.0F);
      float wind = Mth.clamp(ClientWindState.altitudeStrength() * audioExposure, 0.0F, 3.0F);
      float soundWind = soundIntensityFor(wind);
      float rawMaster = playOwn ? ((Double)ClientWindConfig.WIND_AUDIO_VOLUME.get()).floatValue() * 11.34F * windVolumeCurve(wind) : 0.0F;
      ClientWindConfig.WindAudioDebugMode audioTestMode = (ClientWindConfig.WindAudioDebugMode)ClientWindConfig.WIND_AUDIO_DEBUG_MODE.get();
      float master = rawMaster * indoorVolume;
      float stereoMaster = audioTestMode == ClientWindConfig.WindAudioDebugMode.DIRECTIONAL_ONLY ? 0.0F : master;

      for (WindSoundInstance accent : liveAccents) {
         accent.setShelterMultiplier(indoorVolume);
      }

      boolean environmentalEnabled = playOwn && (Boolean)ClientWindConfig.WIND_AUDIO_ENVIRONMENTAL.get();
      if (!environmentalEnabled) {
         environment = WindAudioManager.Environment.NONE;
         nearbyLeaves = false;
         leafSoundPosition = null;
      } else if (tickCount % 40L == 1L) {
         scanEnvironment(level, player);
      }

      boolean nether = level.dimension() == Level.NETHER;
      boolean overworld = level.dimension() == Level.OVERWORLD;
      stormy = overworld && (level.isRaining() || level.isThundering());
      float active = wind < 0.07F ? 0.0F : Mth.clamp((wind - 0.07F) / 0.22F, 0.0F, 1.0F);
      float gust = ClientWindState.gustStrength();
      float gentle = stereoMaster * active * (1.0F - smooth(0.38F, 0.95F, soundWind)) * 0.3F;
      float strongBlend = strongBlendFor(soundWind);
      float moderate = stereoMaster * active * smooth(0.3F, 0.7F, soundWind) * (1.0F - smooth(1.05F, 1.44F, soundWind)) * (1.0F - 0.62F * strongBlend) * 0.31F;
      float strongBase = stereoMaster * active * strongBlend * 0.34F;
      float extremeBlend = smooth(1.2F, 1.6F, soundWind);
      float strongBudget = Math.min(strongBase, 3.25F);
      float strong = strongBudget * (1.0F - 0.78F * extremeBlend);
      float extreme = strongBudget * 0.78F * extremeBlend;
      float netherGain = stereoMaster * active * (0.18F + 0.19F * smooth(0.28F, 1.3F, soundWind));
      update(WindAudioManager.Bed.GENTLE, nether ? 0.0F : gentle);
      update(WindAudioManager.Bed.MODERATE, nether ? 0.0F : moderate);
      update(WindAudioManager.Bed.STRONG, nether ? 0.0F : strong);
      update(WindAudioManager.Bed.EXTREME, nether ? 0.0F : extreme);
      update(WindAudioManager.Bed.NETHER, nether ? netherGain : 0.0F);
      boolean directionalEnabled = isDirectionalAudioEnabled();
      if (audioTestMode == ClientWindConfig.WindAudioDebugMode.STEREO_ONLY) {
         directionalEnabled = false;
      }

      float spatialPreference = directionalEnabled ? ((Double)ClientWindConfig.WIND_AUDIO_DIRECTIONAL_VOLUME.get()).floatValue() : 0.0F;
      float spatialGain = directionalGainFor(rawMaster, active, soundWind, indoorVolume, spatialPreference);
      update(WindAudioManager.Bed.DIRECTIONAL, overworld ? spatialGain : 0.0F);
      update(WindAudioManager.Bed.NETHER_DIRECTIONAL, nether ? spatialGain * 0.75F : 0.0F);
      boolean envAllowed = overworld && environmentalEnabled && stereoMaster > 0.0F;
      boolean oneShotAccentsAllowed = envAllowed && audioTestMode == ClientWindConfig.WindAudioDebugMode.NORMAL;
      float envGain = stereoMaster * active * smooth(0.2F, 1.05F, soundWind) * 0.14F;
      update(WindAudioManager.Bed.MOUNTAIN, envAllowed && environment == WindAudioManager.Environment.MOUNTAIN ? envGain : 0.0F);
      update(WindAudioManager.Bed.SNOWY, envAllowed && environment == WindAudioManager.Environment.SNOWY ? envGain : 0.0F);
      update(WindAudioManager.Bed.DESERT, envAllowed && environment == WindAudioManager.Environment.DESERT ? envGain : 0.0F);
      if (master > 0.0F
         && audioTestMode != ClientWindConfig.WindAudioDebugMode.STEREO_ONLY
         && (Boolean)ClientWindConfig.WIND_AUDIO_GUSTS.get()
         && gust > 0.075F
         && previousGust <= 0.075F
         && tickCount >= nextGustTick) {
         float gustLevel = Mth.clamp(gust * 2.1F, 0.25F, 1.0F);
         float gustWeatherScale = 0.3F + 0.7F * smooth(0.35F, 2.3F, wind);
         float gustVolume = directionalEnabled
            ? Math.min(1.15F, 0.105F * rawMaster * active * gustLevel)
               * gustWeatherScale
               * (0.45F + 0.55F * ((Double)ClientWindConfig.WIND_AUDIO_DIRECTIONAL_VOLUME.get()).floatValue())
            : 0.35F * rawMaster * active * gustLevel * gustWeatherScale;
         playAccent("gust", 11, 0, gustVolume);
         nextGustTick = tickCount + 75L;
      }

      previousGust = gust;
      if (oneShotAccentsAllowed && nearbyLeaves && wind > 0.35F && wind < 1.9F && tickCount >= nextForestAccentTick) {
         playAccent("forest", 1, 3, Math.min(0.78F, 0.05F * rawMaster * active * smooth(0.35F, 0.95F, wind)));
         nextForestAccentTick = tickCount + 520L + RANDOM.nextInt(420);
      }

      boolean forestAccentPlaying = false;

      for (WindSoundInstance accent : liveAccents) {
         if (!accent.isStopped() && accent.debugEventName().equals("wind.forest_01")) {
            forestAccentPlaying = true;
            break;
         }
      }

      if (oneShotAccentsAllowed && nearbyLeaves && !forestAccentPlaying && wind > 0.2F && tickCount >= nextLeavesTick) {
         playAccent("leaves", 7, 1, Math.min(1.45F, 0.12F * rawMaster * active * smooth(0.2F, 1.3F, wind)));
         nextLeavesTick = tickCount + 130L + RANDOM.nextInt(150);
      }

      if (oneShotAccentsAllowed && environment == WindAudioManager.Environment.MOUNTAIN && soundWind > 1.05F && tickCount >= nextMountainGustTick) {
         playAccent("mountain_gust", 2, 2, 0.11F * rawMaster * smooth(1.05F, 1.5F, soundWind));
         nextMountainGustTick = tickCount + 170L + RANDOM.nextInt(150);
      }

      if (master == 0.0F) {
         for (WindSoundInstance accent : liveAccents) {
            accent.fadeOut();
         }
      }

      applyDebugAudioIsolation(audioTestMode);
   }

   private static void applyDebugAudioIsolation(ClientWindConfig.WindAudioDebugMode mode) {
      for (Entry<WindAudioManager.Bed, WindAudioManager.Track> entry : TRACKS.entrySet()) {
         WindAudioManager.Bed bed = entry.getKey();
         boolean positional = bed == WindAudioManager.Bed.DIRECTIONAL || bed == WindAudioManager.Bed.NETHER_DIRECTIONAL;
         boolean audible = mode == ClientWindConfig.WindAudioDebugMode.NORMAL
            || mode == ClientWindConfig.WindAudioDebugMode.DIRECTIONAL_ONLY && positional
            || mode == ClientWindConfig.WindAudioDebugMode.STEREO_ONLY && !positional;
         WindAudioManager.Track track = entry.getValue();
         if (track.current != null) {
            track.current.setDebugAudible(audible);
         }

         if (track.next != null) {
            track.next.setDebugAudible(audible);
         }
      }

      for (WindSoundInstance accent : liveAccents) {
         boolean audible = mode == ClientWindConfig.WindAudioDebugMode.NORMAL
            || mode == ClientWindConfig.WindAudioDebugMode.DIRECTIONAL_ONLY && accent.isDirectionalWind();
         accent.setDebugAudible(audible);
      }
   }

   private static void reconcilePlayback(Minecraft mc) {
      if (!(mc.options.getSoundSourceVolume(SoundSource.MASTER) <= 0.0F) && !(mc.options.getSoundSourceVolume(SoundSource.AMBIENT) <= 0.0F)) {
         SoundManager manager = mc.getSoundManager();

         for (WindAudioManager.Track track : TRACKS.values()) {
            if (playbackLost(track.current, manager)) {
               track.current = null;
            }

            if (playbackLost(track.next, manager)) {
               track.next = null;
            }

            if (track.current == null && track.next != null) {
               track.current = track.next;
               track.next = null;
            }
         }

         liveAccents.removeIf(sound -> playbackLost(sound, manager));
      }
   }

   private static boolean playbackLost(WindSoundInstance sound, SoundManager manager) {
      return sound != null && !sound.isStopped() && tickCount - sound.playbackStartTick() >= 20L && !manager.isActive(sound);
   }

   private static float strongBlendFor(float soundWind) {
      return smooth(0.64F, 1.16F, soundWind);
   }

   private static float directionalGainFor(float rawMaster, float active, float soundWind, float indoorVolume, float spatialPreference) {
      float base = Math.min(0.85F, rawMaster * active * (0.06F + 0.018F * smooth(0.55F, 1.2F, soundWind)));
      return base * indoorVolume * spatialPreference * smooth(0.08F, 0.4F, soundWind);
   }

   private static float soundIntensityFor(float physicalStrength) {
      return Mth.clamp(physicalStrength * 0.5F, 0.0F, 3.0F);
   }

   private static float windVolumeCurve(float strength) {
      if (strength <= 0.3F) {
         return Mth.lerp(smooth(0.07F, 0.3F, strength), 0.1F, 0.31F);
      } else if (strength <= 0.75F) {
         return Mth.lerp(smooth(0.3F, 0.75F, strength), 0.31F, 0.57F);
      } else if (strength <= 1.5F) {
         return Mth.lerp(smooth(0.75F, 1.5F, strength), 0.57F, 0.73F);
      } else {
         return strength <= 2.5F ? Mth.lerp(smooth(1.5F, 2.5F, strength), 0.73F, 0.93F) : Mth.lerp(smooth(2.5F, 3.0F, strength), 0.93F, 1.04F);
      }
   }

   private static float smooth(float low, float high, float value) {
      float t = Mth.clamp((value - low) / (high - low), 0.0F, 1.0F);
      return t * t * (3.0F - 2.0F * t);
   }

   private static void scanEnvironment(ClientLevel level, Player player) {
      environment = WindAudioManager.Environment.NONE;
      nearbyLeaves = false;
      leafSoundPosition = null;
      if (level.dimension() == Level.OVERWORLD) {
         BlockPos at = player.blockPosition();
         Biome biome = (Biome)level.getBiome(at).value();
         ResourceLocation id = level.registryAccess().registryOrThrow(Registries.BIOME).getKey(biome);
         String path = id == null ? "" : id.getPath();
         boolean desert = containsAny(path, "desert", "badlands", "mesa", "dunes");
         boolean ocean = containsAny(path, "ocean", "beach", "shore", "coast");
         boolean snow = biome.getBaseTemperature() < 0.15F || containsAny(path, "snow", "frozen", "ice_spikes");
         if (desert) {
            environment = WindAudioManager.Environment.DESERT;
         } else if (ocean) {
            environment = WindAudioManager.Environment.OCEAN;
         } else if (snow) {
            environment = WindAudioManager.Environment.SNOWY;
         } else if (at.getY() >= 152 && ClientWindState.exposure() > 0.4F) {
            environment = WindAudioManager.Environment.MOUNTAIN;
         }

         for (int i = 0; i < 24; i++) {
            BlockPos sampled = at.offset(RANDOM.nextInt(15) - 7, RANDOM.nextInt(11) - 4, RANDOM.nextInt(15) - 7);
            if (level.hasChunkAt(sampled) && level.getBlockState(sampled).is(WindBlockTags.LEAF_EMITTERS)) {
               nearbyLeaves = true;
               leafSoundPosition = sampled.immutable();
               break;
            }
         }
      }
   }

   private static boolean containsAny(String value, String... needles) {
      for (String needle : needles) {
         if (value.contains(needle)) {
            return true;
         }
      }

      return false;
   }

   private static void playAccent(String type, int count, int previousSlot, float volume) {
      if (!(volume < 0.012F)) {
         int selection = select(count, ACCENT_LAST[previousSlot]);
         ACCENT_LAST[previousSlot] = selection;
         String event = "wind." + type + "_" + String.format(Locale.ROOT, "%02d", selection + 1);
         float seconds;
         if (type.equals("leaves")) {
            seconds = 6.08F;
         } else if (type.equals("forest")) {
            seconds = 12.08F;
         } else if (type.equals("gust")) {
            seconds = selection < 7 ? 4.0F : 6.08F;
         } else {
            seconds = selection == 0 ? 6.08F : 11.88F;
         }

         WindSoundInstance sound = new WindSoundInstance(event, pitch(), seconds, 12, tickCount);
         if (type.equals("leaves") && leafSoundPosition != null) {
            sound.positionAt(leafSoundPosition);
         } else if (type.equals("gust") && isDirectionalAudioEnabled()) {
            sound.enableDirectionalWind(true);
            Player player = Minecraft.getInstance().player;
            if (player != null) {
               sound.updateWindPosition(player.getX(), player.getEyeY(), player.getZ(), ClientWindState.directionDegrees());
            }
         }

         sound.setGain(volume);
         float indoorVolume = Mth.lerp(1.0F - audioExposure, ((Double)ClientWindConfig.INDOOR_AUDIO_ATTENUATION.get()).floatValue(), 1.0F);
         sound.setShelterMultiplier(indoorVolume);
         sound.setFluidMuted(fluidAudioMuted);
         Minecraft.getInstance().getSoundManager().play(sound);
         liveAccents.add(sound);
      }
   }

   private static void update(WindAudioManager.Bed bed, float target) {
      WindAudioManager.Track t = TRACKS.get(bed);
      t.targetGain = target;
      if (t.current != null && t.current.isStopped()) {
         t.current = t.next;
         t.next = null;
      }

      if (t.next != null && t.next.isStopped()) {
         t.next = null;
      }

      if (target < 0.007F) {
         if (t.current != null) {
            t.current.fadeOut();
         }

         if (t.next != null) {
            t.next.fadeOut();
         }
      } else {
         if (t.current != null) {
            t.current.cancelFadeOut();
         }

         if (t.next != null) {
            t.next.cancelFadeOut();
         }

         if (t.current == null) {
            t.current = start(bed, t);
            t.next = null;
         }

         t.current.setGain(target);
         if (t.next == null && t.current.remainingTicks() <= 53) {
            t.next = start(bed, t);
         }

         if (t.next != null) {
            t.next.setGain(target);
         }
      }
   }

   private static WindSoundInstance start(WindAudioManager.Bed bed, WindAudioManager.Track track) {
      int next = bed == WindAudioManager.Bed.NETHER
         ? selectNether(track.lastIndex, soundIntensityFor(ClientWindState.localStrength()))
         : (
            bed == WindAudioManager.Bed.DIRECTIONAL
               ? selectDirectional(track.lastIndex, soundIntensityFor(ClientWindState.localStrength()))
               : select(bed.variants, track.lastIndex)
         );
      float seconds = bed.secondsFor(next);
      track.lastIndex = next;
      String event = bed.event(next);
      track.lastEvent = event;
      WindSoundInstance sound = new WindSoundInstance(event, pitch(), seconds, 50, tickCount);
      if (bed == WindAudioManager.Bed.DIRECTIONAL || bed == WindAudioManager.Bed.NETHER_DIRECTIONAL) {
         sound.enableDirectionalWind(false);
         Player player = Minecraft.getInstance().player;
         if (player != null) {
            sound.updateWindPosition(player.getX(), player.getEyeY(), player.getZ(), ClientWindState.directionDegrees());
         }
      }

      sound.setFluidMuted(fluidAudioMuted);
      Minecraft.getInstance().getSoundManager().play(sound);
      return sound;
   }

   private static boolean isDirectionalAudioEnabled() {
      return (
            (Boolean)ClientWindConfig.WIND_AUDIO_DIRECTIONAL_ENABLED.get()
               || ClientWindConfig.WIND_AUDIO_DEBUG_MODE.get() == ClientWindConfig.WindAudioDebugMode.DIRECTIONAL_ONLY
         )
         && ((Double)ClientWindConfig.WIND_AUDIO_DIRECTIONAL_VOLUME.get()).floatValue() > 0.001F;
   }

   private static int selectDirectional(int previous, float wind) {
      int[] variants;
      if (wind < 0.52F) {
         variants = new int[]{0, 1, 2, 3, 4};
      } else if (wind < 1.35F) {
         variants = new int[]{5, 6, 7};
      } else {
         variants = new int[]{8, 9, 10};
      }

      int selected = variants[RANDOM.nextInt(variants.length)];
      if (selected == previous && variants.length > 1) {
         for (int i = 0; i < variants.length; i++) {
            if (variants[i] == previous) {
               selected = variants[(i + 1 + RANDOM.nextInt(variants.length - 1)) % variants.length];
               break;
            }
         }
      }

      return selected;
   }

   private static int selectNether(int previous, float wind) {
      int[] choices;
      if (wind < 0.5F) {
         choices = new int[]{2, 3, 0};
      } else if (wind < 1.25F) {
         choices = new int[]{0, 1, 4, 5};
      } else {
         choices = new int[]{1, 5, 6};
      }

      int selected = choices[RANDOM.nextInt(choices.length)];
      if (choices.length > 1 && selected == previous) {
         int offset = 1 + RANDOM.nextInt(choices.length - 1);

         for (int i = 0; i < choices.length; i++) {
            if (choices[i] == previous) {
               selected = choices[(i + offset) % choices.length];
               break;
            }
         }
      }

      return selected;
   }

   private static int select(int count, int previous) {
      int i = RANDOM.nextInt(count);
      if (count > 1 && i == previous) {
         i = (i + 1 + RANDOM.nextInt(count - 1)) % count;
      }

      return i;
   }

   private static float pitch() {
      return 0.965F + RANDOM.nextFloat() * 0.07F;
   }

   public static String debugBaseClips() {
      return debugTracks(
         WindAudioManager.Bed.GENTLE, WindAudioManager.Bed.MODERATE, WindAudioManager.Bed.STRONG, WindAudioManager.Bed.EXTREME, WindAudioManager.Bed.NETHER
      );
   }

   public static String debugEnvironmentClips() {
      String tracks = debugTracks(WindAudioManager.Bed.MOUNTAIN, WindAudioManager.Bed.SNOWY, WindAudioManager.Bed.DESERT);
      String leaves = debugAccent("wind.leaves_");
      String forest = debugAccent("wind.forest_");
      String directional = debugTracks(WindAudioManager.Bed.DIRECTIONAL, WindAudioManager.Bed.NETHER_DIRECTIONAL);
      String audible = joinNonEmpty(joinNonEmpty(joinNonEmpty(tracks, directional), leaves), forest);
      return environment.name() + (audible.isEmpty() ? " / —" : " / " + audible);
   }

   public static String debugGustClip() {
      String normal = debugAccent("wind.gust_");
      String mountain = debugAccent("wind.mountain_gust_");
      String both = joinNonEmpty(normal, mountain);
      return both.isEmpty() ? "—" : both;
   }

   public static float debugDirectionalGain() {
      return Math.max(TRACKS.get(WindAudioManager.Bed.DIRECTIONAL).targetGain, TRACKS.get(WindAudioManager.Bed.NETHER_DIRECTIONAL).targetGain);
   }

   public static float debugBaseGain() {
      WindAudioManager.Track best = dominantBaseTrack();
      return best == null ? 0.0F : best.targetGain;
   }

   public static float debugBasePitch() {
      WindAudioManager.Track best = dominantBaseTrack();
      return best != null && best.current != null ? best.current.debugPitch() : 1.0F;
   }

   private static WindAudioManager.Track dominantBaseTrack() {
      WindAudioManager.Track best = null;

      for (WindAudioManager.Bed bed : new WindAudioManager.Bed[]{
         WindAudioManager.Bed.GENTLE, WindAudioManager.Bed.MODERATE, WindAudioManager.Bed.STRONG, WindAudioManager.Bed.EXTREME, WindAudioManager.Bed.NETHER
      }) {
         WindAudioManager.Track t = TRACKS.get(bed);
         if (t.current != null && !t.current.isStopped() && (best == null || t.targetGain > best.targetGain)) {
            best = t;
         }
      }

      return best;
   }

   private static String debugTracks(WindAudioManager.Bed... beds) {
      List<String> active = new ArrayList<>();

      for (WindAudioManager.Bed bed : beds) {
         WindAudioManager.Track t = TRACKS.get(bed);
         if (!(t.targetGain < 0.007F) && t.current != null && !t.current.isStopped()) {
            String clip = shortName(t.current.debugEventName());
            if (t.next != null && !t.next.isStopped()) {
               clip = clip + " -> " + shortName(t.next.debugEventName());
            }

            active.add(clip);
         }
      }

      return active.isEmpty() ? "—" : String.join(" + ", active);
   }

   private static String debugAccent(String prefix) {
      for (int i = liveAccents.size() - 1; i >= 0; i--) {
         WindSoundInstance sound = liveAccents.get(i);
         if (!sound.isStopped() && sound.debugEventName().startsWith(prefix)) {
            return shortName(sound.debugEventName());
         }
      }

      return "";
   }

   private static String shortName(String event) {
      return event.startsWith("wind.") ? event.substring(5) : event;
   }

   private static String joinNonEmpty(String a, String b) {
      boolean ae = a == null || a.isEmpty() || a.equals("—");
      boolean be = b == null || b.isEmpty() || b.equals("—");
      if (ae && be) {
         return "";
      } else if (ae) {
         return b;
      } else {
         return be ? a : a + " + " + b;
      }
   }

   static {
      for (WindAudioManager.Bed bed : WindAudioManager.Bed.values()) {
         TRACKS.put(bed, new WindAudioManager.Track());
      }
   }

   private enum Bed {
      GENTLE("gentle", 5, 12.08F),
      MODERATE("moderate", 5, 12.08F),
      STRONG("strong", 5, 12.08F),
      EXTREME("extreme", 3, 12.08F),
      NETHER("nether", 7, 10.03F),
      MOUNTAIN("mountain", 9, 11.88F),
      SNOWY("snowy", 8, 12.08F),
      DESERT("desert", 8, 12.08F),
      DIRECTIONAL("directional", 11, 12.08F),
      NETHER_DIRECTIONAL("nether_directional", 2, 12.08F);

      final String sound;
      final int variants;
      final float seconds;

      Bed(String sound, int variants, float seconds) {
         this.sound = sound;
         this.variants = variants;
         this.seconds = seconds;
      }

      String event(int index) {
         return "wind." + this.sound + "_" + String.format(Locale.ROOT, "%02d", index + 1);
      }

      float secondsFor(int index) {
         if (this == NETHER && index >= 2) {
            return 12.08F;
         } else {
            return this == MOUNTAIN && index >= 4 ? 12.08F : this.seconds;
         }
      }
   }

   private enum Environment {
      NONE,
      MOUNTAIN,
      SNOWY,
      DESERT,
      OCEAN;
   }

   private static final class Track {
      WindSoundInstance current;
      WindSoundInstance next;
      int lastIndex = -1;
      String lastEvent;
      float targetGain;
   }
}

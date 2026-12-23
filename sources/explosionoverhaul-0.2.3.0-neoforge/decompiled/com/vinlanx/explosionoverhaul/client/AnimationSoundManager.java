package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

public class AnimationSoundManager {
   private static final RandomSource RANDOM = RandomSource.create();
   private static final List<Supplier<SoundEvent>> ANIMATION_SOUNDS = new ArrayList<>();
   private static final List<Supplier<SoundEvent>> FAR_POWER_2_SOUNDS = new ArrayList<>();
   private static final List<Supplier<SoundEvent>> FAR_POWER_3_SOUNDS = new ArrayList<>();
   private static final List<Supplier<SoundEvent>> MEDIUM_CAVE_POWER_4_SOUNDS = new ArrayList<>();
   private static final List<Supplier<SoundEvent>> SUPERFAR_POWER_4_SOUNDS = new ArrayList<>();
   private static int lastAnimationSoundIndex = -1;
   private static int lastFarPower2SoundIndex = -1;
   private static int lastFarPower3SoundIndex = -1;
   private static int lastMediumCavePower4SoundIndex = -1;
   private static int lastSuperfar4SoundIndex = -1;

   private static int getNextRandomIndex(List<?> list, int lastIndex) {
      if (list.size() <= 1) {
         return 0;
      }

      int nextIndex;
      do {
         nextIndex = RANDOM.nextInt(list.size());
      } while (nextIndex == lastIndex);

      return nextIndex;
   }

   public static void playRandomAnimationSound() {
      if (!ANIMATION_SOUNDS.isEmpty()) {
         lastAnimationSoundIndex = getNextRandomIndex(ANIMATION_SOUNDS, lastAnimationSoundIndex);
         SoundEvent sound = ANIMATION_SOUNDS.get(lastAnimationSoundIndex).get();
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
      }
   }

   public static void playRandomFarPower2Sound() {
      if (!FAR_POWER_2_SOUNDS.isEmpty()) {
         lastFarPower2SoundIndex = getNextRandomIndex(FAR_POWER_2_SOUNDS, lastFarPower2SoundIndex);
         SoundEvent sound = FAR_POWER_2_SOUNDS.get(lastFarPower2SoundIndex).get();
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
      }
   }

   public static void playRandomFarPower3Sound() {
      if (!FAR_POWER_3_SOUNDS.isEmpty()) {
         lastFarPower3SoundIndex = getNextRandomIndex(FAR_POWER_3_SOUNDS, lastFarPower3SoundIndex);
         SoundEvent sound = FAR_POWER_3_SOUNDS.get(lastFarPower3SoundIndex).get();
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
      }
   }

   public static void playRandomMediumCavePower4Sound() {
      if (!MEDIUM_CAVE_POWER_4_SOUNDS.isEmpty()) {
         lastMediumCavePower4SoundIndex = getNextRandomIndex(MEDIUM_CAVE_POWER_4_SOUNDS, lastMediumCavePower4SoundIndex);
         SoundEvent sound = MEDIUM_CAVE_POWER_4_SOUNDS.get(lastMediumCavePower4SoundIndex).get();
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
      }
   }

   public static void playRandomSuperfar4Sound() {
      if (!SUPERFAR_POWER_4_SOUNDS.isEmpty()) {
         lastSuperfar4SoundIndex = getNextRandomIndex(SUPERFAR_POWER_4_SOUNDS, lastSuperfar4SoundIndex);
         SoundEvent sound = SUPERFAR_POWER_4_SOUNDS.get(lastSuperfar4SoundIndex).get();
         Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
      }
   }

   static {
      ANIMATION_SOUNDS.add(ModSounds.EXPLODE_SUPERFAR_POWER_2_1);
      ANIMATION_SOUNDS.add(ModSounds.EXPLODE_SUPERFAR_POWER_2_2);
      ANIMATION_SOUNDS.add(ModSounds.EXPLODE_SUPERFAR_POWER_3_1);
      FAR_POWER_2_SOUNDS.add(ModSounds.EXPLODE_FAR_POWER_2_1);
      FAR_POWER_2_SOUNDS.add(ModSounds.EXPLODE_FAR_POWER_2_2);
      FAR_POWER_2_SOUNDS.add(ModSounds.EXPLODE_FAR_POWER_2_3);
      FAR_POWER_3_SOUNDS.add(ModSounds.EXPLODE_FAR_POWER_3_1);
      FAR_POWER_3_SOUNDS.add(ModSounds.EXPLODE_FAR_POWER_3_2);
      FAR_POWER_3_SOUNDS.add(ModSounds.EXPLODE_FAR_POWER_3_3);
      MEDIUM_CAVE_POWER_4_SOUNDS.add(ModSounds.EXPLODE_MEDIUM_CAVE_POWER_4_1);
      MEDIUM_CAVE_POWER_4_SOUNDS.add(ModSounds.EXPLODE_MEDIUM_CAVE_POWER_4_2);
      MEDIUM_CAVE_POWER_4_SOUNDS.add(ModSounds.EXPLODE_MEDIUM_CAVE_POWER_4_3);
      SUPERFAR_POWER_4_SOUNDS.add(ModSounds.EXPLODE_SUPERFAR_POWER_4_1);
      SUPERFAR_POWER_4_SOUNDS.add(ModSounds.EXPLODE_SUPERFAR_POWER_4_2);
      SUPERFAR_POWER_4_SOUNDS.add(ModSounds.EXPLODE_SUPERFAR_POWER_4_3);
   }
}

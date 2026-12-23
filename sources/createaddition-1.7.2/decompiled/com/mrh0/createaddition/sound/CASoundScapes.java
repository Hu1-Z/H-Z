package com.mrh0.createaddition.sound;

import com.mrh0.createaddition.CreateAddition;
import com.mrh0.createaddition.index.CASounds;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;

public class CASoundScapes {
   static final int MAX_AMBIENT_SOURCE_DISTANCE = 16;
   static final int UPDATE_INTERVAL = 5;
   static final int SOUND_VOLUME_ARG_MAX = 15;
   private static final Map<CASoundScapes.AmbienceGroup, Map<CASoundScapes.PitchGroup, Set<BlockPos>>> counter = new IdentityHashMap<>();
   private static final Map<Pair<CASoundScapes.AmbienceGroup, CASoundScapes.PitchGroup>, CASoundScape> activeSounds = new HashMap<>();

   private static CASoundScape dynamo(float pitch, CASoundScapes.AmbienceGroup group) {
      return new CASoundScape(pitch, group).continuous((SoundEvent)CASounds.ELECTRIC_MOTOR_BUZZ.get(), 0.75F, 1.0F);
   }

   private static CASoundScape tesla(float pitch, CASoundScapes.AmbienceGroup group) {
      return new CASoundScape(pitch, group).continuous((SoundEvent)CASounds.ELECTRIC_CHARGE.get(), 1.0F, 1.0F);
   }

   private static CASoundScape charge(float pitch, CASoundScapes.AmbienceGroup group) {
      return new CASoundScape(pitch, group).continuous((SoundEvent)CASounds.ELECTRIC_CHARGE.get(), 0.2F, 1.0F);
   }

   public static void play(CASoundScapes.AmbienceGroup group, BlockPos pos, float pitch) {
      if ((Boolean)AllConfigs.client().enableAmbientSounds.get()) {
         if (CASounds.ELECTRIC_MOTOR_BUZZ.isBound() && CASounds.ELECTRIC_CHARGE.isBound()) {
            if (!outOfRange(pos)) {
               addSound(group, pos, pitch);
            }
         }
      }
   }

   public static void tick() {
      if (Minecraft.getInstance().level != null) {
         activeSounds.values().forEach(CASoundScape::tick);
         if (AnimationTickHolder.getTicks() % 5 == 0) {
            boolean disable = false;

            try {
               disable = !(Boolean)AllConfigs.client().enableAmbientSounds.get();
            } catch (Exception error) {
               CreateAddition.LOGGER.error("Suppressed crash in CASoundScapes");
            }

            Iterator<Entry<Pair<CASoundScapes.AmbienceGroup, CASoundScapes.PitchGroup>, CASoundScape>> iterator = activeSounds.entrySet().iterator();

            while (iterator.hasNext()) {
               Entry<Pair<CASoundScapes.AmbienceGroup, CASoundScapes.PitchGroup>, CASoundScape> entry = iterator.next();
               Pair<CASoundScapes.AmbienceGroup, CASoundScapes.PitchGroup> key = entry.getKey();
               CASoundScape value = entry.getValue();
               if (disable || getSoundCount((CASoundScapes.AmbienceGroup)key.getFirst(), (CASoundScapes.PitchGroup)key.getSecond()) == 0) {
                  value.remove();
                  iterator.remove();
               }
            }

            counter.values().forEach(m -> m.values().forEach(Set::clear));
         }
      }
   }

   private static void addSound(CASoundScapes.AmbienceGroup group, BlockPos pos, float pitch) {
      CASoundScapes.PitchGroup groupFromPitch = getGroupFromPitch(pitch);
      Set<BlockPos> set = counter.computeIfAbsent(group, ag -> new IdentityHashMap<>()).computeIfAbsent(groupFromPitch, pg -> new HashSet<>());
      set.add(pos);
      Pair<CASoundScapes.AmbienceGroup, CASoundScapes.PitchGroup> pair = Pair.of(group, groupFromPitch);
      activeSounds.computeIfAbsent(pair, $ -> {
         CASoundScape soundScape = group.instantiate(pitch);
         soundScape.play();
         return soundScape;
      });
   }

   public static void invalidateAll() {
      counter.clear();
      activeSounds.forEach(($, sound) -> sound.remove());
      activeSounds.clear();
   }

   protected static boolean outOfRange(BlockPos pos) {
      return !getCameraPos().closerThan(pos, 16.0);
   }

   protected static BlockPos getCameraPos() {
      Entity renderViewEntity = Minecraft.getInstance().cameraEntity;
      return renderViewEntity == null ? BlockPos.ZERO : renderViewEntity.blockPosition();
   }

   public static int getSoundCount(CASoundScapes.AmbienceGroup group, CASoundScapes.PitchGroup pitchGroup) {
      return getAllLocations(group, pitchGroup).size();
   }

   public static Set<BlockPos> getAllLocations(CASoundScapes.AmbienceGroup group, CASoundScapes.PitchGroup pitchGroup) {
      return counter.getOrDefault(group, Collections.emptyMap()).getOrDefault(pitchGroup, Collections.emptySet());
   }

   public static CASoundScapes.PitchGroup getGroupFromPitch(float pitch) {
      if (pitch < 0.7) {
         return CASoundScapes.PitchGroup.VERY_LOW;
      } else if (pitch < 0.9) {
         return CASoundScapes.PitchGroup.LOW;
      } else if (pitch < 1.1) {
         return CASoundScapes.PitchGroup.NORMAL;
      } else {
         return pitch < 1.3 ? CASoundScapes.PitchGroup.HIGH : CASoundScapes.PitchGroup.VERY_HIGH;
      }
   }

   public enum AmbienceGroup {
      DYNAMO(CASoundScapes::dynamo),
      TESLA(CASoundScapes::tesla),
      CHARGE(CASoundScapes::charge);

      private final BiFunction<Float, CASoundScapes.AmbienceGroup, CASoundScape> factory;

      AmbienceGroup(BiFunction<Float, CASoundScapes.AmbienceGroup, CASoundScape> factory) {
         this.factory = factory;
      }

      CASoundScape instantiate(float pitch) {
         return this.factory.apply(pitch, this);
      }
   }

   public enum PitchGroup {
      VERY_LOW,
      LOW,
      NORMAL,
      HIGH,
      VERY_HIGH;
   }
}

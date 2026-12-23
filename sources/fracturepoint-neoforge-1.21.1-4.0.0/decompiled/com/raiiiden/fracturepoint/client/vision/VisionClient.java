package com.raiiiden.fracturepoint.client.vision;

import com.mojang.blaze3d.shaders.AbstractUniform;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.mixin.client.PostChainAccessor;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.VisionDefinition;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class VisionClient {
   private static final int RELOAD_COOLDOWN_TICKS = 10;
   private static VisionDefinition active;
   private static String loadedChain;
   private static int lastReloadTick = -10;
   private static int liveEnergy = -1;
   private static final Set<Integer> GLOWING = new HashSet<>();
   private static boolean heldForTest;

   private VisionClient() {
   }

   public static VisionDefinition active() {
      return active;
   }

   public static VisionDefinition showing() {
      Minecraft minecraft = Minecraft.getInstance();
      if (active == null || minecraft.player == null || Visor.blocksVision(minecraft.player)) {
         return null;
      } else {
         return !minecraft.options.getCameraType().isFirstPerson() && FPConfig.CLIENT_SPEC.isLoaded() && FPConfig.VISION_FIRST_PERSON_ONLY.get()
            ? null
            : active;
      }
   }

   public static boolean isShowing(VisionDefinition.EntityRendering rendering) {
      VisionDefinition showing = showing();
      return showing != null && showing.entityRendering() == rendering;
   }

   public static boolean isShowingKind(VisionDefinition.Kind kind) {
      VisionDefinition showing = showing();
      return showing != null && showing.kind() == kind;
   }

   public static boolean isOnKind(VisionDefinition.Kind kind) {
      Minecraft minecraft = Minecraft.getInstance();
      return active != null && active.kind() == kind && minecraft.player != null && !Visor.blocksVision(minecraft.player);
   }

   public static void setGlowing(int entityId, boolean on) {
      if (on) {
         GLOWING.add(entityId);
      } else {
         GLOWING.remove(entityId);
      }
   }

   public static boolean isGlowing(int entityId) {
      return GLOWING.contains(entityId);
   }

   public static int liveEnergy() {
      return liveEnergy;
   }

   public static void setLiveEnergy(int energy) {
      liveEnergy = energy;
   }

   public static void toggle() {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null) {
         if (active != null) {
            switchOff(Component.translatable("message.fracturepoint.vision.off"));
         } else {
            ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
            Component problem = problem(helmet);
            if (problem != null) {
               player.displayClientMessage(problem.copy().withStyle(ChatFormatting.RED), true);
            } else {
               GoggleDefinition goggles = GoggleMount.gogglesDefinition(helmet);
               VisionDefinition vision = PackContent.vision(goggles.vision());
               active = vision;
               FPNetwork.sendToServer(new FPNetwork.SetVision(true));
               playToggle(vision);
               String key = Visor.blocksVision(player) ? "message.fracturepoint.vision.on_up" : "message.fracturepoint.vision.on";
               player.displayClientMessage(
                  Component.translatable(key, new Object[]{vision.name()}).withStyle(style -> style.withColor(TextColor.fromRgb(vision.color()))), true
               );
            }
         }
      }
   }

   private static Component problem(ItemStack helmet) {
      if (!GoggleMount.canMount(helmet)) {
         return Component.translatable("message.fracturepoint.vision.no_helmet");
      } else {
         GoggleDefinition goggles = GoggleMount.gogglesDefinition(helmet);
         if (goggles == null) {
            return Component.translatable("message.fracturepoint.vision.no_goggles");
         } else if (PackContent.vision(goggles.vision()) == null) {
            return Component.translatable("message.fracturepoint.vision.unknown", new Object[]{goggles.vision().toString()});
         } else if (goggles.requiresBattery() && !GoggleMount.hasBattery(helmet)) {
            return Component.translatable("message.fracturepoint.vision.no_battery");
         } else {
            return !GoggleMount.isPowered(helmet) ? Component.translatable("message.fracturepoint.vision.battery_dead") : null;
         }
      }
   }

   public static void switchOff(Component message) {
      if (active != null) {
         VisionDefinition previous = active;
         active = null;
         liveEnergy = -1;
         FPNetwork.sendToServer(new FPNetwork.SetVision(false));
         playToggle(previous);
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null && message != null) {
            player.displayClientMessage(message.copy().withStyle(ChatFormatting.YELLOW), true);
         }
      }
   }

   public static void forceOff() {
      if (active != null) {
         active = null;
         liveEnergy = -1;
         LocalPlayer player = Minecraft.getInstance().player;
         if (player != null) {
            player.displayClientMessage(Component.translatable("message.fracturepoint.vision.lost").withStyle(ChatFormatting.YELLOW), true);
         }
      }
   }

   public static void reset() {
      active = null;
      loadedChain = null;
      liveEnergy = -1;
      GLOWING.clear();
   }

   private static void playToggle(VisionDefinition vision) {
      LocalPlayer player = Minecraft.getInstance().player;
      SoundEvent sound = vision.toggleSound() == null ? null : (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(vision.toggleSound());
      if (player != null && sound != null) {
         player.playSound(sound, 1.0F, 1.0F);
      }
   }

   public static void holdForTest(VisionDefinition vision) {
      active = vision;
      heldForTest = vision != null;
   }

   public static void tick() {
      LocalPlayer player = Minecraft.getInstance().player;
      if (player != null && active != null && !heldForTest) {
         ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
         GoggleDefinition goggles = GoggleMount.gogglesDefinition(helmet);
         if (goggles == null || !active.id().equals(goggles.vision())) {
            switchOff(Component.translatable("message.fracturepoint.vision.removed"));
         } else if (!GoggleMount.isPowered(helmet) && liveEnergy <= 0) {
            switchOff(Component.translatable("message.fracturepoint.vision.battery_dead"));
         }
      }
   }

   public static void process() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null && minecraft.player != null) {
         PostChain current = minecraft.gameRenderer.currentEffect();
         VisionDefinition showing = showing();
         if (showing == null) {
            if (loadedChain != null && current != null && loadedChain.equals(current.getName())) {
               minecraft.gameRenderer.shutdownEffect();
            }

            loadedChain = null;
         } else {
            String wanted = showing.postEffect().toString();
            if (current == null || !wanted.equals(current.getName()) || !wanted.equals(loadedChain)) {
               int tick = minecraft.player.tickCount;
               if (!wanted.equals(loadedChain) || tick - lastReloadTick >= 10) {
                  lastReloadTick = tick;
                  minecraft.gameRenderer.loadEffect(showing.postEffect());
                  PostChain loaded = minecraft.gameRenderer.currentEffect();
                  if (loaded == null) {
                     FracturePoint.LOGGER.error("Vision {} could not load post effect {}", showing.id(), showing.postEffect());
                     active = null;
                  } else {
                     loadedChain = loaded.getName();
                     applyUniforms(loaded, showing.uniforms());
                  }
               }
            }
         }
      }
   }

   private static void applyUniforms(PostChain chain, Map<String, float[]> uniforms) {
      for (PostPass pass : ((PostChainAccessor)chain).fracturepoint$passes()) {
         for (Entry<String, float[]> entry : uniforms.entrySet()) {
            AbstractUniform uniform = pass.getEffect().safeGetUniform(entry.getKey());
            float[] v = entry.getValue();
            switch (v.length) {
               case 1:
                  uniform.set(v[0]);
                  break;
               case 2:
                  uniform.set(v[0], v[1]);
                  break;
               case 3:
                  uniform.set(v[0], v[1], v[2]);
                  break;
               default:
                  uniform.set(v[0], v[1], v[2], v[3]);
            }
         }
      }
   }

   public static float lightFloor() {
      VisionDefinition showing = showing();
      return showing != null && showing.amplifyLight() && FPConfig.CLIENT_SPEC.isLoaded() && FPConfig.LIGHT_FLOOR.get()
         ? ((Double)FPConfig.LIGHT_FLOOR_LEVEL.get()).floatValue()
         : 0.0F;
   }
}

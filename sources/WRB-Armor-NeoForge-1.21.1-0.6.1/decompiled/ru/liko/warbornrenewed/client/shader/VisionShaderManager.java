package ru.liko.warbornrenewed.client.shader;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.registries.DeferredItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.liko.warbornrenewed.Warbornrenewed;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;
import ru.liko.warbornrenewed.content.item.BinocularItem;
import ru.liko.warbornrenewed.registry.ModItems;

@OnlyIn(Dist.CLIENT)
public final class VisionShaderManager {
   private static final Logger LOGGER = LoggerFactory.getLogger(VisionShaderManager.class);
   private static final String NVG_SHADER_ID_PREFIX = "nvg/";
   private static final String THERMAL_SHADER_ID = "thermal";
   private static final String BINOCULAR_SHADER_ID = "binocular";
   private static final ResourceLocation DEFAULT_NVG_SHADER = Warbornrenewed.id("shaders/post/pnv10t.json");
   private static final ResourceLocation THERMAL_SHADER = Warbornrenewed.id("shaders/post/thermal.json");
   private static final ResourceLocation BINOCULAR_SHADER = Warbornrenewed.id("shaders/post/binocular.json");

   private VisionShaderManager() {
   }

   public static void registerShaders() {
      VisionShaderRegistry registry = VisionShaderRegistry.getInstance();
      registerNightVisionShaders(registry);
      registerThermalShader(registry);
      registerBinocularShader(registry);
   }

   private static void registerNightVisionShaders(VisionShaderRegistry registry) {
      for (DeferredItem<? extends Item> entry : ModItems.armorPieces()) {
         Item registryItem = (Item)entry.get();
         if (registryItem instanceof WarbornArmorItem armorItem && armorItem.hasVisionCapability("nvg")) {
            ResourceLocation shaderLocation = armorItem.getNvgShader();
            if (shaderLocation == null) {
               shaderLocation = DEFAULT_NVG_SHADER;
            }

            String shaderId = "nvg/" + armorItem.getItemId();
            boolean registered = registry.registerShader(
               shaderId, shaderLocation, minecraft -> isNightVisionActive(minecraft, armorItem), VisionShaderManager::configureNightVision
            );
            if (registered) {
               LOGGER.debug("Registered NVG shader '{}' with id '{}' for helmet '{}'", new Object[]{shaderLocation, shaderId, armorItem.getItemId()});
            } else {
               LOGGER.debug("NVG shader with id '{}' was already registered", shaderId);
            }
         }
      }
   }

   private static void registerThermalShader(VisionShaderRegistry registry) {
      boolean thermalRegistered = registry.registerShader(
         "thermal", THERMAL_SHADER, VisionShaderManager::isThermalVisionActive, VisionShaderManager::configureThermalVision
      );
      if (thermalRegistered) {
         LOGGER.debug("Registered Thermal shader with id '{}'", "thermal");
      } else {
         LOGGER.debug("Thermal shader with id '{}' was already registered", "thermal");
      }
   }

   private static void registerBinocularShader(VisionShaderRegistry registry) {
      boolean binocularRegistered = registry.registerShader(
         "binocular", BINOCULAR_SHADER, VisionShaderManager::isBinocularActive, VisionShaderManager::configureBinocular
      );
      if (binocularRegistered) {
         LOGGER.debug("Registered Binocular shader with id '{}'", "binocular");
      } else {
         LOGGER.debug("Binocular shader with id '{}' was already registered", "binocular");
      }
   }

   public static void processShaders(Minecraft minecraft) {
      VisionShaderRegistry.getInstance().processShaders(minecraft);
   }

   public static void disableShader() {
      VisionShaderRegistry.getInstance().shutdown();
   }

   public static boolean isShaderActive() {
      return VisionShaderRegistry.getInstance().isShaderActive();
   }

   public static void onResourceReload() {
      VisionShaderRegistry.getInstance().onResourceReload();
   }

   public static boolean isThermalShaderActive() {
      return VisionShaderRegistry.getInstance().getCurrentActiveShaderId().filter("thermal"::equals).isPresent();
   }

   private static boolean isNightVisionActive(Minecraft minecraft, WarbornArmorItem targetHelmet) {
      if (minecraft != null && minecraft.player != null) {
         ItemStack helmet = minecraft.player.getItemBySlot(EquipmentSlot.HEAD);
         if (!(!helmet.isEmpty() && helmet.getItem() instanceof WarbornArmorItem armorItem)) {
            return false;
         } else if (armorItem != targetHelmet) {
            return false;
         } else if (!armorItem.hasVisionCapability("nvg")) {
            return false;
         } else {
            return !WarbornArmorItem.isNVGDown(helmet) ? false : !WarbornArmorItem.isHelmetOpen(helmet);
         }
      } else {
         return false;
      }
   }

   private static boolean isThermalVisionActive(Minecraft minecraft) {
      if (minecraft != null && minecraft.player != null) {
         ItemStack helmet = minecraft.player.getItemBySlot(EquipmentSlot.HEAD);
         if (!(!helmet.isEmpty() && helmet.getItem() instanceof WarbornArmorItem armorItem)) {
            return false;
         } else if (!armorItem.hasVisionCapability("thermal")) {
            return false;
         } else {
            return !WarbornArmorItem.isNVGDown(helmet) ? false : !WarbornArmorItem.isHelmetOpen(helmet);
         }
      } else {
         return false;
      }
   }

   private static void configureNightVision(PostChain postChain) {
      Minecraft minecraft = Minecraft.getInstance();
      float time = 0.0F;
      if (minecraft != null) {
         if (minecraft.level != null) {
            time = ((float)minecraft.level.getGameTime() + minecraft.getTimer().getGameTimeDeltaPartialTick(false)) / 20.0F;
         } else {
            time = minecraft.getTimer().getGameTimeDeltaPartialTick(false) / 20.0F;
         }
      }

      for (PostPass pass : VisionShaderRegistry.getPasses(postChain)) {
         if (pass.getEffect().getUniform("NightVisionEnabled") != null) {
            pass.getEffect().safeGetUniform("NightVisionEnabled").set(1.0F);
         }

         if (pass.getEffect().getUniform("VignetteEnabled") != null) {
            pass.getEffect().safeGetUniform("VignetteEnabled").set(1.0F);
         }

         if (pass.getEffect().getUniform("Time") != null) {
            pass.getEffect().safeGetUniform("Time").set(time);
         }
      }
   }

   private static void configureThermalVision(PostChain postChain) {
      Minecraft minecraft = Minecraft.getInstance();
      float time = 0.0F;
      if (minecraft != null) {
         if (minecraft.level != null) {
            time = ((float)minecraft.level.getGameTime() + minecraft.getTimer().getGameTimeDeltaPartialTick(false)) / 20.0F;
         } else {
            time = minecraft.getTimer().getGameTimeDeltaPartialTick(false) / 20.0F;
         }
      }

      for (PostPass pass : VisionShaderRegistry.getPasses(postChain)) {
         if (pass.getEffect().getUniform("VignetteEnabled") != null) {
            pass.getEffect().safeGetUniform("VignetteEnabled").set(1.0F);
         }

         if (pass.getEffect().getUniform("VignetteRadius") != null) {
            pass.getEffect().safeGetUniform("VignetteRadius").set(0.65F);
         }

         if (pass.getEffect().getUniform("Brightness") != null) {
            pass.getEffect().safeGetUniform("Brightness").set(1.1F);
         }

         if (pass.getEffect().getUniform("NoiseAmplification") != null) {
            pass.getEffect().safeGetUniform("NoiseAmplification").set(2.2F);
         }

         if (pass.getEffect().getUniform("Time") != null) {
            pass.getEffect().safeGetUniform("Time").set(time);
         }
      }
   }

   private static boolean isBinocularActive(Minecraft minecraft) {
      if (minecraft != null && minecraft.player != null) {
         ItemStack mainHand = minecraft.player.getMainHandItem();
         ItemStack offHand = minecraft.player.getOffhandItem();
         boolean usingMainHand = mainHand.getItem() instanceof BinocularItem
            && minecraft.player.isUsingItem()
            && minecraft.player.getUsedItemHand() == InteractionHand.MAIN_HAND;
         boolean usingOffHand = offHand.getItem() instanceof BinocularItem
            && minecraft.player.isUsingItem()
            && minecraft.player.getUsedItemHand() == InteractionHand.OFF_HAND;
         return usingMainHand || usingOffHand;
      } else {
         return false;
      }
   }

   private static void configureBinocular(PostChain postChain) {
      Minecraft minecraft = Minecraft.getInstance();
      float time = 0.0F;
      if (minecraft != null) {
         if (minecraft.level != null) {
            time = ((float)minecraft.level.getGameTime() + minecraft.getTimer().getGameTimeDeltaPartialTick(false)) / 20.0F;
         } else {
            time = minecraft.getTimer().getGameTimeDeltaPartialTick(false) / 20.0F;
         }
      }

      for (PostPass pass : VisionShaderRegistry.getPasses(postChain)) {
         if (pass.getEffect().getUniform("Time") != null) {
            pass.getEffect().safeGetUniform("Time").set(time);
         }
      }
   }

   public static boolean isBinocularShaderActive() {
      return VisionShaderRegistry.getInstance().getCurrentActiveShaderId().filter("binocular"::equals).isPresent();
   }
}

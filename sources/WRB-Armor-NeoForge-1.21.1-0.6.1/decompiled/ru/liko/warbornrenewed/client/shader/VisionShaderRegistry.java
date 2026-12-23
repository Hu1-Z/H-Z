package ru.liko.warbornrenewed.client.shader;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.PostPass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.liko.warbornrenewed.content.armorset.WarbornArmorItem;

@OnlyIn(Dist.CLIENT)
public final class VisionShaderRegistry {
   private static final Logger LOGGER = LoggerFactory.getLogger(VisionShaderRegistry.class);
   private static final VisionShaderRegistry INSTANCE = new VisionShaderRegistry();
   private static final Field POST_CHAIN_PASSES_FIELD = locatePassesField();
   private final Map<String, VisionShaderRegistry.ShaderEntry> shaders = new LinkedHashMap<>();
   private String currentActiveShader;
   private boolean internalShutdownInProgress;

   private VisionShaderRegistry() {
   }

   public static VisionShaderRegistry getInstance() {
      return INSTANCE;
   }

   public static List<PostPass> getPasses(PostChain chain) {
      try {
         return POST_CHAIN_PASSES_FIELD == null ? List.of() : (List)POST_CHAIN_PASSES_FIELD.get(chain);
      } catch (Exception e) {
         LOGGER.error("Failed to access PostChain passes", e);
         return List.of();
      }
   }

   public boolean registerShader(String id, ResourceLocation shaderLocation, Predicate<Minecraft> activationCondition, Consumer<PostChain> configurer) {
      Objects.requireNonNull(id, "id");
      Objects.requireNonNull(shaderLocation, "shaderLocation");
      Objects.requireNonNull(activationCondition, "activationCondition");
      Objects.requireNonNull(configurer, "configurer");
      if (this.shaders.containsKey(id)) {
         LOGGER.warn("Shader with id '{}' is already registered", id);
         return false;
      } else {
         this.shaders.put(id, new VisionShaderRegistry.ShaderEntry(shaderLocation, activationCondition, configurer));
         return true;
      }
   }

   public void unregisterShader(String id) {
      VisionShaderRegistry.ShaderEntry removed = this.shaders.remove(id);
      if (removed != null && Objects.equals(this.currentActiveShader, id)) {
         this.shutdownCurrent(Minecraft.getInstance());
      }
   }

   public Set<String> getRegisteredShaderIds() {
      return Set.copyOf(this.shaders.keySet());
   }

   public Optional<String> getCurrentActiveShaderId() {
      return Optional.ofNullable(this.currentActiveShader);
   }

   public boolean isShaderActive() {
      return this.currentActiveShader != null;
   }

   public boolean isShaderForceEnabled(String id) {
      VisionShaderRegistry.ShaderEntry entry = this.shaders.get(id);
      return entry != null && Boolean.TRUE.equals(entry.forceEnabled);
   }

   public boolean setShaderEnabled(String id, boolean enabled) {
      VisionShaderRegistry.ShaderEntry entry = this.shaders.get(id);
      if (entry == null) {
         return false;
      }

      entry.forceEnabled = enabled;
      if (!enabled && Objects.equals(this.currentActiveShader, id)) {
         this.shutdownCurrent(Minecraft.getInstance());
      }

      return true;
   }

   public void processShaders(Minecraft minecraft) {
      if (minecraft != null) {
         if (minecraft.level != null && minecraft.player != null) {
            ItemStack helmet = minecraft.player.getItemBySlot(EquipmentSlot.HEAD);
            if (!helmet.isEmpty() && helmet.getItem() instanceof WarbornArmorItem && WarbornArmorItem.isHelmetOpen(helmet)) {
               this.shutdownCurrent(minecraft);
            } else {
               String shaderToActivate = null;
               VisionShaderRegistry.ShaderEntry entryToActivate = null;

               for (Entry<String, VisionShaderRegistry.ShaderEntry> entry : this.shaders.entrySet()) {
                  VisionShaderRegistry.ShaderEntry shaderEntry = entry.getValue();
                  boolean activatedByCondition = shaderEntry.activationCondition.test(minecraft);
                  boolean forceDisabled = Boolean.FALSE.equals(shaderEntry.forceEnabled);
                  boolean forceEnabled = Boolean.TRUE.equals(shaderEntry.forceEnabled);
                  boolean shouldBeActive = activatedByCondition && !forceDisabled || forceEnabled;
                  if (shouldBeActive) {
                     shaderToActivate = entry.getKey();
                     entryToActivate = shaderEntry;
                     break;
                  }
               }

               GameRenderer gameRenderer = minecraft.gameRenderer;
               if (shaderToActivate == null) {
                  if (this.currentActiveShader != null) {
                     this.shutdownCurrent(minecraft);
                  }
               } else {
                  if (!shaderToActivate.equals(this.currentActiveShader)) {
                     try {
                        gameRenderer.loadEffect(entryToActivate.shaderLocation);
                        this.currentActiveShader = shaderToActivate;
                     } catch (Exception e) {
                        LOGGER.error("Failed to load shader {}", shaderToActivate, e);
                        this.shutdownCurrent(minecraft);
                        return;
                     }
                  }

                  PostChain currentEffect = gameRenderer.currentEffect();
                  if (currentEffect != null) {
                     try {
                        entryToActivate.configurer.accept(currentEffect);
                     } catch (Exception e) {
                        LOGGER.error("Failed to configure shader {}", shaderToActivate, e);
                     }
                  }
               }
            }
         } else {
            this.shutdownCurrent(minecraft);
         }
      }
   }

   public void shutdown() {
      this.shutdownCurrent(Minecraft.getInstance());
   }

   public boolean isInternalShutdownInProgress() {
      return this.internalShutdownInProgress;
   }

   public void onResourceReload() {
      this.shutdown();
   }

   private void shutdownCurrent(Minecraft minecraft) {
      if (minecraft == null) {
         this.currentActiveShader = null;
      } else {
         if (this.currentActiveShader != null) {
            try {
               this.internalShutdownInProgress = true;
               minecraft.gameRenderer.shutdownEffect();
            } finally {
               this.internalShutdownInProgress = false;
            }

            this.currentActiveShader = null;
         }
      }
   }

   private static Field locatePassesField() {
      try {
         Field field = PostChain.class.getDeclaredField("passes");
         field.setAccessible(true);
         return field;
      } catch (NoSuchFieldException e) {
         try {
            for (Field field : PostChain.class.getDeclaredFields()) {
               if (field.getType() == List.class) {
                  field.setAccessible(true);
                  return field;
               }
            }
         } catch (Exception ex) {
            LOGGER.error("Unable to locate PostChain passes field via reflection", ex);
         }

         LOGGER.error("Unable to locate PostChain passes field", e);
         return null;
      }
   }

   private static final class ShaderEntry {
      final ResourceLocation shaderLocation;
      final Predicate<Minecraft> activationCondition;
      final Consumer<PostChain> configurer;
      Boolean forceEnabled;

      ShaderEntry(ResourceLocation shaderLocation, Predicate<Minecraft> activationCondition, Consumer<PostChain> configurer) {
         this.shaderLocation = shaderLocation;
         this.activationCondition = activationCondition;
         this.configurer = configurer;
      }
   }
}

package traben.entity_model_features.utils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.EMF;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.mod_compat.IrisShadowPassDetection;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_texture_features.ETF;

public abstract class EMFLODHandler {
   private static final Map<String, Integer> lodEntityTimers = new ConcurrentHashMap<>();
   private static ThreadLocal<Boolean> lodFrameSkipping = ThreadLocal.withInitial(() -> null);
   @Deprecated
   public static double lastFOV = 70.0;

   public static void setNullLodFrameSkipping() {
      lodFrameSkipping.remove();
   }

   private static int getLODFactorOfEntity(@NotNull EMFEntityRenderState state) {
      if (((EMFConfig)EMF.config().getConfig()).animationLODDistance == 0) {
         return 0;
      }

      if (Minecraft.getInstance().player != null && !Minecraft.getInstance().player.isScoping()) {
         int distance = distanceOfEntityFrom(Minecraft.getInstance().player.blockPosition(), state);
         if (distance < 1) {
            return 0;
         }

         int factor = distance / ((EMFConfig)EMF.config().getConfig()).animationLODDistance;
         int factorByFOV = (int)(factor * lastFOV / 70.0);
         int lodFactor;
         if (((EMFConfig)EMF.config().getConfig()).retainDetailOnLowFps && Minecraft.getInstance().getFps() < 59) {
            float fpsPercentageOf60 = Minecraft.getInstance().getFps() / 60.0F;
            lodFactor = (int)(factorByFOV * fpsPercentageOf60);
         } else {
            lodFactor = factorByFOV;
         }

         if (((EMFConfig)EMF.config().getConfig()).retainDetailOnLargerMobs && state.emfEntity() instanceof Entity entity) {
            float entitySize = Math.max(entity.getBbWidth(), entity.getBbHeight());
            if (entitySize > 2.0F) {
               lodFactor = (int)(lodFactor / (entitySize / 2.0F));
            }
         }

         return lodFactor;
      } else {
         return 0;
      }
   }

   public static boolean isLODSkippingThisFrame(String modelId) {
      if (!EMFState.isInGui && !EMFState.isInShoulderMethod) {
         Boolean cached = lodFrameSkipping.get();
         if (cached != null) {
            return cached;
         }

         if (!ETF.IRIS_DETECTED
            || !IrisShadowPassDetection.getInstance().inShadowPass()
            || !((EMFConfig)EMF.config().getConfig()).animationFrameSkipDuringIrisShadowPass
            || emfEntity() instanceof Player player && player.isLocalPlayer() && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
            EMFEntityRenderState state = emfState();
            if (((EMFConfig)EMF.config().getConfig()).animationLODDistance != 0 && state != null) {
               EntityType<?> type = state.entityType();
               if (type == UEntityTypes.VILLAGER || type == UEntityTypes.HORSE) {
                  return false;
               }

               if (type == UEntityTypes.BLAZE) {
                  return false;
               }

               String lodKey = state.uuid() + modelId;
               int lodTimer = lodEntityTimers.getOrDefault(lodKey, 0);
               int lodResult;
               if (lodTimer < 1) {
                  lodResult = getLODFactorOfEntity(state);
               } else {
                  lodResult = lodTimer - 1;
               }

               lodEntityTimers.put(lodKey, lodResult);
               boolean skipping = lodResult > 0;
               lodFrameSkipping.set(skipping);
               return skipping;
            } else {
               return false;
            }
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   private static int distanceOfEntityFrom(BlockPos pos, @NotNull EMFEntityRenderState state) {
      BlockPos blockPos = state.blockPos();
      float f = blockPos.getX() - pos.getX();
      float g = blockPos.getY() - pos.getY();
      float h = blockPos.getZ() - pos.getZ();
      return (int)Mth.sqrt(f * f + g * g + h * h);
   }

   @Nullable
   private static EMFEntityRenderState emfState() {
      return EMFState.state();
   }

   @Nullable
   private static EMFEntity emfEntity() {
      EMFEntityRenderState state = emfState();
      return state == null ? null : state.emfEntity();
   }
}

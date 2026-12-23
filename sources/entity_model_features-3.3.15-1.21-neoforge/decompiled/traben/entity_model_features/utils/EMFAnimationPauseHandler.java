package traben.entity_model_features.utils;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.models.animation.state.EMFEntityRenderState;
import traben.entity_model_features.models.animation.state.EMFState;

public abstract class EMFAnimationPauseHandler {
   public static HashMap<UUID, ModelPart[]> entitiesPausedParts = new HashMap<>();
   public static Set<UUID> entitiesPaused = new HashSet<>();
   public static List<Function<EMFEntity, Boolean>> pauseListeners = new ArrayList<>();
   private static boolean checkedIfIEmotePlayerExists = false;
   private static Class<?> iEmotePlayerEntityType = null;
   private static Method isPlayingEmoteMethod = null;
   private static boolean skipEssential = false;
   private static Method essentialIsPoseModifiedMethod = null;

   public static boolean shouldAnimationsPause(EMFEntityRenderState state) {
      if (state == null) {
         return false;
      }

      EMFEntity entity = state.emfEntity();
      if (entity != null) {
         if (isPlayerEmoting_KosmX_mod(entity)) {
            return true;
         }

         if (isPlayerEmoting_Essential(entity)) {
            return true;
         }

         for (Function<EMFEntity, Boolean> pauseListener : pauseListeners) {
            try {
               if (pauseListener.apply(entity)) {
                  return true;
               }
            } catch (Exception var5) {
            }
         }
      }

      return entitiesPaused.contains(state.uuid());
   }

   private static boolean isPlayerEmoting_KosmX_mod(EMFEntity entity) {
      if (entity instanceof Player player) {
         Method emoteMethod = getIsPlayingEmoteMethod();
         if (emoteMethod == null) {
            return false;
         }

         try {
            return (Boolean)emoteMethod.invoke(player);
         } catch (Exception ignored) {
            return false;
         }
      } else {
         return false;
      }
   }

   @Nullable
   private static Class<?> getIEmotePlayerEntityType() {
      if (checkedIfIEmotePlayerExists) {
         return iEmotePlayerEntityType;
      }

      checkedIfIEmotePlayerExists = true;

      try {
         try {
            iEmotePlayerEntityType = Class.forName("io.github.kosmx.emotes.executor.emotePlayer.IEmotePlayerEntity");
         } catch (ClassNotFoundException ignored) {
            iEmotePlayerEntityType = Class.forName("io.github.kosmx.emotes.main.mixinFunctions.IPlayerEntity");
         }
      } catch (ClassNotFoundException ignored) {
         iEmotePlayerEntityType = null;
      }

      return iEmotePlayerEntityType;
   }

   @Nullable
   private static Method getIsPlayingEmoteMethod() {
      if (isPlayingEmoteMethod != null) {
         return isPlayingEmoteMethod;
      }

      Class<?> emotePlayerType = getIEmotePlayerEntityType();
      if (emotePlayerType == null) {
         return null;
      }

      try {
         isPlayingEmoteMethod = emotePlayerType.getMethod("isPlayingEmote");
      } catch (NoSuchMethodException ignored) {
         isPlayingEmoteMethod = null;
      }

      return isPlayingEmoteMethod;
   }

   static boolean isPlayerEmoting_Essential(EMFEntity entity) {
      if (skipEssential) {
         return false;
      }

      if (entity == null) {
         return false;
      }

      if (!(entity instanceof AbstractClientPlayer)) {
         return false;
      }

      try {
         if (essentialIsPoseModifiedMethod == null) {
            essentialIsPoseModifiedMethod = Class.forName("gg.essential.mixins.impl.client.entity.AbstractClientPlayerExt").getMethod("isPoseModified");
         }

         return (Boolean)essentialIsPoseModifiedMethod.invoke(entity);
      } catch (Throwable ignored) {
         skipEssential = true;
         return false;
      }
   }

   @Nullable
   public static ModelPart[] getEntityPartsAnimPaused() {
      EMFEntityRenderState state = EMFState.state();
      if (state == null) {
         return null;
      }

      ModelPart[] parts = entitiesPausedParts.get(state.uuid());
      return parts != null && parts.length != 0 ? parts : null;
   }
}

package fr.madu59.fwa.api.animations;

import fr.madu59.fwa.FancyWorldAnimationsClient;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus.Internal;

public class AnimationAdditions {
   private static final Map<ResourceLocation, FancyWorldAnimationsClient.Type> additionalAnimations = new HashMap<>();

   public static void registerAnimationForBlock(ResourceLocation blockId, FancyWorldAnimationsClient.Type animationType) {
      additionalAnimations.put(blockId, animationType);
   }

   @Internal
   public static Map<ResourceLocation, FancyWorldAnimationsClient.Type> getAdditionalBlockAnimations() {
      return new HashMap<>(additionalAnimations);
   }

   @Internal
   public static boolean hasAnimation(ResourceLocation blockId) {
      return additionalAnimations.containsKey(blockId);
   }

   @Internal
   public static FancyWorldAnimationsClient.Type getAnimationType(ResourceLocation blockId) {
      return additionalAnimations.get(blockId);
   }
}

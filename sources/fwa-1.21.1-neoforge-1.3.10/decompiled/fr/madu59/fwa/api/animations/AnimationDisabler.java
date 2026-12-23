package fr.madu59.fwa.api.animations;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus.Internal;

public class AnimationDisabler {
   private static final List<String> disabledMods = new ArrayList<>();
   private static final List<ResourceLocation> disabledBlocks = new ArrayList<>();

   public static void disableForMod(String modId) {
      disabledMods.add(modId);
   }

   public static void disableForBlock(ResourceLocation blockId) {
      disabledBlocks.add(blockId);
   }

   @Internal
   public static List<String> getDisabledMods() {
      return new ArrayList<>(disabledMods);
   }

   @Internal
   public static List<ResourceLocation> getDisabledBlocks() {
      return new ArrayList<>(disabledBlocks);
   }
}

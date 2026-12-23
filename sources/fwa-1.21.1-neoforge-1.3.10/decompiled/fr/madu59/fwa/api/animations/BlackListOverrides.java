package fr.madu59.fwa.api.animations;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus.Internal;

public class BlackListOverrides {
   private static final List<String> overridenMods = new ArrayList<>();
   private static final List<ResourceLocation> overridenBlocks = new ArrayList<>();

   public static void disableForMod(String modId) {
      overridenMods.add(modId);
   }

   public static void disableForBlock(ResourceLocation blockId) {
      overridenBlocks.add(blockId);
   }

   @Internal
   public static boolean containsMod(String modId) {
      return overridenMods.contains(modId);
   }

   @Internal
   public static boolean containsBlock(ResourceLocation blockId) {
      return overridenBlocks.contains(blockId);
   }
}

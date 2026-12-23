package net.mehvahdjukaar.moonlight.core.integration;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import pepjebs.mapatlases.api.MapAtlasesApi;
import pepjebs.mapatlases.api.MapAtlasesClientApi;

public class MapAtlasCompat {
   @Nullable
   public static MapItemSavedData getSavedDataFromAtlas(ItemStack atlas, Level level, Player player) {
      return MapAtlasesApi.getMapDataAt(atlas, level, player.getX(), player.getZ());
   }

   @OnlyIn(Dist.CLIENT)
   public static void scaleDecoration(PoseStack poseStack) {
      MapAtlasesClientApi.scaleDecoration(poseStack);
   }

   @OnlyIn(Dist.CLIENT)
   public static void scaleDecorationText(PoseStack poseStack, float textWidth, float textScale) {
      MapAtlasesClientApi.scaleDecorationText(poseStack, textWidth, textScale);
   }
}

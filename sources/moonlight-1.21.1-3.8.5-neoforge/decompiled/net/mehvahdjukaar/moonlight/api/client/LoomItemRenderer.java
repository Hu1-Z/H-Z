package net.mehvahdjukaar.moonlight.api.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.Nullable;

@FunctionalInterface
public interface LoomItemRenderer {
   boolean render(GuiGraphics var1, ItemStack var2, ItemStack var3, @Nullable BannerPatternLayers var4, int var5, int var6, float var7);

   default boolean renderPatternIcon(GuiGraphics graphics, ItemStack bannerSlotStack, Holder<BannerPattern> pattern, int x, int y) {
      return false;
   }
}

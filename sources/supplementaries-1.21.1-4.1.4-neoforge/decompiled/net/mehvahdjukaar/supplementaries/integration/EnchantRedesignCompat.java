package net.mehvahdjukaar.supplementaries.integration;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.mehvahdjukaar.supplementaries.integration.platform.EnchantRedesignCompatImpl;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;

public class EnchantRedesignCompat {
   public static VertexConsumer getBookColoredFoil(ItemStack var0, MultiBufferSource var1) {
      return EnchantRedesignCompatImpl.getBookColoredFoil(var0, var1);
   }
}

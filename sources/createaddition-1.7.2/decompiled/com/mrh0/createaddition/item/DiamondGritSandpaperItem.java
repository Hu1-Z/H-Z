package com.mrh0.createaddition.item;

import com.mrh0.createaddition.config.CommonConfig;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItem;
import com.simibubi.create.content.equipment.sandPaper.SandPaperItemRenderer;
import com.simibubi.create.foundation.item.render.SimpleCustomRenderer;
import java.util.function.Consumer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class DiamondGritSandpaperItem extends SandPaperItem {
   public DiamondGritSandpaperItem(Properties properties) {
      super(properties);
   }

   public int getMaxDamage(ItemStack stack) {
      return (Integer)CommonConfig.DIAMOND_GRIT_SANDPAPER_USES.get();
   }

   @OnlyIn(Dist.CLIENT)
   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(SimpleCustomRenderer.create(this, new SandPaperItemRenderer()));
   }
}

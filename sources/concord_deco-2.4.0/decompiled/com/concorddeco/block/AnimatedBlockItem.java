package com.concorddeco.block;

import com.concorddeco.client.AnimatedItemRenderer;
import com.concorddeco.init.DecoBlock;
import java.util.function.Consumer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

public class AnimatedBlockItem extends DecoBlockItem {
   public AnimatedBlockItem(Block block, Properties properties, DecoBlock definition) {
      super(block, properties, definition);
   }

   public void initializeClient(Consumer<IClientItemExtensions> consumer) {
      consumer.accept(new IClientItemExtensions() {
         private BlockEntityWithoutLevelRenderer renderer;

         public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (this.renderer == null) {
               this.renderer = new AnimatedItemRenderer(AnimatedBlockItem.this.definition);
            }

            return this.renderer;
         }
      });
   }
}

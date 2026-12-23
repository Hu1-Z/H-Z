package com.railwayteam.railways.neoforge.mixin.self;

import com.railwayteam.railways.content.palettes.boiler.BoilerBlock;
import com.simibubi.create.foundation.block.render.ReducedDestroyEffects;
import java.util.function.Consumer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BoilerBlock.class)
public class BoilerBlockMixin extends Block {
   public BoilerBlockMixin(Properties properties) {
      super(properties);
   }

   public void initializeClient(Consumer<IClientBlockExtensions> consumer) {
      consumer.accept(new ReducedDestroyEffects());
   }
}

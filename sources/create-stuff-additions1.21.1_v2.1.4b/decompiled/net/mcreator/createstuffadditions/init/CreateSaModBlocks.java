package net.mcreator.createstuffadditions.init;

import net.mcreator.createstuffadditions.block.BrassCubeBlock;
import net.mcreator.createstuffadditions.block.PropellerRenderPropBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;

public class CreateSaModBlocks {
   public static final Blocks REGISTRY = DeferredRegister.createBlocks("create_sa");
   public static final DeferredBlock<Block> BRASS_CUBE = REGISTRY.register("brass_cube", BrassCubeBlock::new);
   public static final DeferredBlock<Block> PROPELLER_RENDER_PROP = REGISTRY.register("propeller_render_prop", PropellerRenderPropBlock::new);
}

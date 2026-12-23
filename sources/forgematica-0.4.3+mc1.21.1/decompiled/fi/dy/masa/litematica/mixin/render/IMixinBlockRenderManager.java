package fi.dy.masa.litematica.mixin.render;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BlockRenderDispatcher.class)
public interface IMixinBlockRenderManager {
   @Accessor("blockEntityRenderer")
   BlockEntityWithoutLevelRenderer litematica_getBuiltinRenderer();
}

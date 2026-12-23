package fi.dy.masa.litematica.mixin.block;

import com.google.common.collect.ImmutableMap.Builder;
import fi.dy.masa.litematica.render.schematic.blocks.FallbackBlocks;
import java.util.Map;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockStateModelLoader.class)
public class MixinBlockStatesLoader {
   @Mutable
   @Final
   @Shadow
   private static Map<ResourceLocation, StateDefinition<Block, BlockState>> STATIC_DEFINITIONS;

   @Inject(method = "loadAllBlockStates()V", at = @At("HEAD"))
   private static void litematica$fillFallbackBlocks(CallbackInfo ci) {
      FallbackBlocks.register();
      Builder<ResourceLocation, StateDefinition<Block, BlockState>> builder = new Builder();
      builder.putAll(STATIC_DEFINITIONS);

      for (ResourceLocation id : FallbackBlocks.ID_TO_STATE_MANAGER.keySet()) {
         if (!STATIC_DEFINITIONS.containsKey(id)) {
            builder.put(id, FallbackBlocks.ID_TO_STATE_MANAGER.get(id));
         }
      }

      STATIC_DEFINITIONS = builder.build();
   }
}

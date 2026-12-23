package eu.ha3.presencefootsteps.mixins;

import eu.ha3.presencefootsteps.api.DerivedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Properties.class)
abstract class MBlockSettings implements DerivedBlock.Settings {
   @Nullable
   private Block baseBlock;

   @Override
   public void setBaseBlock(Block baseBlock) {
      this.baseBlock = baseBlock;
   }

   @Nullable
   @Override
   public Block getBaseBlock() {
      return this.baseBlock;
   }

   @Inject(method = "ofFullCopy", at = @At("RETURN"))
   private static void onCopy(BlockBehaviour block, CallbackInfoReturnable<Properties> info) {
      if (block instanceof Block b) {
         ((DerivedBlock.Settings)info.getReturnValue()).setBaseBlock(b);
      }
   }
}

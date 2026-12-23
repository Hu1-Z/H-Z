package net.mehvahdjukaar.supplementaries.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.BlockStateBase;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockStateBase.class)
public abstract class BlockBehaviourPlanterMixin {
   @Shadow
   public abstract Block getBlock();

   @Shadow
   public abstract boolean is(TagKey<Block> var1);

   @ModifyReturnValue(method = "getOffset", at = @At("RETURN"))
   public Vec3 supp$modifyPlanterOffset(Vec3 original, @Local(argsOnly = true) BlockGetter level, @Local(argsOnly = true) BlockPos pos) {
      if (level != null && !original.equals(Vec3.ZERO) && !this.is(ModTags.PLANTER_OFFSET_BLACKLIST)) {
         if (level instanceof LevelReader l && (!l.isClientSide() || !l.hasChunkAt(pos.below(2)))) {
            return original;
         }

         int b = 1;
         if (this.getBlock() instanceof DoublePlantBlock && ((BlockStateBase)this).getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER) {
            b = 2;
         }

         if (level.getBlockState(pos.below(b)).is(ModTags.PREVENTS_OFFSET_ABOVE)) {
            return Vec3.ZERO;
         }
      }

      return original;
   }
}

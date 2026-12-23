package net.mehvahdjukaar.supplementaries.common.items.platform;

import java.util.Optional;
import java.util.function.Supplier;
import net.mehvahdjukaar.supplementaries.common.fluids.FiniteFluid;
import net.mehvahdjukaar.supplementaries.common.fluids.FlammableLiquidBlock;
import net.mehvahdjukaar.supplementaries.common.utils.VibeChecker;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

public class LumiseneBucketItem extends BucketItem {
   private final int capacity;

   public LumiseneBucketItem(Supplier<? extends FiniteFluid> supplier, Properties builder, int capacity) {
      super(supplier.get(), builder);
      this.capacity = capacity;
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
      VibeChecker.assertSameLevel(level, player);
      ItemStack itemstack = player.getItemInHand(usedHand);
      BlockHitResult blockhitresult = getPlayerPOVHitResult(level, player, Fluid.SOURCE_ONLY);
      if (blockhitresult.getType() == Type.MISS) {
         return InteractionResultHolder.pass(itemstack);
      }

      if (blockhitresult.getType() != Type.BLOCK) {
         return InteractionResultHolder.pass(itemstack);
      }

      BlockPos hitPos = blockhitresult.getBlockPos();
      Direction direction = blockhitresult.getDirection();
      BlockPos above = hitPos.relative(direction);
      if (level.mayInteract(player, hitPos) && player.mayUseItemAt(above, direction, itemstack)) {
         BlockState blockstate = level.getBlockState(hitPos);
         BlockPos blockpos2 = this.canBlockContainFluid(player, level, hitPos, blockstate) ? hitPos : above;
         if (this.emptyContents(player, level, blockpos2, blockhitresult, itemstack)) {
            this.checkExtraContent(player, level, itemstack, blockpos2);
            if (player instanceof ServerPlayer sp) {
               CriteriaTriggers.PLACED_BLOCK.trigger(sp, blockpos2, itemstack);
            }

            player.awardStat(Stats.ITEM_USED.get(this));
            return InteractionResultHolder.sidedSuccess(getEmptySuccessItem(itemstack, player), level.isClientSide());
         } else {
            return InteractionResultHolder.fail(itemstack);
         }
      } else {
         return InteractionResultHolder.fail(itemstack);
      }
   }

   public boolean emptyContents(@Nullable Player player, Level level, BlockPos pos, @Nullable BlockHitResult hitResult, @Nullable ItemStack container) {
      BlockState stateAt = level.getBlockState(pos);
      Block blockAt = stateAt.getBlock();
      boolean canReplaceBlock = stateAt.canBeReplaced(this.content);
      boolean canFillBlock = stateAt.isAir()
         || canReplaceBlock
         || blockAt instanceof LiquidBlockContainer lc && lc.canPlaceLiquid(player, level, pos, stateAt, this.content);
      Optional<FluidStack> containedFluidStack = Optional.ofNullable(container).flatMap(FluidUtil::getFluidContained);
      if (canFillBlock) {
         if (containedFluidStack.isPresent() && this.content.getFluidType().isVaporizedOnPlacement(level, pos, containedFluidStack.get())) {
            this.content.getFluidType().onVaporize(player, level, pos, containedFluidStack.get());
            return true;
         } else if (blockAt instanceof LiquidBlockContainer lc && lc.canPlaceLiquid(player, level, pos, stateAt, this.content)) {
            lc.placeLiquid(level, pos, stateAt, (FluidState)this.content.defaultFluidState().setValue(FiniteFluid.LEVEL, this.capacity));
            this.playEmptySound(player, level, pos);
            return true;
         } else {
            if (!level.isClientSide && canReplaceBlock && !stateAt.liquid()) {
               level.destroyBlock(pos, true);
            }

            BlockState newState = (BlockState)this.content
               .defaultFluidState()
               .createLegacyBlock()
               .setValue(FlammableLiquidBlock.MISSING_LEVELS, 16 - this.capacity);
            if (!level.setBlock(pos, newState, 11) && !stateAt.getFluidState().isSource()) {
               return false;
            }

            this.playEmptySound(player, level, pos);
            return true;
         }
      } else {
         return hitResult != null && this.emptyContents(player, level, hitResult.getBlockPos().relative(hitResult.getDirection()), null, container);
      }
   }
}

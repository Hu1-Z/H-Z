package net.mehvahdjukaar.supplementaries.common.items;

import net.mehvahdjukaar.moonlight.api.platform.ForgeHelper;
import net.mehvahdjukaar.supplementaries.common.entities.dispenser_minecart.DispenserMinecartEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public class DispenserMinecartItem extends Item {
   public static final DispenseItemBehavior DISPENSE_ITEM_BEHAVIOR = new DefaultDispenseItemBehavior() {
      private final DefaultDispenseItemBehavior defaultDispenseItemBehavior = new DefaultDispenseItemBehavior();

      public ItemStack execute(BlockSource pSource, ItemStack pStack) {
         Direction direction = (Direction)pSource.state().getValue(DispenserBlock.FACING);
         Level level = pSource.level();
         Vec3 center = pSource.center();
         double d0 = center.x() + direction.getStepX() * 1.125;
         double d1 = Math.floor(center.y()) + direction.getStepY();
         double d2 = center.z() + direction.getStepZ() * 1.125;
         BlockPos blockpos = pSource.pos().relative(direction);
         BlockState blockstate = level.getBlockState(blockpos);
         RailShape railshape = blockstate.getBlock() instanceof BaseRailBlock railBlock
            ? ForgeHelper.getRailDirection(railBlock, blockstate, level, blockpos, null)
            : RailShape.NORTH_SOUTH;
         double d3;
         if (blockstate.is(BlockTags.RAILS)) {
            if (railshape.isAscending()) {
               d3 = 0.6;
            } else {
               d3 = 0.1;
            }
         } else {
            if (!blockstate.isAir() || !level.getBlockState(blockpos.below()).is(BlockTags.RAILS)) {
               return this.defaultDispenseItemBehavior.dispense(pSource, pStack);
            }

            BlockState blockstate1 = level.getBlockState(blockpos.below());
            RailShape railshape1 = blockstate1.getBlock() instanceof BaseRailBlock railBlock
               ? (RailShape)blockstate1.getValue(railBlock.getShapeProperty())
               : RailShape.NORTH_SOUTH;
            if (direction != Direction.DOWN && railshape1.isAscending()) {
               d3 = -0.4;
            } else {
               d3 = -0.9;
            }
         }

         AbstractMinecart abstractminecart = new DispenserMinecartEntity(level, d0, d1 + d3, d2);
         if (pStack.has(DataComponents.CUSTOM_NAME)) {
            abstractminecart.setCustomName(pStack.getHoverName());
         }

         level.addFreshEntity(abstractminecart);
         pStack.shrink(1);
         return pStack;
      }

      protected void playSound(BlockSource blockSource) {
         blockSource.level().levelEvent(1000, blockSource.pos(), 0);
      }
   };

   public DispenserMinecartItem(Properties pProperties) {
      super(pProperties);
   }

   public InteractionResult useOn(UseOnContext pContext) {
      Level level = pContext.getLevel();
      BlockPos blockpos = pContext.getClickedPos();
      BlockState blockstate = level.getBlockState(blockpos);
      if (!blockstate.is(BlockTags.RAILS)) {
         return InteractionResult.FAIL;
      }

      ItemStack itemstack = pContext.getItemInHand();
      if (!level.isClientSide) {
         RailShape railshape = blockstate.getBlock() instanceof BaseRailBlock railBlock
            ? ForgeHelper.getRailDirection(railBlock, blockstate, level, blockpos, null)
            : RailShape.NORTH_SOUTH;
         double d0 = 0.0;
         if (railshape.isAscending()) {
            d0 = 0.5;
         }

         AbstractMinecart abstractminecart = new DispenserMinecartEntity(level, blockpos.getX() + 0.5, blockpos.getY() + 0.0625 + d0, blockpos.getZ() + 0.5);
         level.addFreshEntity(abstractminecart);
         level.gameEvent(pContext.getPlayer(), GameEvent.ENTITY_PLACE, blockpos);
      }

      itemstack.shrink(1);
      return InteractionResult.sidedSuccess(level.isClientSide);
   }
}

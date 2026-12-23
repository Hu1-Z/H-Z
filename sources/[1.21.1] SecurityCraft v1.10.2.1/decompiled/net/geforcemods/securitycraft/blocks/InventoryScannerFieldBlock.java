package net.geforcemods.securitycraft.blocks;

import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.geforcemods.securitycraft.blockentities.InventoryScannerBlockEntity;
import net.geforcemods.securitycraft.compat.curios.CuriosCompat;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.geforcemods.securitycraft.util.InventoryUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.ModList;

public class InventoryScannerFieldBlock extends OwnableBlock implements SimpleWaterloggedBlock {
   public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
   public static final BooleanProperty HORIZONTAL = InventoryScannerBlock.HORIZONTAL;
   public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
   private static final VoxelShape SHAPE_EW = Block.box(0.0, 0.0, 6.0, 16.0, 16.0, 10.0);
   private static final VoxelShape SHAPE_NS = Block.box(6.0, 0.0, 0.0, 10.0, 16.0, 16.0);
   private static final VoxelShape HORIZONTAL_SHAPE = Block.box(0.0, 6.0, 0.0, 16.0, 10.0, 16.0);

   public InventoryScannerFieldBlock(Properties properties) {
      super(properties);
      this.registerDefaultState(
         (BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(HORIZONTAL, false))
            .setValue(WATERLOGGED, false)
      );
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter blockGetter, BlockPos pos, CollisionContext collisionContext) {
      if (collisionContext instanceof EntityCollisionContext ctx && ctx.getEntity() != null) {
         Entity entity = ctx.getEntity();
         Level level = entity.getCommandSenderWorld();
         InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(level, pos);
         return connectedScanner != null && connectedScanner.doesFieldSolidify() && scanEntity(entity, connectedScanner, false)
            ? this.getShape(state, blockGetter, pos, ctx)
            : Shapes.empty();
      } else {
         return Shapes.empty();
      }
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor level, BlockPos currentPos, BlockPos facingPos) {
      if ((Boolean)state.getValue(WATERLOGGED)) {
         level.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
      }

      return super.updateShape(state, facing, facingState, level, currentPos, facingPos);
   }

   public FluidState getFluidState(BlockState state) {
      return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (this.getShape(state, level, pos, CollisionContext.of(entity)).bounds().move(pos).intersects(entity.getBoundingBox())) {
         InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(level, pos);
         if (connectedScanner != null && !connectedScanner.doesFieldSolidify()) {
            scanEntity(entity, connectedScanner, true);
         }
      }
   }

   public static boolean scanEntity(Entity entity, InventoryScannerBlockEntity be, boolean allowInteraction) {
      if (entity instanceof LivingEntity living && !be.isConsideredInvisible(living) && !be.isAllowed(entity)) {
         if (living instanceof Player player && (!be.isOwnedBy(player) || !be.ignoresOwner())) {
            player.closeContainer();
            boolean foundItem = checkInventory(InventoryUtils.ItemAccess.forContainer(player.getInventory()), be, allowInteraction);
            if (ModList.get().isLoaded("curios") && CuriosCompat.hasCuriosInventory(player)) {
               for (InventoryUtils.ItemAccess itemAccess : CuriosCompat.getCuriosItemAccess(player)) {
                  foundItem |= checkInventory(itemAccess, be, allowInteraction);
               }
            }

            return foundItem;
         } else {
            boolean foundItem = checkInventory(InventoryUtils.ItemAccess.forEntityEquipment(living), be, allowInteraction);
            if (living instanceof AbstractChestedHorse horse) {
               foundItem |= checkInventory(InventoryUtils.ItemAccess.forContainer(horse.getInventory()), be, allowInteraction);
            }

            return foundItem;
         }
      } else if (entity instanceof ContainerEntity containerEntity) {
         return checkInventory(InventoryUtils.ItemAccess.forContainer(containerEntity), be, allowInteraction);
      } else {
         return entity instanceof ItemEntity item ? checkItemEntity(item, be, allowInteraction) : false;
      }
   }

   public static boolean checkInventory(InventoryUtils.ItemAccess inventoryAccess, InventoryScannerBlockEntity be, boolean allowInteraction) {
      boolean hasSmartModule = be.isModuleEnabled(ModuleType.SMART);
      boolean hasStorageModule = allowInteraction && be.isModuleEnabled(ModuleType.STORAGE);
      boolean hasRedstoneModule = allowInteraction && be.isModuleEnabled(ModuleType.REDSTONE);
      List<ItemStack> prohibitedItems = be.getAllProhibitedItems();
      if (!prohibitedItems.isEmpty() && (hasRedstoneModule || hasStorageModule || !allowInteraction)) {
         for (ItemStack prohibitedStack : prohibitedItems) {
            int removeInventoryItems = InventoryUtils.checkInventoryForItem(
               inventoryAccess,
               prohibitedStack,
               Integer.MAX_VALUE,
               hasSmartModule,
               hasStorageModule,
               stack -> addItemToStorage(stack, be),
               inventoryAccess::set
            );
            if (removeInventoryItems < Integer.MAX_VALUE) {
               if (hasRedstoneModule) {
                  updateInventoryScannerPower(be);
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean checkItemEntity(ItemEntity entity, InventoryScannerBlockEntity be, boolean allowInteraction) {
      boolean hasSmartModule = be.isModuleEnabled(ModuleType.SMART);
      boolean hasStorageModule = allowInteraction && be.isModuleEnabled(ModuleType.STORAGE);
      boolean hasRedstoneModule = allowInteraction && be.isModuleEnabled(ModuleType.REDSTONE);
      List<ItemStack> prohibitedItems = be.getAllProhibitedItems();
      if (!prohibitedItems.isEmpty() && (hasRedstoneModule || hasStorageModule || !allowInteraction)) {
         for (ItemStack prohibitedStack : prohibitedItems) {
            int removeItems = InventoryUtils.checkItemsInInventorySlot(
               entity.getItem(), 0, prohibitedStack, Integer.MAX_VALUE, hasSmartModule, hasStorageModule, stack -> addItemToStorage(stack, be), (i, stack) -> {
                  if (stack.isEmpty()) {
                     entity.discard();
                  }
               }
            );
            if (removeItems < Integer.MAX_VALUE) {
               if (hasRedstoneModule) {
                  updateInventoryScannerPower(be);
               }

               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   private static void addItemToStorage(ItemStack stack, InventoryScannerBlockEntity be) {
      ItemStack remainder = InventoryUtils.addItemToStorage(InventoryUtils.ItemAccess.forContainer(be), 10, be.getContents().size() - 1, stack);
      if (!remainder.isEmpty()) {
         Block.popResource(be.getLevel(), be.getBlockPos(), remainder.copy());
      }
   }

   private static void updateInventoryScannerPower(InventoryScannerBlockEntity be) {
      if (!be.isProvidingPower() || be.getSignalLength() == 0) {
         InventoryScannerBlockEntity connectedScanner = InventoryScannerBlock.getConnectedInventoryScanner(be.getLevel(), be.getBlockPos());
         if (connectedScanner == null) {
            return;
         }

         be.togglePowerOutput();
         connectedScanner.togglePowerOutput();
      }
   }

   public static boolean areItemStacksEqual(ItemStack stack1, ItemStack stack2) {
      ItemStack s1 = stack1.copy();
      ItemStack s2 = stack2.copy();
      s1.setCount(1);
      s2.setCount(1);
      return ItemStack.matches(s1, s2);
   }

   public void destroy(LevelAccessor level, BlockPos pos, BlockState state) {
      if (!level.isClientSide()) {
         Direction facing = (Direction)state.getValue(FACING);
         BlockUtils.removeInSequence((direction, stateToCheck) -> {
            if (stateToCheck.getBlock() != SCContent.INVENTORY_SCANNER_FIELD.get()) {
               return false;
            }

            Direction stateToCheckFacing = (Direction)stateToCheck.getValue(FACING);
            return stateToCheckFacing == direction || stateToCheckFacing == direction.getOpposite();
         }, level, pos, facing, facing.getOpposite());
      }
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      if ((Boolean)state.getValue(HORIZONTAL)) {
         return HORIZONTAL_SHAPE;
      } else {
         Direction facing = (Direction)state.getValue(FACING);
         if (facing == Direction.EAST || facing == Direction.WEST) {
            return SHAPE_EW;
         } else {
            return facing != Direction.NORTH && facing != Direction.SOUTH ? Shapes.block() : SHAPE_NS;
         }
      }
   }

   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, HORIZONTAL, WATERLOGGED});
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return ItemStack.EMPTY;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new OwnableBlockEntity((BlockEntityType<?>)SCContent.ABSTRACT_BLOCK_ENTITY.get(), pos, state);
   }

   public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
      return (side == Direction.UP || side == Direction.DOWN) && state.getBlock() == adjacentBlockState.getBlock()
         ? true
         : super.skipRendering(state, adjacentBlockState, side);
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
   }
}

package net.mehvahdjukaar.supplementaries.common.block.tiles;

import java.util.ArrayList;
import java.util.List;
import net.mehvahdjukaar.moonlight.api.block.ItemDisplayTile;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.block.ModBlockProperties;
import net.mehvahdjukaar.supplementaries.common.block.blocks.PulleyBlock;
import net.mehvahdjukaar.supplementaries.common.block.blocks.TurnTableBlock;
import net.mehvahdjukaar.supplementaries.common.inventories.PulleyContainerMenu;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.ContinuousPulleyMover;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.InstantPulleyMover;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.PulleyCooperationData;
import net.mehvahdjukaar.supplementaries.common.misc.block_movement.PulleyStructureResolver;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundPulleyAttemptPacket;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.mehvahdjukaar.supplementaries.reg.ModRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class PulleyBlockTile extends ItemDisplayTile {
   public static final Direction ROPE_HANG_DIRECTION = Direction.DOWN;
   private static final int MOVE_ROPE_COLUMN_ONE_STEP_EVENT = 0;
   private static final int MAX_ANIMATION_TICKS_FITTING_IN_EVENT_PARAM = 127;
   private static final int VANILLA_PISTON_ANIMATION_TICKS = 2;
   private static final int CRANK_ANIMATION_TICKS = 4;
   private static final int TICKS_CRANK_KEEPS_WINDING_AFTER_LAST_USE = 5;
   private static final int MAX_SIDEWAYS_ROPE_LENGTH = 7;
   private int ticksUntilNextAnalogStep = 0;
   private long lastAnalogDriveTick = -1L;
   private long lastCrankTick = -100L;
   private boolean crankExtending = false;

   public PulleyBlockTile(BlockPos pos, BlockState state) {
      super(ModRegistry.PULLEY_BLOCK_TILE.get(), pos, state);
   }

   public static ModBlockProperties.Winding getWindingOf(Item item) {
      boolean isChain = item instanceof BlockItem bi && bi.getBlock() instanceof ChainBlock || item.builtInRegistryHolder().is(ModTags.CHAINS);
      if (isChain) {
         return ModBlockProperties.Winding.CHAIN;
      } else {
         return item.builtInRegistryHolder().is(ModTags.ROPES) ? ModBlockProperties.Winding.ROPE : ModBlockProperties.Winding.NONE;
      }
   }

   public static boolean canBeWound(Item item) {
      return getWindingOf(item) != ModBlockProperties.Winding.NONE;
   }

   public void serverSideUpdateWhenChanged(Provider registries) {
      super.serverSideUpdateWhenChanged(registries);
      ModBlockProperties.Winding winding = getWindingOf(this.getDisplayedItem().getItem());
      BlockState state = this.getBlockState();
      if (state.getValue(PulleyBlock.WINDING) != winding) {
         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)state.setValue(PulleyBlock.WINDING, winding));
      }
   }

   @Nullable
   public AbstractContainerMenu createMenu(int i, Inventory inventory) {
      return new PulleyContainerMenu(i, inventory, this);
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return canBeWound(stack.getItem());
   }

   public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
      return this.canPlaceItem(index, stack);
   }

   public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
      return true;
   }

   public int getMaxStackSize() {
      return 64;
   }

   public boolean needsToUpdateClientWhenChanged() {
      return true;
   }

   public boolean windByRotation(Rotation rot) {
      if (rot == Rotation.CLOCKWISE_90) {
         return this.moveRopeOneBlock(false, 2);
      } else {
         return rot == Rotation.COUNTERCLOCKWISE_90 ? this.moveRopeOneBlock(true, 2) : false;
      }
   }

   public void windByAnalogRotation(boolean extending, float speed) {
      long now = this.level.getGameTime();
      boolean driverPaused = this.lastAnalogDriveTick != now - 1L;
      if (driverPaused) {
         this.ticksUntilNextAnalogStep = 0;
      }

      this.lastAnalogDriveTick = now;
      if (this.ticksUntilNextAnalogStep > 0) {
         this.ticksUntilNextAnalogStep--;
      } else {
         int ticksPerStep = Math.max(2, TurnTableBlock.getPeriod((int)speed));
         this.moveRopeOneBlock(extending, ticksPerStep);
         this.ticksUntilNextAnalogStep = ticksPerStep;
      }
   }

   public void windByCrank(boolean extending) {
      this.lastCrankTick = this.level.getGameTime();
      this.crankExtending = extending;
      this.keepWindingWhileCranked();
   }

   public void keepWindingWhileCranked() {
      boolean stillCranking = this.level.getGameTime() - this.lastCrankTick <= 5L;
      if (stillCranking) {
         this.moveRopeOneBlock(this.crankExtending, 4);
         this.level.scheduleTick(this.worldPosition, this.getBlockState().getBlock(), 1);
      }
   }

   private boolean moveRopeOneBlock(boolean extending, int animationTicks) {
      if (CommonConfigs.Redstone.PULLEY_CONTINUOUS.get()) {
         return this.postMoveRopeColumnOneStepEvent(extending, animationTicks);
      } else {
         return extending
            ? this.extendInstantly(ROPE_HANG_DIRECTION, Integer.MAX_VALUE, true)
            : this.retractInstantly(ROPE_HANG_DIRECTION, Integer.MAX_VALUE, true);
      }
   }

   private boolean postMoveRopeColumnOneStepEvent(boolean extending, int animationTicks) {
      if (this.level instanceof ServerLevel serverLevel) {
         if (this.isRopeColumnAnimating()) {
            return false;
         }

         if (CommonConfigs.Redstone.COOPERATIVE_PULLEYS.get()) {
            this.registerAttemptSoCooperatorsCanJoin(serverLevel, animationTicks, pushDirection(extending));
         }

         serverLevel.blockEvent(this.worldPosition, this.getBlockState().getBlock(), 0, packEventParam(extending, animationTicks));
         return true;
      } else {
         return false;
      }
   }

   private void registerAttemptSoCooperatorsCanJoin(ServerLevel serverLevel, int animationTicks, Direction pushDir) {
      long now = serverLevel.getGameTime();
      ((PulleyCooperationData)ModData.COOPERATIVE_PULLEYS.getData(serverLevel)).markAttempting(this.worldPosition, animationTicks, pushDir, now);
      NetworkHelper.sendToAllClientPlayersInDefaultRange(
         serverLevel, this.worldPosition, new ClientBoundPulleyAttemptPacket(this.worldPosition, animationTicks, pushDir, now)
      );
   }

   private static int packEventParam(boolean extending, int animationTicks) {
      return (extending ? 1 : 0) | Math.min(animationTicks, 127) << 1;
   }

   private static boolean unpackExtending(int eventParam) {
      return (eventParam & 1) != 0;
   }

   private static int unpackAnimationTicks(int eventParam) {
      return eventParam >>> 1 & 127;
   }

   public boolean triggerEvent(int id, int param) {
      return id != 0 ? super.triggerEvent(id, param) : this.resolveAndMoveRopeColumnOnBothSides(unpackExtending(param), unpackAnimationTicks(param));
   }

   private boolean resolveAndMoveRopeColumnOnBothSides(boolean extending, int animationTicks) {
      Block ropeBlock = this.getWoundOrHangingRopeBlock();
      if (ropeBlock == null) {
         return false;
      }

      long now = this.level.getGameTime();
      boolean cooperative = CommonConfigs.Redstone.COOPERATIVE_PULLEYS.get();
      boolean alreadyMovedByCooperator = cooperative && PulleyCooperationData.wasMovedThisTick(this.level, this.worldPosition, now);
      boolean inputIsDroppedNotFailed = this.isRopeColumnAnimating() || alreadyMovedByCooperator;
      if (inputIsDroppedNotFailed) {
         return true;
      }

      if (!this.hasRopeOrRoomForOneStep(ropeBlock, extending)) {
         return false;
      }

      List<PulleyStructureResolver.RopeColumn> columnsMovingTogether = new ArrayList<>();
      columnsMovingTogether.add(new PulleyStructureResolver.RopeColumn(this.worldPosition, ropeBlock, ROPE_HANG_DIRECTION, extending));
      if (cooperative) {
         this.addCooperatingRopeColumns(columnsMovingTogether, ropeBlock, extending, animationTicks, now);
      }

      PulleyStructureResolver resolver = new PulleyStructureResolver(this.level, columnsMovingTogether);
      if (resolver.resolve() && !resolver.hasNothingToMove()) {
         if (!this.level.isClientSide) {
            for (BlockPos movingPulleyPos : resolver.getPulleysWhoseColumnMoves()) {
               if (this.level.getBlockEntity(movingPulleyPos) instanceof PulleyBlockTile movingPulley) {
                  movingPulley.onRopeColumnStartedMoving(ropeBlock, extending);
               }
            }
         }

         ContinuousPulleyMover.moveOneStep(this.level, resolver, animationTicks);
         if (cooperative) {
            for (PulleyStructureResolver.RopeColumn column : columnsMovingTogether) {
               PulleyCooperationData.markMovedThisTick(this.level, column.pulleyPos(), now);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private void addCooperatingRopeColumns(List<PulleyStructureResolver.RopeColumn> columns, Block ropeBlock, boolean extending, int animationTicks, long now) {
      for (BlockPos cooperatorPos : PulleyCooperationData.getCooperators(this.level, this.worldPosition, animationTicks, pushDirection(extending), now)) {
         if (this.level.isLoaded(cooperatorPos)
            && this.level.getBlockEntity(cooperatorPos) instanceof PulleyBlockTile cooperator
            && cooperator.canMoveTogetherWithColumnOf(ropeBlock, extending)) {
            columns.add(new PulleyStructureResolver.RopeColumn(cooperatorPos, ropeBlock, ROPE_HANG_DIRECTION, extending));
         }
      }
   }

   private boolean canMoveTogetherWithColumnOf(Block otherRopeBlock, boolean extending) {
      return !this.isRopeColumnAnimating() && this.getWoundOrHangingRopeBlock() == otherRopeBlock && this.hasRopeOrRoomForOneStep(otherRopeBlock, extending);
   }

   private boolean hasRopeOrRoomForOneStep(Block ropeBlock, boolean extending) {
      ItemStack stack = this.getDisplayedItem();
      return extending ? stack.is(ropeBlock.asItem()) : stack.isEmpty() || stack.is(ropeBlock.asItem()) && stack.getCount() < stack.getMaxStackSize();
   }

   private boolean isRopeColumnAnimating() {
      Block moving = ModRegistry.MOVING_PULLEY_BLOCK.get();
      BlockPos firstSlot = this.worldPosition.relative(ROPE_HANG_DIRECTION);
      return this.level.getBlockState(firstSlot).is(moving) || this.level.getBlockState(firstSlot.relative(ROPE_HANG_DIRECTION)).is(moving);
   }

   private static Direction pushDirection(boolean extending) {
      return extending ? ROPE_HANG_DIRECTION : ROPE_HANG_DIRECTION.getOpposite();
   }

   @Nullable
   private Block getWoundOrHangingRopeBlock() {
      ItemStack stack = this.getDisplayedItem();
      if (!stack.isEmpty() && stack.getItem() instanceof BlockItem bi) {
         return bi.getBlock();
      }

      if (this.level == null) {
         return null;
      }

      Block hanging = this.level.getBlockState(this.worldPosition.relative(ROPE_HANG_DIRECTION)).getBlock();
      return canBeWound(hanging.asItem()) ? hanging : null;
   }

   private void onRopeColumnStartedMoving(Block ropeBlock, boolean extending) {
      ItemStack stack = this.getDisplayedItem();
      if (extending) {
         if (stack.isEmpty() || !stack.is(ropeBlock.asItem())) {
            return;
         }

         stack.shrink(1);
         this.setChanged();
      } else if (stack.isEmpty()) {
         this.setDisplayedItem(new ItemStack(ropeBlock));
      } else if (stack.is(ropeBlock.asItem()) && stack.getCount() < stack.getMaxStackSize()) {
         stack.grow(1);
         this.setChanged();
      }

      this.playWindingSound(ropeBlock, extending);
   }

   private void playWindingSound(Block ropeBlock, boolean extending) {
      SoundType soundType = ropeBlock.defaultBlockState().getSoundType();
      this.level
         .playSound(
            null,
            this.worldPosition,
            extending ? soundType.getPlaceSound() : soundType.getBreakSound(),
            SoundSource.BLOCKS,
            (soundType.getVolume() + 1.0F) / 2.0F,
            soundType.getPitch() * 0.8F
         );
   }

   public boolean retractInstantly(Direction ropeDir, int maxDist, boolean storeRetractedRope) {
      ItemStack stack = this.getDisplayedItem();
      boolean startsNewStack = false;
      if (stack.isEmpty()) {
         Item hangingItem = this.level.getBlockState(this.worldPosition.below()).getBlock().asItem();
         if (!canBeWound(hangingItem)) {
            return false;
         }

         stack = new ItemStack(hangingItem);
         startsNewStack = true;
      }

      if (stack.getCount() + 1 <= stack.getMaxStackSize() && stack.getItem() instanceof BlockItem bi) {
         Block var10 = bi.getBlock();
         boolean success = InstantPulleyMover.removeRope(this.worldPosition.relative(ropeDir), this.level, var10, ropeDir, maxDist);
         if (success) {
            this.playWindingSound(var10, false);
            if (startsNewStack) {
               this.setDisplayedItem(stack);
            } else if (storeRetractedRope) {
               stack.grow(1);
            }

            this.setChanged();
         }

         return success;
      } else {
         return false;
      }
   }

   public boolean extendInstantly(Direction ropeDir, int maxDist, boolean spendWoundRope) {
      ItemStack stack = this.getDisplayedItem();
      if (stack.getCount() >= 1 && stack.getItem() instanceof BlockItem bi) {
         Block var8 = bi.getBlock();
         boolean success = InstantPulleyMover.addRope(this.worldPosition.relative(ropeDir), this.level, null, InteractionHand.MAIN_HAND, var8, ropeDir, maxDist);
         if (success) {
            this.playWindingSound(var8, true);
            if (spendWoundRope) {
               stack.shrink(1);
               this.setChanged();
            }
         }

         return success;
      } else {
         return false;
      }
   }

   public boolean passRopeThroughInstantly(Block ropeBlock, Direction incomingRopeDir, boolean extending) {
      if (CommonConfigs.Redstone.PULLEY_CONTINUOUS.get()) {
         return false;
      }

      ItemStack stack = this.getDisplayedItem();
      if (stack.isEmpty()) {
         if (!extending) {
            return false;
         }

         this.setDisplayedItem(new ItemStack(ropeBlock));
         return true;
      } else {
         if (!stack.is(ropeBlock.asItem())) {
            return false;
         }

         BlockState state = this.getBlockState();
         Axis axis = (Axis)state.getValue(PulleyBlock.AXIS);
         if (axis == incomingRopeDir.getAxis()) {
            return false;
         }

         this.level.setBlockAndUpdate(this.worldPosition, (BlockState)state.cycle(PulleyBlock.FLIPPED));
         Direction[] ropeExitOrder = incomingRopeDir.getAxis().isHorizontal()
            ? new Direction[]{Direction.DOWN}
            : new Direction[]{incomingRopeDir, incomingRopeDir.getClockWise(axis), incomingRopeDir.getCounterClockWise(axis)};
         List<Direction> exitsWithoutRope = new ArrayList<>();

         for (Direction exitDir : ropeExitOrder) {
            boolean ropeAlreadyExitsHere = InstantPulleyMover.isCorrectRope(ropeBlock, this.level.getBlockState(this.worldPosition.relative(exitDir)), exitDir);
            if (ropeAlreadyExitsHere) {
               return this.moveRopeInstantlyAtExit(exitDir, extending);
            }

            exitsWithoutRope.add(exitDir);
         }

         for (Direction exitDir : exitsWithoutRope) {
            if (this.moveRopeInstantlyAtExit(exitDir, extending)) {
               return true;
            }
         }

         boolean unwindsOwnRopeInstead = !extending;
         if (unwindsOwnRopeInstead) {
            stack.shrink(1);
            this.setChanged();
            return true;
         } else {
            return false;
         }
      }
   }

   private boolean moveRopeInstantlyAtExit(Direction exitDir, boolean extending) {
      int maxDist = exitDir == Direction.DOWN ? Integer.MAX_VALUE : 7;
      return extending ? this.extendInstantly(exitDir, maxDist, false) : this.retractInstantly(exitDir, maxDist, false);
   }
}

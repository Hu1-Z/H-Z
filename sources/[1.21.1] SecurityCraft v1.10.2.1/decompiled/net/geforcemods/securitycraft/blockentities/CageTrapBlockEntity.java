package net.geforcemods.securitycraft.blockentities;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.api.Option;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.geforcemods.securitycraft.blocks.CageTrapBlock;
import net.geforcemods.securitycraft.blocks.reinforced.HorizontalReinforcedIronBars;
import net.geforcemods.securitycraft.blocks.reinforced.ReinforcedIronBarsBlock;
import net.geforcemods.securitycraft.misc.ModuleType;
import net.geforcemods.securitycraft.util.ITickingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.apache.commons.lang3.tuple.Pair;

public class CageTrapBlockEntity extends DisguisableBlockEntity implements ITickingBlockEntity {
   private static final int BLOCK_PLACEMENTS_PER_TICK = 4;
   private final Option.BooleanOption shouldCaptureMobsOption = new Option.BooleanOption("captureMobs", false);
   private final Option.DisabledOption disabled = new Option.DisabledOption(false);
   private final Option.IgnoreOwnerOption ignoreOwner = new Option.IgnoreOwnerOption(true);
   private final List<Pair<BlockPos, BlockState>> multiblockModifyQueue = new ArrayList<>();

   public CageTrapBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType<?>)SCContent.CAGE_TRAP_BLOCK_ENTITY.get(), pos, state);
   }

   @Override
   public void tick(Level level, BlockPos pos, BlockState state) {
      if (!this.multiblockModifyQueue.isEmpty()) {
         label31:
         for (int i = 0; i < 4; i++) {
            while (!this.multiblockModifyQueue.isEmpty()) {
               Pair<BlockPos, BlockState> toPlace = this.multiblockModifyQueue.removeFirst();
               BlockState stateInLevel = level.getBlockState((BlockPos)toPlace.getLeft());
               BlockState stateToPlace = (BlockState)toPlace.getRight();
               BlockPos placeLocation = (BlockPos)toPlace.getLeft();
               if (stateInLevel != stateToPlace) {
                  if (stateInLevel.canBeReplaced()) {
                     SoundType soundType = stateToPlace.getSoundType(level, placeLocation, null);
                     level.setBlockAndUpdate(placeLocation, stateToPlace);
                     level.playSound(null, placeLocation, soundType.getPlaceSound(), SoundSource.BLOCKS, soundType.getVolume(), soundType.getPitch());
                     level.gameEvent(null, GameEvent.BLOCK_PLACE, placeLocation);
                     BlockEntity placedBe = level.getBlockEntity(placeLocation);
                     if (placedBe instanceof OwnableBlockEntity ownable) {
                        ownable.setOwner(this.getOwner().getUUID(), this.getOwner().getName());
                     }

                     if (placedBe instanceof ReinforcedIronBarsBlockEntity ironBarsBe) {
                        ironBarsBe.setCanDrop(false);
                     }
                  }
                  continue label31;
               }
            }

            return;
         }
      }
   }

   public void assembleIronBars() {
      BlockPos topMiddle = this.worldPosition.above(4);
      this.loopIronBarPositions(
         this.worldPosition.mutable(),
         barPos -> {
            if (barPos.equals(topMiddle)) {
               this.multiblockModifyQueue
                  .add(Pair.of(barPos.immutable(), ((HorizontalReinforcedIronBars)SCContent.HORIZONTAL_REINFORCED_IRON_BARS.get()).defaultBlockState()));
            } else {
               this.multiblockModifyQueue
                  .add(Pair.of(barPos.immutable(), ((ReinforcedIronBarsBlock)SCContent.REINFORCED_IRON_BARS.get()).getStateForPlacement(this.level, barPos)));
            }
         }
      );
      this.level.setBlockAndUpdate(this.worldPosition, (BlockState)this.blockState.setValue(CageTrapBlock.DEACTIVATED, true));
      this.level.playSound(null, this.worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 3.0F, 1.0F);
   }

   public void disassembleIronBars() {
      if (!this.level.isClientSide()
         && this.level.getBlockEntity(this.worldPosition) instanceof CageTrapBlockEntity be
         && (Boolean)this.blockState.getValue(CageTrapBlock.DEACTIVATED)) {
         be.loopIronBarPositions(this.worldPosition.mutable(), barPos -> {
            if (this.level.getBlockEntity(barPos) instanceof IOwnable ownableBar && be.getOwner().owns(ownableBar)) {
               Block barBlock = this.level.getBlockState(barPos).getBlock();
               if (barBlock == SCContent.REINFORCED_IRON_BARS.get() || barBlock == SCContent.HORIZONTAL_REINFORCED_IRON_BARS.get()) {
                  this.level.destroyBlock(barPos, false);
               }
            }
         });
      }
   }

   public void loopIronBarPositions(MutableBlockPos pos, Consumer<MutableBlockPos> positionAction) {
      pos.move(-1, 1, -1);

      for (int y = 0; y < 4; y++) {
         for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
               if (x != 1 || z != 1 || y == 3) {
                  positionAction.accept(pos);
               }

               pos.move(0, 0, 1);
            }

            pos.move(1, 0, -3);
         }

         pos.move(-3, 1, 0);
      }
   }

   @Override
   public ModuleType[] acceptedModules() {
      return new ModuleType[]{ModuleType.DISGUISE, ModuleType.ALLOWLIST};
   }

   public boolean capturesMobs() {
      return (Boolean)this.shouldCaptureMobsOption.get();
   }

   public boolean isDisabled() {
      return (Boolean)this.disabled.get();
   }

   @Override
   public boolean ignoresOwner() {
      return (Boolean)this.ignoreOwner.get();
   }

   @Override
   public Option<?>[] customOptions() {
      return new Option[]{this.shouldCaptureMobsOption, this.disabled, this.ignoreOwner};
   }
}

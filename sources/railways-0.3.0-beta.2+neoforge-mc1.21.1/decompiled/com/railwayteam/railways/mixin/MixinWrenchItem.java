package com.railwayteam.railways.mixin;

import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.content.trains.station.StationBlock;
import com.simibubi.create.content.trains.station.StationBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = WrenchItem.class, remap = false)
public abstract class MixinWrenchItem {
   @Inject(method = "useOn", at = @At("HEAD"), cancellable = true, remap = false)
   private void deployerWrenchStationInteraction(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
      Player player = context.getPlayer();
      if (player != null) {
         if (player instanceof DeployerFakePlayer deployerFakePlayer) {
            Level level = context.getLevel();
            BlockPos pos = context.getClickedPos();
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof StationBlock) {
               if (!level.isClientSide) {
                  if (level.getBlockEntity(pos) instanceof StationBlockEntity stationBe) {
                     GlobalStation var12 = stationBe.getStation();
                     boolean isAssemblyMode = (Boolean)state.getValue(StationBlock.ASSEMBLING);
                     if (var12 == null || var12.getPresentTrain() != null || !stationBe.isAssembling() && !stationBe.tryEnterAssemblyMode()) {
                        BlockState newState = null;
                        if (!isAssemblyMode) {
                           newState = (BlockState)state.setValue(StationBlock.ASSEMBLING, true);
                        }

                        if (this.disassembleAndEnterMode(deployerFakePlayer, stationBe)) {
                           if (newState != null) {
                              level.setBlock(pos, newState, 3);
                              stationBe.refreshBlockState();
                              stationBe.refreshAssemblyInfo();
                           }

                           cir.setReturnValue(InteractionResult.SUCCESS);
                        }
                     } else {
                        stationBe.assemble(deployerFakePlayer.getUUID());
                        if (isAssemblyMode) {
                           level.setBlock(pos, (BlockState)state.setValue(StationBlock.ASSEMBLING, false), 3);
                           stationBe.refreshBlockState();
                        }

                        cir.setReturnValue(InteractionResult.SUCCESS);
                     }
                  }
               }
            }
         }
      }
   }

   private boolean disassembleAndEnterMode(ServerPlayer sender, StationBlockEntity te) {
      GlobalStation station = te.getStation();
      if (station != null) {
         Train train = station.getPresentTrain();
         BlockPos trackPosition = te.edgePoint.getGlobalPosition();
         ItemStack schedule = train == null ? ItemStack.EMPTY : train.runtime.returnSchedule(te.getLevel().registryAccess());
         if (train != null && !train.disassemble(te.getAssemblyDirection(), trackPosition.above())) {
            return false;
         }

         this.dropSchedule(sender, te, schedule);
      }

      return te.tryEnterAssemblyMode();
   }

   private void dropSchedule(ServerPlayer player, StationBlockEntity te, ItemStack schedule) {
      if (!schedule.isEmpty()) {
         ItemEntity itemEntity = new ItemEntity(
            te.getLevel(), te.getBlockPos().getX() + 0.5, te.getBlockPos().getY() + 1.5, te.getBlockPos().getZ() + 0.5, schedule
         );
         itemEntity.setDefaultPickUpDelay();
         te.getLevel().addFreshEntity(itemEntity);
      }
   }
}

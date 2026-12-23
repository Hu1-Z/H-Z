package com.mrh0.createaddition.mixin;

import com.mrh0.createaddition.compat.simulated.DockEnergyStorage;
import com.mrh0.createaddition.compat.simulated.DockingConnectorBEAccess;
import com.mrh0.createaddition.config.CommonConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "dev.simulated_team.simulated.content.blocks.docking_connector.DockingConnectorBlockEntity")
public abstract class DockingConnectorBEMixin implements DockingConnectorBEAccess {
   @Unique
   private DockEnergyStorage energyStorage;
   @Shadow
   public BlockPos otherConnectorPosition;

   @Inject(method = "<init>", at = @At("TAIL"), remap = false)
   private void onInit(BlockEntityType<?> type, BlockPos pos, BlockState state, CallbackInfo ci) {
      this.energyStorage = new DockEnergyStorage((BlockEntity)this, CommonConfig.DOCKING_CONNECTOR_CAPACITY.getAsInt());
   }

   @Inject(
      method = "setDock",
      at = @At(
         value = "INVOKE",
         target = "Ldev/simulated_team/simulated/content/blocks/docking_connector/DockingConnectorTank;connect(Lnet/minecraft/core/BlockPos;Ldev/simulated_team/simulated/content/blocks/docking_connector/DockingConnectorTank;)V",
         shift = Shift.AFTER
      ),
      remap = false
   )
   private void onConnect(CallbackInfo ci) {
      BlockPos otherPos = this.otherConnectorPosition;
      if (otherPos != null) {
         Level level = ((BlockEntity)this).getLevel();
         if (level != null) {
            if (level.getBlockEntity(otherPos) instanceof DockingConnectorBEAccess otherAccess) {
               this.energyStorage.connect(otherPos, otherAccess.getEnergyStorage());
            }
         }
      }
   }

   @Inject(
      method = "unDock",
      at = @At(
         value = "INVOKE",
         target = "Ldev/simulated_team/simulated/content/blocks/docking_connector/DockingConnectorTank;disconnect()V",
         shift = Shift.AFTER
      ),
      remap = false
   )
   private void onDisconnect(CallbackInfo ci) {
      this.energyStorage.disconnect();
   }

   @Override
   public DockEnergyStorage getEnergyStorage() {
      return this.energyStorage;
   }
}

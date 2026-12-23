package top.cnpcplus.mixin;

import java.util.UUID;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.station.StationOperator;

@Mixin(value = BaseContainerBlockEntity.class, remap = false)
public abstract class MixinStationOperator implements StationOperator {
   @Unique
   private UUID cnpcplus$operator;

   @Unique
   @Override
   public UUID cnpcplus$getOperator() {
      return this.cnpcplus$operator;
   }

   @Unique
   @Override
   public void cnpcplus$setOperator(UUID id) {
      this.cnpcplus$operator = id;
      ((BlockEntity)this).setChanged();
   }

   @Inject(method = "loadAdditional", at = @At("TAIL"), require = 1)
   private void cnpcplus$load(CompoundTag tag, Provider registries, CallbackInfo ci) {
      this.cnpcplus$operator = tag.hasUUID("CNPCPlusOperator") ? tag.getUUID("CNPCPlusOperator") : null;
   }

   @Inject(method = "saveAdditional", at = @At("TAIL"), require = 1)
   private void cnpcplus$save(CompoundTag tag, Provider registries, CallbackInfo ci) {
      if (this.cnpcplus$operator != null) {
         tag.putUUID("CNPCPlusOperator", this.cnpcplus$operator);
      }
   }

   @Inject(
      method = "createMenu(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/entity/player/Player;)Lnet/minecraft/world/inventory/AbstractContainerMenu;",
      at = @At("RETURN"),
      require = 1
   )
   private void cnpcplus$opened(int id, Inventory inventory, Player player, CallbackInfoReturnable<AbstractContainerMenu> cir) {
      if (cir.getReturnValue() != null
         && !player.level().isClientSide
         && (this instanceof BrewingStandBlockEntity || this instanceof AbstractFurnaceBlockEntity)) {
         this.cnpcplus$setOperator(player.getUUID());
      }
   }
}

package com.copycatsplus.copycats.mixin.foundation.copycat;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CopycatBlockEntity.class, remap = false)
public abstract class CopycatBlockEntityMixin implements ICopycatBlockEntity {
   @Shadow
   private BlockState material;
   @Shadow
   private ItemStack consumedItem;
   @Unique
   private boolean copycats$enableCT = true;

   @Override
   public boolean isCTEnabled() {
      return this.copycats$enableCT;
   }

   @Override
   public void setMaterialInternal(BlockState material) {
      this.material = material;
   }

   @Override
   public void setConsumedItemInternal(ItemStack consumedItem) {
      this.consumedItem = consumedItem;
   }

   @Override
   public void setCTEnabledInternal(boolean value) {
      this.copycats$enableCT = value;
   }

   @Unique
   @Override
   public void onLoad() {
      ICopycatBlockEntity.super.onLoad();
   }

   @Inject(
      at = @At("HEAD"),
      method = "write(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;)V"
   )
   private void writeCT(CompoundTag tag, Provider registries, ItemStack stack, BlockState material, CallbackInfo ci) {
      tag.putBoolean("EnableCT", this.copycats$enableCT);
   }

   @Inject(at = @At("HEAD"), method = "read(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/HolderLookup$Provider;Z)V")
   private void readCT(CompoundTag tag, Provider registries, boolean clientPacket, CallbackInfo ci) {
      if (tag.contains("EnableCT")) {
         this.copycats$enableCT = tag.getBoolean("EnableCT");
      } else {
         this.copycats$enableCT = true;
      }
   }
}

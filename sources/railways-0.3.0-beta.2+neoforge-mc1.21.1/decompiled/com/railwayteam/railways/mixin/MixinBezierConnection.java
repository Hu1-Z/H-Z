package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.railwayteam.railways.registry.CRTags;
import com.simibubi.create.content.trains.track.BezierConnection;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = BezierConnection.class, remap = false)
public abstract class MixinBezierConnection implements IHasTrackCasing {
   @Shadow
   public Couple<BlockPos> bePositions;
   protected Block trackCasing;
   protected boolean isShiftedDown;

   @Shadow
   public abstract Vec3 getPosition(double var1);

   @Nullable
   @Override
   public Block getTrackCasing() {
      return this.trackCasing;
   }

   @Override
   public void setTrackCasing(@Nullable Block trackCasing) {
      if (trackCasing == null || !CRTags.AllBlockTags.TRACK_CASING_BLACKLIST.matches(trackCasing)) {
         this.trackCasing = trackCasing;
      }
   }

   @Override
   public boolean isAlternate() {
      return this.isShiftedDown;
   }

   @Override
   public void setAlternate(boolean alternate) {
      this.isShiftedDown = alternate;
   }

   @Inject(method = "write(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/nbt/CompoundTag;", at = @At("RETURN"), cancellable = true, remap = true)
   private void write(
      BlockPos localTo,
      CallbackInfoReturnable<CompoundTag> cir,
      @Local(ordinal = 0) Couple<BlockPos> tePositions,
      @Local(ordinal = 1) Couple<Vec3> starts,
      @Local CompoundTag compound
   ) {
      if (this.getTrackCasing() != null) {
         if (BuiltInRegistries.BLOCK.getKey(this.getTrackCasing()).toString().equals("minecraft:block")) {
            Railways.LOGGER
               .error(
                  "NBTwrite trackCasing was minecraft:block!!! for BezierConnection: starts="
                     + starts
                     + ", primary="
                     + tePositions.getFirst()
                     + ", secondary="
                     + tePositions.getSecond()
                     + ", casing: "
                     + this.getTrackCasing()
               );
         } else {
            compound.putString("Casing", BuiltInRegistries.BLOCK.getKey(this.getTrackCasing()).toString());
         }
      }

      compound.putBoolean("ShiftDown", this.isAlternate());
      cir.setReturnValue(compound);
   }

   @Inject(method = "write(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At("RETURN"), remap = true)
   private void netWrite(FriendlyByteBuf buffer, CallbackInfo ci) {
      buffer.writeBoolean(this.getTrackCasing() != null);
      if (this.getTrackCasing() != null) {
         buffer.writeResourceLocation(BuiltInRegistries.BLOCK.getKey(this.getTrackCasing()));
         buffer.writeBoolean(this.isAlternate());
      }
   }

   @Inject(method = "<init>(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/core/BlockPos;)V", at = @At("RETURN"), remap = true)
   private void nbtConstructor(CompoundTag compound, BlockPos localTo, CallbackInfo ci) {
      if (compound.contains("Casing", 8)) {
         if (compound.getString("Casing").equals("minecraft:block")) {
            Railways.LOGGER
               .error(
                  "NBTCtor trackCasing was minecraft:block!!! for BezierConnection: primary={}, secondary={}",
                  this.bePositions.getFirst(),
                  this.bePositions.getSecond()
               );
         }

         this.setTrackCasing((Block)BuiltInRegistries.BLOCK.get(ResourceLocation.parse(compound.getString("Casing"))));
      }

      if (compound.contains("ShiftDown", 1)) {
         this.setAlternate(compound.getBoolean("ShiftDown"));
      } else {
         this.setAlternate(false);
      }
   }

   @Inject(method = "<init>(Lnet/minecraft/network/FriendlyByteBuf;)V", at = @At("RETURN"), remap = true)
   private void byteBufConstructor(FriendlyByteBuf buffer, CallbackInfo ci) {
      if (buffer.readBoolean()) {
         this.setTrackCasing((SlabBlock)BuiltInRegistries.BLOCK.get(buffer.readResourceLocation()));
         this.setAlternate(buffer.readBoolean());
      } else {
         this.setTrackCasing(null);
      }
   }

   @Inject(method = "spawnItems", at = @At("TAIL"))
   private void spawnCasing(Level level, CallbackInfo ci) {
      if (this.getTrackCasing() != null) {
         Vec3 origin = Vec3.atLowerCornerOf((Vec3i)this.bePositions.getFirst());
         Vec3 spawnPos = this.getPosition(0.5);
         ItemEntity entity = new ItemEntity(level, spawnPos.x, spawnPos.y, spawnPos.z, new ItemStack(this.getTrackCasing()));
         entity.setDefaultPickUpDelay();
         level.addFreshEntity(entity);
      }
   }

   @Inject(method = "addItemsToPlayer", at = @At("TAIL"))
   private void addCasingItem(Player player, CallbackInfo ci) {
      if (this.getTrackCasing() != null) {
         Inventory inv = player.getInventory();
         inv.placeItemBackInInventory(new ItemStack(this.getTrackCasing()));
      }
   }
}

package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolbox;
import com.railwayteam.railways.util.EntityUtils;
import com.simibubi.create.content.equipment.toolbox.ToolboxBlockEntity;
import com.simibubi.create.content.equipment.toolbox.ToolboxHandler;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ToolboxHandler.class, remap = false)
public abstract class MixinToolboxHandler {
   @Shadow
   public static void syncData(Player player) {
      throw new AssertionError();
   }

   @Inject(method = {"onLoad", "onUnload"}, at = @At("HEAD"), cancellable = true)
   private static void railways$keepMountedToolboxesOutOfMap(ToolboxBlockEntity be, CallbackInfo ci) {
      if (be instanceof MountedToolbox) {
         ci.cancel();
      }
   }

   @Inject(
      method = "entityTick",
      remap = false,
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;isLoaded(Lnet/minecraft/core/BlockPos;)Z", remap = true)
   )
   private static void railways$connectConductorToolboxes(
      Entity entity,
      Level world,
      CallbackInfo ci,
      @Local ServerPlayer player,
      @Local(ordinal = 0) CompoundTag compound,
      @Local(ordinal = 0) int i,
      @Local String key,
      @Local(ordinal = 1) CompoundTag data,
      @Local(ordinal = 1) int slot
   ) {
      if (data.hasUUID("EntityUUID") && world instanceof ServerLevel level) {
         UUID uuid = data.getUUID("EntityUUID");
         if (level.getEntity(uuid) instanceof ConductorEntity conductor) {
            MountedToolbox toolbox = conductor.getToolbox();
            if (toolbox != null) {
               toolbox.connectPlayer(slot, player, i);
            }
         } else {
            compound.remove(key);
            syncData(player);
         }
      }
   }

   @ModifyVariable(
      method = "unequip",
      remap = false,
      at = @At(
         value = "INVOKE_ASSIGN",
         target = "Lnet/minecraft/world/level/Level;getBlockEntity(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/entity/BlockEntity;",
         remap = true
      )
   )
   private static BlockEntity railways$getConductorToolbox(BlockEntity be, Player player, int hotbarSlot, boolean keepItems) {
      if (player.level() instanceof ServerLevel level) {
         CompoundTag var11 = EntityUtils.getPersistentData(player).getCompound("CreateToolboxData");
         String key = String.valueOf(hotbarSlot);
         CompoundTag data = var11.getCompound(key);
         if (!data.hasUUID("EntityUUID")) {
            return be;
         }

         UUID uuid = data.getUUID("EntityUUID");
         return (BlockEntity)(level.getEntity(uuid) instanceof ConductorEntity conductor && conductor.isCarryingToolbox() ? conductor.getToolbox() : be);
      } else {
         return be;
      }
   }

   @Inject(method = "getNearest", at = @At("RETURN"))
   private static void railways$findNearbyConductors(LevelAccessor world, Player player, int maxAmount, CallbackInfoReturnable<List<ToolboxBlockEntity>> cir) {
      List<ToolboxBlockEntity> toolboxes = (List<ToolboxBlockEntity>)cir.getReturnValue();
      Set<ConductorEntity> conductors = (Set<ConductorEntity>)ConductorEntity.WITH_TOOLBOXES.get(world);
      if (!conductors.isEmpty()) {
         Vec3 playerPos = player.position();
         double maxRangeSqr = Math.pow(ToolboxHandler.getMaxRange(player), 2.0);

         for (ConductorEntity conductor : conductors) {
            if (ToolboxHandler.distance(playerPos, conductor.blockPosition()) < maxRangeSqr) {
               toolboxes.add(conductor.getToolbox());
            }
         }

         toolboxes.sort((be1, be2) -> {
            double d1 = ToolboxHandler.distance(playerPos, be1.getBlockPos());
            double d2 = ToolboxHandler.distance(playerPos, be2.getBlockPos());
            return Double.compare(d1, d2);
         });
      }
   }
}

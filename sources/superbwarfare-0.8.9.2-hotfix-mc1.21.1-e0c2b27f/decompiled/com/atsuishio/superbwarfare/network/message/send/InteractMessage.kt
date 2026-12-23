package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.TraceTool
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Vec3i
import net.minecraft.nbt.CompoundTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.handling.IPayloadContext

public object InteractMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getMainHandItem()
      val tag: CompoundTag = NBTTool.getTag(stack)
      if (stack.is(ModItems.MONITOR.get() as Item)
         && tag.getBoolean("Using")
         && tag.getBoolean("Linked")
         && !player.getCooldowns().isOnCooldown(stack.getItem())) {
         val var10000: Level = player.level()
         val var10001: java.lang.String = tag.getString("LinkedDrone")
         val var10: DroneEntity = EntityFindUtil.findDrone(var10000, var10001)
         if (var10 == null) {
            return
         }

         val looking: Vec3 = Vec3.atLowerCornerOf(
            player.level()
               .clip(
                  ClipContext(var10.getEyePosition(), var10.getEyePosition().add(var10.getLookAngle().scale(2.0)), Block.OUTLINE, Fluid.NONE, player as Entity)
               )
               .getBlockPos() as Vec3i
         )
         val blockPos: BlockPos = BlockPos.containing(looking.x(), looking.y(), looking.z())
         if (player.level()
            .getBlockState(blockPos)
            .useItemOn(
               player.getMainHandItem(),
               player.level(),
               player as Player,
               InteractionHand.MAIN_HAND,
               BlockHitResult.miss(Vec3((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()), Direction.UP, blockPos)
            ) === ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            player.level()
               .getBlockState(blockPos)
               .useWithoutItem(
                  player.level(),
                  player as Player,
                  BlockHitResult.miss(Vec3((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()), Direction.UP, blockPos)
               )
            }

         val var11: Entity = TraceTool.findLookingEntity(var10, 2.0)
         if (var11 == null) {
            return
         }

         player.attack(var11)
         player.getCooldowns().addCooldown(stack.getItem(), 13)
      }
   }
}

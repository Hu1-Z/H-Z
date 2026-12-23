package com.atsuishio.superbwarfare.network.message.send

import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.misc.ArtilleryIndicatorItem
import com.atsuishio.superbwarfare.item.misc.FiringParametersItem
import com.atsuishio.superbwarfare.network.ServerPacketPayload
import com.atsuishio.superbwarfare.tools.SoundTool
import com.atsuishio.superbwarfare.tools.TraceTool
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Position
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.neoforged.neoforge.network.handling.IPayloadContext

public object SetFiringParametersMessage : ServerPacketPayload {
   public override fun IPayloadContext.handler() {
      val player: ServerPlayer = this.sender(`$this$handler`)
      val stack: ItemStack = player.getOffhandItem()
      val mainStack: ItemStack = player.getMainHandItem()
      var lookAtEntity: Boolean = false
      val lookingEntity: Entity = TraceTool.findLookingEntity(player as Entity, 520.0)
      val hitPos: BlockPos = player.level()
         .clip(
            ClipContext(
               player.getEyePosition(), player.getEyePosition().add(player.getViewVector(1.0F).scale(512.0)), Block.OUTLINE, Fluid.NONE, player as Entity
            )
         )
         .getBlockPos()
         if (lookingEntity != null && !player.isShiftKeyDown()) {
         lookAtEntity = true
      }

      if (stack.is(ModItems.FIRING_PARAMETERS.get() as Item)) {
         val item: FiringParametersItem.Parameters = firingParameters
         val pos: Boolean = item.isDepressed
         val parameters: Int = item.radius
         if (lookAtEntity) {
            val var10003: BlockPos = lookingEntity.blockPosition()
            firingParameters = stack
         } else {
            firingParameters = stack
         }

         val isDepressed: BlockPos = firingParameters.pos
         player.displayClientMessage(
            Component.translatable("tips.superbwarfare.mortar.target_pos")
               .withStyle(ChatFormatting.GRAY)
               .append(Component.literal("[${isDepressed.getX()},${isDepressed.getY()},${isDepressed.getZ()}]") as Component) as Component,
            true
         )
      }

      val var14: Item = mainStack.getItem()
      if (var14 is ArtilleryIndicatorItem) {
         val var10000: BlockPos
         if (lookAtEntity) {
            var10000 = BlockPos.containing(lookingEntity.getBoundingBox().getCenter() as Position)
         } else {
            var10000 = hitPos
         }

         val var16: FiringParametersItem.Parameters = firingParameters
         val var17: Boolean = var16.isDepressed
         val radius: Int = var16.radius
         firingParameters = mainStack
         player.displayClientMessage(
            Component.translatable("tips.superbwarfare.mortar.target_pos")
               .withStyle(ChatFormatting.GRAY)
               .append(Component.literal("[${var10000.getX()},${var10000.getY()},${var10000.getZ()}]") as Component) as Component,
            true
         )
         val var10001: Any = ModSounds.CANNON_ZOOM_IN.get()
         SoundTool.playLocalSound(player, var10001 as SoundEvent, 2.0F, 1.0F)
         (var14 as ArtilleryIndicatorItem).setTarget(mainStack, player as Player)
      }
   }
}

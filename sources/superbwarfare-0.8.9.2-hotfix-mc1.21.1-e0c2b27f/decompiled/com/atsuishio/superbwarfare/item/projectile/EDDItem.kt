package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.EDDEntity
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.Vec3

public open class EDDItem : Item(Properties()) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.edd").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   public open fun useOn(context: UseOnContext): InteractionResult {
      val pos: BlockPos = context.getClickedPos()
      val direction: Direction = context.getClickedFace()
      val relative: BlockPos = pos.relative(direction)
      val player: Player = context.getPlayer()
      val stack: ItemStack = context.getItemInHand()
      if (player != null) {
         if (!this.mayPlace(player, direction, stack, relative)) {
            return InteractionResult.FAIL
         }
      }

      if (direction.getAxis().isVertical()) {
         return InteractionResult.FAIL
      } else {
         val level: Level = context.getLevel()
         val var10003: LivingEntity = player as LivingEntity
         val var10010: Vec3 = context.getClickLocation()
         val entity: EDDEntity = EDDEntity(null, var10003, level, relative, direction, this.getCornerFromHit(direction, pos, var10010), 1, null)
         if (entity.survives()) {
            if (!level.isClientSide) {
               entity.playPlacementSound()
               level.gameEvent(player as Entity, GameEvent.ENTITY_PLACE as Holder, entity.position())
               level.addFreshEntity(entity as Entity)
            }

            stack.shrink(1)
            val var10000: InteractionResult = InteractionResult.sidedSuccess(level.isClientSide)
            return var10000
         } else {
            return InteractionResult.CONSUME
         }
      }
   }

   public open fun mayPlace(player: Player, direction: Direction, stack: ItemStack, pos: BlockPos): Boolean {
      return !player.level().isOutsideBuildHeight(pos) && player.mayUseItemAt(pos, direction, stack)
   }

   public fun getCornerFromHit(face: Direction, pos: BlockPos, hitVec: Vec3): Int {
      val x: Double = hitVec.x
val z: Double = hitVec.z
val top: Boolean = hitVec.y > pos.getY() + 0.5
var var10000: Boolean
      when (EDDItem.WhenMappings.$EnumSwitchMapping$0[face.ordinal()]) {
         1 -> var10000 = z < pos.getZ() + 0.5
         2 -> var10000 = z > pos.getZ() + 0.5
         3 -> var10000 = x < pos.getX() + 0.5
         4 -> var10000 = x > pos.getX() + 0.5
         else -> var10000 = false
      }

      return if (var10000 && top) 0 else (if (var10000) 1 else (if (!top) 2 else 3))
   }
}

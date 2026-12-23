package com.atsuishio.superbwarfare.item.misc

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.core.Direction.Axis
import net.minecraft.server.level.ServerLevel
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.Shapes

public abstract class AbstractDeployerItem : Item {
   open fun AbstractDeployerItem(properties: Properties) {
      super(properties)
   }

   public abstract fun spawnDeployedEntity(level: Level, player: Player): Entity {
   }

   public open fun useOn(context: UseOnContext): InteractionResult {
      val level: Level = context.getLevel()
      if (level !is ServerLevel) {
         return InteractionResult.SUCCESS
      } else {
         val stack: ItemStack = context.getItemInHand()
         val clickedPos: BlockPos = context.getClickedPos()
         val direction: Direction = context.getClickedFace()
         val var10000: Player = context.getPlayer()
         if (var10000 == null) {
            return InteractionResult.PASS
         } else {
            val pos: BlockPos = if ((level as ServerLevel).getBlockState(clickedPos).getCollisionShape(level as BlockGetter, clickedPos).isEmpty())
               clickedPos
               else
               clickedPos.relative(direction)
               val entity: Entity = this.spawnDeployedEntity(level, var10000)
            entity.setPos((double)pos.getX() + 0.5, (double)(pos.getY() + 1), (double)pos.getZ() + 0.5)
            val var10001: LevelReader = level as LevelReader
            val var10003: Boolean = !(clickedPos == pos) && direction === Direction.UP
            val var10004: AABB = entity.getBoundingBox()
            entity.moveTo((double)pos.getX() + 0.5, (double)pos.getY() + this.getYOffset(var10001, pos, var10003, var10004), (double)pos.getZ() + 0.5)
            (level as ServerLevel).addFreshEntity(entity)
            if (!var10000.getAbilities().instabuild) {
               stack.shrink(1)
            }

            (level as ServerLevel).gameEvent(var10000 as Entity, GameEvent.ENTITY_PLACE as Holder, clickedPos)
            return InteractionResult.CONSUME
         }
      }
   }

   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val itemstack: ItemStack = player.getItemInHand(hand)
      val hitResult: BlockHitResult = Item.getPlayerPOVHitResult(level, player, Fluid.SOURCE_ONLY)
      if (hitResult.getType() != Type.BLOCK) {
         val var11: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
         return var11
      } else if (level !is ServerLevel) {
         val var10: InteractionResultHolder = InteractionResultHolder.success(itemstack)
         return var10
      } else {
         val blockpos: BlockPos = hitResult.getBlockPos()
         if ((level as ServerLevel).getBlockState(blockpos).getBlock() !is LiquidBlock) {
            val var9: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
            return var9
         } else if ((level as ServerLevel).mayInteract(player, blockpos) && player.mayUseItemAt(blockpos, hitResult.getDirection(), itemstack)) {
            val entity: Entity = this.spawnDeployedEntity(level, player)
            entity.setPos((double)blockpos.getX() + 0.5, (double)blockpos.getY(), (double)blockpos.getZ() + 0.5)
            (level as ServerLevel).addFreshEntity(entity)
            if (!player.getAbilities().instabuild) {
               itemstack.shrink(1)
            }

            player.awardStat(Stats.ITEM_USED.get(this))
            level.gameEvent(player as Entity, GameEvent.ENTITY_PLACE as Holder, entity.position())
            val var8: InteractionResultHolder = InteractionResultHolder.consume(itemstack)
            return var8
         } else {
            val var10000: InteractionResultHolder = InteractionResultHolder.fail(itemstack)
            return var10000
         }
      }
   }

   public fun getYOffset(pLevel: LevelReader, pPos: BlockPos, pShouldOffsetYMore: Boolean, pBox: AABB): Double {
      var aabb: AABB = AABB(pPos)
      if (pShouldOffsetYMore) {
         val var10000: AABB = aabb.expandTowards(0.0, -1.0, 0.0)
         aabb = var10000
      }

      return 1 + Shapes.collide(Axis.Y, pBox, pLevel.getCollisions(null, aabb), (double)(if (pShouldOffsetYMore) -2 else -1))
   }
}

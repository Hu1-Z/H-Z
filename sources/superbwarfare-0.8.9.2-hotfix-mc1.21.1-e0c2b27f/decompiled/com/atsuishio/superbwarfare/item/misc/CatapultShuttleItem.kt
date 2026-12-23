package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.block.AircraftCatapultBlock
import com.atsuishio.superbwarfare.entity.misc.CatapultShuttleEntity
import com.atsuishio.superbwarfare.init.ModBlocks
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerLevel
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.Property
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type

public open class CatapultShuttleItem : AbstractDeployerItem {
   public override fun useOn(context: UseOnContext): InteractionResult {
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
            val blockstate: BlockState = (level as ServerLevel).getBlockState(clickedPos)
            if (!blockstate.is(ModBlocks.AIRCRAFT_CATAPULT.get() as Block)) {
               return InteractionResult.PASS
            } else {
               val pos: BlockPos = if (blockstate.getCollisionShape(level as BlockGetter, clickedPos).isEmpty()) clickedPos else clickedPos.relative(direction)
               val entity: Entity = this.spawnDeployedEntity(level, var10000)
               entity.setPos((double)pos.getX() + 0.5, (double)pos.getY() - (double)1, (double)pos.getZ() + 0.5)
               entity.setYRot(-this.getWorldYRot(level, pos, blockstate))
               (level as ServerLevel).addFreshEntity(entity)
               if (!var10000.getAbilities().instabuild) {
                  stack.shrink(1)
               }

               (level as ServerLevel).gameEvent(var10000 as Entity, GameEvent.ENTITY_PLACE as Holder, clickedPos)
               return InteractionResult.CONSUME
            }
         }
      }
   }

   public override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val itemstack: ItemStack = player.getItemInHand(hand)
      val hitResult: BlockHitResult = Item.getPlayerPOVHitResult(level, player, Fluid.SOURCE_ONLY)
      if (hitResult.getType() != Type.BLOCK) {
         val var13: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
         return var13
      } else if (level !is ServerLevel) {
         val var12: InteractionResultHolder = InteractionResultHolder.success(itemstack)
         return var12
      } else {
         val blockpos: BlockPos = hitResult.getBlockPos()
         val blockstate: BlockState = (level as ServerLevel).getBlockState(blockpos)
         if (!blockstate.is(ModBlocks.AIRCRAFT_CATAPULT.get() as Block)) {
            val var11: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
            return var11
         } else if (blockstate.getBlock() !is LiquidBlock) {
            val var10: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
            return var10
         } else if ((level as ServerLevel).mayInteract(player, blockpos) && player.mayUseItemAt(blockpos, hitResult.getDirection(), itemstack)) {
            val entity: Entity = this.spawnDeployedEntity(level, player)
            entity.setPos((double)blockpos.getX() + 0.5, (double)blockpos.getY() - (double)1, (double)blockpos.getZ() + 0.5)
            entity.setYRot(-this.getWorldYRot(level, blockpos, blockstate))
            (level as ServerLevel).addFreshEntity(entity)
            if (!player.getAbilities().instabuild) {
               itemstack.shrink(1)
            }

            player.awardStat(Stats.ITEM_USED.get(this))
            level.gameEvent(player as Entity, GameEvent.ENTITY_PLACE as Holder, entity.position())
            val var9: InteractionResultHolder = InteractionResultHolder.consume(itemstack)
            return var9
         } else {
            val var10000: InteractionResultHolder = InteractionResultHolder.fail(itemstack)
            return var10000
         }
      }
   }

   public override fun spawnDeployedEntity(level: Level, player: Player): Entity {
      return CatapultShuttleEntity(level)
   }

   private fun getWorldYRot(level: Level, pos: BlockPos, blockstate: BlockState): Float {
      val facing: Direction = blockstate.getValue(AircraftCatapultBlock.FACING as Property) as Direction
      val localDir: Vec3 = Vec3(facing.getStepX(), 0.0, facing.getStepZ())
      return (float)Math.toDegrees(Math.atan2(localDir.x, localDir.z))
   }
}

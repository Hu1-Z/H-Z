package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.init.ModEntities
import java.util.function.Predicate
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.server.level.ServerLevel
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.MobSpawnType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult.Type

@SourceDebugExtension(["SMAP\nTargetDeployerItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TargetDeployerItem.kt\ncom/atsuishio/superbwarfare/item/misc/TargetDeployerItem\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,124:1\n1#2:125\n*E\n"])
public class TargetDeployerItem : Item(Properties()) {
   public open fun useOn(pContext: UseOnContext): InteractionResult {
      val level: Level = pContext.getLevel()
      if (level !is ServerLevel) {
         return InteractionResult.SUCCESS
      } else {
         val itemstack: ItemStack = pContext.getItemInHand()
         val blockpos: BlockPos = pContext.getClickedPos()
         val direction: Direction = pContext.getClickedFace()
         val var11: BlockPos
         if ((level as ServerLevel).getBlockState(blockpos).getCollisionShape(level as BlockGetter, blockpos).isEmpty()) {
            var11 = blockpos
         } else {
            var11 = blockpos.relative(direction)
         }

         if (!(level as ServerLevel)
            .getEntities(
               null,
               (ModEntities.TARGET.get() as EntityType).getSpawnAABB((double)var11.getX() + 0.5, (double)var11.getY() + 0.5, (double)var11.getZ() + 0.5),
               IS_TARGET
            )
            .isEmpty()) {
            return InteractionResult.FAIL
         } else {
            val entity: TargetEntity = (ModEntities.TARGET.get() as EntityType)
               .spawn(
                  level as ServerLevel,
                  itemstack,
                  pContext.getPlayer(),
                  var11,
                  MobSpawnType.SPAWN_EGG,
                  true,
                  !(blockpos == var11) && direction === Direction.UP
               ) as TargetEntity
            if (entity != null) {
               val var10000: Player = pContext.getPlayer()
               if (var10000 != null) {
                  entity.facePlayer(var10000)
               }

               itemstack.shrink(1)
               (level as ServerLevel).gameEvent(pContext.getPlayer() as Entity, GameEvent.ENTITY_PLACE as Holder, blockpos)
            }

            return InteractionResult.CONSUME
         }
      }
   }

   public open fun use(pLevel: Level, pPlayer: Player, pHand: InteractionHand): InteractionResultHolder<ItemStack?> {
      val itemstack: ItemStack = pPlayer.getItemInHand(pHand)
      val blockhitresult: BlockHitResult = Item.getPlayerPOVHitResult(pLevel, pPlayer, Fluid.SOURCE_ONLY)
      if (blockhitresult.getType() != Type.BLOCK) {
         val var13: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
         return var13
      } else if (pLevel !is ServerLevel) {
         val var12: InteractionResultHolder = InteractionResultHolder.success(itemstack)
         return var12
      } else {
         val blockpos: BlockPos = blockhitresult.getBlockPos()
         if ((pLevel as ServerLevel).getBlockState(blockpos).getBlock() !is LiquidBlock) {
            val var11: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
            return var11
         } else if ((pLevel as ServerLevel).mayInteract(pPlayer, blockpos) && pPlayer.mayUseItemAt(blockpos, blockhitresult.getDirection(), itemstack)) {
            if (!(pLevel as ServerLevel)
               .getEntities(
                  null,
                  (ModEntities.TARGET.get() as EntityType)
                     .getSpawnAABB((double)blockpos.getX() + 0.5, (double)blockpos.getY() + 0.5, (double)blockpos.getZ() + 0.5),
                  IS_TARGET
               )
               .isEmpty()) {
               val var10: InteractionResultHolder = InteractionResultHolder.fail(itemstack)
               return var10
            } else {
               val entity: TargetEntity = (ModEntities.TARGET.get() as EntityType)
                  .spawn(pLevel as ServerLevel, itemstack, pPlayer, blockpos, MobSpawnType.SPAWN_EGG, false, false) as TargetEntity
               if (entity == null) {
                  val var9: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
                  return var9
               } else {
                  entity.facePlayer(pPlayer)
                  if (!pPlayer.getAbilities().instabuild) {
                     itemstack.shrink(1)
                  }

                  pPlayer.awardStat(Stats.ITEM_USED.get(this))
                  pLevel.gameEvent(pPlayer as Entity, GameEvent.ENTITY_PLACE as Holder, entity.position())
                  val var8: InteractionResultHolder = InteractionResultHolder.consume(itemstack)
                  return var8
               }
            }
         } else {
            val var10000: InteractionResultHolder = InteractionResultHolder.fail(itemstack)
            return var10000
         }
      }
   }

   public companion object {
      private final val IS_TARGET: Predicate<Entity?>
   }
}

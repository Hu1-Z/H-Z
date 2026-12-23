package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.atsuishio.superbwarfare.init.ModEntities
import java.util.function.Predicate
import javax.annotation.ParametersAreNonnullByDefault
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.ChatFormatting
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Holder
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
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
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.gameevent.GameEvent
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.HitResult.Type

@SourceDebugExtension(["SMAP\nDPSGeneratorDeployerItem.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DPSGeneratorDeployerItem.kt\ncom/atsuishio/superbwarfare/item/misc/DPSGeneratorDeployerItem\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,141:1\n1#2:142\n*E\n"])
public class DPSGeneratorDeployerItem : Item(Properties()) {
   @ParametersAreNonnullByDefault
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.dps_generator_deployer")
         .withStyle(ChatFormatting.GRAY)
         .withStyle(ChatFormatting.ITALIC)
         tooltipComponents.add(var10001)
   }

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
               (ModEntities.DPS_GENERATOR.get() as EntityType).getSpawnAABB((double)var11.getX() + 0.5, (double)var11.getY() + 0.5, (double)var11.getZ() + 0.5),
               IS_GENERATOR
            )
            .isEmpty()) {
            return InteractionResult.FAIL
         } else {
            val entity: DPSGeneratorEntity = (ModEntities.DPS_GENERATOR.get() as EntityType)
               .spawn(
                  level as ServerLevel,
                  itemstack,
                  pContext.getPlayer(),
                  var11,
                  MobSpawnType.SPAWN_EGG,
                  true,
                  !(blockpos == var11) && direction === Direction.UP
               ) as DPSGeneratorEntity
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

   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack?> {
      val itemstack: ItemStack = player.getItemInHand(hand)
      val blockhitresult: BlockHitResult = Item.getPlayerPOVHitResult(level, player, Fluid.SOURCE_ONLY)
      if (blockhitresult.getType() != Type.BLOCK) {
         val var13: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
         return var13
      } else if (level !is ServerLevel) {
         val var12: InteractionResultHolder = InteractionResultHolder.success(itemstack)
         return var12
      } else {
         val blockpos: BlockPos = blockhitresult.getBlockPos()
         if ((level as ServerLevel).getBlockState(blockpos).getBlock() !is LiquidBlock) {
            val var11: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
            return var11
         } else if ((level as ServerLevel).mayInteract(player, blockpos) && player.mayUseItemAt(blockpos, blockhitresult.getDirection(), itemstack)) {
            if (!(level as ServerLevel)
               .getEntities(
                  null,
                  (ModEntities.DPS_GENERATOR.get() as EntityType)
                     .getSpawnAABB((double)blockpos.getX() + 0.5, (double)blockpos.getY() + 0.5, (double)blockpos.getZ() + 0.5),
                  IS_GENERATOR
               )
               .isEmpty()) {
               val var10: InteractionResultHolder = InteractionResultHolder.fail(itemstack)
               return var10
            } else {
               val entity: DPSGeneratorEntity = (ModEntities.DPS_GENERATOR.get() as EntityType)
                  .spawn(level as ServerLevel, itemstack, player, blockpos, MobSpawnType.SPAWN_EGG, false, false) as DPSGeneratorEntity
               if (entity == null) {
                  val var9: InteractionResultHolder = InteractionResultHolder.pass(itemstack)
                  return var9
               } else {
                  entity.facePlayer(player)
                  if (!player.getAbilities().instabuild) {
                     itemstack.shrink(1)
                  }

                  player.awardStat(Stats.ITEM_USED.get(this))
                  level.gameEvent(player as Entity, GameEvent.ENTITY_PLACE as Holder, entity.position())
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
      private final val IS_GENERATOR: Predicate<Entity?>
   }
}

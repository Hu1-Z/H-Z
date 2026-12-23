package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.Blu43Entity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import kotlin.random.Random
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.DispenserBlock
import net.minecraft.world.level.block.state.properties.Property
import org.joml.Math

public class Blu43MineItem : Item(Properties()), DispenserLaunchable {
   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(hand)
      if (!level.isClientSide) {
         val randomRot: Float = (float)RangesKt.coerceIn(((double)2 * Random.Default.nextDouble() - (double)1) * (double)180, -180.0, 180.0)
         val entity: Blu43Entity = Blu43Entity(player as LivingEntity, level)
         entity.moveTo(player.getX(), player.getY() + 1.1, player.getZ(), randomRot, 0.0F)
         entity.setYBodyRot(randomRot)
         entity.setYHeadRot(randomRot)
         entity.setDeltaMovement(0.5 * player.getLookAngle().x, 0.5 * player.getLookAngle().y, 0.5 * player.getLookAngle().z)
         level.addFreshEntity(entity)
      }

      player.getCooldowns().addCooldown(this, 4)
      if (!player.getAbilities().instabuild) {
         stack.shrink(1)
      }

      val var10000: InteractionResultHolder = InteractionResultHolder.success(stack)
      return var10000
   }

   public open fun getLaunchBehavior(): DefaultDispenseItemBehavior {
      return object : DefaultDispenseItemBehavior {
         public open fun execute(pSource: BlockSource, pStack: ItemStack): ItemStack {
            val var10000: ServerLevel = pSource.level()
            val level: Level = var10000 as Level
            val position: Position = DispenserBlock.getDispensePosition(pSource)
            val direction: Direction = pSource.state().getValue(DispenserBlock.FACING as Property) as Direction
            val var10002: Any = ModEntities.BLU_43.get()
            val blu43: Blu43Entity = Blu43Entity(var10002 as EntityType<Blu43Entity>, level)
            blu43.setPos(position.x(), position.y(), position.z())
            val randomRot: Float = (float)Mth.clamp(((double)2 * Math.random() - (double)1) * (double)180, -180.0, 180.0)
            blu43.shoot((double)direction.getStepX(), (double)direction.getStepY(), (double)direction.getStepZ(), 0.4F, 10.0F)
            blu43.setYRot(randomRot)
            blu43.yRotO = blu43.getYRot()
            level.addFreshEntity(blu43)
            pStack.shrink(1)
            return pStack
         }
      }
   }
}

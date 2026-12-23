package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.ClaymoreEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior
import net.minecraft.core.dispenser.DispenseItemBehavior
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
import net.minecraft.world.phys.Vec3

public open class ClaymoreMineItem : Item(Properties()), DispenserLaunchable {
   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(hand)
      if (!level.isClientSide) {
         val entity: ClaymoreEntity = ClaymoreEntity(player as LivingEntity, level)
         entity.moveTo(player.getX(), player.getY() + 1.1, player.getZ(), player.getYRot(), 0.0F)
         entity.setYBodyRot(player.getYRot())
         entity.setYHeadRot(player.getYRot())
         entity.setDeltaMovement(0.5 * player.getLookAngle().x, 0.5 * player.getLookAngle().y, 0.5 * player.getLookAngle().z)
         level.addFreshEntity(entity)
      }

      player.getCooldowns().addCooldown(this, 20)
      if (!player.getAbilities().instabuild) {
         stack.shrink(1)
      }

      val var10000: InteractionResultHolder = InteractionResultHolder.consume(stack)
      return var10000
   }

   public override fun getLaunchBehavior(): DispenseItemBehavior {
      return object : DefaultDispenseItemBehavior {
         public open fun execute(pSource: BlockSource, pStack: ItemStack): ItemStack {
            val var10000: ServerLevel = pSource.level()
            val level: Level = var10000 as Level
            val position: Position = DispenserBlock.getDispensePosition(pSource)
            val direction: Direction = pSource.state().getValue(DispenserBlock.FACING as Property) as Direction
            val var10002: Any = ModEntities.CLAYMORE.get()
            val claymore: ClaymoreEntity = ClaymoreEntity(var10002 as EntityType<ClaymoreEntity>, level)
            claymore.setPos(position.x(), position.y(), position.z())
            val vec3: Vec3 = Vec3((double)direction.getStepX(), (double)((float)direction.getStepY() + 0.1F), (double)direction.getStepZ())
               .normalize()
               .scale(0.05)
               claymore.setDeltaMovement(vec3)
            val d0: Double = vec3.horizontalDistance()
            claymore.setYRot((float)(Mth.atan2(vec3.x, vec3.z) * 180.0F / (float)Math.PI))
            claymore.setXRot((float)(Mth.atan2(vec3.y, d0) * 180.0F / (float)Math.PI))
            claymore.yRotO = claymore.getYRot()
            claymore.xRotO = claymore.getXRot()
            level.addFreshEntity(claymore)
            pStack.shrink(1)
            return pStack
         }
      } as DispenseItemBehavior
   }
}

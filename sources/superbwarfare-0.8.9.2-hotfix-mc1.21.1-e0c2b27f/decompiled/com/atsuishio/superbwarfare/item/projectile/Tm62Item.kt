package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.client.renderer.item.Tm62ItemRenderer
import com.atsuishio.superbwarfare.entity.projectile.Tm62Entity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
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
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent
import org.joml.Math

public open class Tm62Item : Item(Properties().stacksTo(8)), DispenserLaunchable {
   public open fun use(level: Level, player: Player, hand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(hand)
      if (!level.isClientSide) {
         val randomRot: Float = (float)Mth.clamp(((double)2 * Math.random() - (double)1) * (double)180, -180.0, 180.0)
         val entity: Tm62Entity = Tm62Entity(player as LivingEntity, level, player.isShiftKeyDown())
         entity.moveTo(player.getX(), player.getY() + 1.1, player.getZ(), randomRot, 0.0F)
         entity.setYBodyRot(randomRot)
         entity.setYHeadRot(randomRot)
         entity.setDeltaMovement(0.5 * player.getLookAngle().x, 0.5 * player.getLookAngle().y, 0.5 * player.getLookAngle().z)
         level.addFreshEntity(entity)
      }

      player.getCooldowns().addCooldown(this, 20)
      if (!player.getAbilities().instabuild) {
         stack.shrink(1)
      }

      val var10000: InteractionResultHolder = InteractionResultHolder.success(stack)
      return var10000
   }

   public override fun getLaunchBehavior(): DispenseItemBehavior {
      return object : DefaultDispenseItemBehavior {
         public open fun execute(pSource: BlockSource, pStack: ItemStack): ItemStack {
            val var10000: ServerLevel = pSource.level()
            val level: Level = var10000 as Level
            val position: Position = DispenserBlock.getDispensePosition(pSource)
            val direction: Direction = pSource.state().getValue(DispenserBlock.FACING as Property) as Direction
            val var10002: Any = ModEntities.TM_62.get()
            val tm62: Tm62Entity = Tm62Entity(var10002 as EntityType<Tm62Entity>, level)
            tm62.setPos(position.x(), position.y(), position.z())
            val randomRot: Float = (float)RangesKt.coerceIn(((double)2 * Math.random() - (double)1) * (double)180, -180.0, 180.0)
            tm62.shoot((double)direction.getStepX(), (double)direction.getStepY(), (double)direction.getStepZ(), 0.2F, 25.0F)
            tm62.setYRot(randomRot)
            tm62.yRotO = tm62.getYRot()
            level.addFreshEntity(tm62)
            pStack.shrink(1)
            return pStack
         }
      } as DispenseItemBehavior
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      @SubscribeEvent
      private fun registerItemExtensions(event: RegisterClientExtensionsEvent) {
         event.registerItem(object : IClientItemExtensions {
            private final var renderer: BlockEntityWithoutLevelRenderer?

            public open fun getCustomRenderer(): BlockEntityWithoutLevelRenderer {
               if (this.renderer == null) {
                  val var10003: BlockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher()
                  val var10004: EntityModelSet = mc.getEntityModels()
                  this.renderer = Tm62ItemRenderer(var10003, var10004)
               }

               val var10000: BlockEntityWithoutLevelRenderer = this.renderer
               return var10000
            }
         }, arrayOf(ModItems.TM_62))
      }
   }
}

package com.atsuishio.superbwarfare.item

import com.atsuishio.superbwarfare.client.renderer.item.HandGrenadeRenderer
import com.atsuishio.superbwarfare.config.server.ExplosionConfig
import com.atsuishio.superbwarfare.entity.projectile.HandGrenadeEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.projectile.AbstractProjectileDispenseBehavior
import com.atsuishio.superbwarfare.tools.CustomExplosion
import net.minecraft.client.model.geom.EntityModelSet
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.UseAnim
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.Level
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent

public open class HandGrenade : Item(Properties().rarity(Rarity.UNCOMMON)), DispenserLaunchable {
   public open fun use(worldIn: Level, playerIn: Player, handIn: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = playerIn.getItemInHand(handIn)
      playerIn.startUsingItem(handIn)
      if (playerIn is ServerPlayer) {
         playerIn.level().playSound(null, (playerIn as ServerPlayer).getOnPos(), ModSounds.GRENADE_PULL.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
      }

      val var10000: InteractionResultHolder = InteractionResultHolder.consume(stack)
      return var10000
   }

   public open fun getUseAnimation(stack: ItemStack): UseAnim {
      return UseAnim.SPEAR
   }

   public open fun releaseUsing(stack: ItemStack, level: Level, living: LivingEntity, timeLeft: Int) {
      if (!level.isClientSide && living is Player) {
         val usingTime: Int = this.getUseDuration(stack, living) - timeLeft
         if (usingTime > 3) {
            (living as Player).getCooldowns().addCooldown(stack.getItem(), 25)
            val power: Float = Math.min((float)usingTime / 10.0F, 1.5F)
            val handGrenade: HandGrenadeEntity = HandGrenadeEntity(living, level)
            handGrenade.setLife(100 - usingTime)
            handGrenade.shootFromRotation(living as Entity, (living as Player).getXRot(), (living as Player).getYRot(), 0.0F, power, 0.0F)
            level.addFreshEntity(handGrenade as Entity)
            if (level is ServerLevel) {
               (level as ServerLevel)
                  .playSound(null, (living as Player).getOnPos(), ModSounds.GRENADE_THROW.get() as SoundEvent, SoundSource.PLAYERS, 1.0F, 1.0F)
               }

            if (!(living as Player).isCreative()) {
               stack.shrink(1)
            }
         }
      }
   }

   public open fun finishUsingItem(pStack: ItemStack, pLevel: Level, pLivingEntity: LivingEntity): ItemStack {
      if (!pLevel.isClientSide) {
         CustomExplosion.Builder(HandGrenadeEntity(pLivingEntity, pLevel) as Entity)
            .attacker(pLivingEntity as Entity)
            .damage((float)(ExplosionConfig.M67_GRENADE_EXPLOSION_DAMAGE.get() as java.lang.Number).intValue())
            .radius((float)(ExplosionConfig.M67_GRENADE_EXPLOSION_RADIUS.get() as java.lang.Number).intValue())
            .explode()
            if (pLivingEntity is Player) {
            (pLivingEntity as Player).getCooldowns().addCooldown(pStack.getItem(), 25)
         }

         if (pLivingEntity is Player && !(pLivingEntity as Player).isCreative()) {
            pStack.shrink(1)
         }
      }

      val var10000: ItemStack = super.finishUsingItem(pStack, pLevel, pLivingEntity)
      return var10000
   }

   public open fun getUseDuration(stack: ItemStack, entity: LivingEntity): Int {
      return 100
   }

   public override fun getLaunchBehavior(): DispenseItemBehavior {
      return object : AbstractProjectileDispenseBehavior {
         protected override fun getProjectile(level: Level, position: Position, stack: ItemStack): Projectile {
            val var10002: Any = ModEntities.HAND_GRENADE.get()
            return HandGrenadeEntity(var10002 as EntityType<out HandGrenadeEntity>, position.x(), position.y(), position.z(), level) as Projectile
         }

         protected override fun playSound(source: BlockSource) {
            source.level().playSound(null, source.pos(), ModSounds.GRENADE_THROW.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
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
                  this.renderer = HandGrenadeRenderer(var10003, var10004)
               }

               val var10000: BlockEntityWithoutLevelRenderer = this.renderer
               return var10000
            }
         }, arrayOf(ModItems.HAND_GRENADE))
      }
   }
}

package com.atsuishio.superbwarfare.item.misc

import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.entity.projectile.MedicalKitEntity
import com.atsuishio.superbwarfare.init.ModEntities
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.UseAnim
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level
import org.joml.Math

public open class MedicalKitItem : Item(Properties().stacksTo(16)) {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.medical_kit").withStyle(ChatFormatting.GRAY)
      tooltipComponents.add(var10001)
   }

   public open fun use(level: Level, player: Player, handIn: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(handIn)
      if (player.isShiftKeyDown()) {
         if (!MiscConfig.THROW_MEDICAL_KIT.get() as java.lang.Boolean) {
            val var9: InteractionResultHolder = InteractionResultHolder.fail(stack)
            return var9
         } else {
            if (!level.isClientSide) {
               val randomRot: Float = (float)RangesKt.coerceIn(((double)2 * Math.random() - (double)1) * (double)180, -180.0, 180.0)
               val var10002: Any = ModEntities.MEDICAL_KIT.get()
               val entity: MedicalKitEntity = MedicalKitEntity(var10002 as EntityType<MedicalKitEntity>, level)
               entity.moveTo(player.getX(), player.getEyeY() - 0.25, player.getZ(), randomRot, 0.0F)
               entity.setYBodyRot(randomRot)
               entity.setYHeadRot(randomRot)
               entity.setDeltaMovement(0.8 * player.getLookAngle().x, 0.8 * player.getLookAngle().y, 0.8 * player.getLookAngle().z)
               level.addFreshEntity(entity)
            }

            if (!player.isCreative()) {
               stack.shrink(1)
            }

            player.getCooldowns().addCooldown(this, 25)
            val var8: InteractionResultHolder = InteractionResultHolder.success(stack)
            return var8
         }
      } else if (player.getHealth() < player.getMaxHealth()) {
         player.startUsingItem(handIn)
         val var7: InteractionResultHolder = InteractionResultHolder.success(stack)
         return var7
      } else {
         val var10000: InteractionResultHolder = InteractionResultHolder.fail(stack)
         return var10000
      }
   }

   public open fun getUseAnimation(stack: ItemStack): UseAnim {
      return UseAnim.BOW
   }

   public open fun finishUsingItem(pStack: ItemStack, pLevel: Level, pLivingEntity: LivingEntity): ItemStack {
      if (!pLevel.isClientSide) {
         this.treat(pLivingEntity)
         if (pLivingEntity is ServerPlayer) {
            pLivingEntity.level()
               .playSound(
                  null, (pLivingEntity as ServerPlayer).getOnPos(), SoundEvents.ARMOR_EQUIP_LEATHER.value() as SoundEvent, SoundSource.PLAYERS, 0.5F, 1.0F
               )
            }

         if (pLivingEntity is Player) {
            (pLivingEntity as Player).getCooldowns().addCooldown(pStack.getItem(), 25)
         }

         if (pLivingEntity !is Player || !(pLivingEntity as Player).isCreative()) {
            pStack.shrink(1)
         }
      }

      val var10000: ItemStack = super.finishUsingItem(pStack, pLevel, pLivingEntity)
      return var10000
   }

   public open fun getUseDuration(stack: ItemStack, entity: LivingEntity): Int {
      return 40
   }

   public open fun treat(living: LivingEntity) {
      living.heal(
         (float)(
            (MiscConfig.MEDICAL_KIT_HEAL_AMOUNT.get() as java.lang.Number).doubleValue()
               + (MiscConfig.MEDICAL_KIT_HEAL_PERCENTAGE.get() as java.lang.Number).doubleValue() * (double)living.getMaxHealth()
         )
      )
      living.addEffect(MobEffectInstance(MobEffects.REGENERATION, 100, 1, false, false), living as Entity)
   }
}

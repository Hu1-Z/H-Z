package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.M18SmokeGrenadeEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import com.atsuishio.superbwarfare.item.IDyeableSmokeItem
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.ChatFormatting
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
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
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.UseAnim
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level

public open class M18SmokeGrenadeItem : Item(Properties().rarity(Rarity.UNCOMMON)), DispenserLaunchable, IDyeableSmokeItem {
   public override fun setColor(stack: ItemStack, color: Int) {
      MinecraftUtil.getOrCreateTag(stack).putInt("Color", color)
   }

   public override fun getColor(stack: ItemStack): Int {
      if (tag != null) {
         var var10000: CompoundTag = tag
         if (var10000.contains("Color")) {
            var10000 = tag
            return var10000.getInt("Color")
         }
      }

      return 16777215
   }

   @ParametersAreNonnullByDefault
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.m18_smoke_grenade")
         .withStyle(ChatFormatting.GRAY)
         .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
         .append(Component.literal("#${Integer.toHexString(this.getColor(stack))}").withStyle(Style.EMPTY.withColor(this.getColor(stack))) as Component)
         tooltipComponents.add(var10001)
   }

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
            (living as Player).getCooldowns().addCooldown(stack.getItem(), 20)
            val power: Float = Math.min((float)usingTime / 8.0F, 1.8F)
            val color: Int = this.getColor(stack)
            val grenade: M18SmokeGrenadeEntity = M18SmokeGrenadeEntity(living, level, 80 - usingTime)
               .setColor((float)(color shr 16 and 255) / 255.0F, (float)(color shr 8 and 255) / 255.0F, (float)(color and 255) / 255.0F)
               grenade.shootFromRotation(living as Entity, (living as Player).getXRot(), (living as Player).getYRot(), 0.0F, power, 0.0F)
            level.addFreshEntity(grenade as Entity)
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
         val color: Int = this.getColor(pStack)
         pLevel.addFreshEntity(
            M18SmokeGrenadeEntity(pLivingEntity, pLevel, 2)
               .setColor((float)(color shr 16 and 255) / 255.0F, (float)(color shr 8 and 255) / 255.0F, (float)(color and 255) / 255.0F) as Entity
         )
         if (pLivingEntity is Player) {
            (pLivingEntity as Player).getCooldowns().addCooldown(pStack.getItem(), 20)
         }

         if (pLivingEntity is Player && !(pLivingEntity as Player).isCreative()) {
            pStack.shrink(1)
         }
      }

      val var10000: ItemStack = super.finishUsingItem(pStack, pLevel, pLivingEntity)
      return var10000
   }

   public open fun getUseDuration(stack: ItemStack, entity: LivingEntity): Int {
      return 80
   }

   public override fun getLaunchBehavior(): DispenseItemBehavior {
      return object : AbstractProjectileDispenseBehavior {
         protected override fun getProjectile(level: Level, position: Position, stack: ItemStack): Projectile {
            val color: Int = M18SmokeGrenadeItem.this.getColor(stack)
            val var10002: Any = ModEntities.M18_SMOKE_GRENADE.get()
            return M18SmokeGrenadeEntity(var10002 as EntityType<out M18SmokeGrenadeEntity>, position.x(), position.y(), position.z(), level)
               .setColor((float)(color shr 16 and 255) / 255.0F, (float)(color shr 8 and 255) / 255.0F, (float)(color and 255) / 255.0F) as Projectile
         }

         protected override fun playSound(source: BlockSource) {
            source.level().playSound(null, source.pos(), ModSounds.GRENADE_THROW.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
         }
      } as DispenseItemBehavior
   }
}

package com.atsuishio.superbwarfare.item.weapon

import com.atsuishio.superbwarfare.client.tooltip.component.CellImageComponent
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.CustomDamageProperty
import com.atsuishio.superbwarfare.item.EnergyStorageItem
import com.atsuishio.superbwarfare.tiers.ModItemTier
import com.atsuishio.superbwarfare.tools.NBTTool
import java.util.Optional
import kotlin.math.MathKt
import net.minecraft.ChatFormatting
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResultHolder
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.tooltip.TooltipComponent
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.ItemLike
import net.minecraft.world.level.Level
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage
import org.joml.Math

public class ElectricBatonItem : SwordItem(ModItemTier.STEEL, CustomDamageProperty(1114).attributes(SwordItem.createAttributes(ModItemTier.STEEL, 2, -2.5F))),
   EnergyStorageItem {
   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      var var10001: MutableComponent = Component.translatable("des.superbwarfare.electric_baton").withStyle(ChatFormatting.AQUA)
      tooltipComponents.add(var10001)
      if (NBTTool.getTag(stack).getBoolean("Open")) {
         var10001 = Component.translatable("des.superbwarfare.electric_baton.open").withStyle(ChatFormatting.GRAY)
         tooltipComponents.add(var10001)
      }
   }

   public override fun getMaxEnergy(stack: ItemStack): Int {
      return 30000
   }

   public open fun use(level: Level, player: Player, usedHand: InteractionHand): InteractionResultHolder<ItemStack> {
      val stack: ItemStack = player.getItemInHand(usedHand)
      if (player.isShiftKeyDown()) {
         val tag: CompoundTag = NBTTool.getTag(stack)
         tag.putBoolean("Open", !tag.getBoolean("Open"))
         NBTTool.saveTag(stack, tag)
         player.displayClientMessage(
            Component.translatable("des.superbwarfare.electric_baton.${if (tag.getBoolean("Open")) "open" else "close"}") as Component, true
         )
      }

      val var10000: InteractionResultHolder = InteractionResultHolder.fail(stack)
      return var10000
   }

   public open fun isBarVisible(stack: ItemStack): Boolean {
      return NBTTool.getTag(stack).getBoolean("Open") || super.isBarVisible(stack)
   }

   public open fun getBarWidth(stack: ItemStack): Int {
      label14@
      if (NBTTool.getTag(stack).getBoolean("Open")) {
         val var10000: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         return if (var10000 == null) 0 else MathKt.roundToInt((float)var10000.getEnergyStored() * 13.0F / (float)30000)
      } else {
         return super.getBarWidth(stack)
      }
   }

   public open fun getBarColor(stack: ItemStack): Int {
      return if (NBTTool.getTag(stack).getBoolean("Open")) 16776960 else super.getBarColor(stack)
   }

   public open fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity): Boolean {
      attacker.level()
         .playSound(
            null,
            target.getOnPos(),
            ModSounds.MELEE_HIT.get() as SoundEvent,
            SoundSource.PLAYERS,
            1.0F,
            (float)(((double)2 * Math.random() - (double)1) * (double)0.1F + (double)1)
         )
         if (NBTTool.getTag(stack).getBoolean("Open")) {
         val cap: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         if (cap != null && cap.getEnergyStored() >= 2000) {
            cap.extractEnergy(2000, false)
            if (!target.level().isClientSide) {
               target.addEffect(MobEffectInstance(ModMobEffects.SHOCK, 30, 2), attacker as Entity)
            }
         }
      }

      return super.hurtEnemy(stack, target, attacker)
   }

   public open fun getTooltipImage(pStack: ItemStack): Optional<TooltipComponent> {
      val var10000: Optional = Optional.of(CellImageComponent(pStack))
      return var10000
   }

   override fun getMaxReceiveEnergy(stack: ItemStack): Int {
      EnergyStorageItem.DefaultImpls.getMaxReceiveEnergy(this, stack)
   }

   override fun getMaxExtractEnergy(stack: ItemStack): Int {
      EnergyStorageItem.DefaultImpls.getMaxExtractEnergy(this, stack)
   }

   public companion object {
      public const val MAX_ENERGY: Int = 30000
      public const val ENERGY_COST: Int = 2000
      public const val TAG_OPEN: String = "Open"

      public fun makeFullEnergyStack(): ItemStack {
         val stack: ItemStack = ItemStack(ModItems.ELECTRIC_BATON.get() as ItemLike)
         val cap: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
         if (cap != null) {
            cap.receiveEnergy(30000, false)
         }

         val tag: CompoundTag = NBTTool.getTag(stack)
         tag.putBoolean("Open", true)
         NBTTool.saveTag(stack, tag)
         return stack
      }
   }
}

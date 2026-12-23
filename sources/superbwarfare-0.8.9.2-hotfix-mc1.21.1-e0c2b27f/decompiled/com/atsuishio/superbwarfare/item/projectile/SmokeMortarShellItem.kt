package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.IDyeableSmokeItem
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import net.minecraft.ChatFormatting
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.level.Level

public class SmokeMortarShellItem : MortarShellItem, IDyeableSmokeItem {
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

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10001: MutableComponent = Component.translatable("des.superbwarfare.m18_smoke_grenade")
         .withStyle(ChatFormatting.GRAY)
         .append(Component.empty().withStyle(ChatFormatting.RESET) as Component)
         .append(Component.literal("#${Integer.toHexString(this.getColor(stack))}").withStyle(Style.EMPTY.withColor(this.getColor(stack))) as Component)
         tooltipComponents.add(var10001)
   }

   public override fun getLaunchBehavior(): DispenseItemBehavior {
      return object : AbstractProjectileDispenseBehavior {
         protected override fun getPower(): Float {
            return 0.5F
         }

         protected override fun getProjectile(level: Level, position: Position, stack: ItemStack): Projectile {
            val color: Int = SmokeMortarShellItem.this.getColor(stack)
            val var10002: Any = ModEntities.MORTAR_SHELL.get()
            val shell: MortarShellEntity = MortarShellEntity(
               var10002 as EntityType<out MortarShellEntity>, position.x(), position.y(), position.z(), level, 0.13F
            )
            shell.setType(MortarShellEntity.Type.SMOKE)
            shell.setRGB(floatArrayOf((float)(color shr 16 and 255), (float)(color shr 8 and 255), (float)(color and 255)))
            return shell as Projectile
         }

         protected override fun playSound(source: BlockSource) {
            source.level().playSound(null, source.pos(), ModSounds.MORTAR_FIRE.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
         }
      } as DispenseItemBehavior
   }
}

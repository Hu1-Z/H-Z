package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import net.minecraft.core.Position
import net.minecraft.core.component.DataComponents
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.util.FastColor.ARGB32
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item.TooltipContext
import net.minecraft.world.item.alchemy.PotionContents
import net.minecraft.world.item.alchemy.Potions
import net.minecraft.world.level.Level
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item

public class PotionMortarShellItem : MortarShellItem, DispenserLaunchable {
   public open fun getDefaultInstance(): ItemStack {
      val stack: ItemStack = super.getDefaultInstance()
      stack.set(DataComponents.POTION_CONTENTS, PotionContents(Potions.POISON))
      return stack
   }

   public open fun appendHoverText(stack: ItemStack, context: TooltipContext, tooltipComponents: MutableList<Component>, tooltipFlag: TooltipFlag) {
      val var10000: PotionContents = stack.get(DataComponents.POTION_CONTENTS) as PotionContents
      if (var10000 != null) {
         var10000.addPotionTooltip({ e: Component ->
            `$tooltipComponents`.add(e)
         }, 0.125F, context.tickRate())
      }
   }

   public override fun getLaunchBehavior(): DispenseItemBehavior {
      return object : AbstractProjectileDispenseBehavior {
         protected override fun getPower(): Float {
            return 0.5F
         }

         protected override fun getProjectile(level: Level, position: Position, stack: ItemStack): Projectile {
            val var10002: Any = ModEntities.MORTAR_SHELL.get()
            val shell: MortarShellEntity = MortarShellEntity(
               var10002 as EntityType<out MortarShellEntity>, position.x(), position.y(), position.z(), level, 0.13F
            )
            shell.setEffectsFromItem(stack)
            return shell as Projectile
         }

         protected override fun playSound(source: BlockSource) {
            source.level().playSound(null, source.pos(), ModSounds.MORTAR_FIRE.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
         }
      } as DispenseItemBehavior
   }

   @EventBusSubscriber([Dist.CLIENT])
   public companion object {
      @SubscribeEvent
      public fun onRegisterColorHandlers(event: Item) {
         event.register({ stack: ItemStack, layer: Int ->
            if (layer == 1) ARGB32.opaque((stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY) as PotionContents).getColor()) else -1
         }, arrayOf(ModItems.POTION_MORTAR_SHELL.get()))
      }
   }
}

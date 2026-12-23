package com.atsuishio.superbwarfare.item.projectile

import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity
import com.atsuishio.superbwarfare.init.ModEntities
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.item.DispenserLaunchable
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.nbt.CompoundTag
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Item.Properties
import net.minecraft.world.level.Level

public open class MortarShellItem : Item(Properties().stacksTo(8)), DispenserLaunchable {
   public override fun getLaunchBehavior(): DispenseItemBehavior {
      return object : AbstractProjectileDispenseBehavior {
         protected override fun getPower(): Float {
            return 0.5F
         }

         protected override fun getProjectile(level: Level, position: Position, stack: ItemStack): Projectile {
            val var10002: Any = ModEntities.MORTAR_SHELL.get()
            return MortarShellEntity(var10002 as EntityType<out MortarShellEntity>, position.x(), position.y(), position.z(), level, 0.13F) as Projectile
         }

         protected override fun playSound(source: BlockSource) {
            source.level().playSound(null, source.pos(), ModSounds.MORTAR_FIRE.get() as SoundEvent, SoundSource.BLOCKS, 1.0F, 1.0F)
         }
      } as DispenseItemBehavior
   }

   public companion object {
      public fun createShell(
         entity: LivingEntity?,
         level: Level,
         stack: ItemStack,
         gravity: Float,
         damage: Float,
         explosionDamage: Float,
         explosionRadius: Float
      ): MortarShellEntity {
         val shellEntity: MortarShellEntity = MortarShellEntity(entity, level, damage, explosionDamage, explosionRadius)
         shellEntity.setCustomGravity(gravity)
         shellEntity.setEffectsFromItem(stack)
         val var10001: MortarShellEntity.Type
         if (stack.is(ModItems.MORTAR_SHELL_WP.get() as Item)) {
            var10001 = MortarShellEntity.Type.WP
         } else if (stack.is(ModItems.MORTAR_SHELL_SMOKE.get() as Item)) {
            val tag: CompoundTag = tag
            if (tag != null && tag.contains("Color")) {
               val color: Int = tag.getInt("Color")
               shellEntity.setRGB(floatArrayOf((float)(color shr 16 and 255), (float)(color shr 8 and 255), (float)(color and 255)))
            }

            var10001 = MortarShellEntity.Type.SMOKE
         } else {
            var10001 = MortarShellEntity.Type.NORMAL
         }

         shellEntity.setType(var10001)
         return shellEntity
      }
   }
}

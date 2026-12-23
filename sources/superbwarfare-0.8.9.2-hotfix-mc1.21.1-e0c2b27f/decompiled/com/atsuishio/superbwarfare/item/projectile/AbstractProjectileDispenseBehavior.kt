package com.atsuishio.superbwarfare.item.projectile

import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.DispenserBlock
import net.minecraft.world.level.block.state.properties.Property

public abstract class AbstractProjectileDispenseBehavior : DefaultDispenseItemBehavior {
   protected open fun execute(source: BlockSource, stack: ItemStack): ItemStack {
      val var10000: ServerLevel = source.level()
      val level: Level = var10000 as Level
      val position: Position = DispenserBlock.getDispensePosition(source)
      val var7: java.lang.Comparable = source.state().getValue(DispenserBlock.FACING as Property)
      val direction: Direction = var7 as Direction
      val projectile: Projectile = this.getProjectile(level, position, stack)
      projectile.shoot((double)direction.getStepX(), (double)direction.getStepY() + 0.1, (double)direction.getStepZ(), this.getPower(), this.getUncertainty())
      level.addFreshEntity(projectile as Entity)
      stack.shrink(1)
      return stack
   }

   protected open fun playSound(source: BlockSource) {
      source.level().levelEvent(1002, source.pos(), 0)
   }

   protected abstract fun getProjectile(level: Level, position: Position, stack: ItemStack): Projectile {
   }

   protected open fun getPower(): Float {
      return 1.1F
   }

   protected open fun getUncertainty(): Float {
      return 6.0F
   }
}

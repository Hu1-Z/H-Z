package com.atsuishio.superbwarfare.tools

import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.projectile.Projectile

public fun Projectile.customExplode(source: DamageSource?, target: Entity, damage: Float, radius: Float) {
   ProjectileTool.causeCustomExplode(`$this$customExplode`, source, target, damage, radius)
}

public fun Projectile.customExplode(target: Entity, damage: Float, radius: Float) {
   ProjectileTool.causeCustomExplode(`$this$customExplode`, target, damage, radius)
}

public fun Projectile.customExplode(damage: Float, radius: Float) {
   ProjectileTool.causeCustomExplode(`$this$customExplode`, damage, radius)
}

package com.atsuishio.superbwarfare.tools

import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB

public fun AABB.showEdges(level: Level, particle: ParticleOptions = ParticleTypes.END_ROD as ParticleOptions, step: Double = 0.25, sendToAll: Boolean = false) {
   TestTool.renderAABBEdgesWithParticles(level, `$this$showEdges`, particle, step, sendToAll)
}

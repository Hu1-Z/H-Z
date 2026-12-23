package com.atsuishio.superbwarfare.client.lighting

import com.atsuishio.superbwarfare.client.lighting.MuzzleFlashHelper.FlashParams
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.GrapeshotEntity
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketStandardEntity
import com.atsuishio.superbwarfare.entity.projectile.RpgRocketTBGEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.lighting.LevelLightEngine
import net.minecraft.world.phys.Vec3
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
@SourceDebugExtension(["SMAP\nProjectileLightHelper.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ProjectileLightHelper.kt\ncom/atsuishio/superbwarfare/client/lighting/ProjectileLightHelper\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n*L\n1#1,224:1\n13805#2,2:225\n*S KotlinDebug\n*F\n+ 1 ProjectileLightHelper.kt\ncom/atsuishio/superbwarfare/client/lighting/ProjectileLightHelper\n*L\n145#1:225,2\n*E\n"])
public object ProjectileLightHelper {
   private const val TRAIL_CULL_SQ: Double = 16384.0
   private const val EXPLODE_CULL_SQ: Double = 36864.0
   private final val ADJACENT_OFFSETS: Array<IntArray>

   @JvmStatic
   public fun getTrailLight(entity: Entity): com.atsuishio.superbwarfare.client.lighting.ProjectileLightHelper.TrailLight? {
      return if (entity is MissileProjectile)
         ProjectileLightHelper.TrailLight(15, 12, 10, true)
         else
         (
            if (entity !is MediumRocketEntity && entity !is RpgRocketStandardEntity && entity !is RpgRocketTBGEntity)
               (
                  if (entity is SmallRocketEntity)
                     ProjectileLightHelper.TrailLight(14, 9, 7, true)
                     else
                     (
                        if (entity is CannonShellEntity)
                           ProjectileLightHelper.TrailLight(13, 9, 6, false, 8, null)
                           else
                           (
                              if (entity is SmallCannonShellEntity)
                                 ProjectileLightHelper.TrailLight(11, 7, 5, false, 8, null)
                                 else
                                 (
                                    if (entity is MortarShellEntity)
                                       ProjectileLightHelper.TrailLight(12, 8, 6, false, 8, null)
                                       else
                                       (if (entity is GrapeshotEntity) ProjectileLightHelper.TrailLight(8, 6, 3, false, 8, null) else null)
                                 )
                           )
                     )
               )
               else
               ProjectileLightHelper.TrailLight(15, 11, 9, true)
         )
      }

   @JvmStatic
   public fun getLaunchFlash(entity: Entity): FlashParams? {
      return if (entity is MissileProjectile)
         MuzzleFlashHelper.FlashParams(15, 12, 7)
         else
         (
            if (entity !is MediumRocketEntity && entity !is RpgRocketStandardEntity && entity !is RpgRocketTBGEntity)
               (
                  if (entity is SmallRocketEntity)
                     MuzzleFlashHelper.FlashParams(14, 9, 5)
                     else
                     (
                        if (entity is CannonShellEntity)
                           MuzzleFlashHelper.FlashParams(15, 11, 5)
                           else
                           (
                              if (entity is MortarShellEntity)
                                 MuzzleFlashHelper.FlashParams(14, 9, 4)
                                 else
                                 (if (entity is GrapeshotEntity) MuzzleFlashHelper.FlashParams(13, 10, 3) else null)
                           )
                     )
               )
               else
               MuzzleFlashHelper.FlashParams(15, 11, 6)
         )
      }

   @JvmStatic
   public fun emitTrailLight(entity: Entity) {
      val var10000: ProjectileLightHelper.TrailLight = getTrailLight(entity)
      if (var10000 != null) {
         val trail: ProjectileLightHelper.TrailLight = var10000
         val mc: Minecraft = mc
         if (mc.level != null) {
            val level: ClientLevel = mc.level
            if (mc.player != null) {
               val player: LocalPlayer = mc.player
               val currentPos: Vec3 = entity.position()
               if (!(player.distanceToSqr(currentPos.x, currentPos.y, currentPos.z) > 16384.0)) {
                  val prevPos: Vec3 = Vec3(entity.xo, entity.yo, entity.zo)
                  val distance: Double = prevPos.distanceTo(currentPos)
                  val engine: LevelLightEngine = level.getLightEngine()
                  val steps: Int = RangesKt.coerceAtLeast(1, (int)Math.ceil(distance / 1.5))

                  repeat(steps) { centerBp ->
                     val radialTtl: Vec3 = prevPos.lerp(currentPos, (double)centerBp / (double)steps)
                     val `$this$forEach$iv`: BlockPos = BlockPos.containing(radialTtl.x, radialTtl.y, radialTtl.z)
                     LightPositionRegistry.putSpark(`$this$forEach$iv`.asLong(), trail.level, trail.minLevel, trail.ttl)
                     engine.checkBlock(`$this$forEach$iv`)
                  }

                  if (trail.radial) {
                     val var23: BlockPos = BlockPos.containing(currentPos.x, currentPos.y, currentPos.z)
                     val var24: Int = RangesKt.coerceAtLeast(trail.level - 2, 8)
                     val radialMin: Int = RangesKt.coerceAtLeast(trail.minLevel - 2, 4)
                     val var25: Int = RangesKt.coerceAtLeast(trail.ttl - 1, 3)

                     for (`element$iv` in ADJACENT_OFFSETS as Array<Any>) {
                        val bp: BlockPos = var23.offset((`element$iv` as IntArray)[0], (`element$iv` as IntArray)[1], (`element$iv` as IntArray)[2])
                        LightPositionRegistry.putSpark(bp.asLong(), var24, radialMin, var25)
                        engine.checkBlock(bp)
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun emitExplosionFlashDirect(level: Level, center: Vec3, radius: Float) {
      if (!(radius <= 0.0F)) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            if (!(var10000.distanceToSqr(center.x, center.y, center.z) > 36864.0)) {
               val bp: BlockPos = BlockPos.containing(center.x, center.y, center.z)
               val engine: LevelLightEngine = level.getLightEngine()
               val ttl: Int = if (radius >= 5.0F) 4 else 3
               LightPositionRegistry.putSpark(bp.asLong(), 15, 14, if (radius >= 5.0F) 4 else 3)
               engine.checkBlock(bp)
               val innerDist: Double = RangesKt.coerceAtLeast((double)radius * 0.45, 1.5)
               val var11: ProjectileLightHelper = INSTANCE
               var11.spawnExplosionHexRing(center, bp, engine, innerDist, 15, 14, ttl)
               if (radius >= 4.0F) {
                  INSTANCE.spawnExplosionHexRing(center, bp, engine, (double)radius * 0.9, 14, 13, ttl)
               }
            }
         }
      }
   }

   private fun spawnExplosionHexRing(center: Vec3, centerBp: BlockPos, engine: LevelLightEngine, ringDist: Double, maxLevel: Int, minLevel: Int, ttl: Int) {
      repeat(5) { i ->
         val ringBp: BlockPos = BlockPos.containing(
            center.x + ringDist * Math.cos((double)i * (Math.PI / 3)), center.y, center.z + Math.sin((double)i * (Math.PI / 3)) * ringDist
         )
         if (!(ringBp == centerBp)) {
            LightPositionRegistry.putSpark(ringBp.asLong(), maxLevel, minLevel, ttl)
            engine.checkBlock(ringBp)
         }
      }
   }

   public data class TrailLight(level: Int, minLevel: Int, ttl: Int, radial: Boolean = false) {
      public final val level: Int
      public final val minLevel: Int
      public final val ttl: Int
      public final val radial: Boolean

      init {
         this.level = level
         this.minLevel = minLevel
         this.ttl = ttl
         this.radial = radial
      }

      public operator fun component1(): Int {
         return this.level
      }

      public operator fun component2(): Int {
         return this.minLevel
      }

      public operator fun component3(): Int {
         return this.ttl
      }

      public operator fun component4(): Boolean {
         return this.radial
      }

      public fun copy(level: Int = this.level, minLevel: Int = this.minLevel, ttl: Int = this.ttl, radial: Boolean = this.radial): com.atsuishio.superbwarfare.client.lighting.ProjectileLightHelper.TrailLight {
         return ProjectileLightHelper.TrailLight(level, minLevel, ttl, radial)
      }

      public override fun toString(): String {
         return "TrailLight(level=${this.level}, minLevel=${this.minLevel}, ttl=${this.ttl}, radial=${this.radial})"
      }

      public override fun hashCode(): Int {
         return ((Integer.hashCode(this.level) * 31 + Integer.hashCode(this.minLevel)) * 31 + Integer.hashCode(this.ttl)) * 31
            + java.lang.Boolean.hashCode(this.radial)
         }

      public override operator fun equals(other: Any?): Boolean {
         label40@
         if (this === other) {
            return true
         } else {
            return other is ProjectileLightHelper.TrailLight
               && this.level == (other as ProjectileLightHelper.TrailLight).level
               && this.minLevel == (other as ProjectileLightHelper.TrailLight).minLevel
               && this.ttl == (other as ProjectileLightHelper.TrailLight).ttl
               && this.radial == (other as ProjectileLightHelper.TrailLight).radial
            }
      }
   }
}

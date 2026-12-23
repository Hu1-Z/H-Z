package com.atsuishio.superbwarfare.entity.vehicle

import com.atsuishio.superbwarfare.client.particle.CustomFlareOption
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import net.minecraft.world.entity.EntityType
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import org.joml.Math
import org.joml.Matrix4d
import org.joml.Matrix4dc
import org.joml.Vector4d

public open class KirovEntity(type: EntityType<KirovEntity>, world: Level) : VehicleEntity(type, world) {
   public final var propellerO: Float
      internal set

   public final var propeller: Float = 180.0F
      internal set

   public final var propellerVO: Float
      internal set

   public final var propellerV: Float = 180.0F
      internal set

   public final var propellerLO: Float
      internal set

   public final var propellerL: Float = 180.0F
      internal set

   public final var propellerRO: Float
      internal set

   public final var propellerR: Float = 180.0F
      internal set

   public override fun baseTick() {
      this.propellerO = this.propeller
      this.propellerVO = this.propellerV
      this.propellerLO = this.propellerL
      this.propellerRO = this.propellerR
      super.baseTick()
      if (this.level().isClientSide && !this.getSympatheticDetonated()) {
         this.propeller = this.propeller + this.getPower() * 2.0F

         // $VF: Unable to resugar Kotlin loop from Java for loop
         p = Math.abs(this.propeller - this.propellerO)
         while (true) {
            if (this.propeller > 180.0F) break
            this.propeller -= 360.0F

            this.propellerO = this.propeller - p
         }

         while (this.propeller <= -180.0F) {
            this.propeller += 360.0F
            this.propellerO = p + this.propeller
         }

         this.propellerV = this.propellerV + (1 + 2 * this.getLiftSpeed())

         // $VF: Unable to resugar Kotlin loop from Java for loop
         transformV = Math.abs(this.propellerV - this.propellerVO)
         while (true) {
            if (this.propellerV > 180.0F) break
            this.propellerV -= 360.0F

            this.propellerVO = this.propellerV - transformV
         }

         while (this.propellerV <= -180.0F) {
            this.propellerV += 360.0F
            this.propellerVO = transformV + this.propellerV
         }

         this.propellerL = this.propellerL + (this.getPower() * 2.0F - this.getDeltaRot() * 3.0F)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         transform = Math.abs(this.propellerL - this.propellerLO)
         while (true) {
            if (this.propellerL > 180.0F) break
            this.propellerL -= 360.0F

            this.propellerLO = this.propellerL - transform
         }

         while (this.propellerL <= -180.0F) {
            this.propellerL += 360.0F
            this.propellerLO = transform + this.propellerL
         }

         this.propellerR = this.propellerR + (this.getPower() * 2.0F + this.getDeltaRot() * 3.0F)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         worldPosition = Math.abs(this.propellerR - this.propellerRO)
         while (true) {
            if (this.propellerR > 180.0F) break
            this.propellerR -= 360.0F

            this.propellerRO = this.propellerR - worldPosition
         }

         while (this.propellerR <= -180.0F) {
            this.propellerR += 360.0F
            this.propellerRO = worldPosition + this.propellerR
         }
      }

      if (this.sprintInputDown()) {
         if (this.level().isClientSide) {
            val var16: Vec3 = Vec3(0.0, 18.68, -28.188)
            val var19: Vector4d = VehicleVecUtils.transformPosition(Matrix4d(this.getVehicleTransform(1.0F) as Matrix4dc), var16.x, var16.y, var16.z)
            val worldPos: Vec3 = Vec3(var19.x, var19.y, var19.z)
            val l: Double = this.getDeltaMovement().length()
            val var8: Byte = 2

            repeat(var8) { var9 ->
               // $VF: Unable to resugar Kotlin loop from Java for loop
               var i: Double = 0.0
               while (true) {
                  if (i < l) break
                  val pos: Vec3 = worldPos.add(this.getDeltaMovement().normalize().scale(-i))
                  val random: Float = 2 * (this.random.nextFloat() - 0.5F)
                  this.level()
                     .addParticle(
                        CustomFlareOption(0.4F, 0.34F, 0.27F, 600, 0.975F, (int)((float)10 + (float)8 * random), 0.1F, 0.0F, 128, null),
                        pos.x + (double)(random * (float)2),
                        pos.y + (double)(random * (float)2),
                        pos.z + (double)(random * (float)2),
                        0.0,
                        0.0,
                        0.0
                     )

                  i += 2.0
               }
            }
         }

         this.onHurt(5.0E-4F * this.getMaxHealth(), this.getLastAttacker(), false)
      }
   }
}

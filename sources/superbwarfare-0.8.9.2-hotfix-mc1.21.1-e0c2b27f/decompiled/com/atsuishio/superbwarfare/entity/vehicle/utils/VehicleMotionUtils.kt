package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.client.particle.CustomCloudOption
import com.atsuishio.superbwarfare.compat.sable.SableCompatHandler
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.CollisionLevel
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.living.TargetEntity
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModBlocks
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModParticleTypes
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.tools.DamageHandlerKt
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.OBB
import com.atsuishio.superbwarfare.tools.SpritePixelHelper
import com.atsuishio.superbwarfare.tools.VectorToolKt
import java.util.ArrayList
import java.util.Arrays
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.jvm.internal.Ref.DoubleRef
import kotlin.jvm.internal.Ref.IntRef
import kotlin.jvm.internal.Ref.ObjectRef
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.Position
import net.minecraft.core.RegistryAccess
import net.minecraft.core.BlockPos.MutableBlockPos
import net.minecraft.core.Direction.Axis
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.tags.BlockTags
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.vehicle.Boat
import net.minecraft.world.entity.vehicle.Minecart
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.entity.EntityTypeTest
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.minecraft.world.phys.shapes.VoxelShape
import org.joml.Math
import org.joml.Matrix4d
import org.joml.Quaternionfc
import org.joml.Vector3d
import org.joml.Vector4d

@SourceDebugExtension(["SMAP\nVehicleMotionUtils.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleMotionUtils.kt\ncom/atsuishio/superbwarfare/entity/vehicle/utils/VehicleMotionUtils\n+ 2 _Arrays.kt\nkotlin/collections/ArraysKt___ArraysKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,1579:1\n13193#2,3:1580\n1563#3:1583\n1634#3,3:1584\n774#3:1587\n865#3,2:1588\n774#3:1590\n865#3,2:1591\n*S KotlinDebug\n*F\n+ 1 VehicleMotionUtils.kt\ncom/atsuishio/superbwarfare/entity/vehicle/utils/VehicleMotionUtils\n*L\n721#1:1580,3\n1206#1:1583\n1206#1:1584,3\n1456#1:1587\n1456#1:1588,2\n1473#1:1590\n1473#1:1591,2\n*E\n"])
public object VehicleMotionUtils {
   private const val MAX_HEIGHTMAP_PROBE_COLUMNS: Long = 400L

   @JvmStatic
   public fun preventStacking(vehicle: VehicleEntity) {
      for (entity in vehicle.level().getEntities(EntityTypeTest.forClass(VehicleEntity.class), vehicle.getBoundingBox().inflate(6.0), { p0: Any ->
         `$tmp0`(p0)
      })) {
         if (entity.getBoundingBox().intersects(vehicle.getBoundingBox())) {
            val velAdd: Vec3 = vehicle.position()
               .add(Vec3(1.0, 1.0, 1.0).scale((double)(vehicle.getRandom().nextFloat() * 0.01F + 1.0F)))
               .vectorTo(entity.position())
               .normalize()
               .scale(Math.max((double)(vehicle.getBbWidth() + (float)2) - vehicle.position().distanceTo(entity.position()), 0.0) * 0.1)
               val entitySize: Double = entity.getBbWidth() * entity.getBbHeight()
            val thisSize: Double = vehicle.getBbWidth() * vehicle.getBbHeight()
            val f: Double = Math.min(entitySize / thisSize, 2.0)
            val f1: Double = Math.min(thisSize / entitySize, 2.0)
            vehicle.pushNew(-f * velAdd.x, -f * velAdd.y, -f * velAdd.z)
            entity.push(f1 * velAdd.x, f1 * velAdd.y, f1 * velAdd.z)
         }
      }
   }

   @JvmStatic
   public fun supportEntities(vehicle: VehicleEntity) {
      if (!vehicle.isRemoved()) {
         if (!vehicle.enableAABB()) {
            for (entity in vehicle.level()
               .getEntities(EntityTypeTest.forClass(Entity.class), calculateCombinedAABBOptimized(vehicle).inflate(0.5), { p0: Any ->
                  `$tmp0`(p0)
               })) {
               if (entity.isAlive() && (entity !is Player || !(entity as Player).isSpectator())) {
                  if (entity is Player) {
                     INSTANCE.handleEntityObbCollision(vehicle, entity)
                  } else if (!vehicle.level().isClientSide) {
                     val var10000: VehicleMotionUtils = INSTANCE
                     var10000.handleEntityObbCollision(vehicle, entity)
                  }
               }
            }
         }
      }
   }

   private fun handleEntityObbCollision(vehicle: VehicleEntity, entity: Entity) {
      if (entity !is Projectile) {
         if (!vehicle.enableAABB()) {
            if (!entity.noPhysics && !vehicle.noPhysics) {
               if (entity is TurretWreckEntity) {
                  if (entity.tickCount < 1) {
                     return
                  }

                  (entity as TurretWreckEntity).supportByVehicle = true
               }

               val vehicleDx: Double = vehicle.getX() - vehicle.xo
               val vehicleDz: Double = vehicle.getZ() - vehicle.zo
               val movement: Vec3 = entity.getDeltaMovement()
               val minPenetration: Double = 0.01
               val var10: Byte = 4

               repeat(var10) { var11 ->
                  var hasCollision: Double = 0.0
                  var bestMtvY: Double = 0.0
                  var var18: Double = 0.0
                  var bestLenSq: Double = 0.0
                  var probeAabb: Boolean = false

                  for (mtvLenSq in vehicle.getOBBs()) {
                     if (mtvLenSq.part != OBB.Part.COLLISION && mtvLenSq.part != OBB.Part.INTERACTIVE) {
                        val var10000: OBB.Companion = OBB.Companion
                        val var10002: AABB = entity.getBoundingBox()
                        val var69: Vector3d = var10000.computeObbAabbMtv(mtvLenSq, var10002)
                        if (var69 != null) {
                           val mtvLen: Double = var69.x * var69.x + var69.y * var69.y + var69.z * var69.z
                           if (!(var69.x * var69.x + var69.y * var69.y + var69.z * var69.z < minPenetration * minPenetration)
                              && var69.x * var69.x + var69.y * var69.y + var69.z * var69.z > bestLenSq) {
                              bestLenSq = mtvLen
                              hasCollision = var69.x
                              bestMtvY = var69.y
                              var18 = var69.z
                              probeAabb = -var69.y / Math.sqrt(mtvLen) > 0.5
                           }
                        }
                     }
                  }

                  if (bestLenSq != 0.0) {
                     val nx: Double = Math.sqrt(bestLenSq)
                     val ny: Double = -hasCollision / nx
                     val nz: Double = -bestMtvY / nx
                     val velIntoObb: Double = -var18 / nx
                     val pushX: Double = -hasCollision + ny * 0.02
                     var pushY: Double = -bestMtvY + nz * 0.02
                     val pushZ: Double = -var18 + velIntoObb * 0.02
                     if (pushY < 0.0 && entity.onGround()) {
                        pushY = 0.0
                     }

                     if (probeAabb) {
                        entity.setPos(entity.getX() + pushX + vehicleDx, entity.getY() + pushY, entity.getZ() + pushZ + vehicleDz)
                        entity.setDeltaMovement(Vec3(vehicle.getDeltaMovement().x, 0.0, vehicle.getDeltaMovement().z))
                        entity.setOnGround(true)
                        entity.fallDistance = 0.0F
                        return
                     }

                     entity.setPos(entity.getX() + pushX, entity.getY() + pushY, entity.getZ() + pushZ)
                     val velToward: Double = movement.x * ny + movement.y * nz + movement.z * velIntoObb
                     if (movement.x * ny + movement.y * nz + movement.z * velIntoObb > 0.0) {
                        entity.setDeltaMovement(Vec3(movement.x - ny * velToward, movement.y - nz * velToward, movement.z - velIntoObb * velToward))
                     }

                     if (entity is Player && (entity as Player).isCrouching() && !vehicle.level().isClientSide) {
                        vehicle.pushNew(-ny * 0.03, 0.0, -velIntoObb * 0.03)
                     }
                  }
               }

               var clampedDx: Double = 0.0
               clampedDx = movement.x
               var clampedDy: Double = 0.0
               clampedDy = movement.y
               var clampedDz: Double = 0.0
               clampedDz = movement.z
               var var52: Boolean = false
               var var53: Boolean = false
               val var15: Byte = 4

               repeat(var15) { var54 ->
                  var clippedAny: Boolean = false

                  for (obb in vehicle.getOBBs()) {
                     if (obb.part != OBB.Part.COLLISION && obb.part != OBB.Part.INTERACTIVE) {
                        val var57: AABB = entity.getBoundingBox().move(clampedDx, clampedDy, clampedDz)
                        val var70: OBB.Companion = OBB.Companion
                        val var71: Vector3d = var70.computeObbAabbMtv(obb, var57)
                        if (var71 != null) {
                           val var59: Double = var71.x * var71.x + var71.y * var71.y + var71.z * var71.z
                           if (!(var71.x * var71.x + var71.y * var71.y + var71.z * var71.z < minPenetration * minPenetration)) {
                              val var60: Double = Math.sqrt(var59)
                              val var61: Double = -var71.x / var60
                              val var62: Double = -var71.y / var60
                              val var63: Double = -var71.z / var60
                              if (var60 > 0.05) {
                                 val var64: Double = clampedDx * var61 + clampedDy * var62 + clampedDz * var63
                                 if (clampedDx * var61 + clampedDy * var62 + clampedDz * var63 > 0.0) {
                                    val var65: Double = clampedDy
                                    clampedDx -= var61 * var64
                                    clampedDy -= var62 * var64
                                    clampedDz -= var63 * var64
                                    if (clampedDy < var65) {
                                       clampedDy = var65
                                    }

                                    clippedAny = true
                                 }
                              }

                              if (var62 > 0.5) {
                                 var52 = true
                              }

                              var53 = true
                           }
                        }
                     }
                  }

                  if (clippedAny) {
                  }
               }

               if (var53) {
                  if (var52) {
                     entity.setDeltaMovement(Vec3(vehicle.getDeltaMovement().x, 0.0, vehicle.getDeltaMovement().z))
                     entity.setOnGround(true)
                     entity.fallDistance = 0.0F
                  } else {
                     entity.setDeltaMovement(Vec3(clampedDx, clampedDy, clampedDz))
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun crushEntities(vehicle: VehicleEntity) {
      if (vehicle.canCrushEntities()) {
         if (!vehicle.isRemoved()) {
            val vec3: Vec3 = vehicle.getDeltaMovement()
            val var10000: java.util.List
            if (!vehicle.enableAABB()) {
               val entities: java.util.List = vehicle.level().getEntities(EntityTypeTest.forClass(Entity.class), vehicle.getCombinedAABB(), { p0: Any ->
                  `$tmp0`(p0)
               })
               var10000 = entities
            } else {
               val var23: java.util.List = vehicle.level().getEntities(EntityTypeTest.forClass(Entity.class), vehicle.getBoundingBox().move(vec3), { p0: Any ->
                  `$tmp0`(p0)
               })
               var10000 = var23
            }

            if (!var10000.isEmpty()) {
               val var24: ArrayList = ArrayList(var10000.size())

               for (entity in var10000) {
                  if (entity.isAlive()) {
                     val var34: ResourceLocation = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())
                     val var35: Any = VehicleConfig.COLLISION_ENTITY_WHITELIST.get()
                     if (entity is VehicleEntity
                        || entity is Boat
                        || entity is Minecart
                        || entity is TurretWreckEntity && entity.tickCount > 5
                        || entity is LivingEntity && (entity !is Player || !(entity as Player).isSpectator())
                        || CollectionsKt.contains(var35 as java.lang.Iterable, var34.toString())) {
                        if (!vehicle.enableAABB()) {
                           if (!vehicle.isInObb(entity, vec3)) {
                              continue
                           }
                        }

                        var24.add(entity)
                     }
                  }
               }

               if (!var24.isEmpty()) {
                  val var36: java.util.Iterator = var24.iterator()
                  val var25: java.util.Iterator = var36

                  while (var25.hasNext()) {
                     val var37: Any = var25.next()
                     val var26: Entity = var37 as Entity
                     val var27: Double = (var37 as Entity).getBoundingBox().getSize()
                     val var28: Double = vehicle.getBoundingBox().getSize()
                     var f: Double = 0.0
                     var f1: Double = 0.0
                     val v0: Vec3 = vec3.subtract(var26.getDeltaMovement())
                     val var10001: Vec3 = vehicle.position().vectorTo(var26.position())
                     if (VectorToolKt.angleTo(v0, var10001) > 90.0) {
                        return
                     }

                     if (vehicle.getDeltaMovement().lengthSqr() < 0.09) {
                        return
                     }

                     if (var26 !is LivingEntity || !(var26 as LivingEntity).hasEffect(ModMobEffects.STRIKE_PROTECTION)) {
                        if (var26 is VehicleEntity) {
                           f = Mth.clamp((double)((var26 as VehicleEntity).mass / vehicle.mass), 0.25, 4.0)
                           f1 = Mth.clamp((double)(vehicle.mass / (var26 as VehicleEntity).mass), 0.25, 4.0)
                        } else {
                           f = Mth.clamp(var27 / var28, 0.25, 4.0)
                           f1 = Mth.clamp(var28 / var27, 0.25, 4.0)
                        }

                        val length: Float = (float)v0.length()
                        var velAdd: Vec3 = v0.normalize().scale(0.8 * (double)length)
                        if (!(length <= 0.3)) {
                           vehicle.level().playSound(null, vehicle, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, vehicle.getSoundSource(), 1.0F, 1.0F)
                           if (var26 is LivingEntity) {
                              val var39: RegistryAccess = vehicle.level().registryAccess()
                              val var10002: Entity = vehicle
                              var var10003: Entity = vehicle.getFirstPassenger()
                              if (var10003 == null) {
                                 var10003 = vehicle
                              }

                              DamageHandlerKt.forceHurt(
                                 var26,
                                 ModDamageTypes.causeVehicleStrikeDamage(var39, var10002, var10003),
                                 (float)(f1 * (double)80 * ((double)Mth.abs(length) - 0.3) * ((double)Mth.abs(length) - 0.3))
                              )
                           } else {
                              val var40: RegistryAccess = vehicle.level().registryAccess()
                              val var42: Entity = vehicle
                              var var45: Entity = vehicle.getFirstPassenger()
                              if (var45 == null) {
                                 var45 = vehicle
                              }

                              var26.hurt(
                                 ModDamageTypes.causeVehicleStrikeDamage(var40, var42, var45),
                                 (float)(f1 * (double)60 * ((double)Mth.abs(length) - 0.3) * ((double)Mth.abs(length) - 0.3))
                              )
                           }

                           if (var26 !is TargetEntity) {
                              vehicle.pushNew((double)-0.3F * f * velAdd.x, (double)-0.3F * f * velAdd.y, (double)-0.3F * f * velAdd.z)
                           }

                           if (var26 is VehicleEntity) {
                              val var41: RegistryAccess = vehicle.level().registryAccess()
                              var var46: Entity = (var26 as VehicleEntity).getFirstPassenger()
                              if (var46 == null) {
                                 var46 = var26
                              }

                              vehicle.hurt(
                                 ModDamageTypes.causeVehicleStrikeDamage(var41, var26, var46),
                                 (float)(f * (double)40 * ((double)Mth.abs(length) - 0.3) * ((double)Mth.abs(length) - 0.3))
                              )
                              if (!vehicle.enableAABB()) {
                                 val var43: Vec3 = Vec3.ZERO
                                 if (vehicle.isInObb(var26, var43)) {
                                    var var31: Vec3 = vehicle.position()
                                    var otherPos: Vec3 = var26.position()

                                    for (obb in vehicle.getOBBs()) {
                                       if (!(var26 as VehicleEntity).enableAABB()) {
                                          for (obb2 in (var26 as VehicleEntity).getOBBs()) {
                                             if (OBB.Companion.isColliding(obb, obb2)) {
                                                var31 = OBB.Companion.vector3dToVec3(obb.center)
                                                otherPos = OBB.Companion.vector3dToVec3(obb2.center)
                                             }
                                          }
                                       } else {
                                          val var38: OBB.Companion = OBB.Companion
                                          val var44: AABB = (var26 as VehicleEntity).getBoundingBox()
                                          if (var38.isColliding(obb, var44)) {
                                             var31 = OBB.Companion.vector3dToVec3(obb.center)
                                          }
                                       }
                                    }

                                    velAdd = var31.add(Vec3(1.0, 1.0, 1.0).scale((double)(vehicle.getRandom().nextFloat() * 0.01F + 1.0F)))
                                       .vectorTo(otherPos)
                                       .normalize()
                                       .scale(Math.max(var31.distanceTo(otherPos), 0.0) * 0.01)
                                       vehicle.pushNew(-f * velAdd.x, -f * velAdd.y, -f * velAdd.z)
                                 }
                              }

                              val var32: Vec3 = vehicle.getDeltaMovement().normalize().scale(velAdd.length())
                              (var26 as VehicleEntity).pushNew(f1 * var32.x, f1 * var32.y, f1 * var32.z)
                           } else {
                              val vec31: Vec3 = vehicle.getDeltaMovement().normalize().scale(velAdd.length())
                              var26.push(f1 * vec31.x, f1 * vec31.y, f1 * vec31.z)
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun calculateCombinedAABBOptimized(vehicle: VehicleEntity): AABB {
      if (vehicle.enableAABB()) {
         val var15: AABB = vehicle.getBoundingBox()
         return var15
      } else {
         val obbList: java.util.List = vehicle.getOBBs()
         if (obbList.isEmpty()) {
            val var10000: AABB = vehicle.getBoundingBox()
            return var10000
         } else {
            val min: Vector3d = Vector3d(java.lang.Double.MAX_VALUE, java.lang.Double.MAX_VALUE, java.lang.Double.MAX_VALUE)
            val max: Vector3d = Vector3d(-java.lang.Double.MAX_VALUE, -java.lang.Double.MAX_VALUE, -java.lang.Double.MAX_VALUE)
            val axes: Array<Vector3d> = OBB.AXES_A.get()

            for (obb in obbList) {
               obb.getAxesInto(axes)
               val c: Vector3d = obb.center
               val e: Vector3d = obb.extents
               val halfX: Double = Math.abs(axes[0].x) * e.x + Math.abs(axes[1].x) * e.y + Math.abs(axes[2].x) * e.z
               val halfY: Double = Math.abs(axes[0].y) * e.x + Math.abs(axes[1].y) * e.y + Math.abs(axes[2].y) * e.z
               val halfZ: Double = Math.abs(axes[0].z) * e.x + Math.abs(axes[1].z) * e.y + Math.abs(axes[2].z) * e.z
               if (c.x - halfX < min.x) {
                  min.x = c.x - halfX
               }

               if (c.y - halfY < min.y) {
                  min.y = c.y - halfY
               }

               if (c.z - halfZ < min.z) {
                  min.z = c.z - halfZ
               }

               if (c.x + halfX > max.x) {
                  max.x = c.x + halfX
               }

               if (c.y + halfY > max.y) {
                  max.y = c.y + halfY
               }

               if (c.z + halfZ > max.z) {
                  max.z = c.z + halfZ
               }
            }

            return AABB(OBB.Companion.vector3dToVec3(min), OBB.Companion.vector3dToVec3(max))
         }
      }
   }

   @JvmStatic
   public fun collideBlocks(vehicle: VehicleEntity) {
      if (VehicleConfig.COLLISION_DESTROY_SOFT_BLOCKS.get() as java.lang.Boolean
         || VehicleConfig.COLLISION_DESTROY_NORMAL_BLOCKS.get() as java.lang.Boolean
         || VehicleConfig.COLLISION_DESTROY_HARD_BLOCKS.get() as java.lang.Boolean
         || VehicleConfig.COLLISION_DESTROY_BLOCKS_BEASTLY.get() as java.lang.Boolean) {
         val collisionLevel: CollisionLevel = vehicle.computed().collisionLevel
         val limits: java.util.List = collisionLevel.powerLimits
         val power: Float = vehicle.power
         val motion: Double = vehicle.getDeltaMovement().horizontalDistance()
         val flags: BooleanArray = booleanArrayOf(
            VehicleConfig.COLLISION_DESTROY_SOFT_BLOCKS.get() && collisionLevel.level >= 1,
            VehicleConfig.COLLISION_DESTROY_NORMAL_BLOCKS.get() && collisionLevel.level >= 2,
            VehicleConfig.COLLISION_DESTROY_HARD_BLOCKS.get() && collisionLevel.level >= 3,
            VehicleConfig.COLLISION_DESTROY_BLOCKS_BEASTLY.get() && collisionLevel.level >= 4
         )

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var var9: Int = 0
         while (true) {
            if (var9 < flags.length && var9 < limits.size()) break
            val aabb: CollisionLevel.Limit = limits.get(var9) as CollisionLevel.Limit
            flags[var9] &= if (aabb.equals) power >= aabb.power || motion >= aabb.motion else power > aabb.power || motion > aabb.motion

            var9++
         }

         if (!vehicle.enableAABB()) {
            BlockPos.betweenClosedStream(vehicle.getCombinedAABB().inflate(0.25, 0.0, 0.25).move(vehicle.getDeltaMovement()).move(0.0, 0.5, 0.0))
               .forEach({ p0: Any ->
                  `$tmp0`(p0)
               })
            }

         BlockPos.betweenClosedStream(vehicle.getBoundingBox().inflate(0.25, 0.0, 0.25).move(vehicle.getDeltaMovement()).move(0.0, 0.5, 0.0))
            .forEach({ p0: Any ->
               `$tmp0`(p0)
            })
         }
   }

   @JvmStatic
   public fun handleVehicleMoveOnDragonTeeth(vehicle: VehicleEntity) {
      if (vehicle.onGround()) {
         val aabb: AABB = vehicle.getBoundingBox()
         val y: Double = aabb.minY - 0.01
         val level: Level = vehicle.level()
         val pos: MutableBlockPos = MutableBlockPos()
         val checkX: DoubleArray = doubleArrayOf(vehicle.getX(), aabb.minX, aabb.maxX, aabb.minX, aabb.maxX)
         val var10: DoubleArray = doubleArrayOf(vehicle.getZ(), aabb.minZ, aabb.minZ, aabb.maxZ, aabb.maxZ)
         var var11: Int = 0

         for (var9 in checkX.length..var11) {
            pos.set(Mth.floor(checkX[var11]), Mth.floor(y), Mth.floor(var10[var11]))
            if (level.getBlockState(pos as BlockPos).is(ModBlocks.DRAGON_TEETH.get() as Block)) {
               vehicle.power = vehicle.power * 0.8F
               val var10001: Vec3 = vehicle.getDeltaMovement().multiply(-0.1, 0.0, -0.1)
               vehicle.setDeltaMovement(var10001)
               return
            }
         }
      }
   }

   @JvmStatic
   public fun bounceHorizontal(vehicle: VehicleEntity, direction: Direction) {
      val var10000: Axis = direction.getAxis()
      when (if (var10000 == null) -1 else VehicleMotionUtils.WhenMappings.$EnumSwitchMapping$0[var10000.ordinal()]) {
         1 -> {
            val var2: Vec3 = vehicle.getDeltaMovement().multiply(0.8, 0.99, 0.99)
            vehicle.setDeltaMovement(var2)
         }
         2 -> {
            val var10001: Vec3 = vehicle.getDeltaMovement().multiply(0.99, 0.99, 0.8)
            vehicle.setDeltaMovement(var10001)
         }
         else -> {}
      }
   }

   @JvmStatic
   public fun bounceVertical(vehicle: VehicleEntity, direction: Direction) {
      if (!vehicle.level().isClientSide) {
         vehicle.level().playSound(null, vehicle, ModSounds.VEHICLE_STRIKE.get() as SoundEvent, vehicle.getSoundSource(), 1.0F, 1.0F)
      }

      vehicle.collisionCoolDown = 4
      vehicle.crash = true
      if (direction.getAxis() === Axis.Y) {
         val var10001: Vec3 = vehicle.getDeltaMovement().multiply(0.9, -0.8, 0.9)
         vehicle.setDeltaMovement(var10001)
      }
   }

   public fun getHeightAboveGround(vehicle: VehicleEntity): Double {
      val level: Level = vehicle.level()
      return if (!level.hasChunk(vehicle.getBlockX() shr 4, vehicle.getBlockZ() shr 4))
         java.lang.Double.MAX_VALUE
         else
         java.lang.Math.max(0.0, vehicle.getY() - (double)level.getHeight(Types.MOTION_BLOCKING, vehicle.getBlockX(), vehicle.getBlockZ()))
      }

   @JvmStatic
   public fun terrainCompact(vehicle: VehicleEntity, positions: MutableList<Vec3>) {
      if (vehicle.vehicleType != VehicleType.AIRSHIP) {
         val level: Level = vehicle.level()
         if (level.hasChunk(vehicle.getBlockX() shr 4, vehicle.getBlockZ() shr 4)) {
            val groundY: Double = level.getHeight(Types.MOTION_BLOCKING, vehicle.getBlockX(), vehicle.getBlockZ())
            val collisionInfo: OBBInfo = vehicle.getCollisionOBBInfo()
            if (collisionInfo == null) {
               INSTANCE.terrainCompactAABB(vehicle, positions)
            } else {
               val `$this$terrainCompact_u24lambda_u2414`: VehicleMotionUtils = INSTANCE
               val fullTransform: Vec3 = collisionInfo.size
               val maxHalfExtent: Double = java.lang.Math.max(java.lang.Math.max(fullTransform.x, fullTransform.y), fullTransform.z)
               if (vehicle.getY() + collisionInfo.position.y - collisionInfo.size.y - groundY > maxHalfExtent) {
                  if (vehicle.isInFluidType()) {
                     vehicle.setXRot(vehicle.getXRot() * 0.9F)
                     vehicle.setZRot(vehicle.roll * 0.9F)
                  }
               } else if (!(INSTANCE.getHeightAboveGround(vehicle) > 4.0)) {
                  val var69: Matrix4d = vehicle.getWheelsTransform(1.0F)
                  val var70: Matrix4d = Matrix4d()
                  var70.translate(vehicle.getX(), vehicle.getY(), vehicle.getZ())
                  var70.rotate(com.mojang.math.Axis.YP.rotationDegrees(-vehicle.getYRot()) as Quaternionfc)
                  var70.rotate(com.mojang.math.Axis.XP.rotationDegrees(vehicle.getXRot()) as Quaternionfc)
                  var70.rotate(com.mojang.math.Axis.ZP.rotationDegrees(vehicle.roll) as Quaternionfc)
                  val sampleLx: ArrayList = ArrayList()
                  val sampleLz: ArrayList = ArrayList()
                  val sampleLy: ArrayList = ArrayList()
                  val cx: Double = collisionInfo.position.x
                  val cz: Double = collisionInfo.position.z
                  val hx: Double = collisionInfo.size.x
                  val hz: Double = collisionInfo.size.z
                  val bottomY: Double = collisionInfo.position.y - collisionInfo.size.y
                  val cols: Int = 3
                  val rows: Int = 5

                  repeat(cols) { count ->
                     val embedTolerance: Double = cx - hx + 2.0 * hx * count / (cols - 1)

                     repeat(rows) { searchUp ->
                        val lz: Double = cz - hz + 2.0 * hz * searchUp / (rows - 1)
                        sampleLx.add(embedTolerance)
                        sampleLz.add(lz)
                        sampleLy.add(bottomY)
                     }
                  }

                  val var71: Int = sampleLx.size()
                  if (var71 != 0) {
                     val var72: Double = 0.25
                     val var73: Double = stepHeight
                     val searchDown: Double = maxHalfExtent
                     val potholeDepth: Double = 0.6
                     val heightY: DoubleArray = DoubleArray(var71)
                     val isPit: BooleanArray = BooleanArray(var71)

                     repeat(var71) { pitCount ->
                        val var10001: Any = sampleLx.get(pitCount)
                        val var95: Double = (var10001 as java.lang.Number).doubleValue()
                        val var10002: Any = sampleLy.get(pitCount)
                        val var104: Double = (var10002 as java.lang.Number).doubleValue()
                        var var10003: Any = sampleLz.get(pitCount)
                        val ignorePits: Vector4d = VehicleVecUtils.transformPosition(var69, var95, var104, (var10003 as java.lang.Number).doubleValue())
                        val var96: Any = sampleLx.get(pitCount)
                        val var97: Double = (var96 as java.lang.Number).doubleValue()
                        val var105: Any = sampleLy.get(pitCount)
                        val var106: Double = (var105 as java.lang.Number).doubleValue()
                        var10003 = sampleLz.get(pitCount)
                        val n: Vector4d = VehicleVecUtils.transformPosition(var70, var97, var106, (var10003 as java.lang.Number).doubleValue())
                        val var10000: VehicleMotionUtils = INSTANCE
                        val meanLx: java.lang.Double = var10000.sampleTerrainTop(level, ignorePits.x, ignorePits.y, ignorePits.z, var73, searchDown)
                        if (meanLx == null) {
                           isPit[pitCount] = true
                           heightY[pitCount] = searchDown
                        } else {
                           val rawPre: Double = n.y - meanLx
                           isPit[pitCount] = rawPre > potholeDepth
                           heightY[pitCount] = RangesKt.coerceIn(
                              if (-var72 <= rawPre && rawPre <= var72) 0.0 else (if (rawPre > 0.0) rawPre - var72 else rawPre + var72), -var73, searchDown
                           )
                        }
                     }

                     var var79: Int = 0

                     for (var86 in isPit) {
                        if (var86) {
                           var79++
                        }
                     }

                     val var76: Boolean = 1 <= var79 && var79 <= (int)(0.4 * var71)
                     var var78: Int = 0
                     var var80: Double = 0.0
                     var var83: Double = 0.0
                     var var87: Double = 0.0

                     repeat(var71) { sumXH ->
                        if (!var76 || !isPit[sumXH]) {
                           var var98: Any = sampleLx.get(sumXH)
                           var80 += (var98 as java.lang.Number).doubleValue()
                           var98 = sampleLz.get(sumXH)
                           var83 += (var98 as java.lang.Number).doubleValue()
                           var87 += heightY[sumXH]
                           var78++
                        }
                     }

                     if (var78 != 0) {
                        val var81: Double = var80 / var78
                        var83 = var83 / var78
                        var87 = var87 / var78
                        var var89: Double = 0.0
                        var sumZH: Double = 0.0
                        var sumX2: Double = 0.0
                        var sumZ2: Double = 0.0

                        repeat(var71) { i ->
                           if (!var76 || !isPit[i]) {
                              val vec3: Double = (sampleLx.get(i) as java.lang.Number).doubleValue() - var81
                              val p: Double = (sampleLz.get(i) as java.lang.Number).doubleValue() - var83
                              val state: Double = heightY[i] - var87
                              var89 += vec3 * (heightY[i] - var87)
                              sumX2 += vec3 * vec3
                              sumZH += p * state
                              sumZ2 += p * p
                           }
                        }

                        if (sumX2 > 1.0E-6 || sumZ2 > 1.0E-6) {
                           updateTerrainCompact(vehicle, var89, sumZH, sumX2, sumZ2)
                        }

                        if (level.isClientSide && vehicle.getDeltaMovement().horizontalDistanceSqr() > 0.01) {
                           for (var91 in positions) {
                              val v: Vector4d = VehicleVecUtils.transformPosition(var69, var91.x, var91.y - 0.02, var91.z)
                              val var92: Vec3 = Vec3(v.x, v.y, v.z)
                              val var93: BlockState = level.getBlockState(BlockPos.containing(var92.add(0.0, -0.3, 0.0) as Position))
                              if (!var93.isAir()) {
                                 if (!var93.is(BlockTags.SAND) && !var93.is(BlockTags.SNOW)) {
                                    var var101: ParticleOptions = BlockParticleOption(ParticleTypes.BLOCK, var93) as ParticleOptions
                                    var var108: Vec3 = var92.add(0.0, 0.1, 0.0)
                                    vehicle.addRandomParticle(var101, var108, 0.2F, level, 0.0F, 1)
                                    if (vehicle.engineInfo is EngineInfo.Track
                                       && vehicle.drift()
                                       && vehicle.getDeltaMovement().horizontalDistanceSqr() > 4.0E-4
                                       && var93.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
                                       var101 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
                                       var101 = var101
                                       var108 = var92.add(0.0, 0.1, 0.0)
                                       vehicle.addRandomParticle(var101, var108, 0.25F, level, 0.08F, 1)
                                    }
                                 } else {
                                    val sprite: TextureAtlasSprite = Minecraft.getInstance()
                                       .getModelManager()
                                       .getBlockModelShaper()
                                       .getBlockModel(var93)
                                       .getParticleIcon()
                                       val var94: SpritePixelHelper = SpritePixelHelper.INSTANCE
                                    val color: Int = var94.getRandomPixelRGB(sprite, 0)
                                    val speed: Float = (float)Math.min(vehicle.getDeltaMovement().length(), 0.5)
                                    val var100: ParticleOptions = CustomCloudOption(
                                       color, 70, 1.0F + 7.0F * speed + (float)Math.random() * 2, (float)Math.random() * -0.12F, false, false
                                    )
                                    val var107: Vec3 = var92.add(0.0, 0.2, 0.0).subtract(vehicle.getDeltaMovement().scale(1.5))
                                    val var10006: Vec3 = vehicle.getDeltaMovement().scale(1.0)
                                    vehicle.addRandomParticle(var100, var107, speed, level, 1, var10006)
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public fun terrainCompactAABB(vehicle: VehicleEntity, positions: MutableList<Vec3>) {
      if (vehicle.onGround()) {
         val transform: Matrix4d = vehicle.getWheelsTransform(1.0F)
         val supportedPos: Vec3 = this.computeSupportedPosition(vehicle)

         for (vec3 in positions) {
            val vector4d: Vector4d = VehicleVecUtils.transformPosition(transform, vec3.x, vec3.y - 0.02, vec3.z)
            val p: Vec3 = Vec3(vector4d.x, vector4d.y, vector4d.z)
            val level: Level = vehicle.level()
            val res: BlockHitResult = level.clip(
               ClipContext(p, p.add(0.0, -128.0, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, vehicle)
            )
            val heightY: Double = 0.0
            var blockPos: BlockPos = BlockPos.containing(p as Position)
            val blockPosUp: BlockPos = BlockPos.containing(p.add(0.0, 1.0, 0.0) as Position)
            if (level.getBlockState(blockPosUp).canOcclude()) {
               blockPos = blockPosUp
            }

            val state: BlockState = level.getBlockState(blockPos)
            val shape: VoxelShape = state.getCollisionShape(level as BlockGetter, blockPos)
            if (vehicle.level().isClientSide && vehicle.getDeltaMovement().horizontalDistanceSqr() > 0.01) {
               if (!state.is(BlockTags.SAND) && !state.is(BlockTags.SNOW)) {
                  var var24: ParticleOptions = BlockParticleOption(ParticleTypes.BLOCK, state) as ParticleOptions
                  var var27: Vec3 = p.add(0.0, 0.1, 0.0)
                  var var10004: Level = vehicle.level()
                  vehicle.addRandomParticle(var24, var27, 0.2F, var10004, 0.0F, 1)
                  if (vehicle.engineInfo is EngineInfo.Track
                     && vehicle.drift()
                     && vehicle.getDeltaMovement().horizontalDistanceSqr() > 4.0E-4
                     && state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
                     var24 = (ParticleOptions)ModParticleTypes.FIRE_STAR.get()
                     var24 = var24
                     var27 = p.add(0.0, 0.1, 0.0)
                     var10004 = vehicle.level()
                     vehicle.addRandomParticle(var24, var27, 0.25F, var10004, 0.08F, 1)
                  }
               } else {
                  val sprite: TextureAtlasSprite = Minecraft.getInstance().getModelManager().getBlockModelShaper().getBlockModel(state).getParticleIcon()
                  val var10000: SpritePixelHelper = SpritePixelHelper.INSTANCE
                  val color: Int = var10000.getRandomPixelRGB(sprite, 0)
                  val speed: Float = (float)Math.min(vehicle.getDeltaMovement().length(), 0.5)
                  val var10001: ParticleOptions = CustomCloudOption(
                     color, 70, 1.0F + 7.0F * speed + (float)Math.random() * 2, (float)Math.random() * -0.12F, false, false
                  )
                  val var10002: Vec3 = p.add(0.0, 0.2, 0.0).subtract(vehicle.getDeltaMovement().scale(1.5))
                  val var10006: Vec3 = vehicle.getDeltaMovement().scale(1.0)
                  vehicle.addRandomParticle(var10001, var10002, speed, level, 1, var10006)
               }
            }

            updateTerrainCompact(
               vehicle,
               p,
               if (!shape.isEmpty())
                  p.y - (shape.max(Axis.Y) + (double)blockPos.getY())
                  else
                  (if (res.getType() === Type.BLOCK && level.noCollision(AABB(p, p))) Mth.clamp(p.y - res.getLocation().y, 0.0, 20.0) else 0.0),
               supportedPos
            )
         }
      } else if (vehicle.isInFluidType()) {
         vehicle.setXRot(vehicle.getXRot() * 0.9F)
         vehicle.setZRot(vehicle.roll * 0.9F)
      }
   }

   private fun computeSupportedPosition(entity: VehicleEntity): Vec3 {
      val currentPos: Vec3 = entity.position()
      val aabb: AABB = entity.getBoundingBox()
      val supporting: Optional = entity.level().findSupportingBlock(entity, AABB(aabb.minX, aabb.minY - 1.0E-6, aabb.minZ, aabb.maxX, aabb.minY, aabb.maxZ))
      val var10000: Vec3
      if (supporting.isPresent()) {
         val var6: Vec3 = currentPos.add(currentPos.vectorTo((supporting.get() as BlockPos).getCenter()).scale(0.6))
         var10000 = var6
      } else {
         var10000 = currentPos
      }

      return var10000
   }

   @JvmStatic
   public fun updateTerrainCompact(entity: VehicleEntity, landingTarget: Vec3, heightY: Double, supportedPos: Vec3) {
      val horizontalOffset: Vec3 = Vec3(landingTarget.x - supportedPos.x, 0.0, landingTarget.z - supportedPos.z)
      val horizontalDistance: Double = horizontalOffset.length()
      val horizontalDirection: Vec3 = if (horizontalDistance > 0.0) horizontalOffset.normalize() else Vec3.ZERO
      val targetTilt: Float = (float)Math.min(heightY * (double)9 * (double)entity.data().compute().terrainCompatRotateRate * horizontalDistance, 45.0)
      val yawRad: Float = Math.toRadians(-entity.getYRot())
      val localDirection: Vec3 = Vec3(
         horizontalDirection.x * Math.cos(yawRad) - horizontalDirection.z * Math.sin(yawRad),
         0.0,
         horizontalDirection.x * Math.sin(yawRad) + horizontalDirection.z * Math.cos(yawRad)
      )
      val targetXRot: Float = (float)(-localDirection.z * targetTilt)
      val targetZRot: Float = (float)(localDirection.x * targetTilt)
      entity.setXRot(VehicleEngineUtils.lerpAngle(entity.getXRot(), -targetXRot, 0.01F))
      entity.setZRot(VehicleEngineUtils.lerpAngle(entity.roll, -targetZRot, 0.01F))
   }

   @Deprecated(message = "Recomputes findSupportingBlock on every call; use the 4-arg overload with a cached supportedPos when calling in a loop.", replaceWith = @ReplaceWith(expression = "updateTerrainCompact(entity, landingTarget, heightY, computeSupportedPosition(entity))", imports = []))
   @JvmStatic
   public fun updateTerrainCompact(entity: VehicleEntity, landingTarget: Vec3, heightY: Double) {
      updateTerrainCompact(entity, landingTarget, heightY, INSTANCE.computeSupportedPosition(entity))
   }

   private fun sampleTerrainTop(level: Level, wx: Double, wy: Double, wz: Double, searchUp: Double, searchDown: Double): Double? {
      val bx: Int = Mth.floor(wx)
      val bz: Int = Mth.floor(wz)
      val topBlock: Int = Mth.floor(wy + searchUp)
      val botBlock: Int = Mth.floor(wy - searchDown)
      val ceil: Double = wy + searchUp + 1.0E-6
      val best: DoubleRef = DoubleRef()
      best.element = java.lang.Double.NaN
      val pos: MutableBlockPos = MutableBlockPos()

      // $VF: Unable to resugar Kotlin loop from Java for loop
      var by: Int = topBlock
      while (true) {
         if (by >= botBlock) break
         pos.set(bx, by, bz)
         val state: BlockState = level.getBlockState(pos as BlockPos)
         if (!state.isAir()) {
            val shape: VoxelShape = state.getCollisionShape(level as BlockGetter, pos as BlockPos)
            if (!shape.isEmpty()) {
               shape.forAllBoxes({ minX: Double, var12: Double, minZ: Double, maxX: Double, maxY: Double, maxZ: Double ->
                  if (`$wx` >= `$bx` + minX - 1.0E-6 && `$wx` <= `$bx` + maxX + 1.0E-6 && `$wz` >= `$bz` + minZ - 1.0E-6 && `$wz` <= `$bz` + maxZ + 1.0E-6) {
                     val boxTop: Double = `$curBy` + maxY
                     if (`$curBy` + maxY <= `$ceil` && (java.lang.Double.isNaN(`$best`.element) || `$curBy` + maxY > `$best`.element)) {
                        `$best`.element = boxTop
                     }
                  }
               })
            }
         }

         by--
      }

      return if (java.lang.Double.isNaN(best.element)) null else best.element
   }

   @JvmStatic
   public fun updateTerrainCompact(entity: VehicleEntity, sumXH: Double, sumZH: Double, sumX2: Double, sumZ2: Double) {
      val rate: Float = entity.data().compute().terrainCompatRotateRate
      val slopeX: Double = if (sumX2 > 0.0) RangesKt.coerceIn(sumXH / sumX2, -3.0, 3.0) * rate * 2.5 else 0.0
      val targetXRot: Float = Mth.clamp(
         (float)(
            Mth.atan2(if (sumZ2 > 0.0) RangesKt.coerceIn(sumZH / sumZ2, -3.0, 3.0) * (double)rate * 2.5 else 0.0, 1.0)
               * (double)(180.0F / (float)java.lang.Math.PI)
         ),
         -45.0F,
         45.0F
      )
      val targetRoll: Float = -Mth.clamp((float)(Mth.atan2(slopeX, 1.0) * (double)(180.0F / (float)java.lang.Math.PI)), -45.0F, 45.0F)
      entity.setXRot(VehicleEngineUtils.lerpAngle(entity.getXRot(), targetXRot, 0.1F))
      entity.setZRot(VehicleEngineUtils.lerpAngle(entity.roll, targetRoll, 0.1F))
   }

   @JvmStatic
   public fun checkObbOnGround(vehicle: VehicleEntity): Boolean {
      val var10000: OBB = vehicle.getCollisionOBB()
      if (var10000 == null) {
         return vehicle.onGround()
      } else {
         val testObb: OBB = var10000.move(Vec3(0.0, -0.02, 0.0))
         val axes: Array<Vector3d> = testObb.getAxes()
         val ext: Vector3d = testObb.extents
         val halfX: Double = Math.abs(axes[0].x) * ext.x + Math.abs(axes[1].x) * ext.y + Math.abs(axes[2].x) * ext.z
         val halfY: Double = Math.abs(axes[0].y) * ext.x + Math.abs(axes[1].y) * ext.y + Math.abs(axes[2].y) * ext.z
         val halfZ: Double = Math.abs(axes[0].z) * ext.x + Math.abs(axes[1].z) * ext.y + Math.abs(axes[2].z) * ext.z
         val searchAABB: AABB = AABB(
            testObb.center.x - halfX - 0.15,
            testObb.center.y - halfY - 0.15,
            testObb.center.z - halfZ - 0.15,
            testObb.center.x + halfX + 0.15,
            testObb.center.y + halfY + 0.15,
            testObb.center.z + halfZ + 0.15
         )
         val var12: java.util.Iterator = BlockPos.betweenClosedStream(searchAABB).iterator()

         while (var12.hasNext()) {
            val pos: BlockPos = var12.next() as BlockPos
            val state: BlockState = vehicle.level().getBlockState(pos)
            if (!state.isAir()) {
               val shape: VoxelShape = state.getCollisionShape(vehicle.level() as BlockGetter, pos)
               if (!shape.isEmpty()) {
                  for (aabb in shape.toAabbs()) {
                     val var18: OBB.Companion = OBB.Companion
                     val var10002: AABB = aabb.move((double)pos.getX(), (double)pos.getY(), (double)pos.getZ())
                     if (var18.isColliding(testObb, var10002)) {
                        return true
                     }
                  }
               }
            }
         }

         if (SableCompatHandler.hasMod()) {
            val var19: Level = vehicle.level()
            if (SableCompatHandler.isOnSubLevelGround(var19, searchAABB)) {
               return true
            }
         }

         return false
      }
   }

   @JvmStatic
   public fun checkBottomSupportRatio(vehicle: VehicleEntity, obb: OBB): Pair<Double, Double> {
      val level: Level = vehicle.level()
      val axes: Array<Vector3d> = obb.getAxes()
      val center: Vector3d = obb.center
      val ex: Double = obb.extents.x
      val ey: Double = obb.extents.y
      val ez: Double = obb.extents.z
      val sampleOffsets: java.util.List = CollectionsKt.listOf(arrayOf(Pair(-1.0, -1.0), Pair(-1.0, 1.0), Pair(1.0, -1.0), Pair(1.0, 1.0), Pair(0.0, 0.0)))
      val var43: Double = 1.5
      var onSurfaceCount: Int = 0
      var maxPenetration: Double = 0.0

      for (var18 in sampleOffsets) {
         val fz: Double = (var18.component2() as java.lang.Number).doubleValue()
         val lx: Double = (var18.component1() as java.lang.Number).doubleValue() * ex
         val lz: Double = fz * ez
         val wx: Double = center.x + axes[0].x * lx + axes[1].x * -ey + axes[2].x * (fz * ez)
         val wy: Double = center.y + axes[0].y * lx + axes[1].y * -ey + axes[2].y * (fz * ez)
         val p: Vec3 = Vec3(wx, center.y + axes[0].y * lx + axes[1].y * -ey + axes[2].y * lz, center.z + axes[0].z * lx + axes[1].z * -ey + axes[2].z * lz)
         val blockPos: BlockPos = BlockPos.containing(p as Position)
         val blockPosBelow: BlockPos = BlockPos.containing(p.add(0.0, -0.02, 0.0) as Position)
         var shape: VoxelShape = level.getBlockState(blockPosBelow).getCollisionShape(level as BlockGetter, blockPosBelow)
         if (shape.isEmpty()) {
            shape = level.getBlockState(blockPos).getCollisionShape(level as BlockGetter, blockPos)
         }

         if (!shape.isEmpty()) {
            val dist: Double = wy
               - (
                  (if (!level.getBlockState(blockPosBelow).getCollisionShape(level as BlockGetter, blockPosBelow).isEmpty()) blockPosBelow else blockPos)
                        .getY()
                     + shape.max(Axis.Y)
               )
               if (Math.abs(dist) <= var43) {
               onSurfaceCount++
               if (dist < 0.0) {
                  maxPenetration = Math.max(maxPenetration, -dist)
               }
            }
         }
      }

      return Pair((double)onSurfaceCount / (double)sampleOffsets.size(), maxPenetration)
   }

   @JvmStatic
   public fun getWheelsTransform(vehicle: VehicleEntity, partialTicks: Float): Matrix4d {
      val transform: Matrix4d = Matrix4d()
      transform.translate(
         (double)((float)Mth.lerp((double)partialTicks, vehicle.xo, vehicle.getX())),
         (double)((float)Mth.lerp((double)partialTicks, vehicle.yo, vehicle.getY())),
         (double)((float)Mth.lerp((double)partialTicks, vehicle.zo, vehicle.getZ()))
      )
      transform.rotate(com.mojang.math.Axis.YP.rotationDegrees(-Mth.lerp(partialTicks, vehicle.yRotO, vehicle.getYRot())) as Quaternionfc)
      return transform
   }

   @JvmStatic
   public fun resolveObbWorldCollision(vehicle: VehicleEntity, movement: Vec3): Vec3 {
      vehicle.updateOBB()
      val collisionObb: OBB = vehicle.getCollisionOBB()
      if (collisionObb == null) {
         val aabb: AABB = vehicle.getBoundingBox()
         val var10000: Vec3 = Entity.collideBoundingBox(
            vehicle, movement, aabb, vehicle.level(), vehicle.level().getEntityCollisions(vehicle, aabb.expandTowards(movement))
         )
         return var10000
      } else {
         return resolveObbWorldCollision(vehicle, movement, CollectionsKt.listOf(collisionObb))
      }
   }

   @JvmStatic
   public fun resolveObbWorldCollision(vehicle: VehicleEntity, movement: Vec3, obbs: List<OBB>): Vec3 {
      if (movement.lengthSqr() < 1.0E-7) {
         return movement
      } else if (obbs.isEmpty()) {
         val var103: Vec3 = Entity.collideBoundingBox(
            vehicle,
            movement,
            vehicle.getBoundingBox(),
            vehicle.level(),
            vehicle.level().getEntityCollisions(vehicle, vehicle.getBoundingBox().expandTowards(movement))
         )
         return var103
      } else {
         val sMinY: java.lang.Iterable = obbs
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(obbs, 10))

         for (sMaxX in sMinY) {
            `destination$iv$iv`.add(TuplesKt.to(sMaxX as OBB, (sMaxX as OBB).getAxes()))
         }

         val obbsWithAxes: java.util.List = `destination$iv$iv` as java.util.List
         var var49: Double = java.lang.Double.MAX_VALUE
         var var50: Double = java.lang.Double.MAX_VALUE
         var var51: Double = java.lang.Double.MAX_VALUE
         var var52: Double = -java.lang.Double.MAX_VALUE
         var var53: Double = -java.lang.Double.MAX_VALUE
         var sMaxZ: Double = -java.lang.Double.MAX_VALUE

         for (cachedCoords in obbs) {
            val cachedCount: AABB = OBB.Companion.getWorldAABB(cachedCoords).expandTowards(movement)
            if (cachedCount.minX < var49) {
               var49 = cachedCount.minX
            }

            if (cachedCount.minY < var50) {
               var50 = cachedCount.minY
            }

            if (cachedCount.minZ < var51) {
               var51 = cachedCount.minZ
            }

            if (cachedCount.maxX > var52) {
               var52 = cachedCount.maxX
            }

            if (cachedCount.maxY > var53) {
               var53 = cachedCount.maxY
            }

            if (cachedCount.maxZ > sMaxZ) {
               sMaxZ = cachedCount.maxZ
            }
         }

         val var54: AABB = AABB(var49, var50, var51, var52, var53, sMaxZ).inflate(0.5).expandTowards(0.0, (double)stepHeight + 0.5, 0.0)
         val var56: DoubleArray
         val var58: Int
         if (vehicle.blockCollisionCacheTick == vehicle.tickCount) {
            var56 = vehicle.blockCollisionCoords
            var58 = vehicle.blockCollisionCount
         } else {
            val allAabbs: ObjectRef = ObjectRef()
            allAabbs.element = if (vehicle.blockCollisionCoords.length >= 1200) vehicle.blockCollisionCoords else DoubleArray(1200)
            val ci: IntRef = IntRef()
            val var10000: VehicleMotionUtils = INSTANCE
            val var10001: Level = vehicle.level()
            if (!var10000.isSearchBoxProvablyAirborne(var10001, var54)) {
               for (shape in vehicle.level().getBlockCollisions(vehicle, var54)) {
                  shape.forAllBoxes({ x0: Double, y0: Double, z0: Double, x1: Double, y1: Double, z1: Double ->
                     if (`$n`.element + 6 > (`$buf`.element as DoubleArray).length) {
                        val var10001: DoubleArray = Arrays.copyOf(`$buf`.element as DoubleArray, (`$buf`.element as DoubleArray).length * 2)
                        `$buf`.element = var10001
                     }

                     (`$buf`.element as DoubleArray)[`$n`.element] = x0
                     (`$buf`.element as DoubleArray)[`$n`.element + 1] = y0
                     (`$buf`.element as DoubleArray)[`$n`.element + 2] = z0
                     (`$buf`.element as DoubleArray)[`$n`.element + 3] = x1
                     (`$buf`.element as DoubleArray)[`$n`.element + 4] = y1
                     (`$buf`.element as DoubleArray)[`$n`.element + 5] = z1
                     `$n`.element += 6
                  })
               }
            }

            vehicle.blockCollisionCoords = allAabbs.element as DoubleArray
            vehicle.blockCollisionCount = ci.element
            vehicle.blockCollisionCacheTick = vehicle.tickCount
            var56 = allAabbs.element as DoubleArray
            var58 = ci.element
         }

         val var59: ArrayList = ArrayList(var58 / 6 + 4)

         // $VF: Unable to resugar Kotlin loop from Java for loop
         var var60: Int = 0
         while (true) {
            if (var60 < var58) break
            var59.add(AABB(var56[var60], var56[var60 + 1], var56[var60 + 2], var56[var60 + 3], var56[var60 + 4], var56[var60 + 5]))

            var60 += 6
         }

         for (var63 in vehicle.level().getEntityCollisions(vehicle, var54)) {
            var63.forAllBoxes({ x0: Double, y0: Double, z0: Double, x1: Double, y1: Double, z1: Double ->
               `$allAabbs`.add(AABB(x0, y0, z0, x1, y1, z1))
            })
         }

         if (SableCompatHandler.hasMod()) {
            val var93: Level = vehicle.level()
            SableCompatHandler.collectSubLevelBlockCollisions(var93, var54, var59)
         }

         if (var59.isEmpty()) {
            return movement
         } else {
            var var62: Double = movement.x
            var ry: Double = movement.y
            var rz: Double = movement.z
            val minPenetration: Double = 0.005
            val maxPenetration: Double = 0.1

            for (var32 in obbsWithAxes) {
               val obb: OBB = var32.component1() as OBB
               val axes: Array<Vector3d> = var32.component2() as Array<Vector3d>
               val obbAabb: AABB = OBB.Companion.getTranslatedWorldAABB(obb, axes, Vec3(0.0, ry, 0.0))
               val testCenter: Vector3d = Vector3d(obb.center.x, obb.center.y + ry, obb.center.z)
               var var94: AABB = var59.iterator()
               val var37: java.util.Iterator = var94

               while (var37.hasNext()) {
                  var94 = (AABB)var37.next()
                  val aabb: AABB = var94
                  if (!(obbAabb.maxX <= var94.minX) && !(obbAabb.minX >= var94.maxX) && !(obbAabb.maxZ <= var94.minZ) && !(obbAabb.minZ >= var94.maxZ)) {
                     val var96: Vector3d = OBB.Companion.computeObbAabbMtv(testCenter, axes, obb.extents, aabb)
                     if (var96 != null && !(Math.abs(var96.y) < minPenetration)) {
                        val nZ: Double = Math.abs(var96.y) / Math.sqrt(var96.x * var96.x + var96.y * var96.y + var96.z * var96.z)
                        val effectiveMaxPen: Double = maxPenetration * (1.0 - nZ * 0.85)
                        if (ry > 0.0 && var96.y < 0.0) {
                           val var88: Double = -var96.y - effectiveMaxPen
                           if (-var96.y - effectiveMaxPen > 0.0) {
                              ry = Math.max(0.0, ry - var88 * nZ)
                           }
                        } else if (ry < 0.0 && var96.y > 0.0) {
                           val excess: Double = var96.y - effectiveMaxPen
                           if (var96.y - effectiveMaxPen > 0.0) {
                              ry = Math.min(0.0, ry + excess * nZ)
                           }
                        } else if (ry <= 0.0 && var96.y > 0.0 && var96.y > effectiveMaxPen) {
                           ry = Math.min(0.0, ry + (var96.y - effectiveMaxPen) * 0.5 * nZ)
                        }
                     }
                  }
               }
            }

            for (var66 in obbsWithAxes) {
               val var68: OBB = var66.component1() as OBB
               val var70: Array<Vector3d> = var66.component2() as Array<Vector3d>
               val var72: AABB = OBB.Companion.getTranslatedWorldAABB(var68, var70, Vec3(var62, ry, 0.0))
               val var74: Vector3d = Vector3d(var68.center.x + var62, var68.center.y + ry, var68.center.z)
               var var97: AABB = var59.iterator()
               val var76: java.util.Iterator = var97

               while (var76.hasNext()) {
                  var97 = (AABB)var76.next()
                  val var78: AABB = var97
                  if (!(var72.maxY <= var97.minY) && !(var72.minY >= var97.maxY) && !(var72.maxZ <= var97.minZ) && !(var72.minZ >= var97.maxZ)) {
                     val var99: Vector3d = OBB.Companion.computeObbAabbMtv(var74, var70, var68.extents, var78)
                     if (var99 != null && !(Math.abs(var99.x) < minPenetration)) {
                        val var84: Double = Math.abs(var99.x) / Math.sqrt(var99.x * var99.x + var99.y * var99.y + var99.z * var99.z)
                        val var86: Double = maxPenetration * (1.0 - var84)
                        if (var62 > 0.0 && var99.x < 0.0) {
                           val var90: Double = -var99.x - var86
                           if (-var99.x - var86 > 0.0) {
                              var62 = Math.max(0.0, var62 - var90 * var84)
                           }
                        } else if (var62 < 0.0 && var99.x > 0.0) {
                           val var89: Double = var99.x - var86
                           if (var99.x - var86 > 0.0) {
                              var62 = Math.min(0.0, var62 + var89 * var84)
                           }
                        }
                     }
                  }
               }
            }

            for (var67 in obbsWithAxes) {
               val var69: OBB = var67.component1() as OBB
               val var71: Array<Vector3d> = var67.component2() as Array<Vector3d>
               val var73: AABB = OBB.Companion.getTranslatedWorldAABB(var69, var71, Vec3(var62, ry, rz))
               val var75: Vector3d = Vector3d(var69.center.x + var62, var69.center.y + ry, var69.center.z + rz)
               var var100: AABB = var59.iterator()
               val var77: java.util.Iterator = var100

               while (var77.hasNext()) {
                  var100 = (AABB)var77.next()
                  val var79: AABB = var100
                  if (!(var73.maxX <= var100.minX) && !(var73.minX >= var100.maxX) && !(var73.maxY <= var100.minY) && !(var73.minY >= var100.maxY)) {
                     val var102: Vector3d = OBB.Companion.computeObbAabbMtv(var75, var71, var69.extents, var79)
                     if (var102 != null && !(Math.abs(var102.z) < minPenetration)) {
                        val var85: Double = Math.abs(var102.z) / Math.sqrt(var102.x * var102.x + var102.y * var102.y + var102.z * var102.z)
                        val var87: Double = maxPenetration * (1.0 - var85)
                        if (rz > 0.0 && var102.z < 0.0) {
                           val var92: Double = -var102.z - var87
                           if (-var102.z - var87 > 0.0) {
                              rz = Math.max(0.0, rz - var92 * var85)
                           }
                        } else if (rz < 0.0 && var102.z > 0.0) {
                           val var91: Double = var102.z - var87
                           if (var102.z - var87 > 0.0) {
                              rz = Math.min(0.0, rz + var91 * var85)
                           }
                        }
                     }
                  }
               }
            }

            return Vec3(var62, ry, rz)
         }
      }
   }

   @JvmStatic
   public fun towedTick(vehicle: VehicleEntity) {
      if (!StringsKt.isBlank(vehicle.towedByUUID)) {
         val tower: VehicleEntity = vehicle.towedByEntity
         if (tower == null) {
            vehicle.clearTowingInfo()
         } else {
            val dist: Float = vehicle.distanceTo(tower)
            val minDist: Double = java.lang.Math.max(
               (double)(VehicleConfig.TOW_PULL_DISTANCE.get() as java.lang.Number).intValue(),
               calculateLongestSide(vehicle) + calculateLongestSide(tower) + 4.0
            )
            val maxDist: Double = (VehicleConfig.TOW_BREAK_DISTANCE.get() as java.lang.Number).intValue()
            if (dist > maxDist && maxDist > 0.0) {
               vehicle.clearTowingInfo()
            } else if (!(dist <= minDist)) {
               val overshoot: Double = dist - minDist
               val dir: Vec3 = vehicle.position().subtract(tower.position()).normalize()
               val ropeForce: Double = -0.2 * overshoot - 0.01 * vehicle.getDeltaMovement().subtract(tower.getDeltaMovement()).dot(dir)
               val towerFactor: Double = RangesKt.coerceAtLeast((double)tower.computed().towForceFactor, 0.0)
               val towedMass: Double = RangesKt.coerceAtLeast((double)vehicle.mass, 0.01)
               val towerMass: Double = RangesKt.coerceAtLeast((double)tower.mass, 0.01)
               val towForce: Double = towerMass * towerFactor * ropeForce / 6.0
               val maxDeltaV: Double = java.lang.Math.max(2.0, tower.getDeltaMovement().length())
               val towedScalar: Double = RangesKt.coerceIn(towForce / towedMass, -maxDeltaV, maxDeltaV)
               val towerScalar: Double = RangesKt.coerceIn(-ropeForce / towerMass, -maxDeltaV, maxDeltaV)
               var towerDir: Vec3 = dir.scale(towedScalar)
               vehicle.setDeltaMovement(vehicle.getDeltaMovement().add(towerDir))
               tower.setDeltaMovement(tower.getDeltaMovement().add(dir.scale(towerScalar)))
               if (!vehicle.computed().forwardTowed) {
                  towerDir = towerDir.scale(-1.0)
               }

               val var10000: Double = -VehicleVecUtils.getYRotFromVector(towerDir)
               val var10001: Vec3 = vehicle.getViewVector(1.0F)
               vehicle.setYRot(vehicle.getYRot() + 0.05F * (float)Mth.wrapDegrees(var10000 + VehicleVecUtils.getYRotFromVector(var10001)))
            }
         }
      }
   }

   @JvmStatic
   public fun towingTick(vehicle: VehicleEntity) {
      if (vehicle.isTowingAny()) {
         val maxDist: Double = (VehicleConfig.TOW_BREAK_DISTANCE.get() as java.lang.Number).intValue()
         val thisLongestSide: Double = calculateLongestSide(vehicle)

         for (uuid in CollectionsKt.toList(vehicle.towingUUIDs)) {
            val var10000: Level = vehicle.level()
            val towed: Entity = EntityFindUtil.findEntity(var10000, uuid)
            if (towed == null) {
               val `$this$filterTo$iv$iv`: java.lang.Iterable = vehicle.towingUUIDs
               val var33: java.util.Collection = ArrayList()

               for (var36 in `$this$filterTo$iv$iv`) {
                  if (!(var36 as java.lang.String == uuid)) {
                     var33.add(var36)
                  }
               }

               vehicle.towingUUIDs = CollectionsKt.toMutableList(var33 as java.util.List)
            } else if (towed !is VehicleEntity) {
               val dist: Float = vehicle.distanceTo(towed)
               val bb: AABB = towed.getBoundingBox()
               val minDist: Double = java.lang.Math.max(
                  (double)(VehicleConfig.TOW_PULL_DISTANCE.get() as java.lang.Number).intValue(),
                  java.lang.Math.max(bb.getXsize(), java.lang.Math.max(bb.getYsize(), bb.getZsize())) + thisLongestSide + 1.0
               )
               if (dist > maxDist && maxDist > 0.0) {
                  val var39: java.lang.Iterable = vehicle.towingUUIDs
                  val `destination$iv$iv`: java.util.Collection = ArrayList()

                  for (var42 in var39) {
                     if (!(var42 as java.lang.String == uuid)) {
                        `destination$iv$iv`.add(var42)
                     }
                  }

                  vehicle.towingUUIDs = CollectionsKt.toMutableList(`destination$iv$iv` as java.util.List)
                  towed.getPersistentData().remove("TowedByUUID")
               } else if (!(dist <= minDist)) {
                  val overshoot: Double = dist - minDist
                  val dir: Vec3 = vehicle.position().subtract(towed.position()).reverse().normalize()
                  val ropeForce: Double = -0.2 * overshoot - 0.01 * towed.getDeltaMovement().subtract(vehicle.getDeltaMovement()).dot(dir)
                  val maxDeltaV: Double = java.lang.Math.max(2.0, vehicle.getDeltaMovement().length())
                  val pullForce: Vec3 = dir.scale(RangesKt.coerceIn(ropeForce / 6.0, -maxDeltaV, maxDeltaV))
                  towed.fallDistance = 0.0F
                  val var44: Double = -VehicleVecUtils.getYRotFromVector(pullForce)
                  val var10001: Vec3 = towed.getViewVector(1.0F)
                  val diffY: Float = (float)Mth.wrapDegrees(var44 + VehicleVecUtils.getYRotFromVector(var10001))
                  if (towed is Player && (towed as Player).level().isClientSide) {
                     (towed as Player).setDeltaMovement((towed as Player).getDeltaMovement().add(pullForce))
                     (towed as Player).setYRot((towed as Player).getYRot() + 0.05F * diffY)
                  } else {
                     towed.setDeltaMovement(towed.getDeltaMovement().add(pullForce))
                     towed.setYRot(towed.getYRot() + 0.05F * diffY)
                  }
               }
            }
         }
      }
   }

   @JvmStatic
   public fun calculateLongestSide(entity: Entity): Double {
      val bb: AABB = entity.getBoundingBox()
      if (entity !is VehicleEntity) {
         return java.lang.Math.max(bb.getXsize(), java.lang.Math.max(bb.getYsize(), bb.getZsize()))
      } else {
         val obb: OBB = (entity as VehicleEntity).getCollisionOBB()
         return if (obb != null && !(entity as VehicleEntity).enableAABB())
            java.lang.Math.max(obb.extents.x, java.lang.Math.max(obb.extents.y, obb.extents.z))
            else
            java.lang.Math.max(bb.getXsize(), java.lang.Math.max(bb.getYsize(), bb.getZsize()))
         }
   }

   private fun isSearchBoxProvablyAirborne(level: Level, box: AABB): Boolean {
      val minBlockX: Int = Mth.floor(box.minX)
      val maxBlockX: Int = Mth.floor(box.maxX)
      val minBlockZ: Int = Mth.floor(box.minZ)
      val maxBlockZ: Int = Mth.floor(box.maxZ)
      val thresholdY: Double = box.minY
      if ((long)(maxBlockX - minBlockX + 1) * (maxBlockZ - minBlockZ + 1) > 400L) {
         return false
      } else {
         // $VF: Unable to resugar Kotlin loop from Java for loop
         var x: Int = minBlockX
         while (true) {
            if (x <= maxBlockX) break
            // $VF: Unable to resugar Kotlin loop from Java for loop
            var z: Int = minBlockZ
            while (true) {
               if (z <= maxBlockZ) break
               if (!level.hasChunk(x shr 4, z shr 4)) {
                  return false
               }

               if (level.getHeight(Types.MOTION_BLOCKING, x, z) >= thresholdY) {
                  return false
               }

               z++
            }

            x++
         }

         return true
      }
   }
}

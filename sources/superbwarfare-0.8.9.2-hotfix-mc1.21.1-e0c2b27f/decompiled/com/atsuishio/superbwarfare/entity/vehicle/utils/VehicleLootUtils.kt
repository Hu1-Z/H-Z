package com.atsuishio.superbwarfare.entity.vehicle.utils

import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.atsuishio.superbwarfare.data.loot.WreckageLootData
import com.atsuishio.superbwarfare.data.loot.WreckageLootDataManager
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.random.Random
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike

@SourceDebugExtension(["SMAP\nVehicleLootUtils.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleLootUtils.kt\ncom/atsuishio/superbwarfare/entity/vehicle/utils/VehicleLootUtils\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,78:1\n1869#2:79\n1869#2,2:80\n1870#2:82\n*S KotlinDebug\n*F\n+ 1 VehicleLootUtils.kt\ncom/atsuishio/superbwarfare/entity/vehicle/utils/VehicleLootUtils\n*L\n31#1:79\n47#1:80,2\n31#1:82\n*E\n"])
public object VehicleLootUtils {
   @JvmStatic
   public fun generateWreckageLoot(vehicle: VehicleEntity) {
      val var10000: WreckageLootDataManager = WreckageLootDataManager.INSTANCE
      val var10001: EntityType = vehicle.getType()
      val var32: WreckageLootData = var10000.getLootData(var10001)
      if (var32 != null) {
         val pools: java.util.List = var32.pools
         if (!pools.isEmpty()) {
            label144@ for (`element$iv` in pools) {
               val pool: WreckageLootData.Pool = `element$iv` as WreckageLootData.Pool
               val type: WreckageLootData.Pool.Type = (`element$iv` as WreckageLootData.Pool).type
               if (type != WreckageLootData.Pool.Type.TURRET_ONLY) {
                  val entries: java.util.List = pool.entries
                  if (!entries.isEmpty()) {
                     val source: java.lang.String = pool.source
                     if (!(source == "@Default")) {
                        val var33: DamageSource = vehicle.lastDamageSource
                        if (var33 == null) {
                           continue
                        }

                        val var34: ResourceLocation = ResourceLocation.tryParse(source)
                        if (var34 == null) {
                           continue
                        }

                        if (!var33.is(ResourceKey.create(Registries.DAMAGE_TYPE, var34))) {
                           continue
                        }
                     } else {
                        val var35: DamageSource = vehicle.lastDamageSource
                        if (var35 != null && var35.is(ModDamageTypes.REPAIR_TOOL)) {
                           continue
                        }
                     }

                     val var30: Int = pool.rolls

                     repeat(var30) { var31 ->
                        for (`element$ivx` in entries) {
                           val entry: WreckageLootData.Entry = `element$ivx` as WreckageLootData.Entry
                           val random: Double = Random.Default.nextDouble()
                           val var36: Double
                           if (type === WreckageLootData.Pool.Type.VEHICLE_ONLY) {
                              if (!vehicle.hasTurret() || !vehicle.sympatheticDetonated) {
                                 continue@label144
                              }

                              var36 = entry.chance
                           } else if (type === WreckageLootData.Pool.Type.COMPLETE) {
                              if (vehicle.hasTurret()) {
                                 if (vehicle.sympatheticDetonated) {
                                    continue@label144
                                 }

                                 var36 = entry.chance
                              } else {
                                 var36 = entry.chance
                              }
                           } else {
                              val var37: Double = entry.chance
                              val var39: Double
                              if (vehicle.hasTurret() && vehicle.sympatheticDetonated) {
                                 val var10002: Any = VehicleConfig.TURRET_WRECKAGE_LOOT_RATE.get()
                                 var39 = 1.0 - (var10002 as java.lang.Number).doubleValue()
                              } else {
                                 var39 = 1.0
                              }

                              var36 = var37 * var39
                           }

                           if (!(random > var36)) {
                              val var38: Any = BuiltInRegistries.ITEM.get(ResourceLocation.parse(entry.name))
                              val entity: ItemEntity = ItemEntity(
                                 vehicle.level(), vehicle.getX(), vehicle.getY() + 1, vehicle.getZ(), ItemStack((var38 as Item) as ItemLike, entry.count)
                              )
                              entity.setPickUpDelay(10)
                              vehicle.level().addFreshEntity(entity as Entity)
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

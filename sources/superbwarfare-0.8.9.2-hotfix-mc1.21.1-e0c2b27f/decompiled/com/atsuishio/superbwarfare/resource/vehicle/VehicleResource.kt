package com.atsuishio.superbwarfare.resource.vehicle

import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.data.DefaultDataSupplier
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import net.minecraft.world.entity.EntityType

public class VehicleResource private constructor(vehicle: VehicleEntity) : DefaultDataSupplier<DefaultVehicleResource> {
   public final val vehicle: VehicleEntity
   public final val id: String
   private final var cache: DefaultVehicleResource?

   init {
      this.vehicle = vehicle
      val var10001: VehicleResource.Companion = Companion
      val var10002: EntityType = this.vehicle.getType()
      this.id = var10001.getRegistryId(var10002)
   }

   public fun compute(): DefaultVehicleResource {
      if (this.cache != null) {
         val var10000: DefaultVehicleResource = this.cache
         return var10000
      } else {
         val defaultResource: DefaultVehicleResource = this.getDefault().copy()
         this.cache = defaultResource
         return defaultResource
      }
   }

   public fun update() {
      this.cache = null
   }

   public open fun getDefault(): DefaultVehicleResource {
      return Companion.getDefault(this.id)
   }

   @JvmStatic
   fun {
      val var10000: LoadingCache = CacheBuilder.newBuilder().weakKeys().weakValues().build(object : CacheLoader<VehicleEntity, VehicleResource> {
         public open fun load(vehicle: VehicleEntity): VehicleResource {
            VehicleResource(vehicle, null)
         }
      })
      RESOURCE_CACHE = var10000
   }

   public companion object {
      public final val RESOURCE_CACHE: LoadingCache<VehicleEntity, VehicleResource>

      public fun compute(vehicle: VehicleEntity): DefaultVehicleResource {
         return this.from(vehicle).compute()
      }

      public fun getDefault(id: String): DefaultVehicleResource {
         val var10000: Any = CustomData.VEHICLE_RESOURCE.getOrElseGet(id, { 
            DefaultVehicleResource()
         })
         return var10000 as DefaultVehicleResource
      }

      public fun getDefault(vehicle: VehicleEntity): DefaultVehicleResource {
         val var10001: EntityType = vehicle.getType()
         return this.getDefault(var10001)
      }

      public fun getDefault(type: EntityType<*>): DefaultVehicleResource {
         return this.getDefault(this.getRegistryId(type))
      }

      public fun from(stack: VehicleEntity): VehicleResource {
         val var10000: Any = this.RESOURCE_CACHE.getUnchecked(stack)
         return var10000 as VehicleResource
      }

      public fun getRegistryId(type: EntityType<*>): String {
         val var10000: java.lang.String = EntityType.getKey(type).toString()
         return var10000
      }
   }
}

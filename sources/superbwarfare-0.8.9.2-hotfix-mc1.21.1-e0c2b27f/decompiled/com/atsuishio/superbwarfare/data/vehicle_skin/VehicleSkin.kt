package com.atsuishio.superbwarfare.data.vehicle_skin

import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.common.cache.CacheBuilder
import com.google.common.cache.CacheLoader
import com.google.common.cache.LoadingCache
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.world.entity.EntityType
import org.jetbrains.annotations.NotNull

@SourceDebugExtension(["SMAP\nVehicleSkin.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleSkin.kt\ncom/atsuishio/superbwarfare/data/vehicle_skin/VehicleSkin\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,77:1\n1#2:78\n*E\n"])
public class VehicleSkin private constructor(vehicleId: String) {
   public final val vehicleId: String
   private final var cache: VehicleSkinData?

   init {
      this.vehicleId = vehicleId
   }

   public fun compute(): VehicleSkinData {
      if (this.cache != null) {
         val var10000: VehicleSkinData = this.cache
         return var10000
      } else {
         val data: VehicleSkinData = CustomData.VEHICLE_SKINS.getOrElseGet(this.vehicleId, { 
            VehicleSkinData(null, 1, null)
         })
         this.cache = data
         return data
      }
   }

   public fun update() {
      this.cache = null
   }

   public fun getSkin(skinId: String): SkinInfo? {
      if (StringsKt.isBlank(skinId)) {
         return null
      } else {
         val var3: java.util.Iterator = this.compute().skins.iterator()

         var var10000: Any
         while (true) {
            if (var3.hasNext()) {
               val var4: Any = var3.next()
               if (!((var4 as SkinInfo).id == skinId)) {
                  continue
               }

               var10000 = var4
               break
            }

            var10000 = null
            break
         }

         return var10000 as SkinInfo
      }
   }

   @JvmStatic
   fun {
      val var10000: LoadingCache = CacheBuilder.newBuilder().build(object : CacheLoader<String, VehicleSkin> {
         public open fun load(id: String): VehicleSkin {
            VehicleSkin(id, null)
         }
      })
      DATA_CACHE = var10000
   }

   public companion object {
      @JvmField
      @NotNull
      public final val DATA_CACHE: LoadingCache<String, VehicleSkin>

      public fun getSkin(entity: VehicleEntity): SkinInfo? {
         if (StringsKt.isBlank(entity.skinId)) {
            return null
         } else {
            val var10001: EntityType = entity.getType()
            return this.from(var10001).getSkin(entity.skinId)
         }
      }

      public fun getSkin(entityType: EntityType<*>, skinId: String): SkinInfo? {
         return if (StringsKt.isBlank(skinId)) null else this.from(entityType).getSkin(skinId)
      }

      public fun getSkins(entityType: EntityType<*>): VehicleSkinData {
         return this.from(entityType).compute()
      }

      public fun getSkins(vehicleId: String): VehicleSkinData {
         return this.from(vehicleId).compute()
      }

      public fun from(entityType: EntityType<*>): VehicleSkin {
         val var10001: java.lang.String = EntityType.getKey(entityType).toString()
         return this.from(var10001)
      }

      public fun from(entity: VehicleEntity): VehicleSkin {
         val var10001: EntityType = entity.getType()
         return this.from(var10001)
      }

      public fun from(vehicleId: String): VehicleSkin {
         val var10000: Any = VehicleSkin.DATA_CACHE.getUnchecked(vehicleId)
         return var10000 as VehicleSkin
      }
   }
}

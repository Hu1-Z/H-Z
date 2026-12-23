package com.atsuishio.superbwarfare.data

import com.atsuishio.superbwarfare.data.drone_attachment.DroneAttachmentData
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo
import com.atsuishio.superbwarfare.data.mob_guns.DefaultMobGunData
import com.atsuishio.superbwarfare.data.mob_guns.MobGunData
import com.atsuishio.superbwarfare.data.vehicle.DefaultVehicleData
import com.atsuishio.superbwarfare.data.vehicle.VehicleData
import com.atsuishio.superbwarfare.data.vehicle_skin.VehicleSkin
import com.atsuishio.superbwarfare.data.vehicle_skin.VehicleSkinData
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource
import com.atsuishio.superbwarfare.resource.gun.GunResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import org.jetbrains.annotations.NotNull

public object CustomData {
   @JvmField
   @NotNull
   public final val LAUNCHABLE_ENTITY: DataMap<ProjectileInfo> =
      DataLoader.createData$default(DataLoader.INSTANCE, "sbw/launchable", ProjectileInfo.class, false, false, null, 28, null)

   @JvmField
   @NotNull
   public final val VEHICLE_DATA: DataMap<DefaultVehicleData> =
      DataLoader.INSTANCE.createData("sbw/vehicles", DefaultVehicleData.class, true, true, { var0: java.util.Map ->
         VehicleData.dataCache.invalidateAll()
      })

   @JvmField
   @NotNull
   public final val GUN_DATA: DataMap<DefaultGunData> = DataLoader.INSTANCE.createData("sbw/guns", DefaultGunData.class, true, true, { var0: java.util.Map ->
      GunData.DATA_CACHE.invalidateAll()
   })

   @JvmField
   @NotNull
   public final val DRONE_ATTACHMENT: DataMap<DroneAttachmentData> =
      DataLoader.createData$default(DataLoader.INSTANCE, "sbw/drone_attachments", DroneAttachmentData.class, false, false, null, 28, null)

   @JvmField
   @NotNull
   public final val MOB_GUNS: DataMap<DefaultMobGunData> =
      DataLoader.createData$default(DataLoader.INSTANCE, "sbw/mob_guns", DefaultMobGunData.class, false, false, { var0: java.util.Map ->
         MobGunData.dataCache.invalidateAll()
      }, 12, null)

   @JvmField
   @NotNull
   public final val VEHICLE_SKINS: DataMap<VehicleSkinData> =
      DataLoader.INSTANCE.createData("sbw/vehicle_skins", VehicleSkinData.class, true, true, { var0: java.util.Map ->
         VehicleSkin.DATA_CACHE.invalidateAll()
      })

   @JvmField
   @NotNull
   public final val GUN_RESOURCE: DataMap<DefaultGunResource> =
      DataLoader.createResource$default(DataLoader.INSTANCE, "sbw/guns", DefaultGunResource.class, false, { var0: java.util.Map ->
         GunResource.RESOURCE_CACHE.invalidateAll()
      }, 4, null)

   @JvmField
   @NotNull
   public final val VEHICLE_RESOURCE: DataMap<DefaultVehicleResource> =
      DataLoader.INSTANCE.createResource("sbw/vehicles", DefaultVehicleResource.class, true, { var0: java.util.Map ->
         VehicleResource.Companion.RESOURCE_CACHE.invalidateAll()
      })

   public fun load() {
   }
}

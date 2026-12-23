package com.atsuishio.superbwarfare.compat.jade

import com.atsuishio.superbwarfare.block.CatapultControllerBlock
import com.atsuishio.superbwarfare.block.ContainerBlock
import com.atsuishio.superbwarfare.block.VehicleDeployerBlock
import com.atsuishio.superbwarfare.block.entity.VehicleDeployerBlockEntity
import com.atsuishio.superbwarfare.compat.jade.providers.C4InfoProvider
import com.atsuishio.superbwarfare.compat.jade.providers.CatapultControllerProvider
import com.atsuishio.superbwarfare.compat.jade.providers.ContainerEntityProvider
import com.atsuishio.superbwarfare.compat.jade.providers.DPSGeneratorProvider
import com.atsuishio.superbwarfare.compat.jade.providers.VehicleDeployerProvider
import com.atsuishio.superbwarfare.compat.jade.providers.VehicleInfoProvider
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.atsuishio.superbwarfare.entity.projectile.C4Entity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import snownee.jade.api.IComponentProvider
import snownee.jade.api.IWailaClientRegistration
import snownee.jade.api.IWailaCommonRegistration
import snownee.jade.api.IWailaPlugin
import snownee.jade.api.WailaPlugin

@WailaPlugin
public class SbwJadePlugin : IWailaPlugin {
   public open fun register(registration: IWailaCommonRegistration) {
      registration.registerBlockDataProvider(VehicleDeployerProvider.INSTANCE, VehicleDeployerBlockEntity::class.java)
      registration.registerEntityDataProvider(VehicleInfoProvider.INSTANCE, VehicleEntity::class.java)
   }

   public open fun registerClient(registration: IWailaClientRegistration) {
      registration.registerEntityComponent(VehicleInfoProvider.INSTANCE as IComponentProvider, VehicleEntity::class.java)
      registration.registerEntityComponent(C4InfoProvider.INSTANCE as IComponentProvider, C4Entity::class.java)
      registration.registerEntityComponent(DPSGeneratorProvider.INSTANCE as IComponentProvider, DPSGeneratorEntity::class.java)
      registration.registerBlockComponent(ContainerEntityProvider.INSTANCE as IComponentProvider, ContainerBlock::class.java)
      registration.registerBlockComponent(VehicleDeployerProvider.INSTANCE as IComponentProvider, VehicleDeployerBlock::class.java)
      registration.registerBlockComponent(CatapultControllerProvider.INSTANCE as IComponentProvider, CatapultControllerBlock::class.java)
   }
}

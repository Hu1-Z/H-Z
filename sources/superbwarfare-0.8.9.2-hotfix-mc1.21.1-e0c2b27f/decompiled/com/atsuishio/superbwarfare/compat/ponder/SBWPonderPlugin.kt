package com.atsuishio.superbwarfare.compat.ponder

import com.atsuishio.superbwarfare.compat.ponder.scene.AircraftCatapultPonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.BiogasGeneratorPonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.ChargingStationPonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.ContainerPonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.CreativeChargingStationPonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.DpsGeneratorDeployerPonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.DronePonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.JumpPadPonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.TargetDeployerPonderScene
import com.atsuishio.superbwarfare.compat.ponder.scene.VehicleAssemblingTablePonderScene
import net.createmod.ponder.api.registration.PonderPlugin
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper
import net.minecraft.resources.ResourceLocation

public object SBWPonderPlugin : PonderPlugin {
   public open fun getModId(): String {
      return "superbwarfare"
   }

   public open fun registerScenes(helper: PonderSceneRegistrationHelper<ResourceLocation>) {
      AircraftCatapultPonderScene.INSTANCE.register(helper)
      BiogasGeneratorPonderScene.INSTANCE.register(helper)
      ChargingStationPonderScene.INSTANCE.register(helper)
      ContainerPonderScene.INSTANCE.register(helper)
      CreativeChargingStationPonderScene.INSTANCE.register(helper)
      DpsGeneratorDeployerPonderScene.INSTANCE.register(helper)
      DronePonderScene.INSTANCE.register(helper)
      JumpPadPonderScene.INSTANCE.register(helper)
      TargetDeployerPonderScene.INSTANCE.register(helper)
      VehicleAssemblingTablePonderScene.INSTANCE.register(helper)
   }
}

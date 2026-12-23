package com.atsuishio.superbwarfare.client.model.entity

import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.baked.BakedBedrockModel
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance

public open class VehicleModelInstance(base: BakedBedrockModel) : BakedModelInstance(base) {
   public final val boneGroups: VehicleModelBoneGroups = VehicleModelBoneGroups.Companion.compute(this)
}

package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.energy.IEnergyStorage

public object Regeneration : Perk("regeneration", Perk.Type.FUNCTIONAL) {
   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: IEnergyStorage = data.stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
      if (var10000 != null) {
         var10000.receiveEnergy(instance.level * var10000.getMaxEnergyStored() / 2000, false)
      }
   }
}

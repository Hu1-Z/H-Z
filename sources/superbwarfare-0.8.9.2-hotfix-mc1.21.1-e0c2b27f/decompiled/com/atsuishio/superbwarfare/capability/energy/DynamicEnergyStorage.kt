package com.atsuishio.superbwarfare.capability.energy

import java.util.function.Supplier
import net.neoforged.neoforge.energy.EnergyStorage

public open class DynamicEnergyStorage @JvmOverloads  public constructor(maxStorageGetter: Supplier<Int?>,
   maxReceiveGetter: Supplier<Int?> = maxStorageGetter,
   maxExtractGetter: Supplier<Int?> = maxStorageGetter
) : EnergyStorage(Integer.MAX_VALUE) {
   protected final val maxStorageGetter: Supplier<Int?>
   protected final val maxReceiveGetter: Supplier<Int?>
   protected final val maxExtractGetter: Supplier<Int?>

   init {
      this.maxStorageGetter = maxStorageGetter
      this.maxReceiveGetter = maxReceiveGetter
      this.maxExtractGetter = maxExtractGetter
   }

   public open fun extractEnergy(maxExtract: Int, simulate: Boolean): Int {
      this.updateProps()
      return super.extractEnergy(maxExtract, simulate)
   }

   public open fun receiveEnergy(maxReceive: Int, simulate: Boolean): Int {
      this.updateProps()
      return super.receiveEnergy(maxReceive, simulate)
   }

   public open fun canReceive(): Boolean {
      this.updateProps()
      return super.canReceive()
   }

   public open fun canExtract(): Boolean {
      this.updateProps()
      return super.canExtract()
   }

   public open fun getMaxEnergyStored(): Int {
      this.updateProps()
      return super.getMaxEnergyStored()
   }

   protected fun updateProps() {
      var var10001: Any = this.maxStorageGetter.get()
      this.capacity = (var10001 as java.lang.Number).intValue()
      var10001 = this.maxExtractGetter.get()
      this.maxExtract = (var10001 as java.lang.Number).intValue()
      var10001 = this.maxReceiveGetter.get()
      this.maxReceive = (var10001 as java.lang.Number).intValue()
   }

   @JvmOverloads
   open fun DynamicEnergyStorage(maxStorageGetter: Supplier<Integer>, maxReceiveGetter: Supplier<Integer>) {
      this(maxStorageGetter, maxReceiveGetter, null, 4, null)
   }

   @JvmOverloads
   open fun DynamicEnergyStorage(maxStorageGetter: Supplier<Integer>) {
      this(maxStorageGetter, null, null, 6, null)
   }
}

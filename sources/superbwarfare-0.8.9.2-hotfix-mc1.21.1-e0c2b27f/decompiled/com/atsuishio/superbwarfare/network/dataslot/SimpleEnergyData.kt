package com.atsuishio.superbwarfare.network.dataslot

public class SimpleEnergyData(size: Int) : ContainerEnergyData {
   public final val data: LongArray

   init {
      this.data = LongArray(size)
   }

   public override operator fun get(index: Int): Long {
      return this.data[index]
   }

   public override operator fun set(index: Int, value: Long) {
      this.data[index] = value
   }

   public override fun getCount(): Int {
      return this.data.length
   }
}

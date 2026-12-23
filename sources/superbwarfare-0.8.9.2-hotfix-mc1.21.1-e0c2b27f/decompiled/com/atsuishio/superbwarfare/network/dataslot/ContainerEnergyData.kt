package com.atsuishio.superbwarfare.network.dataslot

public interface ContainerEnergyData {
   public abstract operator fun get(index: Int): Long {
   }

   public abstract operator fun set(index: Int, value: Long) {
   }

   public abstract fun getCount(): Int {
   }
}

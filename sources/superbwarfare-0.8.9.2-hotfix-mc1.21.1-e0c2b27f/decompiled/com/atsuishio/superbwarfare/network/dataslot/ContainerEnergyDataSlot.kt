package com.atsuishio.superbwarfare.network.dataslot

public abstract class ContainerEnergyDataSlot {
   private final var prevValue: Long

   public abstract fun get(): Long {
   }

   public abstract fun set(value: Long) {
   }

   public fun checkAndClearUpdateFlag(): Boolean {
      val tmp: Long = this.get()
      val changed: Boolean = tmp != this.prevValue
      this.prevValue = tmp
      return changed
   }

   public companion object {
      public fun forContainer(data: ContainerEnergyData, index: Int): ContainerEnergyDataSlot {
         return object : ContainerEnergyDataSlot {
            public override fun get(): Long {
               return data.get(index)
            }

            public override fun set(value: Long) {
               data.set(index, value)
            }
         }
      }
   }
}

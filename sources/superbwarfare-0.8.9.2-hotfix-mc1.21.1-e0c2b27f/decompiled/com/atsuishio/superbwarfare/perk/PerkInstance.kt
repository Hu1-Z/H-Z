package com.atsuishio.superbwarfare.perk

@JvmRecord
public data class PerkInstance(perk: Perk, level: Short) : Record {
   public final val perk: Perk
   public final val level: Short

   init {
      this.perk = perk
      this.level = level
   }

   public operator fun component1(): Perk {
      return this.perk
   }

   public operator fun component2(): Short {
      return this.level
   }

   public fun copy(perk: Perk = this.perk, level: Short = this.level): PerkInstance {
      return PerkInstance(perk, level)
   }

   public override fun toString(): String {
      return "PerkInstance(perk=${this.perk}, level=${this.level})"
   }

   public override fun hashCode(): Int {
      return this.perk.hashCode() * 31 + java.lang.Short.hashCode(this.level)
   }

   public override operator fun equals(other: Any?): Boolean {
      label28@
      if (this === other) {
         return true
      } else {
         return other is PerkInstance && this.perk == (other as PerkInstance).perk && this.level == (other as PerkInstance).level
      }
   }
}

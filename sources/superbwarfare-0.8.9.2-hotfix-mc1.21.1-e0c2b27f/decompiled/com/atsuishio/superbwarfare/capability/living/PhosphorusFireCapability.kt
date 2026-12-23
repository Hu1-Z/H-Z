package com.atsuishio.superbwarfare.capability.living

import com.atsuishio.superbwarfare.init.ModAttachments
import javax.annotation.ParametersAreNonnullByDefault
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.neoforged.neoforge.common.util.INBTSerializable

public class PhosphorusFireCapability : INBTSerializable<CompoundTag> {
   public final var isOnFire: Boolean
      internal set

   public open fun serializeNBT(provider: Provider): CompoundTag {
      val tag: CompoundTag = CompoundTag()
      tag.putBoolean("SbwPhosphorusFire", this.isOnFire)
      return tag
   }

   @ParametersAreNonnullByDefault
   public open fun deserializeNBT(provider: Provider, nbt: CompoundTag) {
      if (nbt.contains("SbwPhosphorusFire")) {
         this.isOnFire = nbt.getBoolean("SbwPhosphorusFire")
      }
   }

   public companion object {
      public final val ID: ResourceLocation
      public const val TAG_PHOSPHORUS_FIRE: String = "SbwPhosphorusFire"

      public fun of(living: LivingEntity): PhosphorusFireCapability {
         val var10000: Any = living.getData(ModAttachments.PHOSPHORUS_FIRE)
         return var10000 as PhosphorusFireCapability
      }
   }
}

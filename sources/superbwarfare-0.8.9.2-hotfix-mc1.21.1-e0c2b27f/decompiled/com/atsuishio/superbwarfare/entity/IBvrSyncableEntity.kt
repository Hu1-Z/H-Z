package com.atsuishio.superbwarfare.entity

import net.minecraft.nbt.CompoundTag

public interface IBvrSyncableEntity {
   public abstract fun buildBvrSyncNbt(tag: CompoundTag) {
   }
}

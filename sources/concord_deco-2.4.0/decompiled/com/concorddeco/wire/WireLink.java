package com.concorddeco.wire;

import com.concorddeco.platform.Nbt;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Mth;

public record WireLink(BlockPos other, float here, float there, int pattern, int id) {
   public WireLink {
      here = Mth.clamp(here, 0.0F, 5.0F);
      there = Mth.clamp(there, 0.0F, 5.0F);
      pattern = Math.floorMod(pattern, 5);
   }

   public WireLink mirrored(BlockPos self) {
      return new WireLink(self, this.there, this.here, this.pattern, this.id);
   }

   public boolean ownedBy(BlockPos self) {
      return self.compareTo(this.other) < 0;
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.put("Other", NbtUtils.writeBlockPos(this.other));
      tag.putFloat("Here", this.here);
      tag.putFloat("There", this.there);
      tag.putInt("Pattern", this.pattern);
      tag.putInt("Id", this.id);
      return tag;
   }

   public static WireLink load(CompoundTag tag) {
      return new WireLink(Nbt.readPos(tag, "Other"), tag.getFloat("Here"), tag.getFloat("There"), tag.getInt("Pattern"), tag.getInt("Id"));
   }
}

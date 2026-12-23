package com.concorddeco.clutter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public record Decal(BlockPos anchor, int supports, boolean twoSided, float[] corners, float[] uvs, int colour) {
   public boolean restsOn(Direction direction) {
      return (this.supports & 1 << direction.get3DDataValue()) != 0;
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.putLong("A", this.anchor.asLong());
      tag.putByte("S", (byte)this.supports);
      tag.putBoolean("D", this.twoSided);
      tag.putIntArray("P", bits(this.corners));
      tag.putIntArray("U", bits(this.uvs));
      tag.putInt("C", this.colour);
      return tag;
   }

   public static Decal load(CompoundTag tag) {
      return new Decal(
         BlockPos.of(tag.getLong("A")),
         tag.getByte("S") & 63,
         tag.getBoolean("D"),
         floats(tag.getIntArray("P"), 12),
         floats(tag.getIntArray("U"), 8),
         tag.getInt("C")
      );
   }

   public void write(FriendlyByteBuf buffer) {
      buffer.writeLong(this.anchor.asLong());
      buffer.writeByte(this.supports | (this.twoSided ? 64 : 0));

      for (float value : this.corners) {
         buffer.writeFloat(value);
      }

      for (float value : this.uvs) {
         buffer.writeFloat(value);
      }

      buffer.writeInt(this.colour);
   }

   public static Decal read(FriendlyByteBuf buffer) {
      BlockPos anchor = BlockPos.of(buffer.readLong());
      int flags = buffer.readByte();
      float[] corners = new float[12];

      for (int i = 0; i < corners.length; i++) {
         corners[i] = buffer.readFloat();
      }

      float[] uvs = new float[8];

      for (int i = 0; i < uvs.length; i++) {
         uvs[i] = buffer.readFloat();
      }

      return new Decal(anchor, flags & 63, (flags & 64) != 0, corners, uvs, buffer.readInt());
   }

   private static int[] bits(float[] values) {
      int[] bits = new int[values.length];

      for (int i = 0; i < values.length; i++) {
         bits[i] = Float.floatToIntBits(values[i]);
      }

      return bits;
   }

   private static float[] floats(int[] bits, int length) {
      float[] values = new float[length];

      for (int i = 0; i < Math.min(length, bits.length); i++) {
         values[i] = Float.intBitsToFloat(bits[i]);
      }

      return values;
   }
}

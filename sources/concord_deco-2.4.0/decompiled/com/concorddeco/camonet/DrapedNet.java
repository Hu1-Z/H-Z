package com.concorddeco.camonet;

import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

public record DrapedNet(long id, int kind, Direction face, int u0, int v0, int width, int depth, float[] heights, long seed) {
   public static final int GRID = 2;
   public static final String[] KINDS = new String[]{
      "standard_q", "taiga_q", "tropical_q", "desert_q", "winter_q", "standard_c", "taiga_c", "tropical_c", "desert_c", "winter_c"
   };
   public static final int MAX_SIZE = 32;

   public static Axis u(Direction face) {
      return face.getAxis() == Axis.X ? Axis.Z : Axis.X;
   }

   public static Axis v(Direction face) {
      return face.getAxis() == Axis.Y ? Axis.Z : Axis.Y;
   }

   public static Vec3 point(Direction face, double u, double v, double along) {
      double[] xyz = new double[3];
      xyz[u(face).ordinal()] = u;
      xyz[v(face).ordinal()] = v;
      xyz[face.getAxis().ordinal()] = along;
      return new Vec3(xyz[0], xyz[1], xyz[2]);
   }

   public int columns() {
      return this.width * 2 + 1;
   }

   public int rows() {
      return this.depth * 2 + 1;
   }

   public float height(int i, int j) {
      return this.heights[j * this.columns() + i];
   }

   public boolean has(int i, int j) {
      return i >= 0 && j >= 0 && i < this.columns() && j < this.rows() && !Float.isNaN(this.height(i, j));
   }

   public Vec3 at(int i, int j) {
      return point(this.face, this.u0 + i / 2.0, this.v0 + j / 2.0, this.height(i, j));
   }

   public float heightAt(double u, double v) {
      double fi = (u - this.u0) * 2.0;
      double fj = (v - this.v0) * 2.0;
      int i = (int)Math.floor(fi);
      int j = (int)Math.floor(fj);
      if (!(fi < 0.0) && !(fj < 0.0) && i <= this.columns() - 1 && j <= this.rows() - 1) {
         i = Math.min(i, this.columns() - 2);
         j = Math.min(j, this.rows() - 2);
         if (this.has(i, j) && this.has(i + 1, j) && this.has(i, j + 1) && this.has(i + 1, j + 1)) {
            float a = (float)(fi - i);
            float b = (float)(fj - j);
            float top = this.height(i, j) + (this.height(i + 1, j) - this.height(i, j)) * a;
            float bottom = this.height(i, j + 1) + (this.height(i + 1, j + 1) - this.height(i, j + 1)) * a;
            return top + (bottom - top) * b;
         } else {
            return Float.NaN;
         }
      } else {
         return Float.NaN;
      }
   }

   public boolean covers(int u, int v) {
      return u >= this.u0 && u < this.u0 + this.width && v >= this.v0 && v < this.v0 + this.depth;
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.putLong("Id", this.id);
      tag.putInt("Kind", this.kind);
      tag.putInt("Face", this.face.get3DDataValue());
      tag.putInt("U", this.u0);
      tag.putInt("V", this.v0);
      tag.putInt("Width", this.width);
      tag.putInt("Depth", this.depth);
      tag.putLong("Seed", this.seed);
      int[] bits = new int[this.heights.length];

      for (int i = 0; i < bits.length; i++) {
         bits[i] = Float.floatToRawIntBits(this.heights[i]);
      }

      tag.putIntArray("Heights", bits);
      return tag;
   }

   public static DrapedNet load(CompoundTag tag) {
      int[] bits = tag.getIntArray("Heights");
      float[] heights = new float[bits.length];

      for (int i = 0; i < bits.length; i++) {
         heights[i] = Float.intBitsToFloat(bits[i]);
      }

      Direction face = tag.contains("Face") ? Direction.from3DDataValue(tag.getInt("Face")) : Direction.UP;
      int u = tag.contains("U") ? tag.getInt("U") : tag.getInt("X");
      int v = tag.contains("V") ? tag.getInt("V") : tag.getInt("Z");
      return new DrapedNet(tag.getLong("Id"), tag.getInt("Kind"), face, u, v, tag.getInt("Width"), tag.getInt("Depth"), heights, tag.getLong("Seed"));
   }

   public void write(FriendlyByteBuf buffer) {
      buffer.writeLong(this.id);
      buffer.writeByte(this.kind);
      buffer.writeByte(this.face.get3DDataValue());
      buffer.writeInt(this.u0);
      buffer.writeInt(this.v0);
      buffer.writeByte(this.width);
      buffer.writeByte(this.depth);
      buffer.writeLong(this.seed);
      buffer.writeVarInt(this.heights.length);

      for (float height : this.heights) {
         buffer.writeFloat(height);
      }
   }

   public static DrapedNet read(FriendlyByteBuf buffer) {
      long id = buffer.readLong();
      int kind = buffer.readByte();
      Direction face = Direction.from3DDataValue(buffer.readByte());
      int u = buffer.readInt();
      int v = buffer.readInt();
      int width = buffer.readByte();
      int depth = buffer.readByte();
      long seed = buffer.readLong();
      float[] heights = new float[buffer.readVarInt()];

      for (int i = 0; i < heights.length; i++) {
         heights[i] = buffer.readFloat();
      }

      return new DrapedNet(id, kind, face, u, v, width, depth, heights, seed);
   }
}

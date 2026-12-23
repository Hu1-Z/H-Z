package com.concorddeco.dugout;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public record Lining(BlockPos cell, int walls, int openings, int collapse, int style, int seed) {
   public static final int NO_COLLAPSE = -1;
   public static final int COLLAPSE_VARIANTS = 4;
   public static final int PLANKS = 0;
   public static final int LOGS = 1;
   public static final int SLABS = 2;
   public static final int WALL_STYLES = 3;
   public static final int BEAMS_ALONG_X = 4;
   private static final double[] WALL_DEPTH = new double[]{0.075, 0.155, 0.08};
   public static final double CEILING_DEPTH = 0.2;

   public boolean lined(Direction face) {
      return (this.walls & 1 << face.get3DDataValue()) != 0;
   }

   public boolean opensTo(Direction side) {
      return side.getAxis().isHorizontal() && (this.openings & 1 << side.get2DDataValue()) != 0;
   }

   public double depth(Direction face) {
      if (!this.lined(face)) {
         return 0.0;
      }

      return switch (face) {
         case UP -> 0.2;
         case DOWN -> 0.0665;
         default -> WALL_DEPTH[this.wallStyle()];
      };
   }

   public int wallStyle() {
      return Math.floorMod(this.style & 3, 3);
   }

   public Axis beamAxis() {
      return (this.style & 4) != 0 ? Axis.X : Axis.Z;
   }

   @Nullable
   public Direction collapseWall() {
      return this.collapse == -1 ? null : Direction.from2DDataValue(this.collapse & 3);
   }

   public int collapseVariant() {
      return this.collapse == -1 ? 0 : (this.collapse >> 2) % 4;
   }

   @Nullable
   public Lining without(Direction face) {
      int walls = this.walls & ~(1 << face.get3DDataValue());
      int collapse = face != this.collapseWall() && face != Direction.DOWN ? this.collapse : -1;
      return walls == 0 ? null : new Lining(this.cell, walls, this.openings, collapse, this.style, this.seed);
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.putLong("C", this.cell.asLong());
      tag.putByte("W", (byte)this.walls);
      tag.putByte("O", (byte)this.openings);
      tag.putByte("K", (byte)this.collapse);
      tag.putByte("S", (byte)this.style);
      tag.putInt("N", this.seed);
      return tag;
   }

   public static Lining load(CompoundTag tag) {
      return new Lining(BlockPos.of(tag.getLong("C")), tag.getByte("W") & 63, tag.getByte("O") & 15, tag.getByte("K"), tag.getByte("S") & 255, tag.getInt("N"));
   }

   public void write(FriendlyByteBuf buffer) {
      buffer.writeLong(this.cell.asLong());
      buffer.writeByte(this.walls);
      buffer.writeByte(this.openings);
      buffer.writeByte(this.collapse);
      buffer.writeByte(this.style);
      buffer.writeInt(this.seed);
   }

   public static Lining read(FriendlyByteBuf buffer) {
      return new Lining(
         BlockPos.of(buffer.readLong()), buffer.readByte() & 63, buffer.readByte() & 15, buffer.readByte(), buffer.readByte() & 255, buffer.readInt()
      );
   }
}

package fi.dy.masa.malilib.util.position;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable.EnumCodec;
import net.minecraft.world.level.block.Mirror;

public enum BlockMirror implements IConfigOptionListEntry, StringRepresentable {
   NONE(0, "none", null, Mirror.NONE),
   X(1, "x", Axis.X, Mirror.FRONT_BACK),
   Y(2, "y", Axis.Y, Mirror.NONE),
   Z(3, "z", Axis.Z, Mirror.LEFT_RIGHT);

   public static final EnumCodec<BlockMirror> CODEC = StringRepresentable.fromEnum(BlockMirror::values);
   public static final IntFunction<BlockMirror> INDEX_TO_VALUE = ByIdMap.continuous(BlockMirror::getIndex, values(), OutOfBoundsStrategy.WRAP);
   public static final StreamCodec<ByteBuf, BlockMirror> PACKET_CODEC = ByteBufCodecs.idMapper(INDEX_TO_VALUE, BlockMirror::getIndex);
   public static final BlockMirror[] VALUES = values();
   private final int index;
   private final String name;
   private final String translationKey;
   private final Mirror vanillaMirror;
   @Nullable
   private final Axis axis;

   BlockMirror(int index, String name, @Nullable Axis axis, Mirror vanillaMirror) {
      this.index = index;
      this.name = name;
      this.vanillaMirror = vanillaMirror;
      this.translationKey = "malilib.label.block_mirror." + name;
      this.axis = axis;
   }

   public int getIndex() {
      return this.index;
   }

   @Override
   public String getStringValue() {
      return this.name;
   }

   @Override
   public String getDisplayName() {
      return StringUtils.translate(this.translationKey);
   }

   public String getSerializedName() {
      return this.name;
   }

   public BlockRotation toRotation(Direction direction) {
      return direction.getAxis() == this.axis ? BlockRotation.CW_180 : BlockRotation.NONE;
   }

   public Direction mirror(Direction direction) {
      return direction.getAxis() == this.axis ? direction.getOpposite() : direction;
   }

   public BlockMirror cycle(boolean reverse) {
      int index = this.index + (reverse ? -1 : 1) & 3;
      return VALUES[index];
   }

   @Override
   public IConfigOptionListEntry fromString(String value) {
      return byName(value);
   }

   public Mirror getVanillaMirror() {
      return this.vanillaMirror;
   }

   public static BlockMirror byName(String name) {
      for (BlockMirror mirror : VALUES) {
         if (mirror.name.equalsIgnoreCase(name)) {
            return mirror;
         }
      }

      return NONE;
   }
}

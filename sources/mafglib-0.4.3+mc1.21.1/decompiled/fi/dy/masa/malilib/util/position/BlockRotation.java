package fi.dy.masa.malilib.util.position;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;
import io.netty.buffer.ByteBuf;
import java.util.function.IntFunction;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.util.StringRepresentable.EnumCodec;
import net.minecraft.world.level.block.Rotation;

public enum BlockRotation implements IConfigOptionListEntry, StringRepresentable {
   NONE(0, Rotation.NONE, "none"),
   CW_90(1, Rotation.CLOCKWISE_90, "rotate_90"),
   CW_180(2, Rotation.CLOCKWISE_180, "rotate_180"),
   CCW_90(3, Rotation.COUNTERCLOCKWISE_90, "rotate_270");

   public static final EnumCodec<BlockRotation> CODEC = StringRepresentable.fromEnum(BlockRotation::values);
   public static final IntFunction<BlockRotation> INDEX_TO_VALUE = ByIdMap.continuous(BlockRotation::getIndex, values(), OutOfBoundsStrategy.WRAP);
   public static final StreamCodec<ByteBuf, BlockRotation> PACKET_CODEC = ByteBufCodecs.idMapper(INDEX_TO_VALUE, BlockRotation::getIndex);
   public static final BlockRotation[] VALUES = values();
   private final int index;
   private final String configString;
   private final String translationKey;
   private final Rotation vanillaRotation;

   BlockRotation(int index, Rotation vanillaRotation, String name) {
      this.index = index;
      this.vanillaRotation = vanillaRotation;
      this.configString = name;
      this.translationKey = "malilib.label.block_rotation." + name;
   }

   public int getIndex() {
      return this.index;
   }

   @Override
   public String getStringValue() {
      return this.configString;
   }

   @Override
   public String getDisplayName() {
      return StringUtils.translate(this.translationKey);
   }

   public String getSerializedName() {
      return this.configString;
   }

   public BlockRotation add(BlockRotation rotation) {
      int index = this.index + rotation.index & 3;
      return VALUES[index];
   }

   public Direction rotate(Direction direction) {
      if (direction.getAxis() != Axis.Y) {
         switch (this) {
            case CW_90:
               return direction.getClockWise();
            case CW_180:
               return direction.getOpposite();
            case CCW_90:
               return direction.getCounterClockWise();
         }
      }

      return direction;
   }

   public BlockRotation getReverseRotation() {
      switch (this) {
         case CW_90:
            return CCW_90;
         case CW_180:
            return CW_180;
         case CCW_90:
            return CW_90;
         default:
            return this;
      }
   }

   public BlockRotation cycle(boolean reverse) {
      int index = this.index + (reverse ? -1 : 1) & 3;
      return VALUES[index];
   }

   @Override
   public IConfigOptionListEntry fromString(String value) {
      return byName(value);
   }

   public Rotation getVanillaRotation() {
      return this.vanillaRotation;
   }

   public static BlockRotation byName(String name) {
      for (BlockRotation rot : VALUES) {
         if (rot.configString.equalsIgnoreCase(name)) {
            return rot;
         }
      }

      return NONE;
   }
}

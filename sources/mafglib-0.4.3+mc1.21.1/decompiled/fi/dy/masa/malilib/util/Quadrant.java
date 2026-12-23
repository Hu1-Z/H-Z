package fi.dy.masa.malilib.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.UnmodifiableIterator;
import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.StringRepresentable.EnumCodec;
import net.minecraft.world.phys.Vec3;

public enum Quadrant implements IConfigOptionListEntry, StringRepresentable {
   NORTH_WEST("north_west"),
   NORTH_EAST("north_east"),
   SOUTH_WEST("south_west"),
   SOUTH_EAST("south_east");

   public static final EnumCodec<Quadrant> CODEC = StringRepresentable.fromEnum(Quadrant::values);
   public static final StreamCodec<ByteBuf, Quadrant> PACKET_CODEC = ByteBufCodecs.STRING_UTF8.map(Quadrant::fromStringStatic, Quadrant::getSerializedName);
   public static final ImmutableList<Quadrant> VALUES = ImmutableList.copyOf(values());
   private final String configString;

   Quadrant(String name) {
      this.configString = name;
   }

   public String getSerializedName() {
      return this.configString;
   }

   @Override
   public String getStringValue() {
      return this.configString;
   }

   @Override
   public String getDisplayName() {
      return this.configString;
   }

   @Override
   public IConfigOptionListEntry cycle(boolean forward) {
      int id = this.ordinal();
      if (forward) {
         if (++id >= values().length) {
            id = 0;
         }
      } else if (--id < 0) {
         id = values().length - 1;
      }

      return values()[id % values().length];
   }

   public Quadrant fromString(String name) {
      return fromStringStatic(name);
   }

   public static Quadrant fromStringStatic(String name) {
      UnmodifiableIterator var1 = VALUES.iterator();

      while (var1.hasNext()) {
         Quadrant val = (Quadrant)var1.next();
         if (val.configString.equalsIgnoreCase(name)) {
            return val;
         }
      }

      return NORTH_WEST;
   }

   public static Quadrant getQuadrant(BlockPos pos, Vec3 center) {
      return getQuadrant(pos.getX(), pos.getZ(), center);
   }

   public static Quadrant getQuadrant(int x, int z, Vec3 center) {
      if (x <= center.x) {
         return z <= center.z ? NORTH_WEST : SOUTH_WEST;
      } else {
         return z <= center.z ? NORTH_EAST : SOUTH_EAST;
      }
   }

   public static Quadrant getQuadrant(double x, double z, Vec3 center) {
      if (x <= center.x) {
         return z <= center.z ? NORTH_WEST : SOUTH_WEST;
      } else {
         return z <= center.z ? NORTH_EAST : SOUTH_EAST;
      }
   }
}

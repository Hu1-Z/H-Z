package com.sk89q.worldedit.util;

import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.math.Vector3;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import javax.annotation.Nullable;

public enum Direction {
   NORTH(Vector3.at(0.0, 0.0, -1.0), Direction.Flag.CARDINAL),
   EAST(Vector3.at(1.0, 0.0, 0.0), Direction.Flag.CARDINAL),
   SOUTH(Vector3.at(0.0, 0.0, 1.0), Direction.Flag.CARDINAL),
   WEST(Vector3.at(-1.0, 0.0, 0.0), Direction.Flag.CARDINAL),
   UP(Vector3.at(0.0, 1.0, 0.0), Direction.Flag.UPRIGHT),
   DOWN(Vector3.at(0.0, -1.0, 0.0), Direction.Flag.UPRIGHT),
   NORTHEAST(Vector3.at(1.0, 0.0, -1.0), Direction.Flag.ORDINAL),
   NORTHWEST(Vector3.at(-1.0, 0.0, -1.0), Direction.Flag.ORDINAL),
   SOUTHEAST(Vector3.at(1.0, 0.0, 1.0), Direction.Flag.ORDINAL),
   SOUTHWEST(Vector3.at(-1.0, 0.0, 1.0), Direction.Flag.ORDINAL),
   WEST_NORTHWEST(Vector3.at(-Math.cos(Math.PI / 8), 0.0, -Math.sin(Math.PI / 8)), Direction.Flag.SECONDARY_ORDINAL),
   WEST_SOUTHWEST(Vector3.at(-Math.cos(Math.PI / 8), 0.0, Math.sin(Math.PI / 8)), Direction.Flag.SECONDARY_ORDINAL),
   NORTH_NORTHWEST(Vector3.at(-Math.sin(Math.PI / 8), 0.0, -Math.cos(Math.PI / 8)), Direction.Flag.SECONDARY_ORDINAL),
   NORTH_NORTHEAST(Vector3.at(Math.sin(Math.PI / 8), 0.0, -Math.cos(Math.PI / 8)), Direction.Flag.SECONDARY_ORDINAL),
   EAST_NORTHEAST(Vector3.at(Math.cos(Math.PI / 8), 0.0, -Math.sin(Math.PI / 8)), Direction.Flag.SECONDARY_ORDINAL),
   EAST_SOUTHEAST(Vector3.at(Math.cos(Math.PI / 8), 0.0, Math.sin(Math.PI / 8)), Direction.Flag.SECONDARY_ORDINAL),
   SOUTH_SOUTHEAST(Vector3.at(Math.sin(Math.PI / 8), 0.0, Math.cos(Math.PI / 8)), Direction.Flag.SECONDARY_ORDINAL),
   SOUTH_SOUTHWEST(Vector3.at(-Math.sin(Math.PI / 8), 0.0, Math.cos(Math.PI / 8)), Direction.Flag.SECONDARY_ORDINAL);

   private final Vector3 direction;
   private final int flags;
   private final BlockVector3 blockPoint;

   Direction(Vector3 vector, int flags) {
      this.blockPoint = vector.toBlockPoint();
      this.direction = vector.normalize();
      this.flags = flags;
   }

   public boolean isCardinal() {
      return (this.flags & Direction.Flag.CARDINAL) > 0;
   }

   public boolean isOrdinal() {
      return (this.flags & Direction.Flag.ORDINAL) > 0;
   }

   public boolean isSecondaryOrdinal() {
      return (this.flags & Direction.Flag.SECONDARY_ORDINAL) > 0;
   }

   public boolean isUpright() {
      return (this.flags & Direction.Flag.UPRIGHT) > 0;
   }

   public Vector3 toVector() {
      return this.direction;
   }

   public BlockVector3 toBlockVector() {
      return this.blockPoint;
   }

   @Nullable
   public static Direction findClosest(Vector3 vector, int flags) {
      if ((flags & Direction.Flag.UPRIGHT) == 0) {
         vector = vector.withY(0.0);
      }

      vector = vector.normalize();
      Direction closest = null;
      double closestDot = -2.0;

      for (Direction direction : values()) {
         if ((~flags & direction.flags) <= 0) {
            double dot = direction.toVector().dot(vector);
            if (dot >= closestDot) {
               closest = direction;
               closestDot = dot;
            }
         }
      }

      return closest;
   }

   public static List<Direction> valuesOf(int flags) {
      List<Direction> directions = new ArrayList<>();

      for (Direction direction : values()) {
         if ((~flags & direction.flags) == 0) {
            directions.add(direction);
         }
      }

      return directions;
   }

   public static Optional<Direction> fromRotationIndex(int rotation) {
      return switch (rotation) {
         case 0 -> Optional.of(SOUTH);
         case 1 -> Optional.of(SOUTH_SOUTHWEST);
         case 2 -> Optional.of(SOUTHWEST);
         case 3 -> Optional.of(WEST_SOUTHWEST);
         case 4 -> Optional.of(WEST);
         case 5 -> Optional.of(WEST_NORTHWEST);
         case 6 -> Optional.of(NORTHWEST);
         case 7 -> Optional.of(NORTH_NORTHWEST);
         case 8 -> Optional.of(NORTH);
         case 9 -> Optional.of(NORTH_NORTHEAST);
         case 10 -> Optional.of(NORTHEAST);
         case 11 -> Optional.of(EAST_NORTHEAST);
         case 12 -> Optional.of(EAST);
         case 13 -> Optional.of(EAST_SOUTHEAST);
         case 14 -> Optional.of(SOUTHEAST);
         case 15 -> Optional.of(SOUTH_SOUTHEAST);
         default -> Optional.empty();
      };
   }

   public OptionalInt toRotationIndex() {
      return switch (this) {
         case NORTH -> OptionalInt.of(8);
         case EAST -> OptionalInt.of(12);
         case SOUTH -> OptionalInt.of(0);
         case WEST -> OptionalInt.of(4);
         default -> OptionalInt.empty();
         case NORTHEAST -> OptionalInt.of(10);
         case NORTHWEST -> OptionalInt.of(6);
         case SOUTHEAST -> OptionalInt.of(14);
         case SOUTHWEST -> OptionalInt.of(2);
         case WEST_NORTHWEST -> OptionalInt.of(5);
         case WEST_SOUTHWEST -> OptionalInt.of(3);
         case NORTH_NORTHWEST -> OptionalInt.of(7);
         case NORTH_NORTHEAST -> OptionalInt.of(9);
         case EAST_NORTHEAST -> OptionalInt.of(11);
         case EAST_SOUTHEAST -> OptionalInt.of(13);
         case SOUTH_SOUTHEAST -> OptionalInt.of(15);
         case SOUTH_SOUTHWEST -> OptionalInt.of(1);
      };
   }

   public static final class Flag {
      public static int CARDINAL = 1;
      public static int ORDINAL = 2;
      public static int SECONDARY_ORDINAL = 4;
      public static int UPRIGHT = 8;
      public static int ALL = CARDINAL | ORDINAL | SECONDARY_ORDINAL | UPRIGHT;

      private Flag() {
      }
   }
}

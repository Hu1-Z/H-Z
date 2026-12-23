package com.sk89q.worldedit.util.formatting.text;

import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface BlockNbtComponent extends NbtComponent<BlockNbtComponent, BlockNbtComponent.Builder>, ScopedComponent<BlockNbtComponent> {
   static BlockNbtComponent.@NonNull Builder builder() {
      return new BlockNbtComponentImpl.BuilderImpl();
   }

   static @NonNull BlockNbtComponent of(final @NonNull String nbtPath, final BlockNbtComponent.@NonNull Pos pos) {
      return builder().nbtPath(nbtPath).pos(pos).build();
   }

   static @NonNull BlockNbtComponent make(final @NonNull Consumer<? super BlockNbtComponent.Builder> consumer) {
      BlockNbtComponent.Builder builder = builder();
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   BlockNbtComponent.@NonNull Pos pos();

   @NonNull BlockNbtComponent pos(final BlockNbtComponent.@NonNull Pos pos);

   default @NonNull BlockNbtComponent localPos(final double left, final double up, final double forwards) {
      return this.pos(BlockNbtComponent.LocalPos.of(left, up, forwards));
   }

   default @NonNull BlockNbtComponent worldPos(
      final BlockNbtComponent.WorldPos.@NonNull Coordinate x,
      final BlockNbtComponent.WorldPos.@NonNull Coordinate y,
      final BlockNbtComponent.WorldPos.@NonNull Coordinate z
   ) {
      return this.pos(BlockNbtComponent.WorldPos.of(x, y, z));
   }

   default @NonNull BlockNbtComponent absoluteWorldPos(final int x, final int y, final int z) {
      return this.worldPos(
         BlockNbtComponent.WorldPos.Coordinate.absolute(x),
         BlockNbtComponent.WorldPos.Coordinate.absolute(y),
         BlockNbtComponent.WorldPos.Coordinate.absolute(z)
      );
   }

   default @NonNull BlockNbtComponent relativeWorldPos(final int x, final int y, final int z) {
      return this.worldPos(
         BlockNbtComponent.WorldPos.Coordinate.relative(x),
         BlockNbtComponent.WorldPos.Coordinate.relative(y),
         BlockNbtComponent.WorldPos.Coordinate.relative(z)
      );
   }

   interface Builder extends NbtComponentBuilder<BlockNbtComponent, BlockNbtComponent.Builder> {
      BlockNbtComponent.@NonNull Builder pos(final BlockNbtComponent.@NonNull Pos pos);

      default BlockNbtComponent.@NonNull Builder localPos(final double left, final double up, final double forwards) {
         return this.pos(BlockNbtComponent.LocalPos.of(left, up, forwards));
      }

      default BlockNbtComponent.@NonNull Builder worldPos(
         final BlockNbtComponent.WorldPos.@NonNull Coordinate x,
         final BlockNbtComponent.WorldPos.@NonNull Coordinate y,
         final BlockNbtComponent.WorldPos.@NonNull Coordinate z
      ) {
         return this.pos(BlockNbtComponent.WorldPos.of(x, y, z));
      }

      default BlockNbtComponent.@NonNull Builder absoluteWorldPos(final int x, final int y, final int z) {
         return this.worldPos(
            BlockNbtComponent.WorldPos.Coordinate.absolute(x),
            BlockNbtComponent.WorldPos.Coordinate.absolute(y),
            BlockNbtComponent.WorldPos.Coordinate.absolute(z)
         );
      }

      default BlockNbtComponent.@NonNull Builder relativeWorldPos(final int x, final int y, final int z) {
         return this.worldPos(
            BlockNbtComponent.WorldPos.Coordinate.relative(x),
            BlockNbtComponent.WorldPos.Coordinate.relative(y),
            BlockNbtComponent.WorldPos.Coordinate.relative(z)
         );
      }
   }

   interface LocalPos extends BlockNbtComponent.Pos {
      static BlockNbtComponent.@NonNull LocalPos of(final double left, final double up, final double forwards) {
         return new BlockNbtComponentImpl.LocalPosImpl(left, up, forwards);
      }

      double left();

      double up();

      double forwards();
   }

   interface Pos {
   }

   interface WorldPos extends BlockNbtComponent.Pos {
      static BlockNbtComponent.@NonNull WorldPos of(
         final BlockNbtComponent.WorldPos.@NonNull Coordinate x,
         final BlockNbtComponent.WorldPos.@NonNull Coordinate y,
         final BlockNbtComponent.WorldPos.@NonNull Coordinate z
      ) {
         return new BlockNbtComponentImpl.WorldPosImpl(x, y, z);
      }

      BlockNbtComponent.WorldPos.@NonNull Coordinate x();

      BlockNbtComponent.WorldPos.@NonNull Coordinate y();

      BlockNbtComponent.WorldPos.@NonNull Coordinate z();

      interface Coordinate {
         static BlockNbtComponent.WorldPos.@NonNull Coordinate absolute(final int value) {
            return of(value, BlockNbtComponent.WorldPos.Coordinate.Type.ABSOLUTE);
         }

         static BlockNbtComponent.WorldPos.@NonNull Coordinate relative(final int value) {
            return of(value, BlockNbtComponent.WorldPos.Coordinate.Type.RELATIVE);
         }

         static BlockNbtComponent.WorldPos.@NonNull Coordinate of(final int value, final BlockNbtComponent.WorldPos.Coordinate.@NonNull Type type) {
            return new BlockNbtComponentImpl.WorldPosImpl.CoordinateImpl(value, type);
         }

         int value();

         BlockNbtComponent.WorldPos.Coordinate.@NonNull Type type();

         enum Type {
            ABSOLUTE,
            RELATIVE;
         }
      }
   }
}

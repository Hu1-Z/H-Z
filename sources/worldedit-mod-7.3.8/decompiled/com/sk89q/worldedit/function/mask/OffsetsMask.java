package com.sk89q.worldedit.function.mask;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Iterables;
import com.google.common.collect.UnmodifiableIterator;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.util.Direction;
import javax.annotation.Nullable;

public class OffsetsMask extends AbstractMask {
   private static final ImmutableSet<BlockVector3> OFFSET_LIST = Direction.valuesOf(Direction.Flag.CARDINAL | Direction.Flag.UPRIGHT)
      .stream()
      .map(Direction::toBlockVector)
      .collect(ImmutableSet.toImmutableSet());
   private final Mask mask;
   private final boolean excludeSelf;
   private final int minMatches;
   private final int maxMatches;
   private final ImmutableSet<BlockVector3> offsets;

   public static OffsetsMask single(Mask mask, BlockVector3 offset) {
      return builder(mask).maxMatches(1).offsets(ImmutableList.of(offset)).build();
   }

   public static OffsetsMask.Builder builder(Mask mask) {
      return new OffsetsMask.Builder().mask(mask);
   }

   private OffsetsMask(Mask mask, boolean excludeSelf, int minMatches, int maxMatches, ImmutableSet<BlockVector3> offsets) {
      Preconditions.checkNotNull(mask);
      Preconditions.checkNotNull(offsets);
      Preconditions.checkArgument(minMatches <= maxMatches, "minMatches must be less than or equal to maxMatches");
      Preconditions.checkArgument(minMatches >= 0, "minMatches must be greater than or equal to 0");
      Preconditions.checkArgument(minMatches <= offsets.size(), "minMatches must be less than or equal to the number of offsets");
      Preconditions.checkArgument(offsets.size() > 0, "offsets must have at least one element");
      this.mask = mask;
      this.excludeSelf = excludeSelf;
      this.minMatches = minMatches;
      this.maxMatches = maxMatches;
      this.offsets = offsets;
   }

   public Mask getMask() {
      return this.mask;
   }

   public boolean getExcludeSelf() {
      return this.excludeSelf;
   }

   public int getMinMatches() {
      return this.minMatches;
   }

   public int getMaxMatches() {
      return this.maxMatches;
   }

   public ImmutableSet<BlockVector3> getOffsets() {
      return this.offsets;
   }

   @Override
   public boolean test(BlockVector3 vector) {
      if (this.excludeSelf && this.mask.test(vector)) {
         return false;
      }

      int matches = 0;
      UnmodifiableIterator var3 = this.offsets.iterator();

      while (var3.hasNext()) {
         BlockVector3 offset = (BlockVector3)var3.next();
         if (this.mask.test(vector.add(offset))) {
            if (++matches > this.maxMatches) {
               return false;
            }
         }
      }

      return this.minMatches <= matches && matches <= this.maxMatches;
   }

   @Nullable
   @Override
   public Mask2D toMask2D() {
      Mask2D childMask = this.getMask().toMask2D();
      return childMask != null
         ? OffsetsMask2D.builder(childMask)
            .excludeSelf(this.excludeSelf)
            .minMatches(this.minMatches)
            .maxMatches(this.maxMatches)
            .offsets(Iterables.transform(this.offsets, BlockVector3::toBlockVector2))
            .build()
         : null;
   }

   public static final class Builder {
      private Mask mask;
      private boolean excludeSelf;
      private int minMatches = 1;
      private int maxMatches = Integer.MAX_VALUE;
      private ImmutableSet<BlockVector3> offsets = OffsetsMask.OFFSET_LIST;

      private Builder() {
      }

      public OffsetsMask.Builder mask(Mask mask) {
         this.mask = mask;
         return this;
      }

      public OffsetsMask.Builder excludeSelf(boolean excludeSelf) {
         this.excludeSelf = excludeSelf;
         return this;
      }

      public OffsetsMask.Builder minMatches(int minMatches) {
         this.minMatches = minMatches;
         return this;
      }

      public OffsetsMask.Builder maxMatches(int maxMatches) {
         this.maxMatches = maxMatches;
         return this;
      }

      public OffsetsMask.Builder offsets(Iterable<BlockVector3> offsets) {
         this.offsets = ImmutableSet.copyOf(offsets);
         return this;
      }

      public OffsetsMask build() {
         return new OffsetsMask(this.mask, this.excludeSelf, this.minMatches, this.maxMatches, this.offsets);
      }
   }
}

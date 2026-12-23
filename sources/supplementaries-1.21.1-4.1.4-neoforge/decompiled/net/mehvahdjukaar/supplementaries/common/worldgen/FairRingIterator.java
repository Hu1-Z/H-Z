package net.mehvahdjukaar.supplementaries.common.worldgen;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.PriorityQueue;

public class FairRingIterator implements Iterator<FairRingIterator.Ring>, Iterable<FairRingIterator.Ring> {
   private final PriorityQueue<FairRingIterator.GridRing> pq;

   public FairRingIterator(List<Integer> gridSizes, long maxRadius, boolean inclusive) {
      if (gridSizes == null) {
         throw new IllegalArgumentException("gridSizes must not be null");
      }

      this.pq = new PriorityQueue<>(Comparator.comparingLong(FairRingIterator.GridRing::radius).thenComparingInt(r -> r.gridIndex));

      for (int i = 0; i < gridSizes.size(); i++) {
         int s = gridSizes.get(i);
         if (s > 0) {
            int kMax;
            if (inclusive) {
               kMax = (int)Math.ceil((double)maxRadius / s);
            } else {
               kMax = (int)(maxRadius / s);
            }

            this.pq.add(new FairRingIterator.GridRing(i, s, 0, kMax));
         }
      }
   }

   @Override
   public boolean hasNext() {
      return !this.pq.isEmpty();
   }

   private int commonIterations() {
      return this.pq.stream().mapToInt(r -> r.iterations).min().orElse(0);
   }

   public FairRingIterator.Ring next() {
      if (this.pq.isEmpty()) {
         throw new NoSuchElementException();
      }

      FairRingIterator.GridRing gr = this.pq.poll();
      int snapped = gr.radius();
      if (gr.k < gr.kMax) {
         gr.k++;
         this.pq.add(gr);
      }

      int commonIterations = this.commonIterations();
      if (gr.iterations <= commonIterations) {
         gr.iterations++;
         commonIterations = this.commonIterations();
      }

      return new FairRingIterator.Ring(gr.gridSize, snapped, commonIterations);
   }

   @Override
   public Iterator<FairRingIterator.Ring> iterator() {
      return this;
   }

   private static class GridRing {
      final int gridIndex;
      final int gridSize;
      final int kMax;
      int k;
      int iterations = 0;

      GridRing(int gridIndex, int gridSize, int k, int kMax) {
         this.gridIndex = gridIndex;
         this.gridSize = gridSize;
         this.k = k;
         this.kMax = kMax;
      }

      int radius() {
         return this.k * this.gridSize;
      }
   }

   public record Ring(int gridSize, int radius, int commonIterationsIndex) {
   }
}

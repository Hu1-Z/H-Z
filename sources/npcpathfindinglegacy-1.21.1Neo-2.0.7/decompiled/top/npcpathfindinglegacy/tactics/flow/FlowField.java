package top.npcpathfindinglegacy.tactics.flow;

import java.util.Arrays;
import java.util.PriorityQueue;

public final class FlowField {
   private final int width;
   private final int depth;
   private final int[] heights;
   private final int[] next;
   private final double[] distance;

   public FlowField(int width, int depth, int[] heights, int goal) {
      if (width > 0 && depth > 0 && heights.length == width * depth) {
         this.width = width;
         this.depth = depth;
         this.heights = (int[])heights.clone();
         this.next = new int[heights.length];
         this.distance = new double[heights.length];
         Arrays.fill(this.next, -1);
         Arrays.fill(this.distance, Double.POSITIVE_INFINITY);
         if (goal >= 0 && goal < heights.length && heights[goal] != Integer.MIN_VALUE) {
            PriorityQueue<FlowField.Cell> queue = new PriorityQueue<>();
            queue.add(new FlowField.Cell(goal, 0.0));
            this.distance[goal] = 0.0;
            this.next[goal] = goal;

            while (!queue.isEmpty()) {
               if (Thread.currentThread().isInterrupted()) {
                  return;
               }

               FlowField.Cell cell = queue.poll();
               if (!(cell.cost() > this.distance[cell.index()])) {
                  int x = cell.index() % width;
                  int z = cell.index() / width;

                  for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                     int px = x + d[0];
                     int pz = z + d[1];
                     if (px >= 0 && px < width && pz >= 0 && pz < depth) {
                        int previous = pz * width + px;
                        if (heights[previous] != Integer.MIN_VALUE && Math.abs(heights[previous] - heights[cell.index()]) <= 1) {
                           double cost = cell.cost() + 1.0 + Math.abs(heights[previous] - heights[cell.index()]) * 1.2;
                           if (!(cost >= this.distance[previous])) {
                              this.distance[previous] = cost;
                              this.next[previous] = cell.index();
                              queue.add(new FlowField.Cell(previous, cost));
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid field");
      }
   }

   public int next(int index) {
      return index >= 0 && index < this.next.length ? this.next[index] : -1;
   }

   public int height(int index) {
      return this.heights[index];
   }

   public double distance(int index) {
      return this.distance[index];
   }

   private record Cell(int index, double cost) implements Comparable<FlowField.Cell> {
      public int compareTo(FlowField.Cell other) {
         return Double.compare(this.cost, other.cost);
      }
   }
}

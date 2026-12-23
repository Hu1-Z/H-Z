package com.moulberry.axiom.rasterization;

import com.moulberry.axiom.exceptions.FaultyImplementationError;
import com.moulberry.axiom.render.regions.ChunkedBlockRegion;
import it.unimi.dsi.fastutil.ints.Int2ByteMap;
import it.unimi.dsi.fastutil.ints.Int2ByteOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;
import org.joml.Vector4d;

public class SmartSurfaceRasterization {
   private static final class_2680[] VISUALIZATION_BLOCKS = new class_2680[]{
      class_2246.field_10446.method_9564(),
      class_2246.field_10095.method_9564(),
      class_2246.field_10215.method_9564(),
      class_2246.field_10294.method_9564(),
      class_2246.field_10490.method_9564(),
      class_2246.field_10028.method_9564(),
      class_2246.field_10459.method_9564(),
      class_2246.field_10423.method_9564(),
      class_2246.field_10222.method_9564(),
      class_2246.field_10619.method_9564(),
      class_2246.field_10259.method_9564(),
      class_2246.field_10514.method_9564(),
      class_2246.field_10113.method_9564(),
      class_2246.field_10170.method_9564(),
      class_2246.field_10314.method_9564(),
      class_2246.field_10146.method_9564()
   };

   public static void smartSurface(ChunkedBlockRegion region, class_2680 block, class_2338[] points, boolean visualizeMesh) {
      if (points.length != 0) {
         if (points.length == 1) {
            if (visualizeMesh) {
               region.addBlock(points[0], VISUALIZATION_BLOCKS[1]);
            } else {
               region.addBlock(points[0], block);
            }
         } else if (points.length == 2) {
            if (visualizeMesh) {
               Rasterization3D.bresenham(points[0], points[1], (x, y, z) -> region.addBlock(x, y, z, VISUALIZATION_BLOCKS[1]));
            } else {
               Rasterization3D.bresenham(points[0], points[1], (x, y, z) -> region.addBlock(x, y, z, block));
            }
         } else if (points.length == 3) {
            if (visualizeMesh) {
               Rasterization3D.triangle(points[0], points[1], points[2], (x, y, z) -> region.addBlock(x, y, z, VISUALIZATION_BLOCKS[1]));
            } else {
               Rasterization3D.triangle(points[0], points[1], points[2], (x, y, z) -> region.addBlock(x, y, z, block));
            }
         } else {
            PriorityQueue<SmartSurfaceRasterization.Triangle> triangles = new PriorityQueue<>(
               Comparator.comparingDouble(SmartSurfaceRasterization.Triangle::heuristic)
            );
            IntSet addedTriangles = new IntOpenHashSet();
            SmartSurfaceRasterization.Triangle minTriangle = null;

            for (int i = 0; i < points.length - 2; i++) {
               class_2338 one = points[i];

               for (int j = i + 1; j < points.length - 1; j++) {
                  class_2338 two = points[j];

                  for (int k = i + 2; k < points.length; k++) {
                     class_2338 three = points[k];
                     if (calculateNormal(one, two, three) != null) {
                        double heuristic = calculateHeuristic(one, two, three);
                        if (heuristic >= 0.0 && (minTriangle == null || heuristic < minTriangle.heuristic)) {
                           minTriangle = new SmartSurfaceRasterization.Triangle(i, j, k, heuristic);
                        }
                     }
                  }
               }
            }

            if (minTriangle != null) {
               triangles.add(minTriangle);
               addedTriangles.add(calculateTriangleId(minTriangle.v1, minTriangle.v2, minTriangle.v3, points.length));
               BitSet usedVertices = new BitSet();
               Int2ByteMap edgeConnections = new Int2ByteOpenHashMap();
               int remainingVertices = points.length;
               IntSet bannedTriangles = new IntOpenHashSet();
               int blockIndex = 0;
               boolean nearlyDone = false;
               List<SmartSurfaceRasterization.Triangle> failedNearlyDone = new ArrayList<>();

               while (!triangles.isEmpty()) {
                  SmartSurfaceRasterization.Triangle triangle = triangles.poll();
                  int thisTriangleId = calculateTriangleId(triangle.v1, triangle.v2, triangle.v3, points.length);
                  if (!bannedTriangles.contains(thisTriangleId)) {
                     class_2338 one = points[triangle.v1];
                     class_2338 two = points[triangle.v2];
                     class_2338 three = points[triangle.v3];
                     Vector3d normal = calculateNormal(one, two, three);
                     if (normal != null) {
                        int edge1 = triangle.v2 < triangle.v3 ? triangle.v2 + triangle.v3 * points.length : triangle.v3 + triangle.v2 * points.length;
                        int edge1Connections = edgeConnections.getOrDefault(edge1, (byte)0);
                        if (edge1Connections < 2) {
                           int edge2 = triangle.v1 < triangle.v3 ? triangle.v1 + triangle.v3 * points.length : triangle.v3 + triangle.v1 * points.length;
                           int edge2Connections = edgeConnections.getOrDefault(edge2, (byte)0);
                           if (edge2Connections < 2) {
                              int edge3 = triangle.v1 < triangle.v2 ? triangle.v1 + triangle.v2 * points.length : triangle.v2 + triangle.v1 * points.length;
                              int edge3Connections = edgeConnections.getOrDefault(edge3, (byte)0);
                              if (edge3Connections < 2) {
                                 boolean usedVert1 = usedVertices.get(triangle.v1);
                                 boolean usedVert2 = usedVertices.get(triangle.v2);
                                 boolean usedVert3 = usedVertices.get(triangle.v3);
                                 if (usedVert1 && edge2Connections == 0 && edge3Connections == 0) {
                                    failedNearlyDone.add(triangle);
                                 } else if (usedVert2 && edge1Connections == 0 && edge3Connections == 0) {
                                    failedNearlyDone.add(triangle);
                                 } else if (usedVert3 && edge1Connections == 0 && edge2Connections == 0) {
                                    failedNearlyDone.add(triangle);
                                 } else {
                                    if (nearlyDone) {
                                       boolean allow = false;
                                       if (edge1Connections + edge2Connections + edge3Connections == 2) {
                                          double angle;
                                          if (edge1Connections == 0) {
                                             angle = getAngle(one, two, three);
                                          } else if (edge2Connections == 0) {
                                             angle = getAngle(two, three, one);
                                          } else {
                                             if (edge3Connections != 0) {
                                                throw new FaultyImplementationError();
                                             }

                                             angle = getAngle(three, one, two);
                                          }

                                          if (Math.toDegrees(angle) <= 120.0) {
                                             allow = true;
                                          }
                                       }

                                       allow |= edge1Connections == 1 && edge2Connections == 1 && edge3Connections == 1;
                                       if (!allow) {
                                          failedNearlyDone.add(triangle);
                                          continue;
                                       }

                                       triangles.addAll(failedNearlyDone);
                                       failedNearlyDone.clear();
                                    }

                                    edgeConnections.put(edge1, (byte)(edge1Connections + 1));
                                    edgeConnections.put(edge2, (byte)(edge2Connections + 1));
                                    edgeConnections.put(edge3, (byte)(edge3Connections + 1));
                                    if (visualizeMesh) {
                                       if (++blockIndex >= VISUALIZATION_BLOCKS.length) {
                                          blockIndex = 0;
                                       }

                                       class_2680 visualizationBlock = VISUALIZATION_BLOCKS[blockIndex];
                                       Rasterization3D.triangle(one, two, three, (x, y, z) -> region.addBlock(x, y, z, visualizationBlock));
                                    } else {
                                       Rasterization3D.triangle(one, two, three, (x, y, z) -> region.addBlock(x, y, z, block));
                                    }

                                    int best1 = -1;
                                    double heuristic1 = Double.MAX_VALUE;
                                    int best2 = -1;
                                    double heuristic2 = Double.MAX_VALUE;
                                    int best3 = -1;
                                    double heuristic3 = Double.MAX_VALUE;
                                    Vector4d edgeDirection1 = calculateEdgeDirection(two, three, one, normal);
                                    Vector4d edgeDirection2 = calculateEdgeDirection(one, three, two, normal);
                                    Vector4d edgeDirection3 = calculateEdgeDirection(one, two, three, normal);

                                    for (int k = 0; k < points.length; k++) {
                                       class_2338 kPos = points[k];
                                       if (k != triangle.v2 && k != triangle.v3) {
                                          int triangleId = calculateTriangleId(k, triangle.v2, triangle.v3, points.length);
                                          if (kPos.method_10263() * edgeDirection1.x
                                                + kPos.method_10264() * edgeDirection1.y
                                                + kPos.method_10260() * edgeDirection1.z
                                             < edgeDirection1.w) {
                                             bannedTriangles.add(triangleId);
                                          } else if (!nearlyDone && !addedTriangles.contains(triangleId) && calculateNormal(kPos, two, three) != null) {
                                             double heuristic = calculateHeuristic(kPos, two, three);
                                             if (heuristic >= 0.0 && heuristic < heuristic1) {
                                                heuristic1 = heuristic;
                                                best1 = k;
                                             }
                                          }
                                       }

                                       if (k != triangle.v1 && k != triangle.v3) {
                                          int triangleId = calculateTriangleId(triangle.v1, k, triangle.v3, points.length);
                                          if (kPos.method_10263() * edgeDirection2.x
                                                + kPos.method_10264() * edgeDirection2.y
                                                + kPos.method_10260() * edgeDirection2.z
                                             < edgeDirection2.w) {
                                             bannedTriangles.add(triangleId);
                                          } else if (!nearlyDone && !addedTriangles.contains(triangleId) && calculateNormal(one, kPos, three) != null) {
                                             double heuristic = calculateHeuristic(one, kPos, three);
                                             if (heuristic >= 0.0 && heuristic < heuristic2) {
                                                heuristic2 = heuristic;
                                                best2 = k;
                                             }
                                          }
                                       }

                                       if (k != triangle.v1 && k != triangle.v2) {
                                          int triangleId = calculateTriangleId(triangle.v1, triangle.v2, k, points.length);
                                          if (kPos.method_10263() * edgeDirection3.x
                                                + kPos.method_10264() * edgeDirection3.y
                                                + kPos.method_10260() * edgeDirection3.z
                                             < edgeDirection3.w) {
                                             bannedTriangles.add(triangleId);
                                          } else if (!nearlyDone && !addedTriangles.contains(triangleId) && calculateNormal(one, two, kPos) != null) {
                                             double heuristic = calculateHeuristic(one, two, kPos);
                                             if (heuristic >= 0.0 && heuristic < heuristic3) {
                                                heuristic3 = heuristic;
                                                best3 = k;
                                             }
                                          }
                                       }
                                    }

                                    if (best1 >= 0) {
                                       triangles.add(new SmartSurfaceRasterization.Triangle(best1, triangle.v2, triangle.v3, heuristic1));
                                       addedTriangles.add(calculateTriangleId(best1, triangle.v2, triangle.v3, points.length));
                                    }

                                    if (best2 >= 0) {
                                       triangles.add(new SmartSurfaceRasterization.Triangle(triangle.v1, best2, triangle.v3, heuristic2));
                                       addedTriangles.add(calculateTriangleId(triangle.v1, best2, triangle.v3, points.length));
                                    }

                                    if (best3 >= 0) {
                                       triangles.add(new SmartSurfaceRasterization.Triangle(triangle.v1, triangle.v2, best3, heuristic3));
                                       addedTriangles.add(calculateTriangleId(triangle.v1, triangle.v2, best3, points.length));
                                    }

                                    if (!nearlyDone) {
                                       if (!usedVert1) {
                                          usedVertices.set(triangle.v1);
                                          remainingVertices--;
                                       }

                                       if (!usedVert2) {
                                          usedVertices.set(triangle.v2);
                                          remainingVertices--;
                                       }

                                       if (!usedVert3) {
                                          usedVertices.set(triangle.v3);
                                          remainingVertices--;
                                       }

                                       if (remainingVertices <= 0) {
                                          triangles.addAll(failedNearlyDone);
                                          nearlyDone = true;
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static int calculateTriangleId(int v1, int v2, int v3, int numPoints) {
      int min1;
      int min2;
      int min3;
      if (v1 < v2 && v1 < v3) {
         min1 = v1;
         if (v2 < v3) {
            min2 = v2;
            min3 = v3;
         } else {
            min2 = v3;
            min3 = v2;
         }
      } else if (v2 < v3) {
         min1 = v2;
         if (v1 < v3) {
            min2 = v1;
            min3 = v3;
         } else {
            min2 = v3;
            min3 = v1;
         }
      } else {
         min1 = v3;
         if (v1 < v2) {
            min2 = v1;
            min3 = v2;
         } else {
            min2 = v2;
            min3 = v1;
         }
      }

      return min1 + min2 * numPoints + min3 * numPoints * numPoints;
   }

   private static double calculateHeuristic(class_2338 one, class_2338 two, class_2338 three) {
      int leftX = one.method_10263() - two.method_10263();
      int leftY = one.method_10264() - two.method_10264();
      int leftZ = one.method_10260() - two.method_10260();
      int rightX = one.method_10263() - three.method_10263();
      int rightY = one.method_10264() - three.method_10264();
      int rightZ = one.method_10260() - three.method_10260();
      double angle1 = getAngle(one, two, three);
      double angle2 = getAngle(three, one, two);
      double angle3 = getAngle(two, three, one);
      double maxAngle = Math.toDegrees(Math.max(angle1, Math.max(angle2, angle3)));
      if (maxAngle > 160.0) {
         return -1.0;
      }

      double multiplier;
      if (maxAngle <= 120.0) {
         multiplier = 1.0;
      } else {
         multiplier = 60.0 / (180.0 - maxAngle);
      }

      int otherX = two.method_10263() - three.method_10263();
      int otherY = two.method_10264() - three.method_10264();
      int otherZ = two.method_10260() - three.method_10260();
      double edgeLength1 = Math.sqrt(leftX * leftX + leftY * leftY + leftZ * leftZ);
      double edgeLength2 = Math.sqrt(rightX * rightX + rightY * rightY + rightZ * rightZ);
      double edgeLength3 = Math.sqrt(otherX * otherX + otherY * otherY + otherZ * otherZ);
      double edgeLength = Math.max(edgeLength1, Math.max(edgeLength2, edgeLength3));
      return edgeLength * multiplier;
   }

   private static double getAngle(class_2338 one, class_2338 two, class_2338 three) {
      int x1 = one.method_10263();
      int x2 = two.method_10263();
      int x3 = three.method_10263();
      int y1 = one.method_10264();
      int y2 = two.method_10264();
      int y3 = three.method_10264();
      int z1 = one.method_10260();
      int z2 = two.method_10260();
      int z3 = three.method_10260();
      int num = (x2 - x1) * (x3 - x1) + (y2 - y1) * (y3 - y1) + (z2 - z1) * (z3 - z1);
      double den = Math.sqrt(Math.pow(x2 - x1, 2.0) + Math.pow(y2 - y1, 2.0) + Math.pow(z2 - z1, 2.0))
         * Math.sqrt(Math.pow(x3 - x1, 2.0) + Math.pow(y3 - y1, 2.0) + Math.pow(z3 - z1, 2.0));
      return Math.acos(num / den);
   }

   @Nullable
   private static Vector3d calculateNormal(class_2338 one, class_2338 two, class_2338 three) {
      int leftX = one.method_10263() - two.method_10263();
      int leftY = one.method_10264() - two.method_10264();
      int leftZ = one.method_10260() - two.method_10260();
      int rightX = one.method_10263() - three.method_10263();
      int rightY = one.method_10264() - three.method_10264();
      int rightZ = one.method_10260() - three.method_10260();
      long normalX = (long)leftY * rightZ - (long)leftZ * rightY;
      long normalY = (long)leftZ * rightX - (long)leftX * rightZ;
      long normalZ = (long)leftX * rightY - (long)leftY * rightX;
      long normalLengthSq = normalX * normalX + normalY * normalY + normalZ * normalZ;
      if (normalLengthSq > 1.0E-5) {
         double normalLength = Math.sqrt(normalLengthSq);
         return new Vector3d(normalX / normalLength, normalY / normalLength, normalZ / normalLength);
      } else {
         return null;
      }
   }

   private static Vector4d calculateEdgeDirection(class_2338 one, class_2338 two, class_2338 three, Vector3d normal) {
      double leftX = one.method_10263() - two.method_10263();
      double leftY = one.method_10264() - two.method_10264();
      double leftZ = one.method_10260() - two.method_10260();
      double rightX = normal.x;
      double rightY = normal.y;
      double rightZ = normal.z;
      double crossX = leftY * rightZ - leftZ * rightY;
      double crossY = leftZ * rightX - leftX * rightZ;
      double crossZ = leftX * rightY - leftY * rightX;
      double k = one.method_10263() * crossX + one.method_10264() * crossY + one.method_10260() * crossZ;
      if (three.method_10263() * crossX + three.method_10264() * crossY + three.method_10260() * crossZ >= k) {
         crossX *= -1.0;
         crossY *= -1.0;
         crossZ *= -1.0;
         k = one.method_10263() * crossX + one.method_10264() * crossY + one.method_10260() * crossZ;
      }

      return new Vector4d(crossX, crossY, crossZ, k);
   }

   record Triangle(int v1, int v2, int v3, double heuristic) {
   }
}

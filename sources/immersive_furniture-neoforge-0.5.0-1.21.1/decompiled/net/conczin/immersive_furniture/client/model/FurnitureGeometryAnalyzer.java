package net.conczin.immersive_furniture.client.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.conczin.immersive_furniture.data.ElementRotation;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.conczin.immersive_furniture.data.ModelUtils;
import net.conczin.immersive_furniture.data.TransparencyType;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3i;

final class FurnitureGeometryAnalyzer {
   private static final float Z_FIGHT_MARGIN = 0.01F;
   private final Map<FurnitureData.Element, Map<Direction, FurnitureGeometryAnalyzer.FaceGeometry>> faceGeometry = new IdentityHashMap<>();
   private final Map<FurnitureData.Element, FurnitureGeometryAnalyzer.Bounds> elementBounds = new IdentityHashMap<>();
   private final FurnitureGeometryAnalyzer.SpatialIndex spatialIndex;
   private final Vector3i size;

   FurnitureGeometryAnalyzer(List<FurnitureData.Element> elements, Vector3i size) {
      this.size = size;

      for (FurnitureData.Element element : elements) {
         if (hasFaces(element)) {
            float[] shape = ClientModelUtils.getShapeData(element);
            Map<Direction, FurnitureGeometryAnalyzer.FaceGeometry> faces = new EnumMap<>(Direction.class);

            for (Direction direction : Direction.values()) {
               Vector3f[] vertices = ClientModelUtils.getVertices(element, direction, shape, null);
               faces.put(direction, new FurnitureGeometryAnalyzer.FaceGeometry(vertices, FurnitureGeometryAnalyzer.Bounds.of(vertices)));
            }

            this.faceGeometry.put(element, faces);
            this.elementBounds.put(element, FurnitureGeometryAnalyzer.Bounds.ofVoxelSpace(ModelUtils.getCorners(element)));
         }
      }

      this.spatialIndex = new FurnitureGeometryAnalyzer.SpatialIndex(elements, this.elementBounds);
   }

   Direction getCullDirection(FurnitureData.Element element, Direction direction) {
      Vector3f[] vertices = this.getFace(element, direction).vertices;

      for (Axis axis : Axis.values()) {
         if (this.blockCullAllowed(axis)) {
            if (onPlane(vertices, axis, 0.0F) && withinBlock(vertices, axis)) {
               return Direction.get(AxisDirection.NEGATIVE, axis);
            }

            if (onPlane(vertices, axis, 1.0F) && withinBlock(vertices, axis)) {
               return Direction.get(AxisDirection.POSITIVE, axis);
            }
         }
      }

      return null;
   }

   private boolean blockCullAllowed(Axis axis) {
      return axis == Axis.Y ? this.size.y <= 1 : this.size.x <= 1 && this.size.z <= 1;
   }

   private static boolean withinBlock(Vector3f[] vertices, Axis skipped) {
      for (Vector3f vertex : vertices) {
         for (Axis axis : Axis.values()) {
            if (axis != skipped) {
               float c = vertex.get(axis.ordinal());
               if (c < 0.0F || c > 1.0F) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   boolean isFaceFullyContained(FurnitureData.Element element, Direction direction, int state) {
      FurnitureGeometryAnalyzer.FaceGeometry face = this.getFace(element, direction);

      for (FurnitureData.Element other : this.spatialIndex.query(face.bounds, 0.0F)) {
         if (other != element
            && other.isMasked(state)
            && other.type == FurnitureData.ElementType.ELEMENT
            && other.material.transparency == TransparencyType.SOLID
            && (!sameGeometry(element, other) || other.hashCode() >= element.hashCode())
            && this.elementBounds.get(other).contains(face.bounds)
            && fullyContained(other, face.vertices)) {
            return true;
         }
      }

      return false;
   }

   boolean mightZFight(
      FurnitureData.Element element, Map<Direction, BlockElementFace> elementFaces, Map<FurnitureData.Element, Map<Direction, BlockElementFace>> stateFaces
   ) {
      Vector3f firstVertex = new Vector3f();
      Vector3f oppositeVertex = new Vector3f();

      for (Direction direction : elementFaces.keySet()) {
         FurnitureGeometryAnalyzer.FaceGeometry face = this.getFace(element, direction);

         for (FurnitureData.Element other : this.spatialIndex.query(face.bounds, 0.01F)) {
            if (other != element && !(other.getVolume() < element.getVolume())) {
               Map<Direction, BlockElementFace> otherFaces = stateFaces.getOrDefault(other, Collections.emptyMap());
               if (!otherFaces.isEmpty() && this.elementBounds.get(other).intersects(face.bounds, 0.01F)) {
                  ElementRotation rotation = other.getRotation();
                  Quaternionf inverseRotation = ModelUtils.getElementRotation(rotation).conjugate();
                  toLocalVoxelSpace(firstVertex, face.vertices[0], rotation, inverseRotation);
                  toLocalVoxelSpace(oppositeVertex, face.vertices[2], rotation, inverseRotation);
                  FurnitureGeometryAnalyzer.Bounds localFace = FurnitureGeometryAnalyzer.Bounds.between(firstVertex, oppositeVertex);
                  if (overlaps(localFace.minY, localFace.maxY, other.from.y, other.to.y)
                     && overlaps(localFace.minZ, localFace.maxZ, other.from.z, other.to.z)
                     && coplanar(localFace.minX, localFace.maxX, other.from.x, other.to.x, Direction.WEST, Direction.EAST, otherFaces)) {
                     return true;
                  }

                  if (overlaps(localFace.minX, localFace.maxX, other.from.x, other.to.x)
                     && overlaps(localFace.minZ, localFace.maxZ, other.from.z, other.to.z)
                     && coplanar(localFace.minY, localFace.maxY, other.from.y, other.to.y, Direction.DOWN, Direction.UP, otherFaces)) {
                     return true;
                  }

                  if (overlaps(localFace.minX, localFace.maxX, other.from.x, other.to.x)
                     && overlaps(localFace.minY, localFace.maxY, other.from.y, other.to.y)
                     && coplanar(localFace.minZ, localFace.maxZ, other.from.z, other.to.z, Direction.NORTH, Direction.SOUTH, otherFaces)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   static boolean hasFaces(FurnitureData.Element element) {
      return element.type == FurnitureData.ElementType.ELEMENT || element.type == FurnitureData.ElementType.SPRITE;
   }

   private FurnitureGeometryAnalyzer.FaceGeometry getFace(FurnitureData.Element element, Direction direction) {
      return this.faceGeometry.get(element).get(direction);
   }

   private static boolean fullyContained(FurnitureData.Element element, Vector3f[] vertices) {
      ElementRotation rotation = element.getRotation();
      Quaternionf inverseRotation = ModelUtils.getElementRotation(rotation).conjugate();
      Vector3f localVertex = new Vector3f();

      for (Vector3f vertex : vertices) {
         toLocalVoxelSpace(localVertex, vertex, rotation, inverseRotation);
         if (!element.contains(localVertex)) {
            return false;
         }
      }

      return true;
   }

   private static boolean sameGeometry(FurnitureData.Element first, FurnitureData.Element second) {
      return first.from.equals(second.from) && first.to.equals(second.to) && first.getRotation().equals(second.getRotation());
   }

   private static boolean onPlane(Vector3f[] vertices, Axis axis, float coordinate) {
      for (Vector3f vertex : vertices) {
         if (vertex.get(axis.ordinal()) != coordinate) {
            return false;
         }
      }

      return true;
   }

   private static boolean overlaps(float firstMin, float firstMax, float secondMin, float secondMax) {
      return firstMin < secondMax - 0.01F && firstMax > secondMin + 0.01F;
   }

   private static boolean coplanar(
      float faceMin, float faceMax, float elementMin, float elementMax, Direction minFace, Direction maxFace, Map<Direction, BlockElementFace> faces
   ) {
      return Math.abs(faceMin - faceMax) >= 0.01F
         ? false
         : faces.containsKey(minFace) && Math.abs(faceMin - elementMin) < 0.01F || faces.containsKey(maxFace) && Math.abs(faceMax - elementMax) < 0.01F;
   }

   private static void toLocalVoxelSpace(Vector3f target, Vector3f source, ElementRotation rotation, Quaternionf inverseRotation) {
      target.set(source).sub(rotation.origin());
      inverseRotation.transform(target);
      target.add(rotation.origin()).mul(16.0F);
   }

   private record Bounds(float minX, float minY, float minZ, float maxX, float maxY, float maxZ) {
      private static FurnitureGeometryAnalyzer.Bounds of(Vector3f[] vertices) {
         float minX = Float.POSITIVE_INFINITY;
         float minY = Float.POSITIVE_INFINITY;
         float minZ = Float.POSITIVE_INFINITY;
         float maxX = Float.NEGATIVE_INFINITY;
         float maxY = Float.NEGATIVE_INFINITY;
         float maxZ = Float.NEGATIVE_INFINITY;

         for (Vector3f vertex : vertices) {
            minX = Math.min(minX, vertex.x);
            minY = Math.min(minY, vertex.y);
            minZ = Math.min(minZ, vertex.z);
            maxX = Math.max(maxX, vertex.x);
            maxY = Math.max(maxY, vertex.y);
            maxZ = Math.max(maxZ, vertex.z);
         }

         return new FurnitureGeometryAnalyzer.Bounds(minX, minY, minZ, maxX, maxY, maxZ);
      }

      private static FurnitureGeometryAnalyzer.Bounds ofVoxelSpace(Vector3f[] vertices) {
         FurnitureGeometryAnalyzer.Bounds bounds = of(vertices);
         return new FurnitureGeometryAnalyzer.Bounds(
            bounds.minX / 16.0F, bounds.minY / 16.0F, bounds.minZ / 16.0F, bounds.maxX / 16.0F, bounds.maxY / 16.0F, bounds.maxZ / 16.0F
         );
      }

      private static FurnitureGeometryAnalyzer.Bounds between(Vector3f first, Vector3f second) {
         return new FurnitureGeometryAnalyzer.Bounds(
            Math.min(first.x, second.x),
            Math.min(first.y, second.y),
            Math.min(first.z, second.z),
            Math.max(first.x, second.x),
            Math.max(first.y, second.y),
            Math.max(first.z, second.z)
         );
      }

      private boolean contains(FurnitureGeometryAnalyzer.Bounds other) {
         float epsilon = 1.0E-4F;
         return this.minX <= other.minX + epsilon
            && this.minY <= other.minY + epsilon
            && this.minZ <= other.minZ + epsilon
            && this.maxX >= other.maxX - epsilon
            && this.maxY >= other.maxY - epsilon
            && this.maxZ >= other.maxZ - epsilon;
      }

      private boolean intersects(FurnitureGeometryAnalyzer.Bounds other, float margin) {
         return this.maxX + margin >= other.minX
            && this.minX - margin <= other.maxX
            && this.maxY + margin >= other.minY
            && this.minY - margin <= other.maxY
            && this.maxZ + margin >= other.minZ
            && this.minZ - margin <= other.maxZ;
      }
   }

   private record BucketKey(int x, int y, int z) {
   }

   private record FaceGeometry(Vector3f[] vertices, FurnitureGeometryAnalyzer.Bounds bounds) {
   }

   private record IndexedElement(int index, FurnitureData.Element element) {
   }

   private static final class SpatialIndex {
      private static final float BUCKET_SIZE = 0.25F;
      private final Map<FurnitureGeometryAnalyzer.BucketKey, List<FurnitureGeometryAnalyzer.IndexedElement>> buckets = new HashMap<>();
      private final List<FurnitureData.Element> queryResult = new ArrayList<>();
      private final int[] visitStamp;
      private int queryStamp;

      private SpatialIndex(List<FurnitureData.Element> elements, Map<FurnitureData.Element, FurnitureGeometryAnalyzer.Bounds> bounds) {
         this.visitStamp = new int[elements.size()];
         int index = 0;

         for (FurnitureData.Element element : elements) {
            FurnitureGeometryAnalyzer.Bounds elementBounds = bounds.get(element);
            int elementIndex = index++;
            if (elementBounds != null) {
               FurnitureGeometryAnalyzer.IndexedElement indexedElement = new FurnitureGeometryAnalyzer.IndexedElement(elementIndex, element);

               for (int x = bucket(elementBounds.minX); x <= bucket(elementBounds.maxX); x++) {
                  for (int y = bucket(elementBounds.minY); y <= bucket(elementBounds.maxY); y++) {
                     for (int z = bucket(elementBounds.minZ); z <= bucket(elementBounds.maxZ); z++) {
                        this.buckets.computeIfAbsent(new FurnitureGeometryAnalyzer.BucketKey(x, y, z), ignored -> new ArrayList<>()).add(indexedElement);
                     }
                  }
               }
            }
         }
      }

      private List<FurnitureData.Element> query(FurnitureGeometryAnalyzer.Bounds bounds, float margin) {
         this.queryResult.clear();
         if (++this.queryStamp == 0) {
            Arrays.fill(this.visitStamp, 0);
            this.queryStamp = 1;
         }

         for (int x = bucket(bounds.minX - margin); x <= bucket(bounds.maxX + margin); x++) {
            for (int y = bucket(bounds.minY - margin); y <= bucket(bounds.maxY + margin); y++) {
               for (int z = bucket(bounds.minZ - margin); z <= bucket(bounds.maxZ + margin); z++) {
                  List<FurnitureGeometryAnalyzer.IndexedElement> candidates = this.buckets.get(new FurnitureGeometryAnalyzer.BucketKey(x, y, z));
                  if (candidates != null) {
                     for (FurnitureGeometryAnalyzer.IndexedElement candidate : candidates) {
                        if (this.visitStamp[candidate.index] != this.queryStamp) {
                           this.visitStamp[candidate.index] = this.queryStamp;
                           this.queryResult.add(candidate.element);
                        }
                     }
                  }
               }
            }
         }

         return this.queryResult;
      }

      private static int bucket(float coordinate) {
         return (int)Math.floor(coordinate / 0.25F);
      }
   }
}

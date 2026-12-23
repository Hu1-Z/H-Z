package org.admany.taczt.platform.fabric.v21.client;

import com.tacz.guns.client.model.bedrock.BedrockPolygon;
import com.tacz.guns.client.model.bedrock.BedrockVertex;
import java.nio.ByteBuffer;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.class_287;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class BedrockCubeCompiler {
   private static final ThreadLocal<Vector3f> NORMAL_SCRATCH = ThreadLocal.withInitial(Vector3f::new);
   private static volatile BedrockCubeCompiler.Mode mode = defaultMode();
   private static final boolean PROFILE_CUBES = Boolean.parseBoolean(System.getProperty("taczt.profile.cubes", "false"));
   private static volatile boolean sparseEnabled = true;
   private static volatile boolean packedEnabled = Boolean.parseBoolean(System.getProperty("taczt.render.packedVertices", "true"));
   private static final boolean COUNT_PACKED = Boolean.getBoolean("taczt.benchmark.packed");
   private static long packedCubes;
   private static final int MAX_COMPILED_GEOMETRIES = 4096;
   private static final Map<BedrockPolygon[], BedrockCubeCompiler.CompiledGeometry> GEOMETRY_CACHE = new ConcurrentHashMap<>();
   private static final ThreadLocal<BedrockCubeCompiler.GeometryLookup> LAST_GEOMETRY = ThreadLocal.withInitial(BedrockCubeCompiler.GeometryLookup::new);

   private BedrockCubeCompiler() {
   }

   public static BedrockCubeCompiler.Mode mode() {
      return mode;
   }

   public static void use(BedrockCubeCompiler.Mode requestedMode) {
      mode = requestedMode;
   }

   public static void useSparse(boolean enabled) {
      sparseEnabled = enabled;
   }

   public static void usePacked(boolean enabled) {
      packedEnabled = enabled;
   }

   public static boolean tryPacked(
      BedrockCubeCompiler.CompiledGeometry geometry,
      class_4665 pose,
      class_4588 consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      boolean written = packedEnabled
         && consumer.getClass() == class_287.class
         && consumer instanceof PackedGunVertexSink sink
         && sink.taczt$writeCube(geometry, pose, light, overlay, red, green, blue, alpha);
      if (written && COUNT_PACKED) {
         packedCubes++;
      }

      return written;
   }

   public static long packedCubes() {
      return packedCubes;
   }

   public static void pack(
      BedrockCubeCompiler.CompiledGeometry geometry,
      class_4665 pose,
      ByteBuffer output,
      int offset,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Matrix4f m = pose.method_23761();
      Matrix3f n = pose.method_23762();
      int color = (int)(red * 255.0F) & 0xFF | ((int)(green * 255.0F) & 0xFF) << 8 | ((int)(blue * 255.0F) & 0xFF) << 16 | ((int)(alpha * 255.0F) & 0xFF) << 24;
      int vertexOffset = 0;

      for (int polygon = 0; polygon < geometry.polygonCount; polygon++) {
         int ni = polygon * 3;
         float nx = geometry.normals[ni];
         float ny = geometry.normals[ni + 1];
         float nz = geometry.normals[ni + 2];
         int normal = VertexEmission.normalIntValue(nx * n.m00() + ny * n.m10() + nz * n.m20()) & 255
            | (VertexEmission.normalIntValue(nx * n.m01() + ny * n.m11() + nz * n.m21()) & 255) << 8
            | (VertexEmission.normalIntValue(nx * n.m02() + ny * n.m12() + nz * n.m22()) & 255) << 16;
         int end = vertexOffset + geometry.polygonVertexCounts[polygon];

         while (vertexOffset < end) {
            int pi = vertexOffset * 3;
            int ui = vertexOffset * 2;
            float x = geometry.positions[pi];
            float y = geometry.positions[pi + 1];
            float z = geometry.positions[pi + 2];
            output.putFloat(offset, x * m.m00() + y * m.m10() + z * m.m20() + m.m30());
            output.putFloat(offset + 4, x * m.m01() + y * m.m11() + z * m.m21() + m.m31());
            output.putFloat(offset + 8, x * m.m02() + y * m.m12() + z * m.m22() + m.m32());
            output.putInt(offset + 12, color);
            output.putFloat(offset + 16, geometry.uvs[ui]);
            output.putFloat(offset + 20, geometry.uvs[ui + 1]);
            output.putInt(offset + 24, overlay);
            output.putInt(offset + 28, light);
            output.putInt(offset + 32, normal);
            vertexOffset++;
            offset += 36;
         }
      }
   }

   public static void clear() {
      GEOMETRY_CACHE.clear();
      LAST_GEOMETRY.remove();
   }

   public static void compile(
      BedrockPolygon[] polygons, class_4665 pose, class_4588 consumer, int light, int overlay, float red, float green, float blue, float alpha
   ) {
      compile(geometry(polygons), pose, consumer, light, overlay, red, green, blue, alpha);
   }

   public static BedrockCubeCompiler.CompiledGeometry prepare(BedrockPolygon[] polygons) {
      return geometry(polygons);
   }

   public static boolean culled(BedrockCubeCompiler.CompiledGeometry geometry, class_4665 pose) {
      return FixedModelCulling.outside(pose.method_23761(), geometry.minX, geometry.minY, geometry.minZ, geometry.maxX, geometry.maxY, geometry.maxZ);
   }

   public static boolean omitsEmptyFaces(BedrockCubeCompiler.CompiledGeometry geometry, BedrockPolygon[] polygons) {
      return sparseEnabled && geometry.polygonCount < polygons.length;
   }

   public static void compile(
      BedrockCubeCompiler.CompiledGeometry geometry,
      class_4665 pose,
      class_4588 consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      if (!FixedModelCulling.outside(pose.method_23761(), geometry.minX, geometry.minY, geometry.minZ, geometry.maxX, geometry.maxY, geometry.maxZ)) {
         BedrockCubeCompiler.Mode activeMode = mode;
         if (!PROFILE_CUBES) {
            if (activeMode == BedrockCubeCompiler.Mode.SCALAR) {
               compileScalar(geometry, pose, consumer, light, overlay, red, green, blue, alpha);
            } else {
               compileVanilla(geometry, pose, consumer, light, overlay, red, green, blue, alpha);
            }
         } else {
            long started = GunRenderProfiler.begin();
            if (activeMode == BedrockCubeCompiler.Mode.SCALAR) {
               compileScalar(geometry, pose, consumer, light, overlay, red, green, blue, alpha);
               GunRenderProfiler.endCubeScalar(started);
            } else {
               compileVanilla(geometry, pose, consumer, light, overlay, red, green, blue, alpha);
               GunRenderProfiler.endCubeVanilla(started);
            }
         }
      }
   }

   private static void compileVanilla(
      BedrockCubeCompiler.CompiledGeometry geometry,
      class_4665 pose,
      class_4588 consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Matrix4f transform = pose.method_23761();
      Matrix3f normalTransform = pose.method_23762();
      float n00 = normalTransform.m00();
      float n01 = normalTransform.m01();
      float n02 = normalTransform.m02();
      float n10 = normalTransform.m10();
      float n11 = normalTransform.m11();
      float n12 = normalTransform.m12();
      float n20 = normalTransform.m20();
      float n21 = normalTransform.m21();
      float n22 = normalTransform.m22();
      float m00 = transform.m00();
      float m01 = transform.m01();
      float m02 = transform.m02();
      float m10 = transform.m10();
      float m11 = transform.m11();
      float m12 = transform.m12();
      float m20 = transform.m20();
      float m21 = transform.m21();
      float m22 = transform.m22();
      float m30 = transform.m30();
      float m31 = transform.m31();
      float m32 = transform.m32();
      int vertexOffset = 0;

      for (int polygon = 0; polygon < geometry.polygonCount; polygon++) {
         float sourceNormalX = geometry.normals[polygon * 3];
         float sourceNormalY = geometry.normals[polygon * 3 + 1];
         float sourceNormalZ = geometry.normals[polygon * 3 + 2];
         float normalX = sourceNormalX * n00 + sourceNormalY * n10 + sourceNormalZ * n20;
         float normalY = sourceNormalX * n01 + sourceNormalY * n11 + sourceNormalZ * n21;
         float normalZ = sourceNormalX * n02 + sourceNormalY * n12 + sourceNormalZ * n22;
         Vector3f resolvedNormal = pose.method_56820(sourceNormalX, sourceNormalY, sourceNormalZ, NORMAL_SCRATCH.get());
         normalX = resolvedNormal.x;
         normalY = resolvedNormal.y;
         normalZ = resolvedNormal.z;
         int vertexCount = geometry.polygonVertexCounts[polygon];

         for (int vertex = 0; vertex < vertexCount; vertex++) {
            int index = (vertexOffset + vertex) * 3;
            float x = geometry.positions[index];
            float y = geometry.positions[index + 1];
            float z = geometry.positions[index + 2];
            float positionX = x * m00 + y * m10 + z * m20 + m30;
            float positionY = x * m01 + y * m11 + z * m21 + m31;
            float positionZ = x * m02 + y * m12 + z * m22 + m32;
            int uvIndex = (vertexOffset + vertex) * 2;
            VertexEmission.vertex(
               consumer,
               positionX,
               positionY,
               positionZ,
               red,
               green,
               blue,
               alpha,
               geometry.uvs[uvIndex],
               geometry.uvs[uvIndex + 1],
               overlay,
               light,
               normalX,
               normalY,
               normalZ
            );
         }

         vertexOffset += vertexCount;
      }
   }

   private static void compileScalar(
      BedrockCubeCompiler.CompiledGeometry geometry,
      class_4665 pose,
      class_4588 consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha
   ) {
      Matrix4f transform = pose.method_23761();
      Matrix3f normalTransform = pose.method_23762();
      float n00 = normalTransform.m00();
      float n01 = normalTransform.m01();
      float n02 = normalTransform.m02();
      float n10 = normalTransform.m10();
      float n11 = normalTransform.m11();
      float n12 = normalTransform.m12();
      float n20 = normalTransform.m20();
      float n21 = normalTransform.m21();
      float n22 = normalTransform.m22();
      float m00 = transform.m00();
      float m01 = transform.m01();
      float m02 = transform.m02();
      float m10 = transform.m10();
      float m11 = transform.m11();
      float m12 = transform.m12();
      float m20 = transform.m20();
      float m21 = transform.m21();
      float m22 = transform.m22();
      float m30 = transform.m30();
      float m31 = transform.m31();
      float m32 = transform.m32();
      if (n00 == 1.0F
         && n01 == 0.0F
         && n02 == 0.0F
         && n10 == 0.0F
         && n11 == 1.0F
         && n12 == 0.0F
         && n20 == 0.0F
         && n21 == 0.0F
         && n22 == 1.0F
         && m00 == 1.0F
         && m01 == 0.0F
         && m02 == 0.0F
         && m10 == 0.0F
         && m11 == 1.0F
         && m12 == 0.0F
         && m20 == 0.0F
         && m21 == 0.0F
         && m22 == 1.0F) {
         if (m30 == 0.0F && m31 == 0.0F && m32 == 0.0F) {
            compileRaw(geometry, consumer, light, overlay, red, green, blue, alpha);
         } else {
            compileTranslated(geometry, consumer, light, overlay, red, green, blue, alpha, m30, m31, m32);
         }
      } else {
         int vertexOffset = 0;

         for (int polygon = 0; polygon < geometry.polygonCount; polygon++) {
            float sourceNormalX = geometry.normals[polygon * 3];
            float sourceNormalY = geometry.normals[polygon * 3 + 1];
            float sourceNormalZ = geometry.normals[polygon * 3 + 2];
            float normalX = n00 * sourceNormalX + n10 * sourceNormalY + n20 * sourceNormalZ;
            float normalY = n01 * sourceNormalX + n11 * sourceNormalY + n21 * sourceNormalZ;
            float normalZ = n02 * sourceNormalX + n12 * sourceNormalY + n22 * sourceNormalZ;
            Vector3f resolvedNormal = pose.method_56820(sourceNormalX, sourceNormalY, sourceNormalZ, NORMAL_SCRATCH.get());
            normalX = resolvedNormal.x;
            normalY = resolvedNormal.y;
            normalZ = resolvedNormal.z;
            int vertexCount = geometry.polygonVertexCounts[polygon];

            for (int vertex = 0; vertex < vertexCount; vertex++) {
               int index = (vertexOffset + vertex) * 3;
               float x = geometry.positions[index];
               float y = geometry.positions[index + 1];
               float z = geometry.positions[index + 2];
               float transformedX = m00 * x + m10 * y + m20 * z + m30;
               float transformedY = m01 * x + m11 * y + m21 * z + m31;
               float transformedZ = m02 * x + m12 * y + m22 * z + m32;
               int uvIndex = (vertexOffset + vertex) * 2;
               VertexEmission.vertex(
                  consumer,
                  transformedX,
                  transformedY,
                  transformedZ,
                  red,
                  green,
                  blue,
                  alpha,
                  geometry.uvs[uvIndex],
                  geometry.uvs[uvIndex + 1],
                  overlay,
                  light,
                  normalX,
                  normalY,
                  normalZ
               );
            }

            vertexOffset += vertexCount;
         }
      }
   }

   private static void compileTranslated(
      BedrockCubeCompiler.CompiledGeometry geometry,
      class_4588 consumer,
      int light,
      int overlay,
      float red,
      float green,
      float blue,
      float alpha,
      float xOffset,
      float yOffset,
      float zOffset
   ) {
      int vertexOffset = 0;

      for (int polygon = 0; polygon < geometry.polygonCount; polygon++) {
         float normalX = geometry.normals[polygon * 3];
         float normalY = geometry.normals[polygon * 3 + 1];
         float normalZ = geometry.normals[polygon * 3 + 2];
         int vertexCount = geometry.polygonVertexCounts[polygon];

         for (int vertex = 0; vertex < vertexCount; vertex++) {
            int index = (vertexOffset + vertex) * 3;
            int uvIndex = (vertexOffset + vertex) * 2;
            VertexEmission.vertex(
               consumer,
               geometry.positions[index] + xOffset,
               geometry.positions[index + 1] + yOffset,
               geometry.positions[index + 2] + zOffset,
               red,
               green,
               blue,
               alpha,
               geometry.uvs[uvIndex],
               geometry.uvs[uvIndex + 1],
               overlay,
               light,
               normalX,
               normalY,
               normalZ
            );
         }

         vertexOffset += vertexCount;
      }
   }

   private static void compileRaw(
      BedrockCubeCompiler.CompiledGeometry geometry, class_4588 consumer, int light, int overlay, float red, float green, float blue, float alpha
   ) {
      int vertexOffset = 0;

      for (int polygon = 0; polygon < geometry.polygonCount; polygon++) {
         int normalIndex = polygon * 3;
         float normalX = geometry.normals[normalIndex];
         float normalY = geometry.normals[normalIndex + 1];
         float normalZ = geometry.normals[normalIndex + 2];
         int vertexCount = geometry.polygonVertexCounts[polygon];

         for (int vertex = 0; vertex < vertexCount; vertex++) {
            int positionIndex = (vertexOffset + vertex) * 3;
            int uvIndex = (vertexOffset + vertex) * 2;
            VertexEmission.vertex(
               consumer,
               geometry.positions[positionIndex],
               geometry.positions[positionIndex + 1],
               geometry.positions[positionIndex + 2],
               red,
               green,
               blue,
               alpha,
               geometry.uvs[uvIndex],
               geometry.uvs[uvIndex + 1],
               overlay,
               light,
               normalX,
               normalY,
               normalZ
            );
         }

         vertexOffset += vertexCount;
      }
   }

   private static BedrockCubeCompiler.Mode defaultMode() {
      return "VANILLA".equalsIgnoreCase(System.getProperty("taczt.render.cubeMode")) ? BedrockCubeCompiler.Mode.VANILLA : BedrockCubeCompiler.Mode.SCALAR;
   }

   private static BedrockCubeCompiler.CompiledGeometry geometry(BedrockPolygon[] polygons) {
      BedrockCubeCompiler.GeometryLookup last = LAST_GEOMETRY.get();
      if (last.polygons == polygons) {
         return last.geometry;
      }

      BedrockCubeCompiler.CompiledGeometry cached = GEOMETRY_CACHE.get(polygons);
      if (cached != null) {
         last.polygons = polygons;
         last.geometry = cached;
         return cached;
      }

      BedrockCubeCompiler.CompiledGeometry compiled = BedrockCubeCompiler.CompiledGeometry.create(polygons);
      if (GEOMETRY_CACHE.size() >= 4096) {
         GEOMETRY_CACHE.clear();
      }

      BedrockCubeCompiler.CompiledGeometry raced = GEOMETRY_CACHE.putIfAbsent(polygons, compiled);
      BedrockCubeCompiler.CompiledGeometry result = raced == null ? compiled : raced;
      last.polygons = polygons;
      last.geometry = result;
      return result;
   }

   public static final class CompiledGeometry {
      private final int polygonCount;
      private final int[] polygonVertexCounts;
      private final float[] positions;
      private final float[] uvs;
      private final float[] normals;
      private final float minX;
      private final float minY;
      private final float minZ;
      private final float maxX;
      private final float maxY;
      private final float maxZ;

      public int vertexCount() {
         return this.positions.length / 3;
      }

      public boolean quads() {
         for (int count : this.polygonVertexCounts) {
            if (count != 4) {
               return false;
            }
         }

         return true;
      }

      private CompiledGeometry(int polygonCount, int[] polygonVertexCounts, float[] positions, float[] uvs, float[] normals) {
         this.polygonCount = polygonCount;
         this.polygonVertexCounts = polygonVertexCounts;
         this.positions = positions;
         this.uvs = uvs;
         this.normals = normals;
         float lowX = Float.POSITIVE_INFINITY;
         float lowY = Float.POSITIVE_INFINITY;
         float lowZ = Float.POSITIVE_INFINITY;
         float highX = Float.NEGATIVE_INFINITY;
         float highY = Float.NEGATIVE_INFINITY;
         float highZ = Float.NEGATIVE_INFINITY;

         for (int i = 0; i < positions.length; i += 3) {
            lowX = Math.min(lowX, positions[i]);
            lowY = Math.min(lowY, positions[i + 1]);
            lowZ = Math.min(lowZ, positions[i + 2]);
            highX = Math.max(highX, positions[i]);
            highY = Math.max(highY, positions[i + 1]);
            highZ = Math.max(highZ, positions[i + 2]);
         }

         this.minX = lowX;
         this.minY = lowY;
         this.minZ = lowZ;
         this.maxX = highX;
         this.maxY = highY;
         this.maxZ = highZ;
      }

      private static BedrockCubeCompiler.CompiledGeometry create(BedrockPolygon[] polygons) {
         int vertexTotal = 0;
         int polygonTotal = 0;

         for (BedrockPolygon polygon : polygons) {
            if (!emptyFace(polygon)) {
               vertexTotal += polygon.vertices.length;
               polygonTotal++;
            }
         }

         int[] vertexCounts = new int[polygonTotal];
         float[] positions = new float[vertexTotal * 3];
         float[] uvs = new float[vertexTotal * 2];
         float[] normals = new float[polygonTotal * 3];
         int vertexOffset = 0;
         int polygonIndex = 0;

         for (BedrockPolygon polygon : polygons) {
            if (!emptyFace(polygon)) {
               vertexCounts[polygonIndex] = polygon.vertices.length;
               normals[polygonIndex * 3] = polygon.normal.x;
               normals[polygonIndex * 3 + 1] = polygon.normal.y;
               normals[polygonIndex * 3 + 2] = polygon.normal.z;

               for (BedrockVertex vertex : polygon.vertices) {
                  int positionIndex = vertexOffset * 3;
                  positions[positionIndex] = vertex.pos.x * 0.0625F;
                  positions[positionIndex + 1] = vertex.pos.y * 0.0625F;
                  positions[positionIndex + 2] = vertex.pos.z * 0.0625F;
                  int uvIndex = vertexOffset * 2;
                  uvs[uvIndex] = vertex.u;
                  uvs[uvIndex + 1] = vertex.v;
                  vertexOffset++;
               }

               polygonIndex++;
            }
         }

         return new BedrockCubeCompiler.CompiledGeometry(polygonTotal, vertexCounts, positions, uvs, normals);
      }

      private static boolean emptyFace(BedrockPolygon polygon) {
         if (polygon.vertices.length == 0) {
            return true;
         }

         BedrockVertex first = polygon.vertices[0];

         for (int i = 1; i < polygon.vertices.length; i++) {
            BedrockVertex vertex = polygon.vertices[i];
            if (!first.pos.equals(vertex.pos) || first.u != vertex.u || first.v != vertex.v) {
               return false;
            }
         }

         return true;
      }
   }

   private static final class GeometryLookup {
      private BedrockPolygon[] polygons;
      private BedrockCubeCompiler.CompiledGeometry geometry;
   }

   public enum Mode {
      VANILLA,
      SCALAR;
   }
}

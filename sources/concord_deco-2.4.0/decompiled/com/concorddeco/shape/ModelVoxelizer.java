package com.concorddeco.shape;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ModelVoxelizer {
   private static final float MIN_THICKNESS = 1.0F;
   private static final float EPSILON = 1.0E-4F;

   private ModelVoxelizer() {
   }

   public static List<ModelVoxelizer.Element> blockModel(String path) {
      JsonObject model = read("models/" + path + ".json");

      while (!model.has("elements")) {
         String parent = model.has("parent") ? model.get("parent").getAsString() : null;
         if (parent == null || !parent.startsWith("concord_deco:")) {
            throw new IllegalStateException("models/" + path + ".json has no elements of its own");
         }

         model = read("models/" + parent.substring("concord_deco".length() + 1) + ".json");
      }

      List<ModelVoxelizer.Element> elements = new ArrayList<>();

      for (JsonElement entry : model.getAsJsonArray("elements")) {
         JsonObject element = entry.getAsJsonObject();
         elements.add(new ModelVoxelizer.Element(vec(element.getAsJsonArray("from")), vec(element.getAsJsonArray("to")), elementTransform(element)));
      }

      return elements;
   }

   private static Matrix4f elementTransform(JsonObject element) {
      Matrix4f matrix = new Matrix4f();
      if (!element.has("rotation")) {
         return matrix;
      }

      JsonObject rotation = element.getAsJsonObject("rotation");
      float angle = rotation.get("angle").getAsFloat();
      if (angle == 0.0F) {
         return matrix;
      }

      Vector3f origin = vec(rotation.getAsJsonArray("origin"));
      String axis = rotation.get("axis").getAsString();
      boolean rescale = rotation.has("rescale") && rotation.get("rescale").getAsBoolean();
      float radians = (float)Math.toRadians(angle);
      Vector3f scale = new Vector3f(1.0F, 1.0F, 1.0F);
      if (rescale) {
         float factor = (float)(1.0 / Math.cos(radians));
         scale.set(axis.equals("x") ? 1.0F : factor, axis.equals("y") ? 1.0F : factor, axis.equals("z") ? 1.0F : factor);
      }

      matrix.translate(origin).scale(scale);
      switch (axis) {
         case "x":
            matrix.rotateX(radians);
            break;
         case "y":
            matrix.rotateY(radians);
            break;
         default:
            matrix.rotateZ(radians);
      }

      return matrix.translate(-origin.x, -origin.y, -origin.z);
   }

   public static List<ModelVoxelizer.Element> geoModel(String path) {
      return geoModel(path, Set.of(), Set.of());
   }

   public static List<ModelVoxelizer.Element> geoModel(String path, Set<String> only, Set<String> without) {
      return geoModel(path, only, without, Map.of());
   }

   public static List<ModelVoxelizer.Element> geoModel(String path, Set<String> only, Set<String> without, Map<String, Vector3f> turned) {
      JsonObject geometry = read("geo/" + path + ".geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
      Map<String, JsonObject> bones = new HashMap<>();

      for (JsonElement entry : geometry.getAsJsonArray("bones")) {
         JsonObject bone = entry.getAsJsonObject();
         bones.put(bone.get("name").getAsString(), bone);
      }

      List<ModelVoxelizer.Element> elements = new ArrayList<>();
      Map<String, Matrix4f> boneTransforms = new HashMap<>();

      for (JsonObject bone : bones.values()) {
         Matrix4f boneMatrix = boneTransform(bone, bones, boneTransforms, turned);
         Set<String> lineage = lineage(bone, bones);
         if (bone.has("cubes") && (only.isEmpty() || !Collections.disjoint(lineage, only)) && Collections.disjoint(lineage, without)) {
            for (JsonElement entry : bone.getAsJsonArray("cubes")) {
               JsonObject cube = entry.getAsJsonObject();
               Vector3f origin = vec(cube.getAsJsonArray("origin"));
               Vector3f size = vec(cube.getAsJsonArray("size"));
               Vector3f from = new Vector3f(-(origin.x + size.x), origin.y, origin.z);
               Vector3f to = new Vector3f(from).add(size);
               Matrix4f matrix = new Matrix4f(boneMatrix);
               if (cube.has("rotation")) {
                  rotateAboutPivot(matrix, pivot(cube), vec(cube.getAsJsonArray("rotation")));
               }

               elements.add(new ModelVoxelizer.Element(from, to, matrix));
            }
         }
      }

      return elements;
   }

   private static Set<String> lineage(JsonObject bone, Map<String, JsonObject> bones) {
      Set<String> names = new HashSet<>();
      JsonObject at = bone;

      while (at != null && names.add(at.get("name").getAsString())) {
         at = at.has("parent") ? bones.get(at.get("parent").getAsString()) : null;
      }

      return names;
   }

   private static Matrix4f boneTransform(JsonObject bone, Map<String, JsonObject> bones, Map<String, Matrix4f> cache, Map<String, Vector3f> turned) {
      String name = bone.get("name").getAsString();
      Matrix4f cached = cache.get(name);
      if (cached != null) {
         return cached;
      }

      Matrix4f matrix;
      if (bone.has("parent") && bones.containsKey(bone.get("parent").getAsString())) {
         matrix = new Matrix4f(boneTransform(bones.get(bone.get("parent").getAsString()), bones, cache, turned));
      } else {
         matrix = new Matrix4f().translate(8.0F, 0.0F, 8.0F);
      }

      Vector3f rotation = bone.has("rotation") ? vec(bone.getAsJsonArray("rotation")) : new Vector3f();
      if (turned.containsKey(name)) {
         rotation.add((Vector3fc)turned.get(name));
      }

      rotateAboutPivot(matrix, pivot(bone), rotation);
      cache.put(name, matrix);
      return matrix;
   }

   private static Vector3f pivot(JsonObject object) {
      if (!object.has("pivot")) {
         return new Vector3f();
      }

      Vector3f pivot = vec(object.getAsJsonArray("pivot"));
      return pivot.set(-pivot.x, pivot.y, pivot.z);
   }

   private static void rotateAboutPivot(Matrix4f matrix, Vector3f pivot, Vector3f degrees) {
      if (degrees.x != 0.0F || degrees.y != 0.0F || degrees.z != 0.0F) {
         matrix.translate(pivot)
            .rotateZ((float)Math.toRadians(degrees.z))
            .rotateY((float)Math.toRadians(-degrees.y))
            .rotateX((float)Math.toRadians(-degrees.x))
            .translate(-pivot.x, -pivot.y, -pivot.z);
      }
   }

   public static VoxelSet voxelize(List<ModelVoxelizer.Element> elements) {
      VoxelSet voxels = new VoxelSet();
      Vector3f local = new Vector3f();

      for (ModelVoxelizer.Element element : elements) {
         Vector3f from = new Vector3f(element.from());
         Vector3f to = new Vector3f(element.to());
         thicken(from, to);
         Matrix4f inverse = new Matrix4f(element.toModel()).invert();
         int[] range = transformedRange(from, to, element.toModel());

         for (int x = range[0]; x < range[3]; x++) {
            for (int y = range[1]; y < range[4]; y++) {
               for (int z = range[2]; z < range[5]; z++) {
                  inverse.transformPosition(x + 0.5F, y + 0.5F, z + 0.5F, local);
                  if (inside(local, from, to)) {
                     voxels.add(x, y, z);
                  }
               }
            }
         }
      }

      return voxels;
   }

   private static void thicken(Vector3f from, Vector3f to) {
      for (int axis = 0; axis < 3; axis++) {
         float min = Math.min(from.get(axis), to.get(axis));
         float max = Math.max(from.get(axis), to.get(axis));
         if (max - min < 1.0F) {
            float middle = (min + max) * 0.5F;
            min = middle - 0.5F;
            max = middle + 0.5F;
         }

         from.setComponent(axis, min);
         to.setComponent(axis, max);
      }
   }

   private static boolean inside(Vector3f point, Vector3f from, Vector3f to) {
      return point.x >= from.x - 1.0E-4F
         && point.x < to.x - 1.0E-4F
         && point.y >= from.y - 1.0E-4F
         && point.y < to.y - 1.0E-4F
         && point.z >= from.z - 1.0E-4F
         && point.z < to.z - 1.0E-4F;
   }

   private static int[] transformedRange(Vector3f from, Vector3f to, Matrix4f matrix) {
      float[] min = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
      float[] max = new float[]{-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
      Vector3f corner = new Vector3f();

      for (int i = 0; i < 8; i++) {
         matrix.transformPosition((i & 1) == 0 ? from.x : to.x, (i & 2) == 0 ? from.y : to.y, (i & 4) == 0 ? from.z : to.z, corner);

         for (int axis = 0; axis < 3; axis++) {
            min[axis] = Math.min(min[axis], corner.get(axis));
            max[axis] = Math.max(max[axis], corner.get(axis));
         }
      }

      return new int[]{
         (int)Math.floor(min[0]), (int)Math.floor(min[1]), (int)Math.floor(min[2]), (int)Math.ceil(max[0]), (int)Math.ceil(max[1]), (int)Math.ceil(max[2])
      };
   }

   private static JsonObject read(String path) {
      String resource = "/assets/concord_deco/" + path;

      try (InputStream stream = ModelVoxelizer.class.getResourceAsStream(resource)) {
         if (stream == null) {
            throw new IllegalStateException("Missing " + resource);
         } else {
            return JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
         }
      } catch (IOException e) {
         throw new IllegalStateException("Could not read " + resource, e);
      }
   }

   private static Vector3f vec(JsonArray array) {
      return new Vector3f(array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat());
   }

   public record Element(Vector3f from, Vector3f to, Matrix4f toModel) {
   }
}

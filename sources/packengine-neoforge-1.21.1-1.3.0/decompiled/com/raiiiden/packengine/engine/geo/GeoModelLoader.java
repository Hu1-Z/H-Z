package com.raiiiden.packengine.engine.geo;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class GeoModelLoader {
   private static final GeoModelLoader.Face[] FACE_ORDER = new GeoModelLoader.Face[]{
      GeoModelLoader.Face.WEST,
      GeoModelLoader.Face.EAST,
      GeoModelLoader.Face.NORTH,
      GeoModelLoader.Face.SOUTH,
      GeoModelLoader.Face.UP,
      GeoModelLoader.Face.DOWN
   };

   private GeoModelLoader() {
   }

   public static GeoModel load(JsonObject file) {
      JsonArray geometries = file.has("minecraft:geometry") ? file.getAsJsonArray("minecraft:geometry") : null;
      if (geometries != null && !geometries.isEmpty()) {
         JsonObject geometry = geometries.get(0).getAsJsonObject();
         JsonObject description = geometry.getAsJsonObject("description");
         if (description != null && description.has("texture_width") && description.has("texture_height")) {
            float textureWidth = (float)description.get("texture_width").getAsDouble();
            float textureHeight = (float)description.get("texture_height").getAsDouble();
            JsonArray boneArray = geometry.has("bones") ? geometry.getAsJsonArray("bones") : new JsonArray();
            Map<String, GeoModelLoader.Node> topLevel = new Object2ObjectOpenHashMap();
            Map<String, GeoModelLoader.Node> lookup = new Object2ObjectOpenHashMap(boneArray.size());
            List<GeoModelLoader.Node> nodes = new ArrayList<>(boneArray.size());

            for (JsonElement element : boneArray) {
               JsonObject boneObj = element.getAsJsonObject();
               String name = boneObj.has("name") ? boneObj.get("name").getAsString() : null;
               GeoModelLoader.Node node = new GeoModelLoader.Node(boneObj, name);
               nodes.add(node);
               lookup.put(name, node);
               if (parentOf(boneObj) == null) {
                  topLevel.put(name, node);
               }
            }

            for (GeoModelLoader.Node node : nodes) {
               String parent = parentOf(node.json);
               if (parent != null) {
                  if (parent.equals(node.name)) {
                     throw new JsonParseException("Bone has defined itself as its own parent: " + node.name);
                  }

                  GeoModelLoader.Node parentNode = lookup.get(parent);
                  if (parentNode == null) {
                     throw new JsonParseException("Bone has an undefined parent (child -> parent): " + node.name + " -> " + parent);
                  }

                  parentNode.children.put(node.name, lookup.get(node.name));
               }
            }

            List<GeoBone> baked = new ArrayList<>(nodes.size());
            List<Integer> roots = new ArrayList<>();

            for (GeoModelLoader.Node node : topLevel.values()) {
               roots.add(bakeBone(node, -1, baked, textureWidth, textureHeight));
            }

            return new GeoModel(baked.toArray(new GeoBone[0]), roots.stream().mapToInt(Integer::intValue).toArray(), textureWidth, textureHeight);
         } else {
            throw new JsonParseException("Model description must declare texture_width and texture_height");
         }
      } else {
         throw new JsonParseException("Model has no minecraft:geometry entry");
      }
   }

   private static String parentOf(JsonObject boneObj) {
      JsonElement parent = boneObj.get("parent");
      return parent != null && !parent.isJsonNull() ? parent.getAsString() : null;
   }

   private static int bakeBone(GeoModelLoader.Node node, int parent, List<GeoBone> out, float textureWidth, float textureHeight) {
      JsonObject json = node.json;
      int index = out.size();
      out.add(null);
      double[] rotation = doubles(json, "rotation");
      double[] pivot = doubles(json, "pivot");
      Double inflate = optionalDouble(json, "inflate");
      boolean neverRender = json.has("neverRender") && json.get("neverRender").getAsBoolean();
      List<GeoCube> cubes = new ArrayList<>();
      if (json.has("cubes")) {
         for (JsonElement cube : json.getAsJsonArray("cubes")) {
            cubes.add(bakeCube(cube.getAsJsonObject(), inflate, textureWidth, textureHeight));
         }
      }

      int[] children = new int[node.children.size()];
      int c = 0;

      for (GeoModelLoader.Node child : node.children.values()) {
         children[c++] = -1;
      }

      GeoBone bone = new GeoBone(
         node.name,
         index,
         parent,
         (float)(-pivot[0]),
         (float)pivot[1],
         (float)pivot[2],
         (float)Math.toRadians(-rotation[0]),
         (float)Math.toRadians(-rotation[1]),
         (float)Math.toRadians(rotation[2]),
         cubes.toArray(new GeoCube[0]),
         children,
         inflate,
         neverRender
      );
      out.set(index, bone);
      c = 0;

      for (GeoModelLoader.Node child : node.children.values()) {
         children[c++] = bakeBone(child, index, out, textureWidth, textureHeight);
      }

      return index;
   }

   private static GeoCube bakeCube(JsonObject json, Double boneInflate, float textureWidth, float textureHeight) {
      boolean mirror = json.has("mirror") && json.get("mirror").getAsBoolean();
      Double cubeInflate = optionalDouble(json, "inflate");
      double inflate = cubeInflate != null ? cubeInflate / 16.0 : (boneInflate == null ? 0.0 : boneInflate / 16.0);
      double[] size = doubles(json, "size");
      double[] origin = doubles(json, "origin");
      double[] rotation = doubles(json, "rotation");
      double[] pivot = doubles(json, "pivot");
      double ox = -(origin[0] + size[0]) / 16.0;
      double oy = origin[1] / 16.0;
      double oz = origin[2] / 16.0;
      double sx = size[0] * 0.0625;
      double sy = size[1] * 0.0625;
      double sz = size[2] * 0.0625;
      float[] blb = vertex(ox - inflate, oy - inflate, oz - inflate);
      float[] brb = vertex(ox - inflate, oy - inflate, oz + sz + inflate);
      float[] tlb = vertex(ox - inflate, oy + sy + inflate, oz - inflate);
      float[] trb = vertex(ox - inflate, oy + sy + inflate, oz + sz + inflate);
      float[] tlf = vertex(ox + sx + inflate, oy + sy + inflate, oz - inflate);
      float[] trf = vertex(ox + sx + inflate, oy + sy + inflate, oz + sz + inflate);
      float[] blf = vertex(ox + sx + inflate, oy - inflate, oz - inflate);
      float[] brf = vertex(ox + sx + inflate, oy - inflate, oz + sz + inflate);
      JsonElement uv = json.get("uv");
      boolean boxUv = !(uv instanceof JsonObject);
      List<GeoQuad> quads = new ArrayList<>(6);

      for (GeoModelLoader.Face face : FACE_ORDER) {
         float[][] corners = cornersFor(face, boxUv, mirror, blb, brb, tlb, trb, tlf, trf, blf, brf);
         GeoQuad quad;
         if (!boxUv) {
            if (!(((JsonObject)uv).get(face.name().toLowerCase(Locale.ROOT)) instanceof JsonObject faceObj)) {
               continue;
            }

            double[] faceUv = doubles(faceObj, "uv");
            double[] faceSize = doubles(faceObj, "uv_size");
            int rotationIndex = uvRotation(faceObj.has("uv_rotation") ? faceObj.get("uv_rotation").getAsInt() : 0);
            quad = buildQuad(
               corners, (float)faceUv[0], (float)faceUv[1], (float)faceSize[0], (float)faceSize[1], rotationIndex, textureWidth, textureHeight, mirror, face
            );
         } else {
            double[] box = uv instanceof JsonArray array ? toDoubles(array) : new double[]{0.0, 0.0};
            double fx = Math.floor(size[0]);
            double fy = Math.floor(size[1]);
            double fz = Math.floor(size[2]);
            double u;
            double v;
            double us;
            double vs;
            switch (face) {
               case WEST:
                  u = box[0] + fz + fx;
                  v = box[1] + fz;
                  us = fz;
                  vs = fy;
                  break;
               case EAST:
                  u = box[0];
                  v = box[1] + fz;
                  us = fz;
                  vs = fy;
                  break;
               case NORTH:
                  u = box[0] + fz;
                  v = box[1] + fz;
                  us = fx;
                  vs = fy;
                  break;
               case SOUTH:
                  u = box[0] + fz + fx + fz;
                  v = box[1] + fz;
                  us = fx;
                  vs = fy;
                  break;
               case UP:
                  u = box[0] + fz;
                  v = box[1];
                  us = fx;
                  vs = fz;
                  break;
               default:
                  u = box[0] + fz + fx;
                  v = box[1] + fz;
                  us = fx;
                  vs = -fz;
            }

            quad = buildQuad(corners, (float)u, (float)v, (float)us, (float)vs, 0, textureWidth, textureHeight, mirror, face);
         }

         quads.add(quad);
      }

      return new GeoCube(
         quads.toArray(new GeoQuad[0]),
         -pivot[0],
         pivot[1],
         pivot[2],
         Math.toRadians(-rotation[0]),
         Math.toRadians(-rotation[1]),
         Math.toRadians(rotation[2]),
         size[0],
         size[1],
         size[2],
         mirror,
         inflate
      );
   }

   private static float[][] cornersFor(
      GeoModelLoader.Face face,
      boolean boxUv,
      boolean mirror,
      float[] blb,
      float[] brb,
      float[] tlb,
      float[] trb,
      float[] tlf,
      float[] trf,
      float[] blf,
      float[] brf
   ) {
      GeoModelLoader.Face effective = face;
      if (mirror) {
         if (face == GeoModelLoader.Face.WEST) {
            effective = GeoModelLoader.Face.EAST;
         } else if (face == GeoModelLoader.Face.EAST) {
            effective = GeoModelLoader.Face.WEST;
         } else if (!boxUv && face == GeoModelLoader.Face.UP) {
            effective = GeoModelLoader.Face.DOWN;
         } else if (!boxUv && face == GeoModelLoader.Face.DOWN) {
            effective = GeoModelLoader.Face.UP;
         }
      }
      return switch (effective) {
         case WEST -> new float[][]{trb, tlb, blb, brb};
         case EAST -> new float[][]{tlf, trf, brf, blf};
         case NORTH -> new float[][]{tlb, tlf, blf, blb};
         case SOUTH -> new float[][]{trf, trb, brb, brf};
         case UP -> new float[][]{trb, trf, tlf, tlb};
         case DOWN -> new float[][]{blb, blf, brf, brb};
      };
   }

   private static GeoQuad buildQuad(
      float[][] corners,
      float u,
      float v,
      float uSize,
      float vSize,
      int rotation,
      float textureWidth,
      float textureHeight,
      boolean mirror,
      GeoModelLoader.Face face
   ) {
      float uWidth = (u + uSize) / textureWidth;
      float vHeight = (v + vSize) / textureHeight;
      u /= textureWidth;
      v /= textureHeight;
      float nx = face.nx;
      if (!mirror) {
         float swap = uWidth;
         uWidth = u;
         u = swap;
      } else {
         nx *= -1.0F;
      }
      float[] uvs = switch (rotation) {
         case 1 -> new float[]{uWidth, v, uWidth, vHeight, u, vHeight, u, v};
         case 2 -> new float[]{uWidth, vHeight, u, vHeight, u, v, uWidth, v};
         case 3 -> new float[]{u, vHeight, u, v, uWidth, v, uWidth, vHeight};
         default -> new float[]{u, v, uWidth, v, uWidth, vHeight, u, vHeight};
      };
      float[] positions = new float[12];

      for (int i = 0; i < 4; i++) {
         System.arraycopy(corners[i], 0, positions, i * 3, 3);
      }

      return new GeoQuad(positions, uvs, nx, face.ny, face.nz);
   }

   private static int uvRotation(int degrees) {
      int index = degrees % 360 / 90;
      if (index >= 0 && index < 4) {
         return index;
      }

      index = (int)Math.floor(Math.abs(degrees) / 90.0F) * 90 % 360 / 90;
      return index >= 0 && index < 4 ? index : 0;
   }

   private static float[] vertex(double x, double y, double z) {
      return new float[]{(float)x, (float)y, (float)z};
   }

   private static double[] doubles(JsonObject obj, String key) {
      if (obj.get(key) instanceof JsonArray array) {
         double[] values = toDoubles(array);
         if (values.length >= 3) {
            return values;
         }

         double[] padded = new double[3];
         System.arraycopy(values, 0, padded, 0, values.length);
         return padded;
      } else {
         return new double[3];
      }
   }

   private static double[] toDoubles(JsonArray array) {
      double[] values = new double[Math.max(array.size(), 2)];

      for (int i = 0; i < array.size(); i++) {
         values[i] = array.get(i).getAsDouble();
      }

      return values;
   }

   private static Double optionalDouble(JsonObject obj, String key) {
      JsonElement element = obj.get(key);
      return element != null && !element.isJsonNull() ? element.getAsDouble() : null;
   }

   private enum Face {
      WEST(-1.0F, 0.0F, 0.0F),
      EAST(1.0F, 0.0F, 0.0F),
      NORTH(0.0F, 0.0F, -1.0F),
      SOUTH(0.0F, 0.0F, 1.0F),
      UP(0.0F, 1.0F, 0.0F),
      DOWN(0.0F, -1.0F, 0.0F);

      final float nx;
      final float ny;
      final float nz;

      Face(float nx, float ny, float nz) {
         this.nx = nx;
         this.ny = ny;
         this.nz = nz;
      }
   }

   private static final class Node {
      final JsonObject json;
      final String name;
      final Map<String, GeoModelLoader.Node> children = new Object2ObjectOpenHashMap();

      Node(JsonObject json, String name) {
         this.json = json;
         this.name = name;
      }
   }
}

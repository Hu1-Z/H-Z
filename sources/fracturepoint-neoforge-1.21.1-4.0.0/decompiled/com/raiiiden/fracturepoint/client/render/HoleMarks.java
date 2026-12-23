package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.fx.HitSparks;
import com.raiiiden.fracturepoint.gear.BulletHoles;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.GearCategory;
import com.raiiiden.packengine.api.PackEngineArmorClientApi;
import com.raiiiden.packengine.client.armor.ArmorBonePose;
import com.raiiiden.packengine.client.armor.ArmorRenderHook;
import com.raiiiden.packengine.client.armor.PackEngineArmorRenderer;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoCube;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoQuad;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import com.raiiiden.packengine.pack.definition.ArmorDefinition.Part;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class HoleMarks {
   private static final ResourceLocation WHITE = FracturePoint.id("textures/misc/white.png");
   private static final int PIT = 3947580;
   private static final int DARK = 6316128;
   private static final int MID = 10790052;
   private static final int LIGHT = 13948116;
   private static final int BRIGHT = 15790320;
   private static final float SCALE = 0.75F;
   private static final float PIT_REACH = 0.15F;
   private static final float DARK_REACH = 0.375F;
   private static final float MID_REACH = 0.63750005F;
   private static final float CELL = 0.45000002F;
   private static final int ACROSS = 3;
   private static final int DEEP = 3;
   private static final float TILT_MIN = 15.0F;
   private static final float TILT_RANGE = 15.0F;
   private static final float INNER = -0.525F;
   private static final float LAYER = 0.07F;
   private static final float NOISE = 0.3F;
   private static final float CHECKER = 0.7F;
   private static final float UNDER = 0.15F;
   private static final float CLOTH_RADIUS = 1.6500001F;
   private static final float CLOTH_DEPTH = 0.375F;
   private static final float HARD_RADIUS = 1.6F;
   private static final float HARD_DEPTH = 0.4F;
   private static final int IMPACT = 10;
   private static final float PX = 0.0625F;
   private static final int CLEAR = 25;
   private static final int OPAQUE = 250;
   private static final int LIMIT = 64;
   private static final Map<List<Object>, HoleMarks.Marks> CACHE = new LinkedHashMap<List<Object>, HoleMarks.Marks>(16, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<List<Object>, HoleMarks.Marks> eldest) {
         if (this.size() <= 64) {
            return false;
         }

         HoleMarks.release(eldest.getValue());
         return true;
      }
   };
   private static final Map<LivingEntity, Map<ArmorDefinition, Set<Integer>>> SPARKED = new WeakHashMap<>();
   private static int counter;
   static final Set<String> BONES = Set.of(PackEngineArmorRenderer.ARMOR_BONES);
   private static final float[][] PART = new float[][]{
      {0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
      {0.0F, 0.0F, 0.0F, 0.0F, 0.0F},
      {-5.0F, 2.0F, 0.0F, 5.0F, 2.0F},
      {5.0F, 2.0F, 0.0F, -5.0F, 2.0F},
      {-1.9F, 12.0F, 0.0F, 2.0F, 12.0F},
      {1.9F, 12.0F, 0.0F, -2.0F, 12.0F},
      {-1.9F, 12.0F, 0.0F, 2.0F, 12.0F},
      {1.9F, 12.0F, 0.0F, -2.0F, 12.0F}
   };
   private static final float[][] STAND_LIMBS = new float[][]{{-15.0F, 0.0F, 10.0F}, {-10.0F, 0.0F, -10.0F}, {1.0F, 0.0F, 1.0F}, {-1.0F, 0.0F, -1.0F}};

   private HoleMarks() {
   }

   @Nullable
   static HoleMarks.Marks marks(ArmorDefinition definition, ItemStack stack) {
      Object holes = BulletHoles.key(stack);
      if (holes == null) {
         return null;
      }

      GeoModel model = GeoAssets.model(definition.model());
      if (model == null) {
         return null;
      }

      Set<String> hidden = hidden(definition, stack);
      List<Object> key = Arrays.asList(definition, model, holes, hidden);
      HoleMarks.Marks marks = CACHE.get(key);
      if (marks == null) {
         com.raiiiden.fracturepoint.pack.ArmorDefinition gear = Gear.of(definition);
         boolean cloth = gear != null && (gear.category() == GearCategory.VEST || gear.category() == GearCategory.CHESTPLATE);
         marks = build(model, definition.texture(), cloth, definition.renderAs(), stack, hidden);
         key.set(2, ((Tag)holes).copy());
         CACHE.put(key, marks);
      }

      return marks;
   }

   @Nullable
   static HoleMarks.Marks held(ResourceLocation modelId, ResourceLocation texture, ItemStack stack) {
      Object holes = BulletHoles.key(stack);
      if (holes == null) {
         return null;
      }

      GeoModel model = GeoAssets.model(modelId);
      if (model == null) {
         return null;
      }

      List<Object> key = Arrays.asList(modelId, model, holes, texture);
      HoleMarks.Marks marks = CACHE.get(key);
      if (marks == null) {
         marks = build(model, texture, true, Part.CHEST, stack, Set.of());
         key.set(2, ((Tag)holes).copy());
         CACHE.put(key, marks);
      }

      return marks;
   }

   static void drawHeld(HoleMarks.Marks marks, Matrix4f pose, Matrix3f normal, MultiBufferSource buffers, int light) {
      float[] cells = marks.cells[1];
      if (cells != null && cells.length != 0) {
         cells(buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE)), cells, pose, normal, light);
      }
   }

   private static void release(HoleMarks.Marks marks) {
      if (marks.painted != null) {
         Minecraft.getInstance().getTextureManager().release(marks.painted);
      }
   }

   static void draw(
      ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity wearer, Map<String, ArmorBonePose> poses, MultiBufferSource buffers, int light
   ) {
      HoleMarks.Marks marks = marks(definition, stack);
      if (wearer != null) {
         spark(definition, marks, wearer);
      }

      if (marks != null) {
         VertexConsumer buffer = null;
         String[] bones = PackEngineArmorRenderer.ARMOR_BONES;

         for (int a = 0; a < bones.length; a++) {
            float[] cells = marks.cells[a];
            if (cells != null && cells.length != 0) {
               ArmorBonePose pose = poses.get(bones[a]);
               if (pose != null) {
                  if (buffer == null) {
                     buffer = buffers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
                  }

                  cells(buffer, cells, pose.pose(), pose.normal(), light);
               }
            }
         }
      }
   }

   private static void cells(VertexConsumer buffer, float[] cells, Matrix4f matrix, Matrix3f normal, int light) {
      for (int i = 0; i < cells.length; i += 16) {
         int color = Float.floatToRawIntBits(cells[i + 15]);
         int r = color >> 16 & 0xFF;
         int g = color >> 8 & 0xFF;
         int b = color & 0xFF;

         for (int c = 0; c < 4; c++) {
            vertex(
               buffer,
               matrix,
               normal,
               cells[i + c * 3],
               cells[i + c * 3 + 1],
               cells[i + c * 3 + 2],
               r,
               g,
               b,
               c != 1 && c != 2 ? 0.0F : 1.0F,
               c >= 2 ? 1.0F : 0.0F,
               light,
               cells[i + 12],
               cells[i + 13],
               cells[i + 14]
            );
         }
      }
   }

   private static void spark(ArmorDefinition definition, @Nullable HoleMarks.Marks marks, LivingEntity wearer) {
      Map<ArmorDefinition, Set<Integer>> pieces = SPARKED.computeIfAbsent(wearer, w -> new HashMap<>());
      Set<Integer> seen = pieces.get(definition);
      boolean first = seen == null;
      if (first) {
         pieces.put(definition, seen = new HashSet<>());
      }

      if (marks != null) {
         float[] impacts = marks.impacts;

         for (int i = 0; i + 10 <= impacts.length; i += 10) {
            if (seen.add(Float.floatToRawIntBits(impacts[i])) && !first) {
               Vec3 at = BulletHoles.toWorld(wearer, impacts[i + 1], impacts[i + 2], impacts[i + 3]);
               Vec3 normal = BulletHoles.toWorldDirection(wearer, impacts[i + 4], impacts[i + 5], impacts[i + 6]);
               Vec3 way = BulletHoles.toWorldDirection(wearer, impacts[i + 7], impacts[i + 8], impacts[i + 9]);
               HitSparks.burst(at, normal, way);
            }
         }
      }
   }

   private static void vertex(
      VertexConsumer buffer,
      Matrix4f matrix,
      Matrix3f normal,
      float x,
      float y,
      float z,
      int r,
      int g,
      int b,
      float u,
      float v,
      int light,
      float nx,
      float ny,
      float nz
   ) {
      Vector3f n = normal.transform(new Vector3f(nx, ny, nz)).normalize();
      buffer.addVertex(matrix, x, y, z).setColor(r, g, b, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(n.x, n.y, n.z);
   }

   private static HoleMarks.Marks build(GeoModel model, ResourceLocation texture, boolean cloth, Part renderAs, ItemStack stack, Set<String> hidden) {
      String[] armorBones = PackEngineArmorRenderer.ARMOR_BONES;
      float[][] cells = new float[armorBones.length][];
      float[][] dents = new float[armorBones.length][];
      NativeImage image = read(texture);
      if (image == null) {
         return new HoleMarks.Marks(cells, dents, new float[0], null);
      }

      boolean painted = false;
      List<Float> impacts = new ArrayList<>();

      try {
         List<HoleMarks.Cube>[] cubes = new List[armorBones.length];
         int[] armorIndex = new int[armorBones.length];

         for (int a = 0; a < armorBones.length; a++) {
            armorIndex[a] = model.boneIndex(armorBones[a]);
            cubes[a] = new ArrayList<>();
            if (armorIndex[a] >= 0 && PatchPlacement.shows(renderAs, armorBones[a])) {
               collect(model, armorIndex[a], new Matrix4f(), hidden, cubes[a], true);
            }
         }

         List<float[]>[] slotCells = new List[armorBones.length];
         List<Float>[] slotDents = new List[armorBones.length];

         for (int a = 0; a < armorBones.length; a++) {
            slotCells[a] = new ArrayList<>();
            slotDents[a] = new ArrayList<>();
         }

         byte[] owners = null;

         for (BulletHoles.Hit hit : BulletHoles.read(stack)) {
            HoleMarks.Strike strike = shoot(model, hit, armorIndex, cubes, image);
            if (strike != null) {
               Vector3f push = new Vector3f(strike.dir).sub(strike.normal).normalize().mul((cloth ? 0.375F : 0.4F) * 0.0625F);
               Collections.addAll(
                  slotDents[strike.slot], strike.point.x, strike.point.y, strike.point.z, (cloth ? 1.6500001F : 1.6F) * 0.0625F, push.x, push.y, push.z
               );
               if (cloth) {
                  List<float[]> outlines = new ArrayList<>();
                  tear(strike.point, strike.normal, hit.seed(), slotCells[strike.slot], outlines);
                  if (owners == null) {
                     owners = owners(model, image);
                  }

                  painted |= paint(image, owners, strike, outlines, hit.seed());
               } else {
                  Matrix4f toModel = posed(model.bone(armorIndex[strike.slot]), strike.slot, hit);
                  Vector3f at = toModel.transformPosition(new Vector3f(strike.point));
                  Vector3f normal = toModel.transformDirection(new Vector3f(strike.normal)).normalize();
                  Collections.addAll(impacts, Float.intBitsToFloat(hit.seed()), at.x, at.y, at.z, normal.x, normal.y, normal.z, hit.dx(), hit.dy(), hit.dz());
               }
            }
         }

         Vector3f push = new Vector3f();
         Vector3f corner = new Vector3f();

         for (int a = 0; a < armorBones.length; a++) {
            dents[a] = floats(slotDents[a]);
            float[] flat = new float[slotCells[a].size() * 16];

            for (int i = 0; i < slotCells[a].size(); i++) {
               float[] cell = slotCells[a].get(i);
               push.zero();

               for (int c = 0; c < 4; c++) {
                  Dents.displacement(cell[c * 3], cell[c * 3 + 1], cell[c * 3 + 2], dents[a], corner);
                  if (corner.lengthSquared() > push.lengthSquared()) {
                     push.set(corner);
                  }
               }

               for (int c = 0; c < 4; c++) {
                  cell[c * 3] = cell[c * 3] + push.x;
                  cell[c * 3 + 1] = cell[c * 3 + 1] + push.y;
                  cell[c * 3 + 2] = cell[c * 3 + 2] + push.z;
               }

               System.arraycopy(cell, 0, flat, i * 16, 16);
            }

            cells[a] = flat;
         }
      } finally {
         if (!painted) {
            image.close();
         }
      }

      return new HoleMarks.Marks(cells, dents, floats(impacts), painted ? register(image) : null);
   }

   private static float[] floats(List<Float> list) {
      float[] out = new float[list.size()];

      for (int i = 0; i < out.length; i++) {
         out[i] = list.get(i);
      }

      return out;
   }

   private static ResourceLocation register(NativeImage image) {
      ResourceLocation location = FracturePoint.id("dynamic/bullet_holes_" + counter++);
      Minecraft.getInstance().getTextureManager().register(location, new DynamicTexture(image));
      return location;
   }

   @Nullable
   private static HoleMarks.Strike shoot(GeoModel model, BulletHoles.Hit hit, int[] armorIndex, List<HoleMarks.Cube>[] cubes, NativeImage image) {
      float best = Float.MAX_VALUE;
      HoleMarks.Strike strike = null;
      boolean glass = false;

      for (int a = 0; a < cubes.length; a++) {
         if (!cubes[a].isEmpty()) {
            Matrix4f toBone = posed(model.bone(armorIndex[a]), a, hit).invert();
            Vector3f origin = toBone.transformPosition(new Vector3f(hit.x(), hit.y(), hit.z()));
            Vector3f dir = toBone.transformDirection(new Vector3f(hit.dx(), hit.dy(), hit.dz())).normalize();

            for (HoleMarks.Cube cube : cubes[a]) {
               Vector3f o = cube.toCube.transformPosition(new Vector3f(origin));
               Vector3f d = cube.toCube.transformDirection(new Vector3f(dir));
               float[] span = slab(cube.box, o, d);
               if (span != null && !(span[0] < 0.0F) && !(span[0] >= best)) {
                  int axis = (int)span[1];
                  int side = (int)span[2];
                  GeoQuad face = cube.faces[axis * 2 + side];
                  if (face != null) {
                     float[] uv = uv(face, new float[]{o.x + d.x * span[0], o.y + d.y * span[0], o.z + d.z * span[0]});
                     if (uv != null) {
                        int alpha = alpha(image, uv);
                        if (alpha > 25) {
                           best = span[0];
                           glass = alpha < 250;
                           Vector3f n = new Vector3f(axis == 0 ? 1.0F : 0.0F, axis == 1 ? 1.0F : 0.0F, axis == 2 ? 1.0F : 0.0F).mul(side == 0 ? -1.0F : 1.0F);
                           strike = new HoleMarks.Strike(
                              a, new Vector3f(dir).mul(best).add(origin), new Matrix4f(cube.toCube).invert().transformDirection(n).normalize(), dir, cube, face
                           );
                        }
                     }
                  }
               }
            }
         }
      }

      return glass ? null : strike;
   }

   private static Vector3f[] across(Vector3f normal) {
      Vector3f t1 = new Vector3f(normal).cross(Math.abs(normal.y) < 0.9F ? new Vector3f(0.0F, 1.0F, 0.0F) : new Vector3f(1.0F, 0.0F, 0.0F)).normalize();
      return new Vector3f[]{t1, new Vector3f(normal).cross(t1).normalize()};
   }

   private static boolean paint(NativeImage image, byte[] owners, HoleMarks.Strike strike, List<float[]> outlines, int seed) {
      float[] p = strike.face.positions;
      float[] uv = strike.face.uvs;
      if (p.length >= 12 && uv.length >= 8 && !outlines.isEmpty()) {
         Vector3f[] t = across(strike.normal);
         float[][] flat = new float[outlines.size()][8];
         Vector3f q = new Vector3f();

         for (int o = 0; o < outlines.size(); o++) {
            float[] outline = outlines.get(o);

            for (int c = 0; c < 4; c++) {
               q.set(outline[c * 3], outline[c * 3 + 1], outline[c * 3 + 2]).sub(strike.point);
               flat[o][c * 2] = q.dot(t[0]);
               flat[o][c * 2 + 1] = q.dot(t[1]);
            }
         }

         int width = image.getWidth();
         int height = image.getHeight();
         float du1 = uv[2] - uv[0];
         float dv1 = uv[3] - uv[1];
         float du2 = uv[6] - uv[0];
         float dv2 = uv[7] - uv[1];
         float det = du1 * dv2 - du2 * dv1;
         if (Math.abs(det) < 1.0E-12F) {
            return false;
         }

         int x0 = Math.max(0, (int)Math.floor(Math.min(Math.min(uv[0], uv[2]), Math.min(uv[4], uv[6])) * width));
         int x1 = Math.min(width, (int)Math.ceil(Math.max(Math.max(uv[0], uv[2]), Math.max(uv[4], uv[6])) * width));
         int y0 = Math.max(0, (int)Math.floor(Math.min(Math.min(uv[1], uv[3]), Math.min(uv[5], uv[7])) * height));
         int y1 = Math.min(height, (int)Math.ceil(Math.max(Math.max(uv[1], uv[3]), Math.max(uv[5], uv[7])) * height));
         Matrix4f fromCube = new Matrix4f(strike.cube.toCube).invert();
         boolean any = false;

         for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
               float u = (x + 0.5F) / width - uv[0];
               float v = (y + 0.5F) / height - uv[1];
               float s = (u * dv2 - du2 * v) / det;
               float r = (du1 * v - u * dv1) / det;
               if (!(s < 0.0F) && !(s > 1.0F) && !(r < 0.0F) && !(r > 1.0F)) {
                  q.set(
                     p[0] + s * (p[3] - p[0]) + r * (p[9] - p[0]), p[1] + s * (p[4] - p[1]) + r * (p[10] - p[1]), p[2] + s * (p[5] - p[2]) + r * (p[11] - p[2])
                  );
                  fromCube.transformPosition(q).sub(strike.point);
                  float a = q.dot(t[0]);
                  float b = q.dot(t[1]);
                  boolean under = false;

                  for (float[] outline : flat) {
                     if (inside(outline, a, b)) {
                        under = true;
                        break;
                     }
                  }

                  if (under) {
                     float reach = (float)Math.sqrt(a * a + b * b) / 0.0625F + (hash(seed + 201, x, y) - 0.5F) * 0.3F;
                     int grey = reach < 0.15F ? 3947580 : (reach < 0.375F ? 6316128 : (reach < 0.63750005F ? 10790052 : 13948116));
                     int shade = Math.round((hash(seed + 203, x, y) - 0.5F) * 16.0F);
                     any |= set(image, owners, x, y, Math.max(0, Math.min(255, (grey & 0xFF) + shade)));
                  }
               }
            }
         }

         return any;
      } else {
         return false;
      }
   }

   private static boolean inside(float[] outline, float a, float b) {
      int sign = 0;

      for (int c = 0; c < 4; c++) {
         float ax = outline[c * 2];
         float ay = outline[c * 2 + 1];
         float bx = outline[(c + 1) % 4 * 2];
         float by = outline[(c + 1) % 4 * 2 + 1];
         float cross = (bx - ax) * (b - ay) - (by - ay) * (a - ax);
         int here = cross > 0.0F ? 1 : (cross < 0.0F ? -1 : 0);
         if (here != 0) {
            if (sign == 0) {
               sign = here;
            } else if (here != sign) {
               return false;
            }
         }
      }

      return true;
   }

   private static boolean set(NativeImage image, byte[] owners, int x, int y, int grey) {
      if (owners[y * image.getWidth() + x] > 1) {
         return false;
      }

      int under = image.getPixelRGBA(x, y);
      if (under >>> 24 < 250) {
         return false;
      }

      int r = mix(grey, under & 0xFF);
      int g = mix(grey, under >> 8 & 0xFF);
      int b = mix(grey, under >> 16 & 0xFF);
      image.setPixelRGBA(x, y, under & 0xFF000000 | b << 16 | g << 8 | r);
      return true;
   }

   private static int mix(int grey, int under) {
      return Math.round(grey * 0.85F + under * 0.15F);
   }

   private static byte[] owners(GeoModel model, NativeImage image) {
      int width = image.getWidth();
      int height = image.getHeight();
      byte[] owners = new byte[width * height];

      for (int b = 0; b < model.boneCount(); b++) {
         for (GeoCube cube : model.bone(b).cubes) {
            for (GeoQuad quad : cube.quads) {
               if (quad != null && quad.uvs.length >= 8) {
                  float[] uv = quad.uvs;
                  int x0 = Math.max(0, Math.round(Math.min(Math.min(uv[0], uv[2]), Math.min(uv[4], uv[6])) * width));
                  int x1 = Math.min(width, Math.round(Math.max(Math.max(uv[0], uv[2]), Math.max(uv[4], uv[6])) * width));
                  int y0 = Math.max(0, Math.round(Math.min(Math.min(uv[1], uv[3]), Math.min(uv[5], uv[7])) * height));
                  int y1 = Math.min(height, Math.round(Math.max(Math.max(uv[1], uv[3]), Math.max(uv[5], uv[7])) * height));

                  for (int y = y0; y < y1; y++) {
                     for (int x = x0; x < x1; x++) {
                        if (owners[y * width + x] < 2) {
                           owners[y * width + x]++;
                        }
                     }
                  }
               }
            }
         }
      }

      return owners;
   }

   private static void tear(Vector3f point, Vector3f normal, int seed, List<float[]> out, List<float[]> outlines) {
      Random random = new Random(seed);
      Vector3f[] t = across(normal);
      Vector3f t1 = t[0];
      Vector3f t2 = t[1];
      int count = 2 + random.nextInt(2);
      float start = 1.5708F * random.nextInt(4);

      for (int p = 0; p < count; p++) {
         float turn = (float)Math.toRadians((5.0F + random.nextFloat() * 20.0F) * (random.nextBoolean() ? 1 : -1));
         float angle = start + 1.5708F * p * (count == 2 ? 2 : 1) + turn;
         Vector3f radial = new Vector3f(t1).mul((float)Math.cos(angle)).add(new Vector3f(t2).mul((float)Math.sin(angle)));
         Vector3f edge = new Vector3f(normal).cross(radial).normalize();
         int across = p == 0 ? 3 : 3 - random.nextInt(2);
         int deep = 3 - (p == 0 ? 0 : random.nextInt(2));
         float tilt = (float)Math.toRadians(15.0F + random.nextFloat() * 15.0F);
         float c = (float)Math.cos(tilt);
         float s = (float)Math.sin(tilt);
         Vector3f up = new Vector3f(radial).mul(c).add(new Vector3f(normal).mul(s));
         Vector3f facing = new Vector3f(normal).mul(c).sub(new Vector3f(radial).mul(s));
         float inner = -0.525F + random.nextFloat() * 0.3F * 0.75F;
         Vector3f base = new Vector3f(point)
            .add(new Vector3f(radial).mul(inner * 0.0625F))
            .add(new Vector3f(normal).mul((0.04F + p * 0.07F) * 0.0625F))
            .add(new Vector3f(edge).mul((random.nextFloat() - 0.5F) * 0.5F * 0.75F * 0.0625F));
         float half = across * 0.45000002F / 2.0F;
         float[] outline = new float[12];
         float[][] ends = new float[][]{{-half, 0.0F}, {half, 0.0F}, {half, deep * 0.45000002F}, {-half, deep * 0.45000002F}};

         for (int k = 0; k < 4; k++) {
            Vector3f q = new Vector3f(base).add(new Vector3f(edge).mul(ends[k][0] * 0.0625F)).add(new Vector3f(up).mul(ends[k][1] * 0.0625F));
            outline[k * 3] = q.x;
            outline[k * 3 + 1] = q.y;
            outline[k * 3 + 2] = q.z;
         }

         outlines.add(outline);
         boolean[][] kept = new boolean[across][deep];
         float[][] reach = new float[across][deep];

         for (int i = 0; i < across; i++) {
            for (int j = 0; j < deep; j++) {
               float a0 = -half + i * 0.45000002F;
               float b0 = j * 0.45000002F;
               Vector3f off = new Vector3f(edge).mul(a0 + 0.22500001F).add(new Vector3f(radial).mul(inner + (b0 + 0.22500001F) * c));
               reach[i][j] = off.length() + (hash(seed + p, i, j) - 0.5F) * 0.3F;
               kept[i][j] = (!(reach[i][j] >= 0.63750005F) || (i + j + p) % 2 != 1 || !(hash(seed + 31 + p, i, j) < 0.7F))
                  && (j != deep - 1 || i != 0 && i != across - 1 || !(hash(seed + 57 + p, i, j) < 0.5F));
            }
         }

         boolean[][] held = new boolean[across][deep];

         for (int i = 0; i < across; i++) {
            hold(kept, held, i, 0);
         }

         for (int i = 0; i < across; i++) {
            for (int j = 0; j < deep; j++) {
               if (held[i][j]) {
                  float a0 = -half + i * 0.45000002F;
                  float b0 = j * 0.45000002F;
                  float r = reach[i][j];
                  boolean outer = j == deep - 1 || i == 0 || i == across - 1;
                  int grey = r < 0.15F ? 3947580 : (r < 0.375F ? 6316128 : (r < 0.63750005F ? 10790052 : 13948116));
                  if (grey == 13948116 && outer && hash(seed + 77 + p, i, j) < 0.4F) {
                     grey = 15790320;
                  }

                  int shade = Math.round((hash(seed + 91 + p, i, j) - 0.5F) * 16.0F);
                  int v = Math.max(0, Math.min(255, (grey & 0xFF) + shade));
                  int color = v << 16 | v << 8 | v;
                  float[] cell = new float[16];
                  float[][] corners = new float[][]{{a0, b0}, {a0 + 0.45000002F, b0}, {a0 + 0.45000002F, b0 + 0.45000002F}, {a0, b0 + 0.45000002F}};

                  for (int k = 0; k < 4; k++) {
                     Vector3f q = new Vector3f(base).add(new Vector3f(edge).mul(corners[k][0] * 0.0625F)).add(new Vector3f(up).mul(corners[k][1] * 0.0625F));
                     cell[k * 3] = q.x;
                     cell[k * 3 + 1] = q.y;
                     cell[k * 3 + 2] = q.z;
                  }

                  cell[12] = facing.x;
                  cell[13] = facing.y;
                  cell[14] = facing.z;
                  cell[15] = Float.intBitsToFloat(color);
                  out.add(cell);
               }
            }
         }
      }
   }

   private static void hold(boolean[][] kept, boolean[][] held, int i, int j) {
      if (i >= 0 && j >= 0 && i < kept.length && j < kept[i].length && kept[i][j] && !held[i][j]) {
         held[i][j] = true;
         hold(kept, held, i + 1, j);
         hold(kept, held, i - 1, j);
         hold(kept, held, i, j + 1);
         hold(kept, held, i, j - 1);
      }
   }

   private static Set<String> hidden(ArmorDefinition definition, ItemStack stack) {
      Set<String> hidden = new HashSet<>(definition.hiddenBones());

      for (ArmorRenderHook hook : PackEngineArmorClientApi.renderHooks()) {
         Set<String> tracked = hook.trackedBones(definition);
         if (tracked != null) {
            for (String bone : tracked) {
               Boolean hide = hook.hidden(definition, stack, null, bone);
               if (hide != null) {
                  if (hide) {
                     hidden.add(bone);
                  } else {
                     hidden.remove(bone);
                  }
               }
            }
         }
      }

      return hidden;
   }

   private static void collect(GeoModel model, int index, Matrix4f parent, Set<String> hidden, List<HoleMarks.Cube> out, boolean skipRoot) {
      GeoBone bone = model.bone(index);
      if (!hidden.contains(bone.name)) {
         Matrix4f here = new Matrix4f(parent);
         if (!skipRoot) {
            PatchPlacement.restBone(here, bone);
         }

         if (!bone.neverRender) {
            for (GeoCube cube : bone.cubes) {
               float[] box = PatchPlacement.bounds(cube);
               if (box != null) {
                  Matrix4f toBone = new Matrix4f(here).translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F);
                  if (cube.rotZ != 0.0F) {
                     toBone.rotateZ(cube.rotZ);
                  }

                  if (cube.rotY != 0.0F) {
                     toBone.rotateY(cube.rotY);
                  }

                  if (cube.rotX != 0.0F) {
                     toBone.rotateX(cube.rotX);
                  }

                  toBone.translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);
                  out.add(new HoleMarks.Cube(box, toBone.invert(), PatchPlacement.faces(cube, box)));
               }
            }
         }

         for (int i = 0; i < bone.childCount(); i++) {
            collect(model, bone.child(i), here, hidden, out, false);
         }
      }
   }

   private static Matrix4f posed(GeoBone armor, int slot, BulletHoles.Hit hit) {
      float[] part = PART[slot];
      float x = part[0];
      float y = part[1];
      float z = part[2];
      float xRot = 0.0F;
      float yRot = 0.0F;
      float zRot = 0.0F;
      boolean crouch = hit.crouching() && !hit.stand();
      if (hit.stand()) {
         if (slot == 0) {
            y = 1.0F;
         } else if (slot >= 4) {
            y = 11.0F;
         }

         if (slot >= 2) {
            float[] limb = STAND_LIMBS[slot <= 3 ? slot - 2 : 2 + (slot & 1)];
            xRot = limb[0] * (float) (Math.PI / 180.0);
            yRot = limb[1] * (float) (Math.PI / 180.0);
            zRot = limb[2] * (float) (Math.PI / 180.0);
         }
      }

      switch (slot) {
         case 0:
            if (crouch) {
               y = 4.2F;
            }

            xRot = hit.headPitch();
            yRot = hit.headYaw();
            break;
         case 1:
            if (crouch) {
               y = 3.2F;
               xRot = 0.5F;
            }
            break;
         case 2:
         case 3:
            if (crouch) {
               y = 5.2F;
               xRot = 0.4F;
            }
            break;
         default:
            if (crouch) {
               y = 12.2F;
               z = 4.0F;
            }
      }

      float posX = x + part[3];
      float posY = part[4] - y;
      float posZ = z;
      Matrix4f m = new Matrix4f()
         .translate(-posX / 16.0F, posY / 16.0F, posZ / 16.0F)
         .translate(armor.pivotX / 16.0F, armor.pivotY / 16.0F, armor.pivotZ / 16.0F);
      if (zRot != 0.0F) {
         m.rotateZ(zRot);
      }

      if (yRot != 0.0F) {
         m.rotateY(-yRot);
      }

      if (xRot != 0.0F) {
         m.rotateX(-xRot);
      }

      return m.translate(-armor.pivotX / 16.0F, -armor.pivotY / 16.0F, -armor.pivotZ / 16.0F);
   }

   private static float @Nullable [] slab(float[] box, Vector3f o, Vector3f d) {
      float[] os = new float[]{o.x, o.y, o.z};
      float[] ds = new float[]{d.x, d.y, d.z};
      float enter = -Float.MAX_VALUE;
      float leave = Float.MAX_VALUE;
      int axisIn = -1;
      int axisOut = -1;
      int farIn = 0;
      int farOut = 0;

      for (int axis = 0; axis < 3; axis++) {
         if (Math.abs(ds[axis]) < 1.0E-7F) {
            if (os[axis] < box[axis] || os[axis] > box[axis + 3]) {
               return null;
            }
         } else {
            float t0 = (box[axis] - os[axis]) / ds[axis];
            float t1 = (box[axis + 3] - os[axis]) / ds[axis];
            boolean forward = ds[axis] > 0.0F;
            float near = forward ? t0 : t1;
            float far = forward ? t1 : t0;
            if (near > enter) {
               enter = near;
               axisIn = axis;
               farIn = forward ? 0 : 1;
            }

            if (far < leave) {
               leave = far;
               axisOut = axis;
               farOut = forward ? 1 : 0;
            }

            if (enter > leave) {
               return null;
            }
         }
      }

      return axisIn >= 0 && axisOut >= 0 ? new float[]{enter, axisIn, farIn, leave, axisOut, farOut} : null;
   }

   private static float @Nullable [] uv(GeoQuad quad, float[] point) {
      float[] p = quad.positions;
      float[] uv = quad.uvs;
      if (p.length >= 12 && uv.length >= 8) {
         float e1x = p[3] - p[0];
         float e1y = p[4] - p[1];
         float e1z = p[5] - p[2];
         float e2x = p[9] - p[0];
         float e2y = p[10] - p[1];
         float e2z = p[11] - p[2];
         float l1 = e1x * e1x + e1y * e1y + e1z * e1z;
         float l2 = e2x * e2x + e2y * e2y + e2z * e2z;
         if (!(l1 < 1.0E-12F) && !(l2 < 1.0E-12F)) {
            float dx = point[0] - p[0];
            float dy = point[1] - p[1];
            float dz = point[2] - p[2];
            float s = clamp01((dx * e1x + dy * e1y + dz * e1z) / l1);
            float t = clamp01((dx * e2x + dy * e2y + dz * e2z) / l2);
            return new float[]{uv[0] + s * (uv[2] - uv[0]) + t * (uv[6] - uv[0]), uv[1] + s * (uv[3] - uv[1]) + t * (uv[7] - uv[1])};
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static float clamp01(float value) {
      return Math.min(0.9999F, Math.max(1.0E-4F, value));
   }

   private static int alpha(NativeImage image, float[] uv) {
      int x = Math.min(image.getWidth() - 1, Math.max(0, (int)Math.floor(uv[0] * image.getWidth())));
      int y = Math.min(image.getHeight() - 1, Math.max(0, (int)Math.floor(uv[1] * image.getHeight())));
      return image.getPixelRGBA(x, y) >>> 24;
   }

   private static float hash(int seed, int x, int y) {
      int h = seed * -1640531535 + x * -2048144789 + y * -1028477387;
      h ^= h >>> 15;
      h *= 739982445;
      h ^= h >>> 12;
      return (h & 16777215) / 1.6777216E7F;
   }

   @Nullable
   private static NativeImage read(ResourceLocation texture) {
      if (texture == null) {
         return null;
      }

      try (InputStream in = Minecraft.getInstance().getResourceManager().open(texture)) {
         return NativeImage.read(in);
      } catch (Exception e) {
         FracturePoint.LOGGER.warn("Could not read {} to find where bullet holes go", texture, e);
         return null;
      }
   }

   private record Cube(float[] box, Matrix4f toCube, GeoQuad[] faces) {
   }

   record Marks(float[][] cells, float[][] dents, float[] impacts, @Nullable ResourceLocation painted) {
      boolean dented() {
         for (float[] d : this.dents) {
            if (d != null && d.length > 0) {
               return true;
            }
         }

         return false;
      }
   }

   private record Strike(int slot, Vector3f point, Vector3f normal, Vector3f dir, HoleMarks.Cube cube, GeoQuad face) {
   }
}

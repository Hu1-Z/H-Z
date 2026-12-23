package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.raiiiden.fracturepoint.gear.GearMenus;
import com.raiiiden.fracturepoint.gear.PatchSlots;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.packengine.client.armor.PackEngineArmorRenderer;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoCube;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoQuad;
import com.raiiiden.packengine.pack.definition.ArmorDefinition.Part;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

public final class PatchPlacement {
   private static final float GAP = 0.001875F;
   private static final float FLAT = 0.0125F;
   public static final float STEP = 0.125F;
   private static final float GRID = 0.0078125F;
   private static final float RIM = 0.003125F;
   private static final int SHRINKS = 8;
   public static final float MIN_SCALE = 0.5F;
   private static final float SEARCH = 8.0F;
   private static final float SEARCH_STEP = 0.25F;
   public static final int FACES = 4;
   private static final int CACHE_LIMIT = 512;
   private static final float MAX_SLOPE = 0.84F;
   private static final int SOLID_ALPHA = 26;
   private static final Matrix4f[] FACE = new Matrix4f[4];
   private static final Matrix4f[] FACE_INVERSE = new Matrix4f[4];
   private static final Vector3f[] OUTWARD = new Vector3f[4];
   private static final Map<List<Object>, PatchPlacement.Body> BODIES;
   private static final Map<List<Object>, PatchPlacement.Slot> SLOTS;
   private static final Map<List<Object>, Optional<PatchPlacement.Alpha>> ALPHAS;
   private static final List<float[]> AROUND;

   private PatchPlacement() {
   }

   public static float snap(float pixels) {
      return Math.round(pixels / 0.125F) * 0.125F;
   }

   public static Map<String, PatchPlacement.Spot> layout(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece, List<ArmorDefinition.PatchSlot> slots, ItemStack gear, @Nullable LivingEntity entity
   ) {
      return layout(piece, slots, gear, entity, null);
   }

   private static Map<String, PatchPlacement.Spot> layout(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      List<ArmorDefinition.PatchSlot> slots,
      ItemStack gear,
      @Nullable LivingEntity entity,
      @Nullable String without
   ) {
      Map<String, ItemStack> patches = new LinkedHashMap<>(PatchSlots.patches(gear));
      if (without != null) {
         patches.remove(without);
      }

      Map<String, PatchPlacement.Spot> out = new LinkedHashMap<>();
      List<PatchPlacement.Placed> placed = new ArrayList<>();

      for (ArmorDefinition.PatchSlot slot : slots) {
         if (patches.containsKey(slot.id())) {
            PatchPlacement.Slot s = slot(piece, slot, entity);
            PatchPlacement.Spot spot = s.place(asked(s, gear), placed);
            if (spot.fits()) {
               placed.add(new PatchPlacement.Placed(s.body, spot));
            }

            out.put(slot.id(), spot);
         }
      }

      for (ArmorDefinition.PatchSlot slot : slots) {
         if (!out.containsKey(slot.id()) && !slot.id().equals(without)) {
            PatchPlacement.Slot s = slot(piece, slot, entity);
            PatchPlacement.Spot spot = s.place(asked(s, gear), placed);
            if (spot.fits()) {
               placed.add(new PatchPlacement.Placed(s.body, spot));
            }

            out.put(slot.id(), spot);
         }
      }

      return out;
   }

   @Nullable
   public static PatchPlacement.Spot tryAt(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      List<ArmorDefinition.PatchSlot> slots,
      ItemStack gear,
      ArmorDefinition.PatchSlot slot,
      int face,
      float x,
      float y,
      @Nullable LivingEntity entity
   ) {
      if (face >= 0 && face < 4 && !(Math.abs(x) > 24.0F) && !(Math.abs(y) > 24.0F)) {
         PatchPlacement.Slot s = slot(piece, slot, entity);
         return s.best(face, snap(x), snap(y), others(piece, slots, gear, slot, entity));
      } else {
         return null;
      }
   }

   public static boolean blocked(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      List<ArmorDefinition.PatchSlot> slots,
      ItemStack gear,
      ArmorDefinition.PatchSlot slot,
      int face,
      float x,
      float y,
      @Nullable LivingEntity entity
   ) {
      if (face >= 0 && face < 4 && !(Math.abs(x) > 24.0F) && !(Math.abs(y) > 24.0F)) {
         PatchPlacement.Slot s = slot(piece, slot, entity);
         PatchPlacement.Spot alone = s.alone(face, snap(x), snap(y));
         return alone != null && s.overlaps(alone, others(piece, slots, gear, slot, entity));
      } else {
         return false;
      }
   }

   @Nullable
   public static PatchPlacement.Spot tryNear(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      List<ArmorDefinition.PatchSlot> slots,
      ItemStack gear,
      ArmorDefinition.PatchSlot slot,
      int face,
      float x,
      float y,
      float radius,
      @Nullable LivingEntity entity
   ) {
      if (face >= 0 && face < 4) {
         PatchPlacement.Slot s = slot(piece, slot, entity);
         List<PatchPlacement.Placed> others = others(piece, slots, gear, slot, entity);
         x = snap(x);
         y = snap(y);
         PatchPlacement.Spot exact = Math.abs(x) <= 24.0F && Math.abs(y) <= 24.0F ? s.best(face, x, y, others) : null;
         if (exact != null) {
            return exact;
         }

         int steps = Math.round(radius / 0.125F);
         PatchPlacement.Spot nearest = null;
         float nearestDistance = Float.MAX_VALUE;

         for (int i = -steps; i <= steps; i++) {
            for (int j = -steps; j <= steps; j++) {
               float d = i * i + j * j;
               if (!(d > steps * steps) && !(d >= nearestDistance)) {
                  float px = x + i * 0.125F;
                  float py = y + j * 0.125F;
                  if (!(Math.abs(px) > 24.0F) && !(Math.abs(py) > 24.0F)) {
                     PatchPlacement.Spot spot = s.best(face, px, py, others);
                     if (spot != null) {
                        nearest = spot;
                        nearestDistance = d;
                     }
                  }
               }
            }
         }

         return nearest;
      } else {
         return null;
      }
   }

   @Nullable
   public static PatchPlacement.Pick pick(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      ArmorDefinition.PatchSlot slot,
      @Nullable LivingEntity entity,
      Vector3f origin,
      Vector3f dir
   ) {
      PatchPlacement.Slot s = slot(piece, slot, entity);
      Matrix4f toBody = new Matrix4f(s.boneFromBody).invert();
      return s.body.pick(toBody.transformPosition(new Vector3f(origin)), toBody.transformDirection(new Vector3f(dir)));
   }

   public static float[] hang(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece, ArmorDefinition.PatchSlot slot, @Nullable LivingEntity entity, PatchPlacement.Spot spot
   ) {
      PatchPlacement.Slot s = slot(piece, slot, entity);
      Matrix4f bodyFromPatch = new Matrix4f(s.boneFromBody).invert().mul(spot.frame());
      Vector3f in = bodyFromPatch.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F)).normalize();
      float overhang = 0.0F;
      float gap = 0.0F;
      int n = 24;

      for (int i = 0; i <= n; i++) {
         for (int j = 0; j <= n; j++) {
            float px = spot.halfWidth() * (2.0F * i / n - 1.0F) * 0.999F;
            float py = spot.halfHeight() * (2.0F * j / n - 1.0F) * 0.999F;
            Vector3f at = bodyFromPatch.transformPosition(new Vector3f(px, py, 0.0F));
            float g = s.body.gap(at, in);
            if (!Float.isNaN(g) && !(g * 16.0F > 0.3F)) {
               gap = Math.max(gap, g * 16.0F);
            } else {
               overhang = Math.max(overhang, Math.min(spot.halfWidth() - Math.abs(px), spot.halfHeight() - Math.abs(py)) * 16.0F);
            }
         }
      }

      return new float[]{overhang, gap};
   }

   public static String surfaceUnder(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece, ArmorDefinition.PatchSlot slot, @Nullable LivingEntity entity, int face, float x, float y
   ) {
      PatchPlacement.Slot s = slot(piece, slot, entity);
      PatchPlacement.Surface surface = s.body.surfaces[face];
      float cx = -x / 16.0F;
      float cy = y / 16.0F;
      int ia = (int)Math.floor((cx - s.halfWidth) / 0.0078125F + 0.001);
      int ib = (int)Math.ceil((cx + s.halfWidth) / 0.0078125F - 0.001);
      int ja = (int)Math.floor((cy - s.halfHeight) / 0.0078125F + 0.001);
      int jb = (int)Math.ceil((cy + s.halfHeight) / 0.0078125F - 0.001);
      StringBuilder out = new StringBuilder("fits=" + (s.fit(face, x, y, 1.0F, List.of()) != null) + " | ");

      for (int j = jb; j >= ja; j--) {
         for (int i = ia; i <= ib; i++) {
            float d = surface.at(i, j);
            out.append(Float.isNaN(d) ? "  ----" : String.format(Locale.ROOT, "%6.2f", d * 16.0F));
         }

         out.append(" | ");
      }

      return out.toString();
   }

   private static List<PatchPlacement.Placed> others(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      List<ArmorDefinition.PatchSlot> slots,
      ItemStack gear,
      ArmorDefinition.PatchSlot slot,
      @Nullable LivingEntity entity
   ) {
      Map<String, ItemStack> patches = PatchSlots.patches(gear);
      Map<String, PatchPlacement.Spot> layout = layout(piece, slots, gear, entity, slot.id());
      List<PatchPlacement.Placed> others = new ArrayList<>();

      for (ArmorDefinition.PatchSlot other : slots) {
         if (!other.id().equals(slot.id()) && patches.containsKey(other.id())) {
            PatchPlacement.Spot spot = layout.get(other.id());
            if (spot != null && spot.fits()) {
               others.add(new PatchPlacement.Placed(slot(piece, other, entity).body, spot));
            }
         }
      }

      return others;
   }

   private static float[] asked(PatchPlacement.Slot s, ItemStack gear) {
      float[] stored = PatchSlots.place(gear, s.slot.id());
      return stored[0] < 0.0F
         ? new float[]{s.homeFace, snap(s.homeX + stored[1]), snap(s.homeY + stored[2])}
         : new float[]{Math.min(3, (int)stored[0]), snap(stored[1]), snap(stored[2])};
   }

   private static PatchPlacement.Slot slot(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece, ArmorDefinition.PatchSlot slot, @Nullable LivingEntity entity
   ) {
      List<com.raiiiden.packengine.pack.definition.ArmorDefinition> worn = new ArrayList<>();
      worn.add(piece);
      if (entity != null) {
         for (ItemStack stack : wornBy(entity)) {
            if (stack.getItem() instanceof PackEngineArmorItem item && !worn.contains(item.definition())) {
               worn.add(item.definition());
            }
         }
      }

      List<Object> wornKey = new ArrayList<>(worn.size() * 2);

      for (com.raiiiden.packengine.pack.definition.ArmorDefinition definition : worn) {
         wornKey.add(GeoAssets.model(definition.model()));
         wornKey.add(definition.renderAs());
      }

      List<Object> key = new ArrayList<>(wornKey);
      key.add(slot);
      PatchPlacement.Slot cached = SLOTS.get(key);
      if (cached != null) {
         return cached;
      }

      PatchPlacement.Slot built = buildSlot(piece, slot, worn, wornKey);
      if (SLOTS.size() > 512) {
         SLOTS.clear();
      }

      SLOTS.put(key, built);
      return built;
   }

   private static List<ItemStack> wornBy(LivingEntity entity) {
      if (entity instanceof Player player) {
         return GearMenus.worn(player);
      } else {
         List<ItemStack> out = new ArrayList<>();
         entity.getArmorSlots().forEach(stack -> {
            if (!stack.isEmpty()) {
               out.add(stack);
            }
         });
         return out;
      }
   }

   private static PatchPlacement.Slot buildSlot(
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      ArmorDefinition.PatchSlot slot,
      List<com.raiiiden.packengine.pack.definition.ArmorDefinition> worn,
      List<Object> wornKey
   ) {
      GeoModel own = GeoAssets.model(piece.model());
      int slotBone = own == null ? -1 : own.boneIndex(slot.bone());
      int armorBone = slotBone;

      while (armorBone >= 0 && !isArmorBone(own.bone(armorBone).name)) {
         armorBone = own.bone(armorBone).parent;
      }

      if (armorBone < 0) {
         PatchPlacement.Body empty = new PatchPlacement.Body("");
         empty.survey();
         return new PatchPlacement.Slot(slot, empty, 0, 0.0F, 0.0F, new Matrix4f());
      } else {
         String armorName = own.bone(armorBone).name;
         PatchPlacement.Body body = body(armorName, worn, wornKey, piece, own);
         GeoBone bone = own.bone(slotBone);
         Matrix4f bodyFromBone = chain(own, armorBone, slotBone).translate(bone.pivotX / 16.0F, bone.pivotY / 16.0F, bone.pivotZ / 16.0F);
         float[] offset = slot.offset();
         Vector3f origin = bodyFromBone.transformPosition(new Vector3f(-offset[0] / 16.0F, offset[1] / 16.0F, offset[2] / 16.0F));
         int homeFace = Math.floorMod(Math.round(slot.rotation()[1] / 90.0F), 4);
         Vector3f home = FACE_INVERSE[homeFace].transformPosition(origin);
         return new PatchPlacement.Slot(slot, body, homeFace, snap(-home.x * 16.0F), snap(home.y * 16.0F), new Matrix4f(bodyFromBone).invert());
      }
   }

   private static PatchPlacement.Body body(
      String armorName,
      List<com.raiiiden.packengine.pack.definition.ArmorDefinition> worn,
      List<Object> wornKey,
      com.raiiiden.packengine.pack.definition.ArmorDefinition piece,
      GeoModel own
   ) {
      List<Object> key = new ArrayList<>(wornKey);
      key.add(armorName);
      PatchPlacement.Body cached = BODIES.get(key);
      if (cached != null) {
         return cached;
      }

      PatchPlacement.Body body = new PatchPlacement.Body(armorName);

      for (com.raiiiden.packengine.pack.definition.ArmorDefinition definition : worn) {
         if (shows(definition.renderAs(), armorName)) {
            GeoModel model = definition == piece ? own : GeoAssets.model(definition.model());
            if (model != null) {
               int root = model.boneIndex(armorName);
               if (root >= 0) {
                  Set<String> hidden = new HashSet<>(definition.hiddenBones());
                  collect(model, root, root, new Matrix4f(), hidden, alpha(model, definition.texture()), body);
               }
            }
         }
      }

      body.survey();
      if (BODIES.size() > 512) {
         BODIES.clear();
      }

      BODIES.put(key, body);
      return body;
   }

   static boolean isArmorBone(String name) {
      for (String armor : PackEngineArmorRenderer.ARMOR_BONES) {
         if (armor.equals(name)) {
            return true;
         }
      }

      return false;
   }

   static boolean shows(Part part, String armorBone) {
      return switch (part) {
         case HEAD -> armorBone.equals("armorHead");
         case CHEST -> armorBone.equals("armorBody") || armorBone.equals("armorRightArm") || armorBone.equals("armorLeftArm");
         case LEGS -> armorBone.equals("armorRightLeg") || armorBone.equals("armorLeftLeg");
         case FEET -> armorBone.equals("armorRightBoot") || armorBone.equals("armorLeftBoot");
         case BODY -> !armorBone.equals("armorHead");
         default -> throw new MatchException(null, null);
      };
   }

   static Matrix4f chain(GeoModel model, int armorBone, int bone) {
      List<GeoBone> path = new ArrayList<>();
      int i = bone;

      while (i >= 0 && i != armorBone) {
         path.add(model.bone(i));
         i = model.bone(i).parent;
      }

      Matrix4f out = new Matrix4f();

      for (int ix = path.size() - 1; ix >= 0; ix--) {
         restBone(out, path.get(ix));
      }

      return out;
   }

   static void restBone(Matrix4f matrix, GeoBone bone) {
      matrix.translate(bone.pivotX / 16.0F, bone.pivotY / 16.0F, bone.pivotZ / 16.0F);
      if (bone.rotZ != 0.0F) {
         matrix.rotateZ(bone.rotZ);
      }

      if (bone.rotY != 0.0F) {
         matrix.rotateY(bone.rotY);
      }

      if (bone.rotX != 0.0F) {
         matrix.rotateX(bone.rotX);
      }

      matrix.translate(-bone.pivotX / 16.0F, -bone.pivotY / 16.0F, -bone.pivotZ / 16.0F);
   }

   private static void collect(
      GeoModel model, int armorBone, int index, Matrix4f parent, Set<String> hidden, @Nullable PatchPlacement.Alpha alpha, PatchPlacement.Body body
   ) {
      GeoBone bone = model.bone(index);
      if (!hidden.contains(bone.name)) {
         Matrix4f here = new Matrix4f(parent);
         if (index != armorBone) {
            restBone(here, bone);
         }

         if (!bone.neverRender) {
            for (GeoCube cube : bone.cubes) {
               float[] box = bounds(cube);
               if (box != null) {
                  Matrix4f toBody = new Matrix4f(here).translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F);
                  if (cube.rotZ != 0.0F) {
                     toBody.rotateZ(cube.rotZ);
                  }

                  if (cube.rotY != 0.0F) {
                     toBody.rotateY(cube.rotY);
                  }

                  if (cube.rotX != 0.0F) {
                     toBody.rotateX(cube.rotX);
                  }

                  toBody.translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);
                  body.add(toBody, box, cube, alpha);
               }
            }
         }

         for (int i = 0; i < bone.childCount(); i++) {
            collect(model, armorBone, bone.child(i), here, hidden, alpha, body);
         }
      }
   }

   static float @Nullable [] bounds(GeoCube cube) {
      float[] box = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
      boolean any = false;

      for (GeoQuad quad : cube.quads) {
         if (quad != null) {
            for (int v = 0; v + 2 < quad.positions.length; v += 3) {
               for (int axis = 0; axis < 3; axis++) {
                  box[axis] = Math.min(box[axis], quad.positions[v + axis]);
                  box[axis + 3] = Math.max(box[axis + 3], quad.positions[v + axis]);
               }

               any = true;
            }
         }
      }

      if (!any) {
         return null;
      }

      for (int axis = 0; axis < 3; axis++) {
         if (box[axis + 3] - box[axis] < 1.25E-4F) {
            box[axis] -= 6.25E-5F;
            box[axis + 3] = box[axis + 3] + 6.25E-5F;
         }
      }

      return box;
   }

   private static float enter(float[] line, float[] box, float x, float y, float[] hit) {
      float enter = -Float.MAX_VALUE;
      float leave = Float.MAX_VALUE;
      int across = -1;
      int far = 0;

      for (int axis = 0; axis < 3; axis++) {
         float o = line[axis] + x * line[3 + axis] + y * line[6 + axis];
         float d = line[9 + axis];
         float min = box[axis];
         float max = box[axis + 3];
         if (Math.abs(d) < 1.0E-6F) {
            if (o < min - 1.0E-5F || o > max + 1.0E-5F) {
               return Float.NaN;
            }
         } else {
            float t0 = (min - o) / d;
            float t1 = (max - o) / d;
            if (t0 > t1) {
               float swap = t0;
               t0 = t1;
               t1 = swap;
            }

            if (t0 > enter) {
               enter = t0;
               across = axis;
               far = d < 0.0F ? 1 : 0;
            }

            leave = Math.min(leave, t1);
            if (enter > leave) {
               return Float.NaN;
            }
         }
      }

      if (across < 0) {
         return Float.NaN;
      }

      hit[0] = enter;
      hit[1] = across;
      hit[2] = far;

      for (int axis = 0; axis < 3; axis++) {
         hit[3 + axis] = line[axis] + x * line[3 + axis] + y * line[6 + axis] + enter * line[9 + axis];
      }

      return enter;
   }

   static GeoQuad[] faces(GeoCube cube, float[] box) {
      GeoQuad[] out = new GeoQuad[6];
      float[] best = new float[6];
      Arrays.fill(best, Float.MAX_VALUE);

      for (GeoQuad quad : cube.quads) {
         if (quad != null && quad.positions.length >= 12) {
            for (int axis = 0; axis < 3; axis++) {
               float lo = Float.MAX_VALUE;
               float hi = -Float.MAX_VALUE;

               for (int v = 0; v < 4; v++) {
                  lo = Math.min(lo, quad.positions[v * 3 + axis]);
                  hi = Math.max(hi, quad.positions[v * 3 + axis]);
               }

               if (!(hi - lo > 1.0E-5F)) {
                  for (int far = 0; far < 2; far++) {
                     float off = Math.abs(lo - box[axis + far * 3]);
                     if (off < 1.875E-4F && off < best[axis * 2 + far]) {
                        best[axis * 2 + far] = off;
                        out[axis * 2 + far] = quad;
                     }
                  }
               }
            }
         }
      }

      return out;
   }

   @Nullable
   private static PatchPlacement.Alpha alpha(GeoModel model, ResourceLocation texture) {
      if (texture == null) {
         return null;
      }

      List<Object> key = List.of(model, texture);
      if (ALPHAS.size() > 512 && !ALPHAS.containsKey(key)) {
         ALPHAS.clear();
      }

      return ALPHAS.computeIfAbsent(key, k -> {
         try (InputStream in = Minecraft.getInstance().getResourceManager().open(texture)) {
            NativeImage image = NativeImage.read(in);

            Optional var14;
            try {
               int width = image.getWidth();
               int height = image.getHeight();
               byte[] alpha = new byte[width * height];

               for (int y = 0; y < height; y++) {
                  for (int x = 0; x < width; x++) {
                     alpha[y * width + x] = (byte)(image.getPixelRGBA(x, y) >>> 24);
                  }
               }

               var14 = Optional.of(new PatchPlacement.Alpha(width, height, alpha));
            } catch (Throwable var11) {
               if (image != null) {
                  try {
                     image.close();
                  } catch (Throwable var10) {
                     var11.addSuppressed(var10);
                  }
               }

               throw var11;
            }

            if (image != null) {
               image.close();
            }

            return var14;
         } catch (Exception e) {
            return Optional.empty();
         }
      }).orElse(null);
   }

   static {
      for (int f = 0; f < 4; f++) {
         FACE[f] = new Matrix4f().rotateY((float)Math.toRadians(-90 * f));
         FACE_INVERSE[f] = new Matrix4f(FACE[f]).invert();
         OUTWARD[f] = FACE[f].transformDirection(new Vector3f(0.0F, 0.0F, -1.0F)).normalize();
      }

      BODIES = new ConcurrentHashMap<>();
      SLOTS = new ConcurrentHashMap<>();
      ALPHAS = new ConcurrentHashMap<>();
      AROUND = new ArrayList<>();
      int steps = Math.round(32.0F);

      for (int i = -steps; i <= steps; i++) {
         for (int j = -steps; j <= steps; j++) {
            if (i * i + j * j <= steps * steps) {
               AROUND.add(new float[]{i * 0.25F, j * 0.25F});
            }
         }
      }

      AROUND.sort(Comparator.comparingDouble(step -> step[0] * step[0] + step[1] * step[1]));
   }

   private record Alpha(int width, int height, byte[] alpha) {
      boolean solid(GeoQuad quad, float x, float y, float z) {
         float[] p = quad.positions;
         float[] uv = quad.uvs;
         float e1x = p[3] - p[0];
         float e1y = p[4] - p[1];
         float e1z = p[5] - p[2];
         float e2x = p[9] - p[0];
         float e2y = p[10] - p[1];
         float e2z = p[11] - p[2];
         float l1 = e1x * e1x + e1y * e1y + e1z * e1z;
         float l2 = e2x * e2x + e2y * e2y + e2z * e2z;
         if (!(l1 < 1.0E-12F) && !(l2 < 1.0E-12F)) {
            float dx = x - p[0];
            float dy = y - p[1];
            float dz = z - p[2];
            float s = clamp01((dx * e1x + dy * e1y + dz * e1z) / l1);
            float t = clamp01((dx * e2x + dy * e2y + dz * e2z) / l2);
            float u = uv[0] + s * (uv[2] - uv[0]) + t * (uv[6] - uv[0]);
            float v = uv[1] + s * (uv[3] - uv[1]) + t * (uv[7] - uv[1]);
            if (!(Math.abs(uv[2] - uv[0]) + Math.abs(uv[3] - uv[1]) < 1.0E-7F) && !(Math.abs(uv[6] - uv[0]) + Math.abs(uv[7] - uv[1]) < 1.0E-7F)) {
               int tx = Math.min(this.width - 1, Math.max(0, (int)Math.floor(u * this.width)));
               int ty = Math.min(this.height - 1, Math.max(0, (int)Math.floor(v * this.height)));
               return (this.alpha[ty * this.width + tx] & 255) > 26;
            } else {
               return false;
            }
         } else {
            return false;
         }
      }

      private static float clamp01(float value) {
         return Math.min(0.9999F, Math.max(1.0E-4F, value));
      }
   }

   private static final class Body {
      final String armorBone;
      final List<float[]> boxes = new ArrayList<>();
      final List<Matrix4f> toCube = new ArrayList<>();
      final List<Matrix4f> fromCube = new ArrayList<>();
      final List<GeoQuad[]> faces = new ArrayList<>();
      final List<PatchPlacement.@Nullable Alpha> alphas = new ArrayList<>();
      final PatchPlacement.Surface[] surfaces = new PatchPlacement.Surface[4];
      final List<float[]>[] lines = new List[4];

      Body(String armorBone) {
         this.armorBone = armorBone;
      }

      void add(Matrix4f cubeToBody, float[] box, GeoCube cube, @Nullable PatchPlacement.Alpha alpha) {
         this.boxes.add(box);
         this.fromCube.add(new Matrix4f(cubeToBody));
         this.toCube.add(new Matrix4f(cubeToBody).invert());
         this.faces.add(PatchPlacement.faces(cube, box));
         this.alphas.add(alpha);
      }

      boolean solid(int cube, int axis, int far, float x, float y, float z) {
         GeoQuad quad = this.faces.get(cube)[axis * 2 + far];
         if (quad == null) {
            return false;
         }

         PatchPlacement.Alpha alpha = this.alphas.get(cube);
         return alpha == null || alpha.solid(quad, x, y, z);
      }

      void survey() {
         for (int f = 0; f < 4; f++) {
            this.surfaces[f] = this.survey(f);
         }
      }

      private PatchPlacement.Surface survey(int face) {
         float minX = Float.MAX_VALUE;
         float minY = Float.MAX_VALUE;
         float maxX = -Float.MAX_VALUE;
         float maxY = -Float.MAX_VALUE;
         List<float[]> reach = new ArrayList<>(this.boxes.size());
         List<float[]> lines = new ArrayList<>(this.boxes.size());
         this.lines[face] = lines;

         for (int b = 0; b < this.boxes.size(); b++) {
            Matrix4f cubeFromSide = new Matrix4f((Matrix4fc)this.toCube.get(b)).mul(PatchPlacement.FACE[face]);
            Matrix4f sideFromCube = new Matrix4f(cubeFromSide).invert();
            float[] box = this.boxes.get(b);
            float[] r = new float[]{Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};

            for (int corner = 0; corner < 8; corner++) {
               Vector3f p = sideFromCube.transformPosition(
                  new Vector3f(box[(corner & 1) == 0 ? 0 : 3], box[(corner & 2) == 0 ? 1 : 4], box[(corner & 4) == 0 ? 2 : 5])
               );
               r[0] = Math.min(r[0], p.x);
               r[1] = Math.min(r[1], p.y);
               r[2] = Math.max(r[2], p.x);
               r[3] = Math.max(r[3], p.y);
            }

            reach.add(r);
            Vector3f o = cubeFromSide.transformPosition(new Vector3f());
            Vector3f ax = cubeFromSide.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F));
            Vector3f ay = cubeFromSide.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F));
            Vector3f dir = cubeFromSide.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
            lines.add(new float[]{o.x, o.y, o.z, ax.x, ax.y, ax.z, ay.x, ay.y, ay.z, dir.x, dir.y, dir.z});
            minX = Math.min(minX, r[0]);
            minY = Math.min(minY, r[1]);
            maxX = Math.max(maxX, r[2]);
            maxY = Math.max(maxY, r[3]);
         }

         if (this.boxes.isEmpty()) {
            return new PatchPlacement.Surface(0, 0, 0, 0);
         }

         int i0 = (int)Math.floor(minX / 0.0078125F) - 1;
         int j0 = (int)Math.floor(minY / 0.0078125F) - 1;
         int i1 = (int)Math.ceil(maxX / 0.0078125F) + 1;
         int j1 = (int)Math.ceil(maxY / 0.0078125F) + 1;
         PatchPlacement.Surface surface = new PatchPlacement.Surface(i0, j0, i1 - i0 + 1, j1 - j0 + 1);

         for (int b = 0; b < this.boxes.size(); b++) {
            float[] r = reach.get(b);
            float[] line = lines.get(b);
            float[] box = this.boxes.get(b);
            int ia = (int)Math.ceil(r[0] / 0.0078125F - 0.001);
            int ib = (int)Math.floor(r[2] / 0.0078125F + 0.001);
            int ja = (int)Math.ceil(r[1] / 0.0078125F - 0.001);
            int jb = (int)Math.floor(r[3] / 0.0078125F + 0.001);
            float[] hit = new float[6];

            for (int i = ia; i <= ib; i++) {
               for (int j = ja; j <= jb; j++) {
                  float enter = PatchPlacement.enter(line, box, i * 0.0078125F, j * 0.0078125F, hit);
                  if (!Float.isNaN(enter) && this.solid(b, (int)hit[1], (int)hit[2], hit[3], hit[4], hit[5])) {
                     int index = (i - i0) * surface.rows + (j - j0);
                     float now = surface.depth[index];
                     if (Float.isNaN(now) || enter < now) {
                        surface.depth[index] = enter;
                     }
                  }
               }
            }
         }

         return surface;
      }

      float gap(Vector3f origin, Vector3f dir) {
         float nearest = Float.NaN;

         for (int b = 0; b < this.boxes.size(); b++) {
            Matrix4f m = this.toCube.get(b);
            Vector3f o = m.transformPosition(new Vector3f(origin));
            Vector3f d = m.transformDirection(new Vector3f(dir));
            float[] box = this.boxes.get(b);
            float enter = -Float.MAX_VALUE;
            float leave = Float.MAX_VALUE;
            int axisIn = -1;
            float signIn = 0.0F;
            boolean miss = false;
            float[] os = new float[]{o.x, o.y, o.z};
            float[] ds = new float[]{d.x, d.y, d.z};

            for (int axis = 0; axis < 3 && !miss; axis++) {
               if (Math.abs(ds[axis]) < 1.0E-7F) {
                  if (os[axis] < box[axis] || os[axis] > box[axis + 3]) {
                     miss = true;
                  }
               } else {
                  float t0 = (box[axis] - os[axis]) / ds[axis];
                  float t1 = (box[axis + 3] - os[axis]) / ds[axis];
                  float near = Math.min(t0, t1);
                  float far = Math.max(t0, t1);
                  if (near > enter) {
                     enter = near;
                     axisIn = axis;
                     signIn = ds[axis] > 0.0F ? -1.0F : 1.0F;
                  }

                  leave = Math.min(leave, far);
                  if (enter > leave) {
                     miss = true;
                  }
               }
            }

            if (!miss
               && axisIn >= 0
               && !(enter < -0.003125F)
               && (Float.isNaN(nearest) || !(enter >= nearest))
               && this.solid(b, axisIn, signIn > 0.0F ? 1 : 0, os[0] + ds[0] * enter, os[1] + ds[1] * enter, os[2] + ds[2] * enter)) {
               nearest = enter;
            }
         }

         return nearest;
      }

      float depthAt(int face, float x, float y) {
         List<float[]> faceLines = this.lines[face];
         if (faceLines == null) {
            return Float.NaN;
         }

         float[] hit = new float[6];
         float nearest = Float.NaN;

         for (int b = 0; b < this.boxes.size(); b++) {
            float enter = PatchPlacement.enter(faceLines.get(b), this.boxes.get(b), x, y, hit);
            if (!Float.isNaN(enter) && (Float.isNaN(nearest) || !(enter >= nearest)) && this.solid(b, (int)hit[1], (int)hit[2], hit[3], hit[4], hit[5])) {
               nearest = enter;
            }
         }

         return nearest;
      }

      @Nullable
      PatchPlacement.Pick pick(Vector3f origin, Vector3f dir) {
         float nearest = Float.MAX_VALUE;
         Vector3f normal = null;

         for (int b = 0; b < this.boxes.size(); b++) {
            Matrix4f m = this.toCube.get(b);
            Vector3f o = m.transformPosition(new Vector3f(origin));
            Vector3f d = m.transformDirection(new Vector3f(dir));
            float[] box = this.boxes.get(b);
            float enter = -Float.MAX_VALUE;
            float leave = Float.MAX_VALUE;
            int axisIn = -1;
            float signIn = 0.0F;
            boolean miss = false;
            float[] os = new float[]{o.x, o.y, o.z};
            float[] ds = new float[]{d.x, d.y, d.z};

            for (int axis = 0; axis < 3 && !miss; axis++) {
               if (Math.abs(ds[axis]) < 1.0E-7F) {
                  if (os[axis] < box[axis] || os[axis] > box[axis + 3]) {
                     miss = true;
                  }
               } else {
                  float t0 = (box[axis] - os[axis]) / ds[axis];
                  float t1 = (box[axis + 3] - os[axis]) / ds[axis];
                  float near = Math.min(t0, t1);
                  float far = Math.max(t0, t1);
                  if (near > enter) {
                     enter = near;
                     axisIn = axis;
                     signIn = ds[axis] > 0.0F ? -1.0F : 1.0F;
                  }

                  leave = Math.min(leave, far);
                  if (enter > leave) {
                     miss = true;
                  }
               }
            }

            if (!miss
               && axisIn >= 0
               && !(enter >= nearest)
               && this.solid(b, axisIn, signIn > 0.0F ? 1 : 0, os[0] + ds[0] * enter, os[1] + ds[1] * enter, os[2] + ds[2] * enter)) {
               nearest = enter;
               Vector3f n = new Vector3f(axisIn == 0 ? signIn : 0.0F, axisIn == 1 ? signIn : 0.0F, axisIn == 2 ? signIn : 0.0F);
               normal = this.fromCube.get(b).transformDirection(n);
            }
         }

         if (normal != null && !(normal.lengthSquared() < 1.0E-12F)) {
            normal.normalize();
            Vector3f towardViewer = new Vector3f(dir).negate().normalize();
            int face = 0;
            float best = -Float.MAX_VALUE;

            for (int f = 0; f < 4; f++) {
               float dot = normal.dot(PatchPlacement.OUTWARD[f]);
               if (dot > best) {
                  best = dot;
                  face = f;
               }
            }

            if (best < 0.5F) {
               best = -Float.MAX_VALUE;

               for (int f = 0; f < 4; f++) {
                  float dot = towardViewer.dot(PatchPlacement.OUTWARD[f]);
                  if (dot > best) {
                     best = dot;
                     face = f;
                  }
               }
            }

            Vector3f hit = new Vector3f(dir).mul(nearest).add(origin);
            Vector3f onSide = PatchPlacement.FACE_INVERSE[face].transformPosition(hit);
            return new PatchPlacement.Pick(face, -onSide.x * 16.0F, onSide.y * 16.0F);
         } else {
            return null;
         }
      }
   }

   public record Pick(int face, float x, float y) {
   }

   private record Placed(PatchPlacement.Body body, PatchPlacement.Spot spot) {
   }

   private static final class Slot {
      final ArmorDefinition.PatchSlot slot;
      final PatchPlacement.Body body;
      final float halfWidth;
      final float halfHeight;
      final int homeFace;
      final float homeX;
      final float homeY;
      final Matrix4f boneFromBody;
      final Map<List<Object>, PatchPlacement.Spot> placed = new ConcurrentHashMap<>();
      final Map<List<Object>, Optional<PatchPlacement.Spot>> sized = new ConcurrentHashMap<>();

      Slot(ArmorDefinition.PatchSlot slot, PatchPlacement.Body body, int homeFace, float homeX, float homeY, Matrix4f boneFromBody) {
         this.slot = slot;
         this.body = body;
         this.halfWidth = slot.width() / 32.0F;
         this.halfHeight = slot.height() / 32.0F;
         this.homeFace = homeFace;
         this.homeX = homeX;
         this.homeY = homeY;
         this.boneFromBody = boneFromBody;
      }

      PatchPlacement.Spot spot(int face, float x, float y, float depth, float scale, boolean fits) {
         return this.spot(face, x, y, depth, 0.0F, 0.0F, scale, fits);
      }

      PatchPlacement.Spot spot(int face, float x, float y, float depth, float slopeX, float slopeY, float scale, boolean fits) {
         Matrix4f frame = new Matrix4f(this.boneFromBody).mul(PatchPlacement.FACE[face]).translate(-x / 16.0F, y / 16.0F, depth);
         if (slopeX != 0.0F || slopeY != 0.0F) {
            Vector3f across = new Vector3f(1.0F, 0.0F, slopeX).normalize();
            Vector3f in = new Vector3f(-slopeX, -slopeY, 1.0F).normalize();
            Vector3f up = new Vector3f(in).cross(across).normalize();
            frame.mul(new Matrix4f(across.x, across.y, across.z, 0.0F, up.x, up.y, up.z, 0.0F, in.x, in.y, in.z, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F));
         }

         return new PatchPlacement.Spot(face, x, y, depth, scale, fits, frame, this.halfWidth * scale, this.halfHeight * scale);
      }

      @Nullable
      PatchPlacement.Spot at(int face, float x, float y, float scale, List<PatchPlacement.Placed> others) {
         float[] fit = this.fit(face, x, y, scale, others);
         return fit == null ? null : this.spot(face, x, y, fit[0], fit[1], fit[2], scale, true);
      }

      float @Nullable [] fit(int face, float x, float y, float scale, List<PatchPlacement.Placed> others) {
         PatchPlacement.Surface surface = this.body.surfaces[face];
         float cx = -x / 16.0F;
         float cy = y / 16.0F;
         float hw = this.halfWidth * scale;
         float hh = this.halfHeight * scale;

         for (PatchPlacement.Placed other : others) {
            PatchPlacement.Spot o = other.spot;
            if (other.body == this.body
               && o.face() == face
               && Math.abs(-o.x() / 16.0F - cx) < o.halfWidth() + hw - 1.0E-5F
               && Math.abs(o.y() / 16.0F - cy) < o.halfHeight() + hh - 1.0E-5F) {
               return null;
            }
         }

         int ia = (int)Math.ceil((cx - hw + 0.003125F) / 0.0078125F - 0.001);
         int ib = (int)Math.floor((cx + hw - 0.003125F) / 0.0078125F + 0.001);
         int ja = (int)Math.ceil((cy - hh + 0.003125F) / 0.0078125F - 0.001);
         int jb = (int)Math.floor((cy + hh - 0.003125F) / 0.0078125F + 0.001);
         if (ib >= ia && jb >= ja) {
            int columns = ib - ia + 1;
            int rows = jb - ja + 1;
            float[] depth = new float[columns * rows];
            double n = 0.0;
            double sx = 0.0;
            double sy = 0.0;
            double sz = 0.0;
            double sxx = 0.0;
            double sxy = 0.0;
            double syy = 0.0;
            double sxz = 0.0;
            double syz = 0.0;

            for (int i = 0; i < columns; i++) {
               for (int j = 0; j < rows; j++) {
                  float d = surface.at(ia + i, ja + j);
                  if (Float.isNaN(d)) {
                     return null;
                  }

                  depth[i * rows + j] = d;
                  double px = (ia + i) * 0.0078125F - cx;
                  double py = (ja + j) * 0.0078125F - cy;
                  n++;
                  sx += px;
                  sy += py;
                  sz += d;
                  sxx += px * px;
                  sxy += px * py;
                  syy += py * py;
                  sxz += px * d;
                  syz += py * d;
               }
            }

            double det = n * (sxx * syy - sxy * sxy) - sx * (sx * syy - sxy * sy) + sy * (sx * sxy - sxx * sy);
            float slopeY;
            float a;
            float slopeX;
            if (columns >= 2 && rows >= 2 && !(Math.abs(det) < 1.0E-30)) {
               a = (float)((sz * (sxx * syy - sxy * sxy) - sx * (sxz * syy - sxy * syz) + sy * (sxz * sxy - sxx * syz)) / det);
               slopeX = (float)((n * (sxz * syy - syz * sxy) - sz * (sx * syy - sxy * sy) + sy * (sx * syz - sxz * sy)) / det);
               slopeY = (float)((n * (sxx * syz - sxy * sxz) - sx * (sx * syz - sxz * sy) + sz * (sx * sxy - sxx * sy)) / det);
            } else {
               a = (float)(sz / n);
               slopeX = 0.0F;
               slopeY = 0.0F;
            }

            if (Math.abs(slopeX) < 0.001F) {
               slopeX = 0.0F;
            }

            if (Math.abs(slopeY) < 0.001F) {
               slopeY = 0.0F;
            }

            if (slopeX * slopeX + slopeY * slopeY > 0.70559996F) {
               return null;
            }

            float outermost = Float.MAX_VALUE;
            float innermost = -Float.MAX_VALUE;
            float stepX = slopeX * 0.0078125F;
            float stepY = slopeY * 0.0078125F;

            for (int i = 0; i < columns; i++) {
               for (int j = 0; j < rows; j++) {
                  float d = depth[i * rows + j];
                  float r = d - (a + slopeX * ((ia + i) * 0.0078125F - cx) + slopeY * ((ja + j) * 0.0078125F - cy));
                  if (r < outermost) {
                     outermost = r;
                  }

                  if (r > innermost) {
                     innermost = r;
                  }

                  if (innermost - outermost > 0.0125F) {
                     return null;
                  }

                  if (i > 0 && Math.abs(d - depth[(i - 1) * rows + j] - stepX) > 0.0125F) {
                     return null;
                  }

                  if (j > 0 && Math.abs(d - depth[i * rows + j - 1] - stepY) > 0.0125F) {
                     return null;
                  }
               }
            }

            float left = cx - hw + 0.003125F;
            float right = cx + hw - 0.003125F;
            float bottom = cy - hh + 0.003125F;
            float top = cy + hh - 0.003125F;
            int alongX = Math.max(2, (int)Math.ceil((right - left) / 0.0078125F) + 1);
            int alongY = Math.max(2, (int)Math.ceil((top - bottom) / 0.0078125F) + 1);

            for (int k = 0; k < alongX + alongY; k++) {
               boolean horizontal = k < alongX;
               float t = horizontal ? (float)k / (alongX - 1) : (float)(k - alongX) / (alongY - 1);

               for (int side = 0; side < 2; side++) {
                  float px = horizontal ? left + (right - left) * t : (side == 0 ? left : right);
                  float py = horizontal ? (side == 0 ? bottom : top) : bottom + (top - bottom) * t;
                  float d = this.body.depthAt(face, px, py);
                  if (Float.isNaN(d)) {
                     return null;
                  }

                  float r = d - (a + slopeX * (px - cx) + slopeY * (py - cy));
                  if (r < outermost) {
                     outermost = r;
                  }

                  if (r > innermost) {
                     innermost = r;
                  }

                  if (innermost - outermost > 0.0125F) {
                     return null;
                  }
               }
            }

            return new float[]{a + outermost - 0.001875F, slopeX, slopeY};
         } else {
            return null;
         }
      }

      @Nullable
      PatchPlacement.Spot best(int face, float x, float y, List<PatchPlacement.Placed> others) {
         PatchPlacement.Spot alone = this.alone(face, x, y);
         return alone != null && !this.overlaps(alone, others) ? alone : null;
      }

      @Nullable
      PatchPlacement.Spot alone(int face, float x, float y) {
         List<Object> key = List.of(face, x, y);
         Optional<PatchPlacement.Spot> cached = this.sized.get(key);
         if (cached != null) {
            return cached.orElse(null);
         }

         PatchPlacement.Spot found = null;

         for (int shrink = 0; shrink <= 8 && found == null; shrink++) {
            found = this.at(face, x, y, 1.0F - shrink / 16.0F, List.of());
         }

         if (this.sized.size() > 8192) {
            this.sized.clear();
         }

         this.sized.put(key, Optional.ofNullable(found));
         return found;
      }

      boolean overlaps(PatchPlacement.Spot spot, List<PatchPlacement.Placed> others) {
         float cx = -spot.x() / 16.0F;
         float cy = spot.y() / 16.0F;

         for (PatchPlacement.Placed other : others) {
            PatchPlacement.Spot o = other.spot;
            if (other.body == this.body
               && o.face() == spot.face()
               && Math.abs(-o.x() / 16.0F - cx) < o.halfWidth() + spot.halfWidth() - 1.0E-5F
               && Math.abs(o.y() / 16.0F - cy) < o.halfHeight() + spot.halfHeight() - 1.0E-5F) {
               return true;
            }
         }

         return false;
      }

      PatchPlacement.Spot place(float[] asked, List<PatchPlacement.Placed> others) {
         List<Object> key = new ArrayList<>(3 + others.size() * 6);
         key.add(asked[0]);
         key.add(asked[1]);
         key.add(asked[2]);

         for (PatchPlacement.Placed other : others) {
            key.add(other.body);
            key.add(other.spot.face());
            key.add(other.spot.x());
            key.add(other.spot.y());
            key.add(other.spot.halfWidth());
            key.add(other.spot.halfHeight());
         }

         PatchPlacement.Spot cached = this.placed.get(key);
         if (cached != null) {
            return cached;
         }

         PatchPlacement.Spot spot = this.search((int)asked[0], asked[1], asked[2], others);
         if (this.placed.size() > 512) {
            this.placed.clear();
         }

         this.placed.put(key, spot);
         return spot;
      }

      private PatchPlacement.Spot search(int face, float x, float y, List<PatchPlacement.Placed> others) {
         PatchPlacement.Spot exact = this.best(face, x, y, others);
         if (exact != null) {
            return exact;
         }

         PatchPlacement.Spot near = this.nearest(face, x, y, others);
         if (near != null) {
            return near;
         }

         for (int turn = 1; turn < 4; turn++) {
            PatchPlacement.Spot other = this.nearest((face + turn) % 4, 0.0F, y, others);
            if (other != null) {
               return other;
            }
         }

         PatchPlacement.Surface surface = this.body.surfaces[face];
         float under = surface.at(Math.round(-x / 16.0F / 0.0078125F), Math.round(y / 16.0F / 0.0078125F));
         return this.spot(face, x, y, Float.isNaN(under) ? -0.001875F : under - 0.001875F, 1.0F, false);
      }

      @Nullable
      private PatchPlacement.Spot nearest(int face, float x, float y, List<PatchPlacement.Placed> others) {
         for (float[] step : PatchPlacement.AROUND) {
            float px = x + step[0];
            float py = y + step[1];
            if (!(Math.abs(px) > 24.0F) && !(Math.abs(py) > 24.0F)) {
               PatchPlacement.Spot spot = this.best(face, px, py, others);
               if (spot != null && spot.scale() >= 1.0F) {
                  return spot;
               }
            }
         }

         for (float[] step : PatchPlacement.AROUND) {
            float px = x + step[0];
            float py = y + step[1];
            if (!(Math.abs(px) > 24.0F) && !(Math.abs(py) > 24.0F)) {
               PatchPlacement.Spot spot = this.best(face, px, py, others);
               if (spot != null) {
                  return spot;
               }
            }
         }

         return null;
      }
   }

   public record Spot(int face, float x, float y, float depth, float scale, boolean fits, Matrix4f frame, float halfWidth, float halfHeight) {
   }

   private static final class Surface {
      final int i0;
      final int j0;
      final int columns;
      final int rows;
      final float[] depth;

      Surface(int i0, int j0, int columns, int rows) {
         this.i0 = i0;
         this.j0 = j0;
         this.columns = Math.max(0, columns);
         this.rows = Math.max(0, rows);
         this.depth = new float[this.columns * this.rows];
         Arrays.fill(this.depth, Float.NaN);
      }

      float at(int i, int j) {
         i -= this.i0;
         j -= this.j0;
         return i >= 0 && j >= 0 && i < this.columns && j < this.rows ? this.depth[i * this.rows + j] : Float.NaN;
      }
   }
}

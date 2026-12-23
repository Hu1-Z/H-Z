package com.raiiiden.fracturepoint.client.gui;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.fracturepoint.client.render.Attachments;
import com.raiiiden.fracturepoint.client.render.PatchPlacement;
import com.raiiiden.fracturepoint.gear.GoggleMount;
import com.raiiiden.fracturepoint.gear.HelmetAccessories;
import com.raiiiden.fracturepoint.gear.Visor;
import com.raiiiden.fracturepoint.pack.AccessoryDefinition;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.workstation.GearEditSlots;
import com.raiiiden.packengine.client.armor.ArmorBonePose;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoCube;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.engine.geo.GeoQuad;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class BenchPreview {
   public static final int HOVER = 6022014;
   public static final int SELECTED = 13216363;
   private static final int BLOCKED = 14706523;
   @Nullable
   private static LivingEntity entity;
   private static double mouseX;
   private static double mouseY;
   private static boolean mouseInside;
   private static ItemStack carried = ItemStack.EMPTY;
   private static int selected = -1;
   private static int pointed = -1;
   @Nullable
   private static GearEditSlots edit;
   private static final List<BenchPreview.Spot> spots = new ArrayList<>();
   private static final Map<Integer, Matrix4f> patchBones = new HashMap<>();
   private static final Set<Integer> noRoom = new HashSet<>();
   private static final List<BenchPreview.Look> looks = new ArrayList<>();
   private static int hovered = -1;
   private static final Map<Item, GoggleDefinition> defaultGoggles = new HashMap<>();

   private BenchPreview() {
   }

   static void begin(LivingEntity stand, GearEditSlots slots, double mx, double my, boolean inside, ItemStack held, int selectedPart, int pointedPart) {
      entity = stand;
      edit = slots;
      mouseX = mx;
      mouseY = my;
      mouseInside = inside;
      carried = held;
      selected = selectedPart;
      pointed = pointedPart;
      spots.clear();
      looks.clear();
      patchBones.clear();
      hovered = -1;
   }

   @Nullable
   static Matrix4f patchBone(int part) {
      return patchBones.get(part);
   }

   static void clear() {
      spots.clear();
      looks.clear();
      hovered = -1;
   }

   static void end() {
      entity = null;
      edit = null;
   }

   static int hovered() {
      return hovered;
   }

   @Nullable
   static BenchPreview.Spot spot(int part) {
      for (BenchPreview.Spot spot : spots) {
         if (spot.part == part) {
            return spot;
         }
      }

      return null;
   }

   public static boolean capturing(@Nullable LivingEntity wearer) {
      return entity != null && wearer == entity;
   }

   public static void collect(
      com.raiiiden.packengine.pack.definition.ArmorDefinition definition,
      ArmorDefinition gear,
      ItemStack stack,
      Map<String, ArmorBonePose> poses,
      MultiBufferSource buffers
   ) {
      if (edit != null && ItemStack.isSameItemSameComponents(stack, edit.gear())) {
         ArmorDefinition.GoggleMount mount = gear.goggles();
         if (mount != null && edit.shows(0)) {
            BenchPreview.Spot spot = goggleSpot(mount, stack, poses);
            if (spot != null) {
               spots.add(spot);
            }
         }

         if (gear.respirator() != null && edit.shows(2)) {
            BenchPreview.Spot spot = new BenchPreview.Spot(2);

            for (String bone : gear.respirator().filterBones()) {
               ArmorBonePose pose = poses.get(bone);
               if (pose != null) {
                  boneQuads(pose, spot);
               }
            }

            if (!spot.quads.isEmpty()) {
               spots.add(spot);
            }
         }

         GeoModel model = GeoAssets.model(definition.model());

         for (int i = 0; i < 4; i++) {
            int part = 3 + i;
            ArmorDefinition.AccessorySlot fitting = edit.accessorySlot(part);
            if (fitting != null) {
               BenchPreview.Spot spot = accessorySpot(part, fitting, stack, poses, model);
               if (spot != null && !spot.quads.isEmpty()) {
                  spots.add(spot);
               }
            }
         }

         List<ArmorDefinition.PatchSlot> slots = edit.patchSlots();
         noRoom.clear();
         Map<String, PatchPlacement.Spot> layout = slots.isEmpty() ? Map.of() : PatchPlacement.layout(definition, slots, stack, entity);

         for (int i = 0; i < Math.min(slots.size(), 8); i++) {
            ArmorDefinition.PatchSlot slot = slots.get(i);
            ArmorBonePose pose = poses.get(slot.bone());
            PatchPlacement.Spot placed = layout.get(slot.id());
            if (pose != null && placed != null) {
               patchBones.put(7 + i, new Matrix4f(pose.atPivot().last().pose()));
               if (!placed.fits()) {
                  noRoom.add(7 + i);
                  if (edit.parts().getItem(7 + i).isEmpty()) {
                     continue;
                  }
               }

               BenchPreview.Spot spot = patchSpot(7 + i, placed, pose);
               if (spot != null) {
                  spots.add(spot);
               }
            }
         }

         if (mouseInside) {
            float nearest = Float.NEGATIVE_INFINITY;

            for (BenchPreview.Spot spot : spots) {
               float z = spot.hit(mouseX, mouseY);
               if (z > nearest) {
                  nearest = z;
                  hovered = spot.part;
               }
            }
         }

         looks.clear();

         for (BenchPreview.Spot spot : spots) {
            boolean filled = !edit.parts().getItem(spot.part).isEmpty();
            boolean target = !carried.isEmpty() && edit.accepts(spot.part, carried) && !filled && !noRoom.contains(spot.part);
            int line;
            int fill;
            if (filled && noRoom.contains(spot.part)) {
               fill = argb(14706523, spot.part == hovered ? 0.3F : 0.2F);
               line = argb(14706523, 0.9F);
            } else if (spot.part != hovered && spot.part != pointed) {
               if (spot.part == selected) {
                  fill = argb(13216363, 0.16F);
                  line = argb(13216363, 0.95F);
               } else if (target) {
                  fill = argb(6022014, 0.16F);
                  line = argb(6022014, 0.55F);
               } else {
                  if (filled) {
                     continue;
                  }

                  fill = argb(6022014, 0.07F);
                  line = 0;
               }
            } else {
               boolean blocked = !carried.isEmpty() && !target;
               int rgb = blocked ? 14706523 : 6022014;
               fill = argb(rgb, 0.24F);
               line = argb(rgb, 1.0F);
            }

            looks.add(new BenchPreview.Look(spot, fill, line));
         }
      }
   }

   private static int argb(int rgb, float alpha) {
      return Math.round(alpha * 255.0F) << 24 | rgb & 16777215;
   }

   static void render(GuiGraphics graphics, int x0, int y0, int x1, int y1) {
      if (!looks.isEmpty()) {
         double scale = Minecraft.getInstance().getWindow().getGuiScale();
         int thick = Math.max(1, (int)Math.floor(scale * 0.67));
         int cx0 = (int)Math.floor(x0 * scale);
         int cy0 = (int)Math.floor(y0 * scale);
         int cx1 = (int)Math.ceil(x1 * scale);
         int cy1 = (int)Math.ceil(y1 * scale);
         graphics.pose().pushPose();
         graphics.pose().scale((float)(1.0 / scale), (float)(1.0 / scale), 1.0F);
         graphics.drawManaged(() -> {
            for (BenchPreview.Look look : looks) {
               drawLook(graphics, look, scale, thick, cx0, cy0, cx1, cy1);
            }
         });
         graphics.pose().popPose();
      }
   }

   private static void drawLook(GuiGraphics graphics, BenchPreview.Look look, double scale, int thick, int cx0, int cy0, int cx1, int cy1) {
      List<float[]> quads = new ArrayList<>(look.spot.quads.size());
      float minX = Float.MAX_VALUE;
      float minY = Float.MAX_VALUE;
      float maxX = -Float.MAX_VALUE;
      float maxY = -Float.MAX_VALUE;

      for (float[] q : look.spot.quads) {
         float[] p = new float[8];

         for (int i = 0; i < 4; i++) {
            p[i * 2] = (float)(q[i * 3] * scale);
            p[i * 2 + 1] = (float)(q[i * 3 + 1] * scale);
            minX = Math.min(minX, p[i * 2]);
            maxX = Math.max(maxX, p[i * 2]);
            minY = Math.min(minY, p[i * 2 + 1]);
            maxY = Math.max(maxY, p[i * 2 + 1]);
         }

         quads.add(p);
      }

      int bx0 = Math.max(cx0, (int)Math.floor(minX) - thick);
      int by0 = Math.max(cy0, (int)Math.floor(minY) - thick);
      int bx1 = Math.min(cx1, (int)Math.ceil(maxX) + thick + 1);
      int by1 = Math.min(cy1, (int)Math.ceil(maxY) + thick + 1);
      int w = bx1 - bx0;
      int h = by1 - by0;
      if (w > 0 && h > 0 && (long)w * h <= 6000000L) {
         boolean[] mask = new boolean[w * h];

         for (float[] p : quads) {
            float qx0 = Math.min(Math.min(p[0], p[2]), Math.min(p[4], p[6]));
            float qx1 = Math.max(Math.max(p[0], p[2]), Math.max(p[4], p[6]));
            float qy0 = Math.min(Math.min(p[1], p[3]), Math.min(p[5], p[7]));
            float qy1 = Math.max(Math.max(p[1], p[3]), Math.max(p[5], p[7]));
            int sx0 = Math.max(bx0, (int)Math.floor(qx0));
            int sx1 = Math.min(bx1, (int)Math.ceil(qx1));
            int sy0 = Math.max(by0, (int)Math.floor(qy0));
            int sy1 = Math.min(by1, (int)Math.ceil(qy1));

            for (int y = sy0; y < sy1; y++) {
               for (int x = sx0; x < sx1; x++) {
                  int i = (y - by0) * w + (x - bx0);
                  if (!mask[i] && inside2(p, x + 0.5, y + 0.5)) {
                     mask[i] = true;
                  }
               }
            }
         }

         if (look.fill >>> 24 > 0) {
            runs(graphics, mask, w, h, bx0, by0, look.fill);
         }

         if (look.line >>> 24 > 0) {
            boolean[] wide = new boolean[w * h];

            for (int y = 0; y < h; y++) {
               for (int x = 0; x < w; x++) {
                  if (mask[y * w + x]) {
                     for (int d = -thick; d <= thick; d++) {
                        int xx = x + d;
                        if (xx >= 0 && xx < w) {
                           wide[y * w + xx] = true;
                        }
                     }
                  }
               }
            }

            boolean[] ring = new boolean[w * h];

            for (int y = 0; y < h; y++) {
               for (int x = 0; x < w; x++) {
                  if (wide[y * w + x]) {
                     for (int d = -thick; d <= thick; d++) {
                        int yy = y + d;
                        if (yy >= 0 && yy < h && !mask[yy * w + x]) {
                           ring[yy * w + x] = true;
                        }
                     }
                  }
               }
            }

            runs(graphics, ring, w, h, bx0, by0, look.line);
         }
      }
   }

   private static void runs(GuiGraphics graphics, boolean[] cells, int w, int h, int ox, int oy, int color) {
      for (int y = 0; y < h; y++) {
         int x = 0;

         while (x < w) {
            if (!cells[y * w + x]) {
               x++;
            } else {
               int start = x;

               while (x < w && cells[y * w + x]) {
                  x++;
               }

               graphics.fill(ox + start, oy + y, ox + x, oy + y + 1, color);
            }
         }
      }
   }

   private static boolean inside2(float[] p, double x, double y) {
      int sign = 0;

      for (int i = 0; i < 4; i++) {
         int j = (i + 1) % 4;
         double cross = (p[j * 2] - p[i * 2]) * (y - p[i * 2 + 1]) - (p[j * 2 + 1] - p[i * 2 + 1]) * (x - p[i * 2]);
         if (!(Math.abs(cross) < 1.0E-6)) {
            int s = cross > 0.0 ? 1 : -1;
            if (sign == 0) {
               sign = s;
            } else if (s != sign) {
               return false;
            }
         }
      }

      return sign != 0;
   }

   @Nullable
   private static BenchPreview.Spot goggleSpot(ArmorDefinition.GoggleMount mount, ItemStack helmet, Map<String, ArmorBonePose> poses) {
      BenchPreview.Spot spot = new BenchPreview.Spot(0);
      boolean fitted = GoggleMount.hasGoggles(helmet);
      GoggleDefinition goggles = fitted ? GoggleMount.gogglesDefinition(helmet) : null;
      if (fitted && (goggles == null || goggles.model() == null || goggles.preferBuiltin() && !mount.showBones().isEmpty())) {
         for (String bone : mount.showBones()) {
            ArmorBonePose pose = poses.get(bone);
            if (pose != null) {
               boneQuads(pose, spot);
            }
         }
      }

      ArmorBonePose pose = mount.mountBone().isBlank() ? null : poses.get(mount.mountBone());
      if (pose == null) {
         return spot.quads.isEmpty() ? null : spot;
      }

      if (!fitted) {
         goggles = !carried.isEmpty() && GoggleMount.accepts(helmet, carried) ? PackContent.goggles(carried) : null;
         if (goggles == null || goggles.model() == null) {
            goggles = defaultGoggles(helmet);
         }
      }

      float[] offset = GoggleMount.offset(helmet, mount.offset());
      PoseStack stack = pose.atPivot();
      Matrix4f mountFrame = new Matrix4f(stack.last().pose());
      Attachments.translatePixels(stack, offset);
      if (spot.quads.isEmpty()) {
         GeoModel geo = goggles != null && goggles.model() != null ? GeoAssets.model(goggles.model()) : null;
         if (geo != null) {
            Attachments.rotate(stack, mount.rotation());
            if (Visor.isOpen(helmet)) {
               Attachments.rotate(stack, mount.flipRotation());
            }

            GeoBone origin = goggles.mountBone().isBlank() ? null : geo.bone(goggles.mountBone());
            if (origin != null) {
               stack.translate(-origin.pivotX / 16.0F, -origin.pivotY / 16.0F, -origin.pivotZ / 16.0F);
            }

            GeoMeshRenderer.render(
               geo, (BonePose)null, stack, new BenchPreview.Capture(spot), 15728880, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F, null
            );
         } else {
            box(stack.last().pose(), spot, 4.0F, 2.0F, 2.5F);
         }
      }

      spot.right = step(mountFrame, 0.25F, 0.0F, 0.0F);
      spot.up = step(mountFrame, 0.0F, 0.25F, 0.0F);
      spot.out = step(mountFrame, 0.0F, 0.0F, -0.25F);
      return spot;
   }

   @Nullable
   private static BenchPreview.Spot accessorySpot(
      int part, ArmorDefinition.AccessorySlot slot, ItemStack helmet, Map<String, ArmorBonePose> poses, @Nullable GeoModel model
   ) {
      AccessoryDefinition shown = HelmetAccessories.fitted(helmet, slot);
      boolean fitted = shown != null;
      if (shown == null) {
         AccessoryDefinition held = HelmetAccessories.definition(carried);
         if (held != null && slot.accepts().containsKey(held.kind())) {
            shown = held;
         } else if (!HelmetAccessories.available(helmet, slot)) {
            return null;
         }
      }

      String kind = shown != null ? shown.kind() : slot.accepts().keySet().iterator().next();
      if (shown == null) {
         shown = defaultAccessory(kind);
      }

      BenchPreview.Spot spot = new BenchPreview.Spot(part);
      List<String> bones = slot.accepts().getOrDefault(kind, List.of());
      if (!bones.isEmpty()) {
         if (model == null) {
            return null;
         }

         for (String name : bones) {
            GeoBone bone = model.bone(name);
            Matrix4f frame = bone == null ? null : posed(model, bone, poses);
            if (frame != null) {
               boneTree(model, bone, frame, spot);
            }
         }

         return spot;
      } else {
         ArmorBonePose mount = slot.mountBone().isBlank() ? null : poses.get(slot.mountBone());
         if (mount == null) {
            return null;
         } else {
            GeoModel geo = shown == null ? null : GeoAssets.model(shown.model());
            if (geo == null) {
               box(mount.atPivot().last().pose(), spot, 2.0F, 2.0F, 2.0F);
               return spot;
            } else {
               float tilt = fitted ? HelmetAccessories.tilt(helmet, slot.id()) : 0.0F;
               PoseStack stack = Attachments.accessoryStack(mount, geo, shown.mountBone());
               GeoMeshRenderer.render(
                  geo,
                  (BonePose)null,
                  stack,
                  new BenchPreview.Capture(spot),
                  15728880,
                  OverlayTexture.NO_OVERLAY,
                  1.0F,
                  1.0F,
                  1.0F,
                  1.0F,
                  Attachments.tiltHook(shown.tiltBone(), tilt)
               );
               return spot;
            }
         }
      }
   }

   @Nullable
   private static AccessoryDefinition defaultAccessory(String kind) {
      for (AccessoryDefinition accessory : PackContent.accessories()) {
         if (accessory.kind().equals(kind)) {
            return accessory;
         }
      }

      return null;
   }

   @Nullable
   private static Matrix4f posed(GeoModel model, GeoBone target, Map<String, ArmorBonePose> poses) {
      List<GeoBone> chain = new ArrayList<>();
      GeoBone bone = target;

      while (bone != null) {
         ArmorBonePose at = poses.get(bone.name);
         if (at != null) {
            PoseStack stack = new PoseStack();
            stack.last().pose().set(at.pose());

            for (int i = chain.size() - 1; i >= 0; i--) {
               GeoMeshRenderer.prepMatrixForBone(stack, chain.get(i), (BonePose)null);
            }

            return new Matrix4f(stack.last().pose());
         }

         chain.add(bone);
         bone = bone.parent >= 0 ? model.bone(bone.parent) : null;
      }

      return null;
   }

   private static void boneTree(GeoModel model, GeoBone bone, Matrix4f frame, BenchPreview.Spot spot) {
      cubeQuads(frame, bone, spot);
      int i = 0;

      for (int n = bone.childCount(); i < n; i++) {
         GeoBone child = model.bone(bone.child(i));
         PoseStack stack = new PoseStack();
         stack.last().pose().set(frame);
         GeoMeshRenderer.prepMatrixForBone(stack, child, (BonePose)null);
         boneTree(model, child, new Matrix4f(stack.last().pose()), spot);
      }
   }

   @Nullable
   private static BenchPreview.Spot patchSpot(int part, PatchPlacement.Spot placed, ArmorBonePose pose) {
      BenchPreview.Spot spot = new BenchPreview.Spot(part);
      Matrix4f bone = new Matrix4f(pose.atPivot().last().pose());
      Matrix4f m = new Matrix4f(bone).mul(placed.frame());
      float depth = -0.002F;
      float w = placed.halfWidth();
      float h = placed.halfHeight();
      Vector3f facing = m.transformDirection(new Vector3f(0.0F, 0.0F, -1.0F));
      if (!(facing.lengthSquared() < 1.0E-9F) && !(facing.normalize().z < 0.05F)) {
         spot.quads.add(quad(m, new float[]{-w, h, depth, w, h, depth, w, -h, depth, -w, -h, depth}));
         spot.right = step(m, -0.125F, 0.0F, 0.0F);
         spot.up = step(m, 0.0F, 0.125F, 0.0F);
         return spot;
      } else {
         return null;
      }
   }

   private static void boneQuads(ArmorBonePose pose, BenchPreview.Spot spot) {
      cubeQuads(pose.pose(), pose.bone(), spot);
   }

   private static void cubeQuads(Matrix4f frame, GeoBone bone, BenchPreview.Spot spot) {
      Quaternionf rotation = new Quaternionf();

      for (GeoCube cube : bone.cubes) {
         PoseStack stack = new PoseStack();
         stack.last().pose().set(frame);
         stack.translate(cube.pivotX / 16.0F, cube.pivotY / 16.0F, cube.pivotZ / 16.0F);
         stack.mulPose(rotation.rotationXYZ(0.0F, 0.0F, cube.rotZ));
         stack.mulPose(rotation.rotationXYZ(0.0F, cube.rotY, 0.0F));
         stack.mulPose(rotation.rotationXYZ(cube.rotX, 0.0F, 0.0F));
         stack.translate(-cube.pivotX / 16.0F, -cube.pivotY / 16.0F, -cube.pivotZ / 16.0F);

         for (GeoQuad quad : cube.quads) {
            if (quad != null) {
               spot.quads.add(quad(stack.last().pose(), quad.positions));
            }
         }
      }
   }

   private static void box(Matrix4f m, BenchPreview.Spot spot, float hx, float hy, float hz) {
      float x = hx / 16.0F;
      float y = hy / 16.0F;
      float z = hz / 16.0F;
      float[][] faces = new float[][]{
         {-x, y, -z, x, y, -z, x, -y, -z, -x, -y, -z},
         {-x, y, z, x, y, z, x, -y, z, -x, -y, z},
         {-x, y, -z, -x, y, z, -x, -y, z, -x, -y, -z},
         {x, y, -z, x, y, z, x, -y, z, x, -y, -z},
         {-x, y, -z, x, y, -z, x, y, z, -x, y, z},
         {-x, -y, -z, x, -y, -z, x, -y, z, -x, -y, z}
      };

      for (float[] face : faces) {
         spot.quads.add(quad(m, face));
      }
   }

   private static float[] quad(Matrix4f m, float[] local) {
      float[] out = new float[12];
      Vector4f p = new Vector4f();

      for (int i = 0; i < 4; i++) {
         m.transform(local[i * 3], local[i * 3 + 1], local[i * 3 + 2], 1.0F, p);
         out[i * 3] = p.x;
         out[i * 3 + 1] = p.y;
         out[i * 3 + 2] = p.z;
      }

      return out;
   }

   private static float[] step(Matrix4f m, float px, float py, float pz) {
      Vector3f d = m.transformDirection(new Vector3f(px / 16.0F, py / 16.0F, pz / 16.0F));
      return new float[]{d.x, d.y};
   }

   private static boolean inside(float[] q, double x, double y) {
      int sign = 0;

      for (int i = 0; i < 4; i++) {
         int j = (i + 1) % 4;
         double cross = (q[j * 3] - q[i * 3]) * (y - q[i * 3 + 1]) - (q[j * 3 + 1] - q[i * 3 + 1]) * (x - q[i * 3]);
         if (!(Math.abs(cross) < 1.0E-6)) {
            int s = cross > 0.0 ? 1 : -1;
            if (sign == 0) {
               sign = s;
            } else if (s != sign) {
               return false;
            }
         }
      }

      return sign != 0;
   }

   @Nullable
   private static GoggleDefinition defaultGoggles(ItemStack helmet) {
      return defaultGoggles.computeIfAbsent(helmet.getItem(), item -> {
         for (GoggleDefinition goggles : PackContent.goggles()) {
            Item goggleItem = (Item)BuiltInRegistries.ITEM.get(goggles.registryName());
            if (goggles.model() != null && goggleItem != null && GoggleMount.accepts(helmet, new ItemStack(goggleItem))) {
               return goggles;
            }
         }

         return null;
      });
   }

   private static final class Capture implements VertexConsumer {
      private final BenchPreview.Spot spot;
      private final float[] quad = new float[12];
      private int corner;

      Capture(BenchPreview.Spot spot) {
         this.spot = spot;
      }

      public VertexConsumer addVertex(float x, float y, float z) {
         this.quad[this.corner * 3] = x;
         this.quad[this.corner * 3 + 1] = y;
         this.quad[this.corner * 3 + 2] = z;
         if (++this.corner == 4) {
            this.spot.quads.add((float[])this.quad.clone());
            this.corner = 0;
         }

         return this;
      }

      public VertexConsumer setColor(int r, int g, int b, int a) {
         return this;
      }

      public VertexConsumer setUv(float u, float v) {
         return this;
      }

      public VertexConsumer setUv1(int u, int v) {
         return this;
      }

      public VertexConsumer setUv2(int u, int v) {
         return this;
      }

      public VertexConsumer setNormal(float x, float y, float z) {
         return this;
      }
   }

   private record Look(BenchPreview.Spot spot, int fill, int line) {
   }

   public static final class Spot {
      public final int part;
      final List<float[]> quads = new ArrayList<>();
      public float[] right;
      public float[] up;
      public float[] out;

      Spot(int part) {
         this.part = part;
      }

      float hit(double x, double y) {
         float best = Float.NEGATIVE_INFINITY;

         for (float[] q : this.quads) {
            if (BenchPreview.inside(q, x, y)) {
               best = Math.max(best, (q[2] + q[5] + q[8] + q[11]) / 4.0F);
            }
         }

         return best;
      }
   }
}

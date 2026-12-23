package com.concorddeco.client.camonet;

import com.concorddeco.camonet.DrapedNet;
import com.concorddeco.item.CamoNetToolItem;
import com.concorddeco.platform.Ids;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.event.level.LevelEvent.Unload;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class CamoNetClient {
   private static final double RANGE = 128.0;
   private static final long RELIGHT_MILLIS = 2000L;
   private static final float LAYER = 0.07F;
   private static final float SHIFT = 0.37F;
   private static final int STRIDE = 9;
   private static final float SHADOW = 0.2F;
   private static final float NETTING = 0.25F;
   private static final double FACET = 0.22;
   private static final Vec3 LIGHT = new Vec3(0.3, 1.0, 0.45).normalize();
   private static final int PIXELS = 16;
   private static final RenderType[] CLOTH = new RenderType[DrapedNet.KINDS.length];
   private static final RenderType[] MESH = new RenderType[DrapedNet.KINDS.length];
   private static final RenderType[] GARNISH = new RenderType[DrapedNet.KINDS.length];
   private static List<DrapedNet> nets;
   private static final Map<Long, CamoNetClient.Mesh> MESHES;

   private CamoNetClient() {
   }

   private static ResourceLocation texture(String name) {
      return Ids.of("concord_deco", "textures/effect/camo_net/" + name + ".png");
   }

   public static void setNets(List<DrapedNet> received) {
      nets = List.copyOf(received);
      MESHES.keySet().retainAll(nets.stream().map(DrapedNet::id).toList());
   }

   @SubscribeEvent
   public static void onLevelUnload(Unload event) {
      if (event.getLevel().isClientSide()) {
         nets = List.of();
         MESHES.clear();
      }
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      if (level != null) {
         if (event.getStage() == Stage.AFTER_CUTOUT_BLOCKS && !nets.isEmpty()) {
            drawNets(event, minecraft, level);
         } else if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS) {
            drawSelection(event, minecraft);
         }
      }
   }

   private static void drawNets(RenderLevelStageEvent event, Minecraft minecraft, ClientLevel level) {
      Vec3 camera = event.getCamera().getPosition();
      PoseStack pose = event.getPoseStack();
      BufferSource buffers = minecraft.renderBuffers().bufferSource();
      long now = Util.getMillis();
      List<DrapedNet> shown = new ArrayList<>();

      for (DrapedNet net : nets) {
         CamoNetClient.Mesh built = MESHES.computeIfAbsent(net.id(), id -> build(net));
         if (!(built.bounds.distanceToSqr(camera) > 16384.0) && event.getFrustum().isVisible(built.bounds)) {
            if (now - built.lit > 2000L) {
               built.clothLight = light(level, built.cloth, net.face());
               built.meshLight = light(level, built.mesh, net.face());
               built.garnishLight = light(level, built.garnish, net.face());
               built.lit = now;
            }

            shown.add(net);
         }
      }

      for (int kind = 0; kind < DrapedNet.KINDS.length; kind++) {
         for (RenderType[] types : new RenderType[][]{CLOTH, MESH, GARNISH}) {
            VertexConsumer out = null;

            for (DrapedNet net : shown) {
               if (net.kind() == kind) {
                  if (out == null) {
                     out = buffers.getBuffer(types[kind]);
                  }

                  CamoNetClient.Mesh built = MESHES.get(net.id());
                  if (types == CLOTH) {
                     emit(out, pose, built.cloth, built.clothLight, camera);
                  } else if (types == MESH) {
                     emit(out, pose, built.mesh, built.meshLight, camera);
                  } else {
                     emit(out, pose, built.garnish, built.garnishLight, camera);
                  }
               }
            }

            if (out != null) {
               buffers.endBatch(types[kind]);
            }
         }
      }
   }

   public static void renderInGuide(DrapedNet net, PoseStack pose, MultiBufferSource buffers) {
      CamoNetClient.Mesh built = MESHES.computeIfAbsent(net.id(), id -> build(net));

      for (RenderType[] types : new RenderType[][]{CLOTH, MESH, GARNISH}) {
         List<float[]> quads = types == CLOTH ? built.cloth : (types == MESH ? built.mesh : built.garnish);
         int[] light = new int[quads.size() * 4];
         Arrays.fill(light, 15728880);
         emit(buffers.getBuffer(types[net.kind()]), pose, quads, light, Vec3.ZERO);
      }
   }

   private static int[] light(ClientLevel level, List<float[]> quads, Direction face) {
      Vec3 off = Vec3.atLowerCornerOf(face.getNormal()).scale(0.2);
      int[] light = new int[quads.size() * 4];
      MutableBlockPos pos = new MutableBlockPos();

      for (int q = 0; q < quads.size(); q++) {
         float[] quad = quads.get(q);

         for (int corner = 0; corner < 4; corner++) {
            int at = corner * 9;
            pos.set(Mth.floor(quad[at] + off.x), Mth.floor(quad[at + 1] + off.y), Mth.floor(quad[at + 2] + off.z));
            light[q * 4 + corner] = LevelRenderer.getLightColor(level, pos);
         }
      }

      return light;
   }

   private static void emit(VertexConsumer out, PoseStack pose, List<float[]> quads, int[] light, Vec3 camera) {
      Matrix4f matrix = pose.last().pose();
      Pose normals = pose.last();
      float cx = (float)camera.x;
      float cy = (float)camera.y;
      float cz = (float)camera.z;

      for (int q = 0; q < quads.size(); q++) {
         float[] quad = quads.get(q);

         for (int corner = 0; corner < 4; corner++) {
            int at = corner * 9;
            int shade = Mth.clamp((int)(quad[at + 8] * 255.0F), 0, 255);
            out.addVertex(matrix, quad[at] - cx, quad[at + 1] - cy, quad[at + 2] - cz)
               .setColor(shade, shade, shade, 255)
               .setUv(quad[at + 3], quad[at + 4])
               .setOverlay(OverlayTexture.NO_OVERLAY)
               .setLight(light[q * 4 + corner])
               .setNormal(normals, quad[at + 5], quad[at + 6], quad[at + 7]);
         }
      }
   }

   private static CamoNetClient.Mesh build(DrapedNet net) {
      CamoNetClient.Mesh mesh = new CamoNetClient.Mesh();
      int g = 2;
      Vec3 normal = Vec3.atLowerCornerOf(net.face().getNormal());
      int sign = net.face().getAxisDirection().getStep();
      AABB bounds = null;
      int columns = net.width();
      int rows = net.depth();
      float[][] corners = new float[columns + 1][rows + 1];
      float low = Float.MAX_VALUE;
      float high = -Float.MAX_VALUE;

      for (int j = 0; j <= rows; j++) {
         for (int i = 0; i <= columns; i++) {
            corners[i][j] = net.has(i * g, j * g) ? Math.round(sign * net.height(i * g, j * g) * 16.0F) / 16.0F : Float.NaN;
            if (!Float.isNaN(corners[i][j])) {
               low = Math.min(low, corners[i][j]);
               high = Math.max(high, corners[i][j]);
            }
         }
      }

      boolean[][] faces = new boolean[columns][rows];

      for (int j = 0; j < rows; j++) {
         for (int i = 0; i < columns; i++) {
            float h00 = corners[i][j];
            float h10 = corners[i + 1][j];
            float h11 = corners[i + 1][j + 1];
            float h01 = corners[i][j + 1];
            if (!Float.isNaN(h00) && !Float.isNaN(h10) && !Float.isNaN(h11) && !Float.isNaN(h01)) {
               faces[i][j] = true;
               double u0 = net.u0() + i;
               double v0 = net.v0() + j;
               Vec3[] quad = new Vec3[]{
                  DrapedNet.point(net.face(), u0, v0, sign * h00),
                  DrapedNet.point(net.face(), u0, v0 + 1.0, sign * h01),
                  DrapedNet.point(net.face(), u0 + 1.0, v0 + 1.0, sign * h11),
                  DrapedNet.point(net.face(), u0 + 1.0, v0, sign * h10)
               };
               Vec3 facing = quad[1].subtract(quad[3]).cross(quad[2].subtract(quad[0])).normalize();
               if (facing.dot(normal) < 0.0) {
                  facing = facing.scale(-1.0);
               }

               float lu = cells((quad[3].distanceTo(quad[0]) + quad[2].distanceTo(quad[1])) / 2.0);
               float lv = cells((quad[1].distanceTo(quad[0]) + quad[2].distanceTo(quad[3])) / 2.0);
               float pu = (float)u0;
               float pv = (float)v0;
               float[] uv = new float[]{pu, pv, pu, pv + lv, pu + lu, pv + lv, pu + lu, pv};
               float shade = shade(net, (h00 + h10 + h11 + h01) / 4.0F, low, high) * (float)(0.78 + 0.22 * Math.max(0.0, facing.dot(LIGHT)));
               layers(mesh, quad, uv, normal, shade);
               AABB box = new AABB(quad[0], quad[2]).minmax(new AABB(quad[1], quad[3]));
               bounds = bounds == null ? box : bounds.minmax(box);
            }
         }
      }

      RandomSource random = RandomSource.create(net.seed());

      for (int j = 0; j < rows; j++) {
         for (int i = 0; i < columns; i++) {
            if (faces[i][j]) {
               for (int tuft = 0; tuft < 3; tuft++) {
                  if (!(random.nextFloat() > 0.6F)) {
                     float a = 0.1F + random.nextFloat() * 0.8F;
                     float b = 0.1F + random.nextFloat() * 0.8F;
                     float h = Mth.lerp(b, Mth.lerp(a, corners[i][j], corners[i + 1][j]), Mth.lerp(a, corners[i][j + 1], corners[i + 1][j + 1]));
                     Vec3 base = DrapedNet.point(net.face(), net.u0() + i + a, net.v0() + j + b, sign * h).add(normal.scale(0.04F));
                     float width = 0.25F + random.nextFloat() * 0.2F;
                     float length = 0.25F + random.nextFloat() * 0.2F;
                     float turn = random.nextInt(4) * (float) (Math.PI / 2) + (random.nextFloat() - 0.5F) * 0.6F;
                     Vec3 side = across(net.face(), Mth.cos(turn), Mth.sin(turn)).scale(width / 2.0F);
                     Vec3 lie = across(net.face(), -Mth.sin(turn), Mth.cos(turn));
                     Vec3 lift = normal.scale(0.35 + random.nextFloat() * 0.3).add(lie).normalize().scale(length);
                     mesh.garnish.add(sprite(base.subtract(side), base.add(side), lift, random.nextInt(4), normal, 0.85F, 1.0F));
                  }
               }
            }
         }
      }

      for (int j = 0; j < rows; j++) {
         for (int i = 0; i < columns; i++) {
            if (faces[i][j]) {
               for (int[] side : new int[][]{{0, -1}, {1, 0}, {0, 1}, {-1, 0}}) {
                  int ni = i + side[0];
                  int nj = j + side[1];
                  if (ni < 0 || nj < 0 || ni >= columns || nj >= rows || !faces[ni][nj]) {
                     int ai = side[0] > 0 ? i + 1 : i;
                     int aj = side[1] > 0 ? j + 1 : j;
                     int bi = side[0] != 0 ? ai : i + 1;
                     int bj = side[1] != 0 ? aj : j + 1;
                     Vec3 in = across(net.face(), -side[0], -side[1]).scale(0.02);
                     Vec3 a = DrapedNet.point(net.face(), net.u0() + ai, net.v0() + aj, sign * corners[ai][aj]).add(normal.scale(0.07F)).add(in);
                     Vec3 b = DrapedNet.point(net.face(), net.u0() + bi, net.v0() + bj, sign * corners[bi][bj]).add(normal.scale(0.07F)).add(in);
                     Vec3 hang = net.face() == Direction.DOWN ? across(net.face(), -side[0], -side[1]) : new Vec3(0.0, -1.0, 0.0);

                     for (int strip = 0; strip < 2; strip++) {
                        Vec3 from = a.add(b.subtract(a).scale(strip / 2.0));
                        Vec3 to = a.add(b.subtract(a).scale((strip + 1) / 2.0));
                        float length = 0.25F + random.nextFloat() * 0.25F;
                        mesh.garnish.add(sprite(from, to, hang.scale(length), random.nextInt(4), normal, 0.75F, 0.9F));
                     }
                  }
               }
            }
         }
      }

      mesh.bounds = (bounds == null ? new AABB(BlockPos.ZERO) : bounds).inflate(1.0);
      return mesh;
   }

   private static float cells(double length) {
      return Math.max(0.25F, (float)Math.round(length / 0.25) * 0.25F);
   }

   private static float shade(DrapedNet net, float height, float low, float high) {
      if (net.face() == Direction.UP && !(high - low < 0.3F)) {
         float rise = (height - low) / (high - low);
         rise = rise * rise * (3.0F - 2.0F * rise);
         return 1.0F - 0.2F * (1.0F - rise);
      } else {
         return 1.0F;
      }
   }

   private static void layers(CamoNetClient.Mesh mesh, Vec3[] corners, float[] uv, Vec3 facing, float shade) {
      Vec3 out = corners[1].subtract(corners[0]).cross(corners[2].subtract(corners[0]));
      Vec3 off = out.normalize().scale(out.dot(facing) >= 0.0 ? 1.0 : -1.0);
      float[] shifted = (float[])uv.clone();

      for (int c = 0; c < shifted.length; c++) {
         shifted[c] += 0.37F;
      }

      Vec3[] n = new Vec3[]{facing, facing, facing, facing};
      float[] shades = new float[]{shade, shade, shade, shade};
      boolean forward = out.dot(facing) >= 0.0;
      mesh.cloth.add(face(corners, uv, n, shades, 1.0F, Vec3.ZERO, forward));
      mesh.cloth.add(face(corners, uv, n, shades, 1.0F, off.scale(-0.004), !forward));
      mesh.mesh.add(face(corners, shifted, n, shades, 1.0F, off.scale(0.07F), true));
      mesh.mesh.add(face(corners, shifted, n, shades, 1.0F, off.scale(-0.04200000017881393), true));
   }

   private static boolean cell(DrapedNet net, int i, int j) {
      return net.has(i, j) && net.has(i + 1, j) && net.has(i, j + 1) && net.has(i + 1, j + 1);
   }

   private static Vec3 across(Direction face, double a, double b) {
      return DrapedNet.point(face, a, b, 0.0);
   }

   private static float[] face(Vec3[] corners, float[] uv, Vec3[] normals, float[] shades, float light, Vec3 offset, boolean forward) {
      float[] quad = new float[36];

      for (int c = 0; c < 4; c++) {
         int from = forward ? c : 3 - c;
         Vec3 p = corners[from].add(offset);
         int at = c * 9;
         quad[at] = (float)p.x;
         quad[at + 1] = (float)p.y;
         quad[at + 2] = (float)p.z;
         quad[at + 3] = uv[from * 2];
         quad[at + 4] = uv[from * 2 + 1];
         quad[at + 5] = (float)normals[from].x;
         quad[at + 6] = (float)normals[from].y;
         quad[at + 7] = (float)normals[from].z;
         quad[at + 8] = shades[from] * light;
      }

      return quad;
   }

   private static float[] sprite(Vec3 left, Vec3 right, Vec3 tip, int variant, Vec3 normal, float root, float end) {
      float tu = variant % 2 * 0.5F;
      float tv = variant / 2 * 0.5F;
      Vec3[] corners = new Vec3[]{left, right, right.add(tip), left.add(tip)};
      float[] uv = new float[]{tu, tv + 0.5F, tu + 0.5F, tv + 0.5F, tu + 0.5F, tv, tu, tv};
      return face(corners, uv, new Vec3[]{normal, normal, normal, normal}, new float[]{root, root, end, end}, 1.0F, Vec3.ZERO, true);
   }

   private static void drawSelection(RenderLevelStageEvent event, Minecraft minecraft) {
      if (minecraft.player != null) {
         CamoNetToolItem.Corner corner = null;

         for (ItemStack stack : new ItemStack[]{minecraft.player.getMainHandItem(), minecraft.player.getOffhandItem()}) {
            if (stack.getItem() instanceof CamoNetToolItem && corner == null) {
               corner = CamoNetToolItem.cornerIn(stack, minecraft.level);
            }
         }

         if (corner != null) {
            BlockPos other = minecraft.hitResult instanceof BlockHitResult hit && hit.getType() == Type.BLOCK ? hit.getBlockPos() : corner.pos();
            AABB box = new AABB(corner.pos()).minmax(new AABB(other));
            Direction face = corner.face();
            boolean fits = box.max(DrapedNet.u(face)) - box.min(DrapedNet.u(face)) <= 32.0 && box.max(DrapedNet.v(face)) - box.min(DrapedNet.v(face)) <= 32.0;
            Vec3 camera = event.getCamera().getPosition();
            BufferSource buffers = minecraft.renderBuffers().bufferSource();
            LevelRenderer.renderLineBox(
               event.getPoseStack(),
               buffers.getBuffer(RenderType.lines()),
               box.move(camera.scale(-1.0)).inflate(0.002),
               fits ? 0.45F : 1.0F,
               fits ? 0.75F : 0.3F,
               fits ? 0.35F : 0.3F,
               1.0F
            );
            buffers.endBatch(RenderType.lines());
         }
      }
   }

   static {
      for (int kind = 0; kind < DrapedNet.KINDS.length; kind++) {
         String name = DrapedNet.KINDS[kind];
         CLOTH[kind] = RenderType.entityCutout(texture(name + "_cloth"));
         MESH[kind] = RenderType.entityCutoutNoCull(texture(name + "_mesh"));
         GARNISH[kind] = RenderType.entityCutoutNoCull(texture(name + "_garnish"));
      }

      nets = List.of();
      MESHES = new HashMap<>();
   }

   private static final class Mesh {
      final List<float[]> cloth = new ArrayList<>();
      final List<float[]> mesh = new ArrayList<>();
      final List<float[]> garnish = new ArrayList<>();
      int[] clothLight;
      int[] meshLight;
      int[] garnishLight;
      long lit;
      AABB bounds;
   }
}

package com.concorddeco.client.clutter;

import com.concorddeco.client.dugout.DugoutClient;
import com.concorddeco.clutter.Cavity;
import com.concorddeco.clutter.Decal;
import com.concorddeco.dugout.Lining;
import com.concorddeco.item.RoomToolItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class ClutterClient {
   private static final double RANGE = 64.0;
   private static final Map<Long, ClutterClient.ChunkDecals> CHUNKS = new HashMap<>();
   private static List<Vec3> outline = List.of();
   @Nullable
   private static BlockPos outlined;
   private static int outlineAge;

   private ClutterClient() {
   }

   public static void setChunk(long chunk, List<Decal> decals) {
      if (decals.isEmpty()) {
         CHUNKS.remove(chunk);
      } else {
         AABB bounds = null;

         for (Decal decal : decals) {
            AABB cell = new AABB(decal.anchor()).inflate(1.0);
            bounds = bounds == null ? cell : bounds.minmax(cell);
         }

         CHUNKS.put(chunk, new ClutterClient.ChunkDecals(List.copyOf(decals), bounds));
      }
   }

   @SubscribeEvent
   public static void onLogout(LoggingOut event) {
      CHUNKS.clear();
      outline = List.of();
      outlined = null;
   }

   private static boolean stands(ClientLevel level, Decal decal) {
      BlockPos anchor = decal.anchor();
      BlockState state = level.getBlockState(anchor);
      if (!Cavity.isOpen(level, anchor, state)) {
         return false;
      }

      for (Direction direction : Direction.values()) {
         if (decal.restsOn(direction) && level.getBlockState(anchor.relative(direction)).isAir()) {
            return false;
         }
      }

      return true;
   }

   public static Vec3 shift(Decal decal, Function<BlockPos, Lining> linings) {
      Lining lining = linings.apply(decal.anchor());
      if (lining == null) {
         return Vec3.ZERO;
      }

      Vec3 shift = Vec3.ZERO;

      for (Direction direction : Direction.values()) {
         double depth = decal.restsOn(direction) ? lining.depth(direction) : 0.0;
         if (depth > 0.0) {
            shift = shift.subtract(Vec3.atLowerCornerOf(direction.getNormal()).scale(depth));
         }
      }

      return shift;
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      if (level != null) {
         if (event.getStage() == Stage.AFTER_CUTOUT_BLOCKS && !CHUNKS.isEmpty()) {
            drawDecals(event, minecraft, level);
         } else if (event.getStage() == Stage.AFTER_TRANSLUCENT_BLOCKS && !outline.isEmpty()) {
            drawOutline(event, minecraft);
         }
      }
   }

   private static void drawDecals(RenderLevelStageEvent event, Minecraft minecraft, ClientLevel level) {
      Vec3 camera = event.getCamera().getPosition();
      Frustum frustum = event.getFrustum();
      PoseStack pose = event.getPoseStack();
      BufferSource buffers = minecraft.renderBuffers().bufferSource();
      List<Decal> visible = new ArrayList<>();
      double range = 4096.0;

      for (ClutterClient.ChunkDecals chunk : CHUNKS.values()) {
         if (!(chunk.bounds().distanceToSqr(camera) > range) && frustum.isVisible(chunk.bounds())) {
            for (Decal decal : chunk.decals()) {
               if (decal.anchor().distToCenterSqr(camera) <= range && stands(level, decal)) {
                  visible.add(decal);
               }
            }
         }
      }

      for (RenderType type : new RenderType[]{ClutterRenderer.STAINS, ClutterRenderer.WEBS}) {
         VertexConsumer out = buffers.getBuffer(type);

         for (Decal decal : visible) {
            if (ClutterRenderer.type(decal) == type) {
               BlockPos anchor = decal.anchor();
               Vec3 shift = shift(decal, DugoutClient::at);
               ClutterRenderer.emit(
                  out,
                  pose,
                  decal,
                  anchor.getX() + shift.x - camera.x,
                  anchor.getY() + shift.y - camera.y,
                  anchor.getZ() + shift.z - camera.z,
                  LevelRenderer.getLightColor(level, anchor),
                  1.0F
               );
            }
         }

         buffers.endBatch(type);
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      RoomToolItem.Selection selection = null;
      RoomToolItem tool = null;
      if (player != null && minecraft.level != null) {
         for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
            if (stack.getItem() instanceof RoomToolItem item && selection == null) {
               selection = RoomToolItem.selectionIn(stack, minecraft.level);
               tool = item;
            }
         }
      }

      if (selection == null) {
         outline = List.of();
         outlined = null;
      } else {
         if (!selection.origin().equals(outlined) || ++outlineAge >= 40) {
            outlined = selection.origin();
            outlineAge = 0;
            Set<BlockPos> cavity = tool.hollow(minecraft.level, selection.origin());
            outline = cavity == null ? List.of() : edges(cavity);
         }
      }
   }

   private static List<Vec3> edges(Set<BlockPos> cavity) {
      List<Vec3> lines = new ArrayList<>();

      for (BlockPos cell : cavity) {
         for (Direction face : Direction.values()) {
            if (!cavity.contains(cell.relative(face))) {
               for (Direction side : Direction.values()) {
                  if (side.getAxis() != face.getAxis()) {
                     BlockPos next = cell.relative(side);
                     if (!cavity.contains(next) || cavity.contains(next.relative(face))) {
                        edge(lines, cell, face, side);
                     }
                  }
               }
            }
         }
      }

      return lines;
   }

   private static void edge(List<Vec3> lines, BlockPos cell, Direction face, Direction side) {
      Vec3 centre = Vec3.atCenterOf(cell);
      Vec3 out = Vec3.atLowerCornerOf(face.getNormal()).scale(0.49);
      Vec3 across = Vec3.atLowerCornerOf(side.getNormal()).scale(0.49);
      Axis third = Axis.values()[3 - face.getAxis().ordinal() - side.getAxis().ordinal()];
      Vec3 along = Vec3.atLowerCornerOf(Direction.fromAxisAndDirection(third, AxisDirection.POSITIVE).getNormal()).scale(0.5);
      Vec3 middle = centre.add(out).add(across);
      lines.add(middle.subtract(along));
      lines.add(middle.add(along));
   }

   private static void drawOutline(RenderLevelStageEvent event, Minecraft minecraft) {
      Vec3 camera = event.getCamera().getPosition();
      PoseStack pose = event.getPoseStack();
      Matrix4f matrix = pose.last().pose();
      Pose normals = pose.last();
      BufferSource buffers = minecraft.renderBuffers().bufferSource();
      VertexConsumer out = buffers.getBuffer(RenderType.lines());

      for (int i = 0; i + 1 < outline.size(); i += 2) {
         Vec3 a = outline.get(i).subtract(camera);
         Vec3 b = outline.get(i + 1).subtract(camera);
         Vec3 normal = b.subtract(a).normalize();

         for (Vec3 p : new Vec3[]{a, b}) {
            out.addVertex(matrix, (float)p.x, (float)p.y, (float)p.z)
               .setColor(0.55F, 0.9F, 1.0F, 0.7F)
               .setNormal(normals, (float)normal.x, (float)normal.y, (float)normal.z);
         }
      }

      buffers.endBatch(RenderType.lines());
   }

   private record ChunkDecals(List<Decal> decals, AABB bounds) {
   }
}

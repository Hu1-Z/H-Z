package com.concorddeco.client.wire;

import com.concorddeco.block.entity.WirePostBlockEntity;
import com.concorddeco.item.BarbedWireItem;
import com.concorddeco.network.WireNetwork;
import com.concorddeco.platform.ClientTime;
import com.concorddeco.wire.Snag;
import com.concorddeco.wire.Wire;
import com.concorddeco.wire.WireCutting;
import com.concorddeco.wire.WireIndex;
import com.concorddeco.wire.WireLink;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import org.joml.Matrix4f;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class WireClient {
   private static final double PICK_RADIUS = 0.15;
   @Nullable
   private static WireClient.Target target;
   @Nullable
   private static WireClient.Target cutting;
   private static int cutTicks;

   private WireClient() {
   }

   public static void pick(float partialTick) {
      target = null;
      Minecraft minecraft = Minecraft.getInstance();
      Entity camera = minecraft.getCameraEntity();
      if (camera != null && minecraft.level != null && minecraft.player != null && minecraft.gameMode != null && !minecraft.player.isSpectator()) {
         double reach = minecraft.player.blockInteractionRange();
         Vec3 eye = camera.getEyePosition(partialTick);
         Vec3 look = camera.getViewVector(partialTick);
         Vec3 end = eye.add(look.scale(reach));
         HitResult hit = minecraft.hitResult;
         double nearest = hit != null && hit.getType() != Type.MISS ? eye.distanceTo(hit.getLocation()) : reach;

         for (WirePostBlockEntity post : WireIndex.near(minecraft.level, new AABB(eye, end))) {
            for (WireLink link : post.ownedLinks()) {
               double t = Wire.clip(
                  eye, end, Wire.anchor(minecraft.level, post.getBlockPos(), link.here()), Wire.anchor(minecraft.level, link.other(), link.there()), 0.15
               );
               if (t >= 0.0 && t * reach < nearest) {
                  nearest = t * reach;
                  target = new WireClient.Target(post.getBlockPos(), link, eye.add(look.scale(nearest)));
               }
            }
         }

         if (target != null) {
            minecraft.hitResult = BlockHitResult.miss(
               target.point(), Direction.getNearest(look.x, look.y, look.z).getOpposite(), BlockPos.containing(target.point())
            );
            minecraft.crosshairPickEntity = null;
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer player = minecraft.player;
      boolean attacking = player != null && target != null && minecraft.screen == null && minecraft.options.keyAttack.isDown() && !player.isSpectator();
      if (attacking) {
         if (cutting == null || !cutting.same(target)) {
            cutting = target;
            cutTicks = 0;
            WireNetwork.startCutting(target.post(), target.link().id());
         }

         cutTicks++;
         if (cutTicks % 5 == 1) {
            player.swing(InteractionHand.MAIN_HAND);
         }
      } else if (cutting != null) {
         cutting = null;
         cutTicks = 0;
         if (player != null) {
            WireNetwork.stopCutting();
         }
      }
   }

   public static void renderOverlay(GuiGraphics graphics, float partialTick, int width, int height) {
      Minecraft minecraft = Minecraft.getInstance();
      if (cutting != null && minecraft.player != null && !minecraft.options.hideGui) {
         float progress = Mth.clamp((float)cutTicks / WireCutting.duration(minecraft.player), 0.0F, 1.0F);
         int x = width / 2 - 16;
         int y = height / 2 + 9;
         graphics.fill(x - 1, y - 1, x + 33, y + 3, -1610612736);
         graphics.fill(x, y, x + Math.round(32.0F * progress), y + 2, -2565928);
      }
   }

   public static void renderSnagOverlay(GuiGraphics graphics, float partialTick, int width, int height) {
      Minecraft minecraft = Minecraft.getInstance();
      float progress = minecraft.player == null ? -1.0F : Snag.progress(minecraft.player);
      if (!(progress < 0.0F) && !minecraft.options.hideGui) {
         Component hint = Component.translatable("hud.concord_deco.entangled");
         int y = height / 2 + 18;
         graphics.drawCenteredString(minecraft.font, hint, width / 2, y, -2056032);
         int x = width / 2 - 40;
         graphics.fill(x - 1, y + 11, x + 81, y + 15, -1610612736);
         graphics.fill(x, y + 12, x + Math.round(80.0F * progress), y + 14, -4177856);
      }
   }

   @SubscribeEvent
   public static void onRenderLevel(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_BLOCK_ENTITIES) {
         Minecraft minecraft = Minecraft.getInstance();
         LocalPlayer player = minecraft.player;
         if (player != null && minecraft.level != null) {
            PoseStack pose = event.getPoseStack();
            Vec3 camera = event.getCamera().getPosition();
            BufferSource buffers = minecraft.renderBuffers().bufferSource();
            pose.pushPose();
            pose.translate(-camera.x, -camera.y, -camera.z);
            if (target != null && !minecraft.options.hideGui) {
               outline(pose, buffers.getBuffer(RenderType.lines()), target.from(), target.to());
               buffers.endBatch(RenderType.lines());
            }

            ItemStack coil = player.getMainHandItem().getItem() instanceof BarbedWireItem
               ? player.getMainHandItem()
               : (player.getOffhandItem().getItem() instanceof BarbedWireItem ? player.getOffhandItem() : ItemStack.EMPTY);
            BarbedWireItem.Anchor anchor = coil.isEmpty() ? null : BarbedWireItem.anchorIn(coil, minecraft.level);
            if (anchor != null) {
               float partial = ClientTime.partialTick(event);
               RenderType type = WireRenderer.renderType(BarbedWireItem.pattern(coil));
               WireRenderer.strand(
                  pose,
                  buffers.getBuffer(type),
                  anchor.point(minecraft.level),
                  hand(minecraft, player, partial),
                  point -> LevelRenderer.getLightColor(minecraft.level, BlockPos.containing(point)),
                  1.0F
               );
               buffers.endBatch(type);
            }

            pose.popPose();
         }
      }
   }

   private static Vec3 hand(Minecraft minecraft, LocalPlayer player, float partial) {
      Vec3 look = player.getViewVector(partial);
      float yaw = player.getViewYRot(partial) * (float) (Math.PI / 180.0);
      Vec3 right = new Vec3(-Mth.cos(yaw), 0.0, -Mth.sin(yaw));
      return minecraft.options.getCameraType().isFirstPerson() && minecraft.getCameraEntity() == player
         ? player.getEyePosition(partial).add(look.scale(0.5)).add(right.scale(0.3)).add(0.0, -0.3, 0.0)
         : player.getPosition(partial).add(right.scale(0.4)).add(0.0, player.getBbHeight() * 0.45, 0.0);
   }

   private static void outline(PoseStack pose, VertexConsumer out, Vec3 a, Vec3 b) {
      Matrix4f matrix = pose.last().pose();
      Pose normals = pose.last();
      List<Vec3> curve = Wire.curve(a, b);
      double r = 0.09;
      Vec3[] offsets = new Vec3[]{new Vec3(0.0, r, 0.0), new Vec3(0.0, -r, 0.0)};

      for (int i = 1; i < curve.size(); i++) {
         Vec3 p0 = curve.get(i - 1);
         Vec3 p1 = curve.get(i);
         Vec3 direction = p1.subtract(p0).normalize();
         Vec3 side = direction.cross(new Vec3(0.0, 1.0, 0.0));
         side = side.lengthSqr() < 1.0E-4 ? new Vec3(r, 0.0, 0.0) : side.normalize().scale(r);

         for (Vec3 offset : new Vec3[]{offsets[0], offsets[1], side, side.reverse()}) {
            line(out, matrix, normals, p0.add(offset), p1.add(offset), direction);
         }
      }
   }

   private static void line(VertexConsumer out, Matrix4f matrix, Pose normals, Vec3 from, Vec3 to, Vec3 normal) {
      out.addVertex(matrix, (float)from.x, (float)from.y, (float)from.z)
         .setColor(0.0F, 0.0F, 0.0F, 0.4F)
         .setNormal(normals, (float)normal.x, (float)normal.y, (float)normal.z);
      out.addVertex(matrix, (float)to.x, (float)to.y, (float)to.z)
         .setColor(0.0F, 0.0F, 0.0F, 0.4F)
         .setNormal(normals, (float)normal.x, (float)normal.y, (float)normal.z);
   }

   private record Target(BlockPos post, WireLink link, Vec3 point) {
      boolean same(WireClient.Target other) {
         return this.post.equals(other.post) && this.link.id() == other.link.id();
      }

      Vec3 from() {
         return Wire.anchor(Minecraft.getInstance().level, this.post, this.link.here());
      }

      Vec3 to() {
         return Wire.anchor(Minecraft.getInstance().level, this.link.other(), this.link.there());
      }
   }
}

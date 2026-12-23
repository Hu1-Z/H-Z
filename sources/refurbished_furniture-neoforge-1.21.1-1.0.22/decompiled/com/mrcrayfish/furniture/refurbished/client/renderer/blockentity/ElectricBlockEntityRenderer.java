package com.mrcrayfish.furniture.refurbished.client.renderer.blockentity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.client.DeferredElectricRenderer;
import com.mrcrayfish.furniture.refurbished.client.ExtraModels;
import com.mrcrayfish.furniture.refurbished.client.LinkHandler;
import com.mrcrayfish.furniture.refurbished.electricity.Connection;
import com.mrcrayfish.furniture.refurbished.electricity.IElectricityNode;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class ElectricBlockEntityRenderer<T extends BlockEntity & IElectricityNode> implements BlockEntityRenderer<T> {
   private static final Set<Connection> DRAWN_CONNECTIONS = new HashSet<>();
   private static final int DEFAULT_COLOUR = -1;
   private static final int POWERED_COLOUR = -9652;
   private static final int CROSSING_ZONE_COLOUR = -3983818;
   private static final float POWER_NODE_SCALE = 1.5F;

   public ElectricBlockEntityRenderer(Context context) {
   }

   public void render(T node, float partialTick, PoseStack poseStack, MultiBufferSource source, int light, int overlay) {
      drawNodeAndConnections(node);
   }

   public static void drawNodeAndConnections(IElectricityNode node) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && LinkHandler.isHoldingWrench()) {
         DeferredElectricRenderer renderer = DeferredElectricRenderer.get();
         LinkHandler handler = LinkHandler.get();
         boolean isLookingAt = handler.isTargetNode(node);
         if (isLookingAt && !handler.isLinking() && !node.isNodeConnectionLimitReached()
            || handler.isLinkingNode(node)
            || handler.canLinkToNode(node.getNodeLevel(), node) && handler.isTargetNode(node)) {
            AABB box = node.getNodeInteractBox();
            int color = handler.getLinkColour(node.getNodeLevel());
            renderer.deferDraw((pose, consumer) -> {
               pose.pushPose();
               BlockPos pos = node.getNodePosition();
               pose.translate(pos.getX(), pos.getY(), pos.getZ());
               Matrix4f matrix = pose.last().pose();
               renderer.drawInvertedColouredBox(matrix, consumer, box.inflate(0.03125), color, 0.7F);
               pose.popPose();
            });
         }

         for (Connection connection : node.getNodeConnections()) {
            if (!DRAWN_CONNECTIONS.contains(connection)) {
               DRAWN_CONNECTIONS.add(connection);
               renderer.deferDraw((pose, consumer) -> {
                  pose.pushPose();
                  BlockPos pos = node.getNodePosition();
                  pose.translate(pos.getX(), pos.getY(), pos.getZ());
                  pose.translate(0.5, 0.5, 0.5);
                  Vec3 delta = Vec3.atLowerCornerOf(connection.getPosB().subtract(connection.getPosA()));
                  double yaw = Math.atan2(-delta.z, delta.x) + Math.PI;
                  double pitch = Math.atan2(delta.horizontalDistance(), delta.y) + (float) (Math.PI / 2);
                  boolean selected = !handler.isLinking() && connection.equals(handler.getTargetConnection());
                  int color = getConnectionColour(connection, node.getNodeLevel());
                  float offset = (float)(Math.sin(Util.getMillis() / 500.0) + 1.0) / 2.0F * 0.2F;
                  AABB boxx = new AABB(0.0, -0.03125, -0.03125, delta.length(), 0.03125, 0.03125);
                  pose.mulPose(Axis.YP.rotation((float)yaw));
                  pose.mulPose(Axis.ZP.rotation((float)pitch));
                  Matrix4f matrix = pose.last().pose();
                  renderer.drawColouredBox(matrix, consumer, boxx, color, 0.7F + offset);
                  renderer.drawColouredBox(matrix, consumer, boxx.inflate(0.03125), color, 0.5F + offset);
                  if (selected) {
                     renderer.drawColouredBox(matrix, consumer, boxx.inflate(0.03125), -1, 0.8F);
                  }

                  pose.popPose();
               });
            }
         }

         renderer.deferDraw((pose, consumer) -> {
            pose.pushPose();
            BlockPos pos = node.getNodePosition();
            pose.translate(pos.getX(), pos.getY(), pos.getZ());
            Matrix4f matrix = pose.last().pose();
            renderer.drawTexturedBox(matrix, consumer, node.getNodeInteractBox(), 0.0F, 0.0F, 0.25F, 0.25F);
            pose.popPose();
         });
      }
   }

   private static int getConnectionColour(Connection connection, Level level) {
      if (connection.isCrossingPowerableZone(level)) {
         return -3983818;
      } else {
         return connection.isPowered(level) ? -9652 : -1;
      }
   }

   private static BakedModel getNodeModel(IElectricityNode node) {
      if (node.isNodeConnectionLimitReached()) {
         return ExtraModels.ELECTRIC_NODE_ERROR.getModel();
      } else {
         LinkHandler handler = LinkHandler.get();
         if (handler.isLinking() && !handler.isLinkingNode(node)) {
            return handler.canLinkToNode(node.getNodeLevel(), node) ? ExtraModels.ELECTRIC_NODE_SUCCESS.getModel() : ExtraModels.ELECTRIC_NODE_ERROR.getModel();
         } else {
            return node.isNodePowered() ? ExtraModels.ELECTRIC_NODE_NEUTRAL.getModel() : ExtraModels.ELECTRIC_NODE_POWER.getModel();
         }
      }
   }

   public boolean shouldRenderOffScreen(T node) {
      return true;
   }

   public int getViewDistance() {
      return (Integer)Config.CLIENT.electricityViewDistance.get();
   }

   public AABB getRenderBoundingBox(T node) {
      return new AABB(node.getNodePosition()).inflate(((Integer)Config.CLIENT.electricityViewDistance.get()).intValue());
   }

   public static void clearDrawn() {
      DRAWN_CONNECTIONS.clear();
   }

   public static Set<Connection> getDrawnConnections() {
      return DRAWN_CONNECTIONS;
   }
}

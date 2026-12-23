package com.mrcrayfish.furniture.refurbished.client;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.math.Axis;
import com.mrcrayfish.framework.api.config.event.FrameworkConfigEvents;
import com.mrcrayfish.framework.api.config.event.FrameworkConfigEvents.Reload;
import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.ElectricBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.electricity.Connection;
import com.mrcrayfish.furniture.refurbished.electricity.IElectricityNode;
import com.mrcrayfish.furniture.refurbished.electricity.ISourceNode;
import com.mrcrayfish.furniture.refurbished.electricity.LinkHitResult;
import com.mrcrayfish.furniture.refurbished.electricity.NodeHitResult;
import com.mrcrayfish.furniture.refurbished.item.WrenchItem;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageDeleteLink;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import it.unimi.dsi.fastutil.Pair;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Intersectiond;
import org.joml.Matrix4f;
import org.joml.Vector3d;

public class LinkHandler {
   private static final ResourceLocation POWERABLE_AREA = Utils.resource("textures/misc/powerable_area.png");
   private static final ResourceLocation UNPOWERABLE_AREA = Utils.resource("textures/misc/unpowerable_area.png");
   private static final int DEFAULT_LINK_COLOUR = -1;
   private static final int SUCCESS_LINK_COLOUR = -4849844;
   private static final int ERROR_LINK_COLOUR = -3983818;
   private static final double NEAR_DISTANCE = 10.0;
   private static LinkHandler instance;
   @Nullable
   private BlockPos lastNodePos;
   private HitResult result;
   private double linkLength;
   private boolean linkInsideArea;
   private final Set<BlockPos> sourcePositions = new HashSet<>();
   private final Set<BlockPos> lastSourcePositions = new HashSet<>();
   private VoxelShape cachedPowerableAreaShape;

   public static LinkHandler get() {
      if (instance == null) {
         instance = new LinkHandler();
      }

      return instance;
   }

   private LinkHandler() {
      FrameworkConfigEvents.RELOAD.register((Reload)object -> {
         if (object == Config.SERVER) {
            this.lastSourcePositions.clear();
            this.cachedPowerableAreaShape = null;
         }
      });
   }

   public void setLinkingNode(BlockPos pos) {
      this.lastNodePos = pos;
   }

   public boolean isLinkingNode(IElectricityNode node) {
      return this.lastNodePos != null && this.lastNodePos.equals(node.getNodePosition());
   }

   public boolean isLinking() {
      return this.lastNodePos != null;
   }

   public boolean isLinkInsidePowerableArea() {
      return this.linkInsideArea;
   }

   @Nullable
   public IElectricityNode getLinkingNode(Level level) {
      if (this.lastNodePos == null) {
         return null;
      } else {
         LevelChunk chunk = level.getChunkAt(this.lastNodePos);
         if (chunk == null) {
            return null;
         } else {
            return chunk.getBlockEntities().get(this.lastNodePos) instanceof IElectricityNode node && node.isNodeValid() ? node : null;
         }
      }
   }

   public double getLinkLength() {
      return this.lastNodePos != null ? this.linkLength : 0.0;
   }

   public void beforeRender(float partialTick) {
      this.updateHitResult(partialTick);
      this.updatePowerSources();
      this.updateLinkState(partialTick);
   }

   private void updateHitResult(float partialTick) {
      HitResult last = this.result;
      this.result = null;
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null && mc.gameMode != null && mc.player.getMainHandItem().is((Item)ModItems.WRENCH.get())) {
         double range = mc.player.blockInteractionRange();
         HitResult newResult = WrenchItem.performNodeRaycast(mc.level, mc.player, range, partialTick);
         if (newResult.getType() == Type.MISS) {
            newResult = this.performLinkRaycast(mc.player, partialTick, range);
         }

         if (newResult.getType() != Type.MISS) {
            this.playHoverSound(last, newResult, mc.player, mc.level);
            this.result = newResult;
         }
      }
   }

   private void playHoverSound(@Nullable HitResult oldResult, @Nullable HitResult newResult, Player player, Level level) {
      if ((oldResult == null || !oldResult.equals(newResult)) && newResult instanceof LinkHitResult) {
         if (this.lastNodePos != null) {
            return;
         }

         Vec3 pos = newResult.getLocation();
         float pitch = 1.0F + 0.05F * level.random.nextFloat();
         level.playSound(player, pos.x, pos.y, pos.z, (SoundEvent)ModSounds.ITEM_WRENCH_HOVER_LINK.get(), SoundSource.BLOCKS, 1.0F, pitch);
      }
   }

   private void updatePowerSources() {
      this.sourcePositions.clear();
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         IElectricityNode linking = this.getLinkingNode(mc.level);
         this.addSourceNodePositions(this.sourcePositions, this.getLinkingNode(mc.level));
         IElectricityNode target = this.getTargetNode();
         if (linking != null && !linking.isSourceNode()) {
            if (target != null && target.isSourceNode()) {
               this.sourcePositions.clear();
            }

            if (this.sourcePositions.isEmpty()) {
               this.addSourceNodePositions(this.sourcePositions, target);
            }
         }

         if (linking == null && target == null) {
            Connection connection = this.getTargetConnection();
            if (connection != null && connection.isCrossingPowerableZone(mc.level)) {
               IElectricityNode a = connection.getNodeA(mc.level);
               IElectricityNode b = connection.getNodeB(mc.level);
               if (a != null && b != null) {
                  Set<BlockPos> delta = Sets.symmetricDifference(a.getPowerSources(), b.getPowerSources());
                  if (!delta.isEmpty()) {
                     this.sourcePositions.add(List.copyOf(delta).get(0));
                  }
               }
            }
         }
      }
   }

   private void updateLinkState(float partialTick) {
      this.linkInsideArea = false;
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.level != null) {
         if (this.sourcePositions.isEmpty()) {
            this.linkInsideArea = true;
         } else if (this.lastNodePos != null) {
            this.linkInsideArea = this.sourcePositions.stream().anyMatch(pos -> {
               AABB box = ISourceNode.createPowerableZone(mc.level, pos);
               return box.contains(this.lastNodePos.getCenter()) && box.contains(this.getLinkEnd(mc.player, partialTick));
            });
         } else if (this.result instanceof LinkHitResult hitResult) {
            Connection connection = hitResult.getConnection();
            Vec3 start = connection.getPosA().getCenter();
            Vec3 end = connection.getPosB().getCenter();
            this.linkInsideArea = this.sourcePositions.stream().anyMatch(pos -> {
               AABB box = ISourceNode.createPowerableZone(mc.level, pos);
               return box.contains(start) && box.contains(end);
            });
         }
      }
   }

   private void addSourceNodePositions(Set<BlockPos> positions, @Nullable IElectricityNode start) {
      if (start != null) {
         if (start.isSourceNode()) {
            positions.add(start.getNodePosition());
         } else {
            int searchLimit = (Integer)Config.SERVER.electricity.maximumNodesInNetwork.get();
            IElectricityNode.searchNodes(start, searchLimit, true, node -> !node.isSourceNode(), IElectricityNode::isSourceNode)
               .forEach(node -> positions.add(node.getNodePosition()));
         }
      }
   }

   public boolean isTargetNode(IElectricityNode node) {
      return this.result instanceof NodeHitResult nodeResult && nodeResult.getNode() == node;
   }

   @Nullable
   public IElectricityNode getTargetNode() {
      return this.result instanceof NodeHitResult nodeResult ? nodeResult.getNode() : null;
   }

   @Nullable
   public Connection getTargetConnection() {
      return this.result instanceof LinkHitResult linkResult ? linkResult.getConnection() : null;
   }

   public void render(Player player, PoseStack poseStack, BufferSource source, float partialTick) {
      if (!player.isAlive() || !isHoldingWrench()) {
         this.lastNodePos = null;
      }

      this.renderPowerableArea(poseStack, player, partialTick);
      if (this.lastNodePos != null) {
         this.renderUnfinishedLink(player, this.lastNodePos, partialTick);
      }
   }

   private void renderUnfinishedLink(Player player, BlockPos pos, float partialTick) {
      DeferredElectricRenderer renderer = DeferredElectricRenderer.get();
      renderer.deferDraw((pose, consumer) -> {
         Vec3 start = Vec3.atCenterOf(pos);
         Vec3 end = this.getLinkEnd(player, partialTick);
         Vec3 delta = end.subtract(start);
         this.linkLength = delta.length();
         double yaw = Math.atan2(-delta.z, delta.x) + Math.PI;
         double pitch = Math.atan2(delta.horizontalDistance(), delta.y) + (float) (Math.PI / 2);
         pose.pushPose();
         pose.translate(start.x, start.y, start.z);
         pose.mulPose(Axis.YP.rotation((float)yaw));
         pose.mulPose(Axis.ZP.rotation((float)pitch));
         int color = this.getLinkColour(player.level());
         Matrix4f matrix = pose.last().pose();
         renderer.drawColouredBox(matrix, consumer, new AABB(0.0, -0.03125, -0.03125, delta.length(), 0.03125, 0.03125), color, 0.8F);
         renderer.drawColouredBox(matrix, consumer, new AABB(0.0, -0.03125, -0.03125, delta.length(), 0.03125, 0.03125).inflate(0.03125), color, 0.6F);
         pose.popPose();
      });
   }

   private Vec3 getLinkEnd(Player player, float partialTick) {
      IElectricityNode node = this.getTargetNode();
      return node != null && !this.isLinkingNode(node) && this.canLinkToNode(player.level(), node)
         ? node.getNodePosition().getCenter()
         : player.getViewVector(partialTick).normalize().scale(1.5).add(player.getEyePosition(partialTick));
   }

   public int getLinkColour(Level level) {
      IElectricityNode linking = this.getLinkingNode(level);
      if (linking == null) {
         return -1;
      } else if (this.linkLength > 512.0) {
         return -3983818;
      } else {
         IElectricityNode target = this.getTargetNode();
         if (target != null && !this.isLinkingNode(target)) {
            return this.canLinkToNode(level, target) ? -4849844 : -3983818;
         } else {
            return !this.linkInsideArea ? -3983818 : -1;
         }
      }
   }

   public boolean canLinkToNode(Level level, IElectricityNode target) {
      if (this.lastNodePos != null) {
         IElectricityNode lastNode = this.getLinkingNode(level);
         if (lastNode != null && target != null && lastNode != target) {
            if (target.isSourceNode() && lastNode.isSourceNode()) {
               return false;
            }

            if (target.isNodeConnectionLimitReached()) {
               return false;
            }

            return !lastNode.isConnectedToNode(target);
         }
      }

      return false;
   }

   private HitResult performLinkRaycast(Player player, float partialTick, double range) {
      double closestDistance = Double.POSITIVE_INFINITY;
      Connection closestConnection = null;
      Vec3 hit = Vec3.ZERO;

      for (Connection connection : ElectricBlockEntityRenderer.getDrawnConnections()) {
         Vec3 rayStart = player.getEyePosition(partialTick);
         Vec3 rayEnd = rayStart.add(player.getViewVector(partialTick).normalize().scale(range));
         Vec3 linkStart = connection.getPosA().getCenter();
         Vec3 linkEnd = connection.getPosB().getCenter();
         Vector3d result = new Vector3d();
         double squareDistance = Intersectiond.findClosestPointsLineSegments(
            rayStart.x,
            rayStart.y,
            rayStart.z,
            rayEnd.x,
            rayEnd.y,
            rayEnd.z,
            linkStart.x,
            linkStart.y,
            linkStart.z,
            linkEnd.x,
            linkEnd.y,
            linkEnd.z,
            new Vector3d(),
            result
         );
         double distance = Math.sqrt(squareDistance);
         if (distance < 0.1 && distance < closestDistance) {
            closestDistance = distance;
            closestConnection = connection;
            hit = new Vec3(result.x, result.y, result.z);
         }
      }

      return new LinkHitResult(hit, closestConnection);
   }

   public boolean onWrenchLeftClick(Level level) {
      if (!this.isLinking() && this.result instanceof LinkHitResult linkResult) {
         Connection connection = linkResult.getConnection();
         if (connection != null) {
            Vec3 hit = linkResult.getLocation();
            level.playLocalSound(hit.x, hit.y, hit.z, (SoundEvent)ModSounds.ITEM_WRENCH_REMOVE_LINK.get(), SoundSource.BLOCKS, 1.0F, 1.0F, false);
            Network.getPlay().sendToServer(new MessageDeleteLink(connection.getPosA(), connection.getPosB()));
            return true;
         }
      }

      return false;
   }

   @Nullable
   private VoxelShape getPowerableAreaShape() {
      Minecraft mc = Minecraft.getInstance();
      if (this.sourcePositions.isEmpty() || mc.level == null) {
         return null;
      }

      if (this.lastSourcePositions.equals(this.sourcePositions)) {
         return this.cachedPowerableAreaShape;
      }

      this.sourcePositions
         .stream()
         .map(pos -> ISourceNode.createPowerableZone(mc.level, pos))
         .map(aabb -> {
            VoxelShape shape1 = Shapes.create(aabb);
            VoxelShape shape2 = Shapes.create(aabb.inflate(0.001));
            return Pair.of(shape1, shape2);
         })
         .reduce((p1, p2) -> {
            VoxelShape shape1 = Shapes.joinUnoptimized((VoxelShape)p1.first(), (VoxelShape)p2.first(), BooleanOp.OR);
            VoxelShape shape2 = Shapes.joinUnoptimized((VoxelShape)p1.second(), (VoxelShape)p2.second(), BooleanOp.OR);
            return Pair.of(shape1, shape2);
         })
         .map(pair -> Shapes.joinUnoptimized((VoxelShape)pair.first(), (VoxelShape)pair.second(), BooleanOp.ONLY_SECOND))
         .ifPresent(shape -> this.cachedPowerableAreaShape = shape);
      this.lastSourcePositions.clear();
      this.lastSourcePositions.addAll(this.sourcePositions);
      return this.cachedPowerableAreaShape;
   }

   private void renderPowerableArea(PoseStack poseStack, Player player, float partialTick) {
      VoxelShape areaShape = this.getPowerableAreaShape();
      if (areaShape != null) {
         Vec3 eyePos = player.getEyePosition(partialTick);
         double nearDistanceSqr = 100.0;
         float areaAlpha = !this.linkInsideArea
            ? 1.0F
            : areaShape.closestPointTo(eyePos)
               .map(vec -> vec.distanceToSqr(eyePos))
               .map(val -> 1.0F - (float)Mth.clamp(val / nearDistanceSqr, 0.0, 1.0))
               .orElse(0.0F);
         if (!(areaAlpha <= 0.0F)) {
            areaAlpha = 1.0F - (float)Math.pow(1.0F - areaAlpha, 5.0);
            Tesselator tesselator = Tesselator.getInstance();
            RenderSystem.enableBlend();
            RenderSystem.enableDepthTest();
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ZERO);
            RenderSystem.setShaderTexture(0, this.linkInsideArea ? POWERABLE_AREA : UNPOWERABLE_AREA);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.6F * areaAlpha);
            RenderSystem.depthMask(Minecraft.useShaderTransparency());
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.polygonOffset(-3.0F, -3.0F);
            RenderSystem.enablePolygonOffset();
            BufferBuilder builder = tesselator.begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
            areaShape.toAabbs().forEach(box -> this.drawTexturedBox(poseStack, builder, box));
            MeshData data = builder.build();
            if (data != null) {
               BufferUploader.drawWithShader(data);
            }

            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   private void drawTexturedBox(PoseStack poseStack, VertexConsumer consumer, AABB box) {
      Matrix4f matrix = poseStack.last().pose();
      float offset = (float)Util.getMillis() * 0.001F;
      float width = (float)(box.maxX - box.minX);
      float height = (float)(box.maxY - box.minY);
      if (width > 0.01) {
         consumer.addVertex(matrix, (float)box.minX, (float)box.minY, (float)box.minZ).setUv(0.0F, height + offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.minY, (float)box.minZ).setUv(width, height + offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.maxY, (float)box.minZ).setUv(width, offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.maxY, (float)box.minZ).setUv(0.0F, offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.minY, (float)box.maxZ).setUv(0.0F, height + offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.minY, (float)box.maxZ).setUv(width, height + offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.maxY, (float)box.maxZ).setUv(width, offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ).setUv(0.0F, offset);
      }

      width = (float)(box.maxZ - box.minZ);
      if (width > 0.01) {
         consumer.addVertex(matrix, (float)box.minX, (float)box.minY, (float)box.maxZ).setUv(0.0F, height + offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.minY, (float)box.minZ).setUv(width, height + offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.maxY, (float)box.minZ).setUv(width, offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.maxY, (float)box.maxZ).setUv(0.0F, offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.minY, (float)box.minZ).setUv(0.0F, height + offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.minY, (float)box.maxZ).setUv(width, height + offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ).setUv(width, offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.maxY, (float)box.minZ).setUv(0.0F, offset);
      }

      width = (float)(box.maxX - box.minX);
      height = (float)(box.maxZ - box.minZ);
      if (width > 0.01) {
         consumer.addVertex(matrix, (float)box.minX, (float)box.maxY, (float)box.minZ).setUv(0.0F, width + offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.maxY, (float)box.maxZ).setUv(height, width + offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.maxY, (float)box.maxZ).setUv(height, offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.maxY, (float)box.minZ).setUv(0.0F, offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.minY, (float)box.minZ).setUv(0.0F, height + offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.minY, (float)box.minZ).setUv(width, height + offset);
         consumer.addVertex(matrix, (float)box.maxX, (float)box.minY, (float)box.maxZ).setUv(width, offset);
         consumer.addVertex(matrix, (float)box.minX, (float)box.minY, (float)box.maxZ).setUv(0.0F, offset);
      }
   }

   public static boolean isHoldingWrench() {
      Minecraft mc = Minecraft.getInstance();
      return mc.player != null && mc.player.getMainHandItem().is((Item)ModItems.WRENCH.get());
   }
}

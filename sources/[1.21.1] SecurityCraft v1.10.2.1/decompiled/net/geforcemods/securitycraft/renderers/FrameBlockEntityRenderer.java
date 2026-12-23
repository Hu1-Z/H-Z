package net.geforcemods.securitycraft.renderers;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.blockentities.FrameBlockEntity;
import net.geforcemods.securitycraft.blockentities.SecurityCameraBlockEntity;
import net.geforcemods.securitycraft.blocks.FrameBlock;
import net.geforcemods.securitycraft.entity.camera.CameraFeed;
import net.geforcemods.securitycraft.entity.camera.FrameFeedHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.RenderStateShard.ShaderStateShard;
import net.minecraft.client.renderer.RenderType.CompositeState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class FrameBlockEntityRenderer implements BlockEntityRenderer<FrameBlockEntity> {
   private static final ResourceLocation CAMERA_NOT_FOUND = SecurityCraft.resLoc("textures/entity/frame/camera_not_found.png");
   private static final ResourceLocation INACTIVE = SecurityCraft.resLoc("textures/entity/frame/inactive.png");
   private static final ResourceLocation NO_REDSTONE_SIGNAL = SecurityCraft.resLoc("textures/entity/frame/no_redstone_signal.png");
   private static final Material NOISE_BACKGROUND = new Material(InventoryMenu.BLOCK_ATLAS, SecurityCraft.resLoc("entity/frame/noise_background"));
   private static final ResourceLocation SELECT_CAMERA = SecurityCraft.resLoc("textures/entity/frame/select_camera.png");
   private static final RenderType CAMERA_IN_FRAME_RENDER_TYPE = RenderType.create(
      "frame_shader",
      DefaultVertexFormat.POSITION_TEX,
      Mode.QUADS,
      1536,
      CompositeState.builder().setShaderState(new ShaderStateShard(ClientHandler::getFrameFeedShader)).createCompositeState(false)
   );
   public static final float MARGIN = 0.0625F;

   public FrameBlockEntityRenderer(Context ctx) {
   }

   public void render(FrameBlockEntity be, float partialTicks, PoseStack pose, MultiBufferSource buffer, int packedLight, int packedOverlay) {
      Minecraft mc = Minecraft.getInstance();
      Player player = mc.player;
      if (!be.isDisabled() && (be.isOwnedBy(player) || be.isAllowed(player)) && !be.getCameraPositions().isEmpty()) {
         Level level = be.getLevel();
         BlockState state = be.getBlockState();
         GlobalPos cameraPos = be.getCurrentCamera();
         Direction direction = (Direction)state.getValue(FrameBlock.FACING);
         Vec3i normal = direction.getNormal();
         Vector4f innerVertices;
         Vector4f outerVertices;
         switch (direction) {
            case NORTH:
               innerVertices = new Vector4f(0.0625F, 0.9375F, 0.05F, 0.05F);
               outerVertices = new Vector4f(0.0625F, 0.9375F, 0.045F, 0.045F);
               break;
            case SOUTH:
               innerVertices = new Vector4f(0.9375F, 0.0625F, 0.95F, 0.95F);
               outerVertices = new Vector4f(0.9375F, 0.0625F, 0.955F, 0.955F);
               break;
            case WEST:
               innerVertices = new Vector4f(0.05F, 0.05F, 0.9375F, 0.0625F);
               outerVertices = new Vector4f(0.045F, 0.045F, 0.9375F, 0.0625F);
               break;
            case EAST:
               innerVertices = new Vector4f(0.95F, 0.95F, 0.0625F, 0.9375F);
               outerVertices = new Vector4f(0.955F, 0.955F, 0.0625F, 0.9375F);
               break;
            default:
               innerVertices = new Vector4f(0.0F, 1.0F, 0.0F, 1.0F);
               outerVertices = new Vector4f(0.0F, 1.0F, 0.0F, 1.0F);
         }

         if (cameraPos == null) {
            this.renderSolidTexture(pose, buffer, SELECT_CAMERA, innerVertices, packedLight, normal);
         } else if (be.redstoneSignalDisabled()) {
            this.renderNoise(pose, buffer, innerVertices, packedLight, normal);
            this.renderCutoutTexture(pose, buffer, NO_REDSTONE_SIGNAL, outerVertices, packedLight, normal);
         } else if (!be.hasClientInteracted()) {
            this.renderNoise(pose, buffer, innerVertices, packedLight, normal);
            this.renderCutoutTexture(pose, buffer, INACTIVE, outerVertices, packedLight, normal);
         } else {
            CameraFeed feed = FrameFeedHandler.getFeed(cameraPos);
            if (!(
               feed != null
                  && feed.isFrameLinked(be)
                  && level.isLoaded(cameraPos.pos())
                  && level.getBlockEntity(cameraPos.pos()) instanceof SecurityCameraBlockEntity cameraBlockEntity
            )) {
               this.renderSolidTexture(pose, buffer, CAMERA_NOT_FOUND, innerVertices, packedLight, normal);
            } else if (!FrameFeedHandler.isCapturingCamera()) {
               RenderTarget target = feed.renderTarget();
               ShaderInstance shader = ClientHandler.getFrameFeedShader();
               float xStart = innerVertices.x;
               float xEnd = innerVertices.y;
               float zStart = innerVertices.z;
               float zEnd = innerVertices.w;
               shader.setSampler("DiffuseSampler", target.getColorTextureId());
               if (shader.MODEL_VIEW_MATRIX != null) {
                  shader.MODEL_VIEW_MATRIX.set(pose.last().pose());
               }

               if (shader.PROJECTION_MATRIX != null) {
                  shader.PROJECTION_MATRIX.set(mc.gameRenderer.getProjectionMatrix(90.0));
               }

               shader.apply();
               Matrix4f lastPose = pose.last().pose();
               VertexConsumer bufferBuilder = buffer.getBuffer(CAMERA_IN_FRAME_RENDER_TYPE);
               bufferBuilder.addVertex(lastPose, xStart, 0.0625F, zStart).setUv(1.0F, 0.0F).setColor(16777215);
               bufferBuilder.addVertex(lastPose, xStart, 0.9375F, zStart).setUv(1.0F, 1.0F).setColor(16777215);
               bufferBuilder.addVertex(lastPose, xEnd, 0.9375F, zEnd).setUv(0.0F, 1.0F).setColor(16777215);
               bufferBuilder.addVertex(lastPose, xEnd, 0.0625F, zEnd).setUv(0.0F, 0.0F).setColor(16777215);
               shader.clear();
               if (buffer instanceof BufferSource bufferSource) {
                  bufferSource.endBatch();
               } else {
                  mc.levelRenderer.renderBuffers.bufferSource().endBatch();
               }

               ItemStack lens = cameraBlockEntity.getLensContainer().getItem(0);
               if (lens.has(DataComponents.DYED_COLOR)) {
                  this.renderOverlay(
                     pose, buffer, ((DyedItemColor)lens.get(DataComponents.DYED_COLOR)).rgb() + (cameraBlockEntity.getOpacity() << 24), innerVertices
                  );
               }
            }
         }
      }
   }

   private void renderNoise(PoseStack pose, MultiBufferSource buffer, Vector4f vertices, int packedLight, Vec3i normal) {
      this.renderTexture(pose, buffer, NOISE_BACKGROUND.buffer(buffer, RenderType::entitySolid), vertices, packedLight, normal, 0.0625F, 0.9375F);
   }

   private void renderSolidTexture(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture, Vector4f vertices, int packedLight, Vec3i normal) {
      this.renderTexture(pose, buffer, buffer.getBuffer(RenderType.entitySolid(texture)), vertices, packedLight, normal);
   }

   private void renderCutoutTexture(PoseStack pose, MultiBufferSource buffer, ResourceLocation texture, Vector4f vertices, int packedLight, Vec3i normal) {
      this.renderTexture(pose, buffer, buffer.getBuffer(RenderType.entityCutout(texture)), vertices, packedLight, normal);
   }

   private void renderTexture(PoseStack pose, MultiBufferSource buffer, VertexConsumer bufferBuilder, Vector4f vertices, int packedLight, Vec3i normal) {
      this.renderTexture(pose, buffer, bufferBuilder, vertices, packedLight, normal, 0.0F, 1.0F);
   }

   private void renderTexture(
      PoseStack pose, MultiBufferSource buffer, VertexConsumer bufferBuilder, Vector4f vertices, int packedLight, Vec3i normal, float minUv, float maxUv
   ) {
      Pose last = pose.last();
      Matrix4f lastPose = last.pose();
      float xStart = vertices.x;
      float xEnd = vertices.y;
      float zStart = vertices.z;
      float zEnd = vertices.w;
      int nx = normal.getX();
      int ny = normal.getY();
      int nz = normal.getZ();
      bufferBuilder.addVertex(lastPose, xStart, 0.0625F, zStart)
         .setUv(maxUv, maxUv)
         .setColor(16777215)
         .setLight(packedLight)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setNormal(last, nx, ny, nz);
      bufferBuilder.addVertex(lastPose, xStart, 0.9375F, zStart)
         .setUv(maxUv, minUv)
         .setColor(16777215)
         .setLight(packedLight)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setNormal(last, nx, ny, nz);
      bufferBuilder.addVertex(lastPose, xEnd, 0.9375F, zEnd)
         .setUv(minUv, minUv)
         .setColor(16777215)
         .setLight(packedLight)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setNormal(last, nx, ny, nz);
      bufferBuilder.addVertex(lastPose, xEnd, 0.0625F, zEnd)
         .setUv(minUv, maxUv)
         .setColor(16777215)
         .setLight(packedLight)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setNormal(last, nx, ny, nz);
      if (buffer instanceof BufferSource bufferSource) {
         bufferSource.endBatch();
      }
   }

   private void renderOverlay(PoseStack pose, MultiBufferSource buffer, int color, Vector4f vertices) {
      VertexConsumer bufferBuilder = buffer.getBuffer(RenderType.gui());
      float xStart = vertices.x;
      float xEnd = vertices.y;
      float zStart = vertices.z;
      float zEnd = vertices.w;
      Matrix4f lastPose = pose.last().pose();
      bufferBuilder.addVertex(lastPose, xStart, 0.0625F, zStart).setColor(color);
      bufferBuilder.addVertex(lastPose, xStart, 0.9375F, zStart).setColor(color);
      bufferBuilder.addVertex(lastPose, xEnd, 0.9375F, zEnd).setColor(color);
      bufferBuilder.addVertex(lastPose, xEnd, 0.0625F, zEnd).setColor(color);
      if (buffer instanceof BufferSource bufferSource) {
         bufferSource.endBatch();
      }
   }
}

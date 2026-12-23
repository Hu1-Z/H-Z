package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.item.PatchItem;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.GoggleDefinition;
import com.raiiiden.fracturepoint.pack.PatchDefinition;
import com.raiiiden.fracturepoint.pack.TubeGlow;
import com.raiiiden.fracturepoint.pack.VisionDefinition;
import com.raiiiden.packengine.client.armor.ArmorBonePose;
import com.raiiiden.packengine.client.geo.GeoAssets;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer;
import com.raiiiden.packengine.client.geo.GeoMeshRenderer.BoneHook;
import com.raiiiden.packengine.engine.anim.BonePose;
import com.raiiiden.packengine.engine.geo.GeoBone;
import com.raiiiden.packengine.engine.geo.GeoModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

public final class Attachments {
   private static final ResourceLocation LENS_GLOW = FracturePoint.id("textures/misc/lens_glow.png");
   private static final ResourceLocation IR_HALO = FracturePoint.id("textures/misc/ir_halo.png");
   private static final float HALO_SPILL = 0.09375F;

   private Attachments() {
   }

   public static void rotate(PoseStack stack, float[] degrees) {
      if (degrees != null) {
         if (degrees[2] != 0.0F) {
            stack.mulPose(Axis.ZP.rotationDegrees(degrees[2]));
         }

         if (degrees[1] != 0.0F) {
            stack.mulPose(Axis.YP.rotationDegrees(-degrees[1]));
         }

         if (degrees[0] != 0.0F) {
            stack.mulPose(Axis.XP.rotationDegrees(-degrees[0]));
         }
      }
   }

   public static void translatePixels(PoseStack stack, float[] pixels) {
      if (pixels != null) {
         stack.translate(-pixels[0] / 16.0F, pixels[1] / 16.0F, pixels[2] / 16.0F);
      }
   }

   public static void drawGoggles(
      ArmorBonePose mount,
      ArmorDefinition.GoggleMount spec,
      float[] offset,
      boolean flipped,
      ResourceLocation model,
      ResourceLocation texture,
      String goggleMountBone,
      GoggleDefinition.@Nullable Lowered lowered,
      float down,
      @Nullable BonePose pose,
      MultiBufferSource buffers,
      int light
   ) {
      GeoModel geo = GeoAssets.model(model);
      if (geo != null && texture != null) {
         PoseStack stack = goggleStack(mount, spec, offset, flipped, geo, goggleMountBone, lowered, down);
         GeoMeshRenderer.render(
            geo, pose, stack, buffers.getBuffer(RenderType.armorCutoutNoCull(texture)), light, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F, null
         );
      }
   }

   public static void drawAccessory(
      ArmorBonePose mount,
      ResourceLocation model,
      ResourceLocation texture,
      String accessoryMountBone,
      String tiltBone,
      float tilt,
      String lampBone,
      @Nullable Consumer<Matrix4f> lampPose,
      MultiBufferSource buffers,
      int light
   ) {
      GeoModel geo = GeoAssets.model(model);
      if (geo != null && texture != null) {
         PoseStack stack = accessoryStack(mount, geo, accessoryMountBone);
         GeoMeshRenderer.render(
            geo,
            (BonePose)null,
            stack,
            buffers.getBuffer(RenderType.armorCutoutNoCull(texture)),
            light,
            OverlayTexture.NO_OVERLAY,
            1.0F,
            1.0F,
            1.0F,
            1.0F,
            tiltHook(tiltBone, tilt, lampBone, lampPose)
         );
      }
   }

   public static PoseStack accessoryStack(ArmorBonePose mount, GeoModel geo, String accessoryMountBone) {
      PoseStack stack = mount.atPivot();
      GeoBone origin = accessoryMountBone.isBlank() ? null : geo.bone(accessoryMountBone);
      if (origin != null) {
         stack.translate(-origin.pivotX / 16.0F, -origin.pivotY / 16.0F, -origin.pivotZ / 16.0F);
      }

      return stack;
   }

   public static @Nullable BoneHook tiltHook(String tiltBone, float tilt) {
      return tiltHook(tiltBone, tilt, "", null);
   }

   public static @Nullable BoneHook tiltHook(String tiltBone, float tilt, String lampBone, @Nullable Consumer<Matrix4f> lampPose) {
      boolean tilting = tilt != 0.0F && !tiltBone.isBlank();
      return !tilting && lampPose == null ? null : (model, index, stack) -> {
         GeoBone bone = model.bone(index);
         if (tilting && bone.name.equals(tiltBone)) {
            Quaternionf rest = new Quaternionf();

            for (GeoBone at = bone; at != null; at = at.parent >= 0 ? model.bone(at.parent) : null) {
               rest.premul(new Quaternionf().rotationZYX(at.rotZ, at.rotY, at.rotX));
            }

            Vector3f axis = rest.conjugate().transform(new Vector3f(1.0F, 0.0F, 0.0F)).normalize();
            stack.translate(bone.pivotX / 16.0F, bone.pivotY / 16.0F, bone.pivotZ / 16.0F);
            stack.mulPose(new Quaternionf().rotationAxis((float)Math.toRadians(tilt), axis));
            stack.translate(-bone.pivotX / 16.0F, -bone.pivotY / 16.0F, -bone.pivotZ / 16.0F);
         }

         if (lampPose != null && bone.name.equals(lampBone)) {
            lampPose.accept(new Matrix4f(stack.last().pose()));
         }

         return bone.neverRender ? 1 : 0;
      };
   }

   public static List<float[]> drawGoggleGlow(
      ArmorBonePose mount,
      ArmorDefinition.GoggleMount spec,
      float[] offset,
      boolean flipped,
      ResourceLocation model,
      String goggleMountBone,
      GoggleDefinition.@Nullable Lowered lowered,
      float down,
      @Nullable BonePose pose,
      TubeGlow glow,
      int rgb,
      MultiBufferSource buffers
   ) {
      GeoModel geo = GeoAssets.model(model);
      return geo == null
         ? List.of()
         : drawGlow(goggleStack(mount, spec, offset, flipped, geo, goggleMountBone, lowered, down), geo, -1, pose, glow, rgb, buffers);
   }

   private static PoseStack goggleStack(
      ArmorBonePose mount,
      ArmorDefinition.GoggleMount spec,
      float[] offset,
      boolean flipped,
      GeoModel geo,
      String goggleMountBone,
      GoggleDefinition.@Nullable Lowered lowered,
      float down
   ) {
      PoseStack stack = mount.atPivot();
      translatePixels(stack, offset);
      rotate(stack, spec.rotation());
      if (flipped && lowered == null) {
         rotate(stack, spec.flipRotation());
      }

      GeoBone origin = goggleMountBone.isBlank() ? null : geo.bone(goggleMountBone);
      if (origin != null) {
         stack.translate(-origin.pivotX / 16.0F, -origin.pivotY / 16.0F, -origin.pivotZ / 16.0F);
      }

      if (lowered != null && down > 0.0F) {
         float bow = (float)Math.sin(Math.PI * down);
         float[] move = new float[3];
         float[] turn = new float[3];
         float[] back = new float[3];

         for (int i = 0; i < 3; i++) {
            move[i] = lowered.offset()[i] * down + lowered.arc()[i] * bow;
            turn[i] = lowered.rotation()[i] * down;
            back[i] = -lowered.pivot()[i];
         }

         translatePixels(stack, move);
         translatePixels(stack, lowered.pivot());
         rotate(stack, turn);
         translatePixels(stack, back);
      }

      return stack;
   }

   public static List<float[]> drawBoneGlow(ArmorBonePose bone, @Nullable GeoModel model, TubeGlow glow, int rgb, MultiBufferSource buffers) {
      PoseStack stack = bone.atPivot();
      GeoBone geo = bone.bone();
      stack.translate(-geo.pivotX / 16.0F, -geo.pivotY / 16.0F, -geo.pivotZ / 16.0F);
      return drawGlow(stack, model, model == null ? -1 : geo.index, null, glow, rgb, buffers);
   }

   public static List<float[]> drawGlowAt(PoseStack stack, GeoModel model, int root, @Nullable BonePose pose, TubeGlow glow, int rgb, MultiBufferSource buffers) {
      return drawGlow(stack, model, root, pose, glow, rgb, buffers);
   }

   private static List<float[]> drawGlow(
      PoseStack stack, @Nullable GeoModel model, int root, @Nullable BonePose bonePose, TubeGlow glow, int rgb, MultiBufferSource buffers
   ) {
      VertexConsumer buffer = buffers.getBuffer(RenderType.eyes(LENS_GLOW));
      float strength = Math.min(1.0F, glow.intensity() * 1.6F);
      float r = (rgb >> 16 & 0xFF) / 255.0F * strength;
      float g = (rgb >> 8 & 0xFF) / 255.0F * strength;
      float b = (rgb & 0xFF) / 255.0F * strength;
      Matrix4f pose = stack.last().pose();
      List<float[]> faces = LensGlow.faces(model, root, bonePose, glow);
      List<float[]> lights = new ArrayList<>();
      Vector3f back = pose.transformDirection(new Vector3f(0.0F, 0.0F, 1.0F));
      if (back.lengthSquared() > 1.0E-8F) {
         back.normalize();
      }

      for (float[] face : faces) {
         glowVertex(buffer, pose, face, 0, 0.0F, 0.0F, r, g, b);
         glowVertex(buffer, pose, face, 1, 1.0F, 0.0F, r, g, b);
         glowVertex(buffer, pose, face, 2, 1.0F, 1.0F, r, g, b);
         glowVertex(buffer, pose, face, 3, 0.0F, 1.0F, r, g, b);
         glowVertex(buffer, pose, face, 3, 0.0F, 1.0F, r, g, b);
         glowVertex(buffer, pose, face, 2, 1.0F, 1.0F, r, g, b);
         glowVertex(buffer, pose, face, 1, 1.0F, 0.0F, r, g, b);
         glowVertex(buffer, pose, face, 0, 0.0F, 0.0F, r, g, b);
      }

      for (float[] lens : glow.lenses()) {
         Vector3f centre = pose.transformPosition(new Vector3f(-lens[0] / 16.0F, lens[1] / 16.0F, lens[2] / 16.0F));
         lights.add(new float[]{centre.x, centre.y, centre.z, back.x, back.y, back.z});
      }

      return lights;
   }

   private static void glowVertex(VertexConsumer buffer, Matrix4f pose, float[] face, int corner, float u, float v, float r, float g, float bl) {
      Vector4f p = pose.transform(new Vector4f(face[corner * 3], face[corner * 3 + 1], face[corner * 3 + 2], 1.0F));
      buffer.addVertex(p.x(), p.y(), p.z(), argb(r, g, bl), u, v, OverlayTexture.NO_OVERLAY, 15728880, 0.0F, 0.0F, -1.0F);
   }

   public static void drawPatch(ArmorBonePose bone, PatchPlacement.Spot spot, ItemStack patch, MultiBufferSource buffers, int light) {
      if (patch.getItem() instanceof PatchItem item) {
         ResourceLocation texture = PatchTextures.texture(patch);
         if (texture != null) {
            PatchDefinition definition = item.definition();
            boolean shining = definition.infrared()
               && (VisionClient.isOnKind(VisionDefinition.Kind.NIGHT_VISION) || VisionClient.isOnKind(VisionDefinition.Kind.DIGITAL));
            int patchLight = !definition.glow() && !shining ? light : 15728880;
            PoseStack stack = bone.atPivot();
            Matrix4f pose = new Matrix4f(stack.last().pose()).mul(spot.frame());
            Matrix3f normalMatrix = new Matrix3f(stack.last().normal()).mul(new Matrix3f(spot.frame()));
            Vector3f normal = normalMatrix.transform(new Vector3f(0.0F, 0.0F, -1.0F)).normalize();
            float w = spot.halfWidth();
            float h = spot.halfHeight();
            VertexConsumer buffer = buffers.getBuffer(RenderType.armorCutoutNoCull(texture));
            quad(buffer, pose, normal, w, h, 0.0F, 1.0F, patchLight);
            if (shining) {
               VertexConsumer glow = buffers.getBuffer(BacklightType.onModel(texture));
               quad(glow, pose, normal, w, h, -2.5E-4F, 1.0F, 15728880);
               quad(glow, pose, normal, w, h, -5.0E-4F, 1.0F, 15728880);
               VertexConsumer halo = buffers.getBuffer(BacklightType.onModel(IR_HALO));
               quad(halo, pose, normal, w + 0.09375F, h + 0.09375F, -7.5E-4F, 0.55F, 15728880);
            }
         }
      }
   }

   private static void quad(VertexConsumer buffer, Matrix4f pose, Vector3f normal, float w, float h, float z, float shade, int light) {
      vertex(buffer, pose, normal, -w, h, z, 0.0F, 0.0F, shade, light);
      vertex(buffer, pose, normal, w, h, z, 1.0F, 0.0F, shade, light);
      vertex(buffer, pose, normal, w, -h, z, 1.0F, 1.0F, shade, light);
      vertex(buffer, pose, normal, -w, -h, z, 0.0F, 1.0F, shade, light);
   }

   private static int argb(float r, float g, float b) {
      return ARGB32.colorFromFloat(1.0F, Math.min(1.0F, r), Math.min(1.0F, g), Math.min(1.0F, b));
   }

   private static void vertex(VertexConsumer buffer, Matrix4f pose, Vector3f normal, float x, float y, float z, float u, float v, float shade, int light) {
      Vector4f p = pose.transform(new Vector4f(x, y, z, 1.0F));
      buffer.addVertex(p.x(), p.y(), p.z(), argb(shade, shade, shade), u, v, OverlayTexture.NO_OVERLAY, light, normal.x(), normal.y(), normal.z());
   }
}

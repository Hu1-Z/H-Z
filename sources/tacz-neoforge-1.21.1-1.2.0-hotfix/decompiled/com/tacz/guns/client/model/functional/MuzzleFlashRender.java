package com.tacz.guns.client.model.functional;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAttachment;
import com.tacz.guns.api.item.attachment.AttachmentType;
import com.tacz.guns.api.modifier.JsonProperty;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.IFunctionalRenderer;
import com.tacz.guns.client.model.SlotModel;
import com.tacz.guns.client.model.bedrock.BedrockModel;
import com.tacz.guns.client.particle.ThirdPersonMuzzleParticleManager;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.pojo.display.gun.MuzzleFlash;
import com.tacz.guns.compat.iris.IrisCompat;
import com.tacz.guns.resource.modifier.custom.SilenceModifier;
import com.tacz.guns.util.time.GunTime;
import it.unimi.dsi.fastutil.Pair;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public class MuzzleFlashRender implements IFunctionalRenderer {
   private static final SlotModel MUZZLE_FLASH_MODEL = new SlotModel(true);
   private static final long TIME_RANGE = 50L;
   public static boolean isSelf = false;
   private static long shootTimeStamp = -1L;
   private static float muzzleFlashRandomRotate = 0.0F;
   private static Matrix3f muzzleFlashNormal = new Matrix3f();
   private static Matrix4f muzzleFlashPose = new Matrix4f();
   private static final Map<LivingEntity, Long> TP_SHOOT_TIMESTAMPS = new WeakHashMap<>();
   private final BedrockGunModel bedrockGunModel;

   public MuzzleFlashRender(BedrockGunModel bedrockGunModel) {
      this.bedrockGunModel = bedrockGunModel;
   }

   public static void onShoot() {
      shootTimeStamp = GunTime.nowMillis();
      muzzleFlashRandomRotate = (float)(Math.random() * 360.0);
   }

   public static void onEntityShoot(LivingEntity entity) {
      TP_SHOOT_TIMESTAMPS.put(entity, GunTime.nowMillis());
   }

   public static void resetTimestamps() {
      shootTimeStamp = -1L;
      TP_SHOOT_TIMESTAMPS.clear();
   }

   private static void renderMuzzleFlash(GunDisplayInstance display, PoseStack poseStack, BedrockModel bedrockModel, long time, MultiBufferSource bufferSource) {
      MuzzleFlash muzzleFlash = display.getMuzzleFlash();
      if (muzzleFlash != null) {
         muzzleFlashNormal = new Matrix3f(poseStack.last().normal());
         muzzleFlashPose = new Matrix4f(poseStack.last().pose());
         bedrockModel.delegateRender((poseStack1, vertexConsumer1, transformType1, light, overlay) -> doRender(light, overlay, muzzleFlash, time, bufferSource));
      }
   }

   private static void doRender(int light, int overlay, MuzzleFlash muzzleFlash, long time, MultiBufferSource bufferSource) {
      if (muzzleFlashNormal != null && muzzleFlashPose != null) {
         float scale = 0.5F * muzzleFlash.getScale();
         float scaleTime = 25.0F;
         scale = (float)time < scaleTime ? scale * ((float)time / scaleTime) : scale;
         MultiBufferSource multiBufferSource = bufferSource;
         PoseStack poseStack2 = new PoseStack();
         poseStack2.last().normal().mul(muzzleFlashNormal);
         poseStack2.last().pose().mul(muzzleFlashPose);
         poseStack2.pushPose();
         poseStack2.scale(scale, scale, scale);
         poseStack2.mulPose(Axis.ZP.rotationDegrees(muzzleFlashRandomRotate));
         poseStack2.translate(0.0F, -1.0F, 0.0F);
         RenderType renderTypeBg = RenderType.entityTranslucent(muzzleFlash.getTexture());
         MUZZLE_FLASH_MODEL.renderToBuffer(poseStack2, multiBufferSource.getBuffer(renderTypeBg), light, overlay);
         poseStack2.popPose();
         poseStack2.pushPose();
         poseStack2.scale(scale / 2.0F, scale / 2.0F, scale / 2.0F);
         poseStack2.mulPose(Axis.ZP.rotationDegrees(muzzleFlashRandomRotate));
         poseStack2.translate(0.0, -0.9, 0.0);
         renderTypeBg = RenderType.energySwirl(muzzleFlash.getTexture(), 1.0F, 1.0F);
         MUZZLE_FLASH_MODEL.renderToBuffer(poseStack2, multiBufferSource.getBuffer(renderTypeBg), light, overlay);
         poseStack2.popPose();
      }
   }

   @Override
   public void render(PoseStack poseStack, VertexConsumer vertexBuffer, ItemDisplayContext transformType, int light, int overlay) {
   }

   @Override
   public void render(
      PoseStack poseStack, VertexConsumer vertexBuffer, ItemDisplayContext transformType, int light, int overlay, MultiBufferSource bufferSource
   ) {
      if (!IrisCompat.isRenderShadow()) {
         long time;
         if (transformType.firstPerson()) {
            if (!isSelf) {
               return;
            }

            if (!GunTime.isWithin(shootTimeStamp, 51L)) {
               return;
            }

            time = GunTime.nowMillis() - shootTimeStamp;
         } else {
            LivingEntity entity = ThirdPersonMuzzleParticleManager.currentEntity;
            if (entity == null) {
               return;
            }

            Long ts = TP_SHOOT_TIMESTAMPS.get(entity);
            if (ts == null) {
               return;
            }

            time = GunTime.nowMillis() - ts;
            if (time < 0L || time > 50L) {
               TP_SHOOT_TIMESTAMPS.remove(entity);
               return;
            }
         }

         ItemStack currentGunItem = this.bedrockGunModel.getCurrentGunItem();
         TimelessAPI.getGunDisplay(currentGunItem)
            .ifPresent(
               display -> {
                  MuzzleFlash muzzleFlash = display.getMuzzleFlash();
                  if (muzzleFlash != null) {
                     if (!muzzleFlash.isRenew()) {
                        ItemStack muzzleAttachment = this.bedrockGunModel.getCurrentAttachmentItem().get(AttachmentType.MUZZLE);
                        IAttachment iAttachment = IAttachment.getIAttachmentOrNull(muzzleAttachment);
                        if (iAttachment != null) {
                           ResourceLocation attachmentId = iAttachment.getAttachmentId(muzzleAttachment);
                           TimelessAPI.getCommonAttachmentIndex(attachmentId)
                              .ifPresent(
                                 index -> {
                                    Map<String, JsonProperty<?>> modifier = index.getData().getModifier();
                                    if (!modifier.containsKey(SilenceModifier.ID)
                                       || !(modifier.get(SilenceModifier.ID).getValue() instanceof Pair<?, ?> pair && (Boolean)pair.right())) {
                                       renderMuzzleFlash(display, poseStack, this.bedrockGunModel, time, bufferSource);
                                    }
                                 }
                              );
                        } else {
                           renderMuzzleFlash(display, poseStack, this.bedrockGunModel, time, bufferSource);
                        }
                     }
                  }
               }
            );
      }
   }
}

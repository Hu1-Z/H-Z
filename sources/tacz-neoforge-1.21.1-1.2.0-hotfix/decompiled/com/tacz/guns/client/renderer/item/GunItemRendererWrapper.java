package com.tacz.guns.client.renderer.item;

import com.github.mcmodderanchor.simplebedrockmodel.v1.client.handler.FirstPersonRenderHandler;
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.resource.pojo.ParticleEffectData;
import com.github.mcmodderanchor.simplebedrockmodel.v1.particle.firstperson.FirstPersonParticleSystem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.animation.statemachine.LuaAnimationStateMachine;
import com.tacz.guns.api.client.event.BeforeRenderHandEvent;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.client.animation.screen.RefitTransform;
import com.tacz.guns.client.animation.statemachine.GunAnimationStateContext;
import com.tacz.guns.client.event.CameraSetupEvent;
import com.tacz.guns.client.event.FirstPersonRenderGunEvent;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.IFunctionalRenderer;
import com.tacz.guns.client.model.SlotModel;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.model.functional.MuzzleFlashRender;
import com.tacz.guns.client.model.functional.ShellRender;
import com.tacz.guns.client.particle.MuzzleParticleManager;
import com.tacz.guns.client.particle.ThirdPersonMuzzleParticleManager;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.util.FirstPersonRenderMath;
import com.tacz.guns.client.util.ParticleRenderMath;
import com.tacz.guns.util.RenderDistance;
import com.tacz.guns.util.math.MathUtil;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import org.apache.commons.lang3.tuple.Pair;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class GunItemRendererWrapper extends AnimateGeoItemRenderer<BedrockGunModel, GunAnimationStateContext> {
   private static final SlotModel SLOT_GUN_MODEL = new SlotModel();
   private static BedrockGunModel lastModel = null;
   public static final Vector3f muzzleRenderOffset = new Vector3f();

   public GunAnimationStateContext initContext(ItemStack stack, Player player, float partialTick) {
      GunAnimationStateContext context = new GunAnimationStateContext();
      this.updateContext(context, stack, player, partialTick);
      return context;
   }

   public void updateContext(GunAnimationStateContext context, ItemStack stack, Player player, float partialTick) {
      context.setPartialTicks(partialTick);
      context.setCurrentGunItem(stack);
   }

   @Override
   public void tryInit(ItemStack stack, Player player, float partialTick) {
      super.tryInit(stack, player, partialTick);
   }

   @Override
   public void tryExit(ItemStack stack, long putAwayTime) {
      LuaAnimationStateMachine<GunAnimationStateContext> stateMachine = this.getStateMachine(stack);
      if (stateMachine != null) {
         stateMachine.processContextIfExist(context -> {
            context.setPutAwayTime((float)putAwayTime / 1000.0F);
            context.setCurrentGunItem(stack);
         });
         if (stateMachine.isInitialized()) {
            stateMachine.trigger("put_away");
            stateMachine.exit();
            stateMachine.setExitingTime(putAwayTime + 50L);
         }
      }
   }

   @Override
   public long getPutAwayTime(ItemStack stack) {
      return stack.getItem() instanceof IGun iGun
         ? TimelessAPI.getCommonGunIndex(iGun.getGunId(stack)).map(index -> (long)(index.getGunData().getPutAwayTime() * 1000.0F)).orElse(0L)
         : 0L;
   }

   @Nullable
   @Override
   public LuaAnimationStateMachine<GunAnimationStateContext> getStateMachine(ItemStack stack) {
      return TimelessAPI.getGunDisplay(stack).map(GunDisplayInstance::getAnimationStateMachine).orElse(null);
   }

   public BedrockGunModel getModel(ItemStack stack) {
      return TimelessAPI.getGunDisplay(stack).map(GunDisplayInstance::getGunModel).orElse(null);
   }

   @Override
   public ResourceLocation getTextureLocation(ItemStack stack) {
      return TimelessAPI.getGunDisplay(stack).map(GunDisplayInstance::getModelTexture).orElse(null);
   }

   @Override
   public void applyLevelCameraAnimation(ComputeCameraAngles event, ItemStack stack, LocalPlayer player) {
      if (stack.getItem() instanceof IGun iGun) {
         Optional.ofNullable(this.getModel(stack)).ifPresent(model -> {
            if (lastModel != model) {
               model.cleanCameraAnimationTransform();
               lastModel = model;
            }

            IClientPlayerGunOperator clientPlayerGunOperator = IClientPlayerGunOperator.fromLocalPlayer(player);
            float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            float aimingProgress = clientPlayerGunOperator.getClientAimingProgress(partialTicks);
            float zoom = iGun.getAimingZoom(stack);
            float multiplier = 1.0F - aimingProgress + aimingProgress / (float)Math.sqrt(zoom);
            this.applyLevelCameraAnimation(event, stack, multiplier);
         });
      }
   }

   @Override
   public void applyItemInHandCameraAnimation(BeforeRenderHandEvent event, ItemStack stack, LocalPlayer player) {
      if (stack.getItem() instanceof IGun iGun) {
         Optional.ofNullable(this.getModel(stack)).ifPresent(model -> {
            PoseStack poseStack = event.getPoseStack();
            IClientPlayerGunOperator clientPlayerGunOperator = IClientPlayerGunOperator.fromLocalPlayer(player);
            float partialTicks = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            float aimingProgress = clientPlayerGunOperator.getClientAimingProgress(partialTicks);
            float zoom = iGun.getAimingZoom(stack);
            float multiplier = 1.0F - aimingProgress + aimingProgress / (float)Math.sqrt(zoom);
            Quaternionf quaternion = MathUtil.multiplyQuaternion(model.getCameraAnimationObject().rotationQuaternion, multiplier);
            poseStack.mulPose(quaternion);
            model.cleanCameraAnimationTransform();
         });
      }
   }

   @Override
   public void renderFirstPerson(
      LocalPlayer player, ItemStack stack, ItemDisplayContext ctx, PoseStack poseStack, MultiBufferSource bufferSource, int light, float partialTick
   ) {
      if (stack.getItem() instanceof IGun) {
         TimelessAPI.getGunDisplay(stack)
            .ifPresent(
               display -> {
                  BedrockGunModel gunModel = display.getGunModel();
                  LuaAnimationStateMachine<GunAnimationStateContext> animationStateMachine = display.getAnimationStateMachine();
                  if (gunModel != null) {
                     List<ParticleEffectData> pendingParticles = null;
                     if (animationStateMachine != null) {
                        animationStateMachine.processContextIfExist(context -> this.updateContext(context, stack, player, partialTick));
                        animationStateMachine.update();
                        pendingParticles = animationStateMachine.getAnimationController().consumePendingParticles();
                     }

                     poseStack.pushPose();
                     float xRotOffset = Mth.lerp(partialTick, player.xBobO, player.xBob);
                     float yRotOffset = Mth.lerp(partialTick, player.yBobO, player.yBob);
                     float xRot = player.getViewXRot(partialTick) - xRotOffset;
                     float yRot = player.getViewYRot(partialTick) - yRotOffset;
                     poseStack.mulPose(Axis.XP.rotationDegrees(xRot * -0.1F));
                     poseStack.mulPose(Axis.YP.rotationDegrees(yRot * -0.1F));
                     BedrockPart rootNode = gunModel.getRootNode();
                     if (rootNode != null) {
                        xRot = (float)Math.tanh(xRot / 25.0F) * 25.0F;
                        yRot = (float)Math.tanh(yRot / 25.0F) * 25.0F;
                        rootNode.offsetX += yRot * 0.1F / 16.0F / 3.0F;
                        rootNode.offsetY += -xRot * 0.1F / 16.0F / 3.0F;
                        rootNode.additionalQuaternion.mul(Axis.XP.rotationDegrees(xRot * 0.05F));
                        rootNode.additionalQuaternion.mul(Axis.YP.rotationDegrees(yRot * 0.05F));
                     }

                     poseStack.translate(0.0F, 1.5F, 0.0F);
                     poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
                     FirstPersonRenderGunEvent.applyFirstPersonGunTransform(player, stack, poseStack, gunModel, partialTick);
                     final InteractionHand particleHand = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND
                        ? InteractionHand.OFF_HAND
                        : InteractionHand.MAIN_HAND;
                     gunModel.setParticleWindowRenderer(
                        new IFunctionalRenderer() {
                           @Override
                           public void render(PoseStack poseStack1, VertexConsumer vertexBuffer1, ItemDisplayContext transformType1, int light1, int overlay1) {
                           }

                           @Override
                           public void render(
                              PoseStack poseStack1,
                              VertexConsumer vertexBuffer1,
                              ItemDisplayContext transformType1,
                              int light1,
                              int overlay1,
                              MultiBufferSource particleBuffer
                           ) {
                              Matrix4f basePose = MuzzleParticleManager.getBasePose(particleHand);
                              if (basePose != null) {
                                 poseStack1.pushPose();
                                 poseStack1.last().pose().set(basePose);
                                 FirstPersonRenderHandler.renderParticlesNow(particleHand, poseStack1, particleBuffer, light, partialTick);
                                 poseStack1.popPose();
                              }
                           }
                        }
                     );
                     MuzzleFlashRender.isSelf = true;
                     ShellRender.isSelf = true;
                     boolean renderHand = gunModel.getRenderHand();
                     if (RefitTransform.getOpeningProgress() != 0.0F) {
                        gunModel.setRenderHand(false);
                     }

                     InteractionHand hand = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
                     MuzzleParticleManager.spawnAndBind(FirstPersonRenderHandler.getParticleSystem(), poseStack, gunModel, hand, pendingParticles);
                     RenderType renderType = display.enablesTransparency()
                        ? RenderType.entityTranslucent(display.getModelTexture())
                        : RenderType.entityCutout(display.getModelTexture());
                     int modelLight = MuzzleParticleManager.getFirstPersonModelLight(stack, light);
                     gunModel.render(poseStack, stack, ctx, renderType, modelLight, OverlayTexture.NO_OVERLAY, bufferSource);
                     cacheMuzzlePosition(poseStack, gunModel);
                     gunModel.setRenderHand(renderHand);
                     poseStack.popPose();
                     gunModel.cleanAnimationTransform();
                     MuzzleFlashRender.isSelf = false;
                     ShellRender.isSelf = false;
                  }
               }
            );
      }
   }

   public boolean renderParticlesInModelWindow() {
      return true;
   }

   private static void cacheMuzzlePosition(PoseStack poseStack, BedrockGunModel gunModel) {
      if (gunModel.getMuzzleFlashPosPath() != null) {
         poseStack.pushPose();

         for (BedrockPart bedrockPart : gunModel.getMuzzleFlashPosPath()) {
            bedrockPart.translateAndRotateAndScale(poseStack);
         }

         double itemRenderFov = CameraSetupEvent.ITEM_MODEL_FOV_DYNAMICS.get();
         double levelRenderFov = CameraSetupEvent.WORLD_FOV_DYNAMICS.get();
         muzzleRenderOffset.set(FirstPersonRenderMath.muzzleOffset(RenderSystem.getModelViewMatrix(), poseStack.last().pose(), itemRenderFov, levelRenderFov));
         poseStack.popPose();
      }
   }

   public void updateParticleEmitterTransforms(FirstPersonParticleSystem system, PoseStack poseStack, InteractionHand hand) {
      MuzzleParticleManager.captureBasePose(hand, poseStack.last().pose());
   }

   @Override
   public void renderByItem(
      @Nonnull ItemStack stack,
      @Nonnull ItemDisplayContext transformType,
      @Nonnull PoseStack poseStack,
      @Nonnull MultiBufferSource pBuffer,
      int pPackedLight,
      int pPackedOverlay
   ) {
      if (stack.getItem() instanceof IGun) {
         poseStack.pushPose();
         TimelessAPI.getGunDisplay(stack)
            .ifPresentOrElse(
               gunIndex -> {
                  if (transformType != ItemDisplayContext.FIRST_PERSON_LEFT_HAND && transformType != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND) {
                     if (transformType != ItemDisplayContext.THIRD_PERSON_LEFT_HAND) {
                        if (transformType == ItemDisplayContext.GUI) {
                           renderSlotTexture(poseStack, pBuffer, pPackedLight, pPackedOverlay, gunIndex.getSlotTexture());
                        } else {
                           boolean outsideHighPolyDistance = !RenderDistance.inRenderHighPolyModelDistance(poseStack);
                           StaticGunRenderResult vbo = ExternalGunItemVboRenderer.tryRender(
                              stack, transformType, outsideHighPolyDistance, poseStack, pBuffer, pPackedLight, pPackedOverlay
                           );
                           if (vbo.status() == StaticGunRenderResult.Status.UNSUPPORTED) {
                              Pair<BedrockGunModel, ResourceLocation> lodModel = gunIndex.getLodModel();
                              boolean useLod = lodModel != null && outsideHighPolyDistance;
                              BedrockGunModel gunModel;
                              ResourceLocation gunTexture;
                              if (!useLod) {
                                 gunModel = gunIndex.getGunModel();
                                 gunTexture = gunIndex.getModelTexture();
                              } else {
                                 gunModel = (BedrockGunModel)lodModel.getLeft();
                                 gunTexture = (ResourceLocation)lodModel.getRight();
                              }

                              if (gunModel == null) {
                                 renderSlotTexture(poseStack, pBuffer, pPackedLight, pPackedOverlay, gunIndex.getSlotTexture());
                              } else {
                                 GunItemTransforms.apply(transformType, gunIndex.getTransform().getScale(), gunModel, poseStack);
                                 float alpha = ItemPreviewRenderContext.alpha();
                                 RenderType renderType = ItemPreviewRenderContext.isPreview()
                                    ? RenderType.entityTranslucent(gunTexture)
                                    : RenderType.entityCutout(gunTexture);
                                 gunModel.render(poseStack, stack, transformType, renderType, pPackedLight, pPackedOverlay, 1.0F, 1.0F, 1.0F, alpha, pBuffer);
                                 if (transformType == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND) {
                                    captureThirdPersonMuzzle(poseStack, gunModel);
                                 }
                              }
                           }
                        }
                     }
                  }
               },
               () -> renderSlotTexture(poseStack, pBuffer, pPackedLight, pPackedOverlay, MissingTextureAtlasSprite.getLocation())
            );
         poseStack.popPose();
      }
   }

   public static void captureThirdPersonMuzzle(PoseStack poseStack, BedrockGunModel gunModel) {
      if (ThirdPersonMuzzleParticleManager.currentEntity != null) {
         List<BedrockPart> muzzlePath = gunModel.getMuzzleFlashPosPath();
         if (muzzlePath != null) {
            poseStack.pushPose();

            for (BedrockPart part : muzzlePath) {
               part.translateAndRotateAndScale(poseStack);
            }

            captureThirdPersonMuzzle(poseStack.last().pose());
            poseStack.popPose();
         }
      }
   }

   public static void captureThirdPersonMuzzle(Matrix4f pose) {
      if (ThirdPersonMuzzleParticleManager.currentEntity != null) {
         Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
         Vec3 camPos = camera.getPosition();
         Matrix4f muzzleWorld = ParticleRenderMath.worldPose(pose, camPos.x, camPos.y, camPos.z);
         ThirdPersonMuzzleParticleManager.onMuzzleRendered(ThirdPersonMuzzleParticleManager.currentEntity, muzzleWorld);
      }
   }

   private static void renderSlotTexture(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay, ResourceLocation texture) {
      poseStack.translate(0.5, 1.5, 0.5);
      poseStack.mulPose(Axis.ZN.rotationDegrees(180.0F));
      VertexConsumer buffer = bufferSource.getBuffer(RenderType.entityTranslucent(texture));
      SLOT_GUN_MODEL.renderToBuffer(
         poseStack, buffer, packedLight, packedOverlay, ARGB32.color((int)(255.0F * ItemPreviewRenderContext.alpha()), 255, 255, 255)
      );
   }
}

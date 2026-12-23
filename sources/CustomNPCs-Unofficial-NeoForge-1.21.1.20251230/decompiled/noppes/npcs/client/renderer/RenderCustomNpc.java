package noppes.npcs.client.renderer;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.HumanoidModel.ArmPose;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ABGR32;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.ModelData;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.client.layer.LayerGlow;
import noppes.npcs.client.layer.LayerHeadwear;
import noppes.npcs.client.layer.LayerNpcCloak;
import noppes.npcs.client.layer.LayerParts;
import noppes.npcs.client.layer.LayerPreRender;
import noppes.npcs.constants.BodyPart;
import noppes.npcs.controllers.CobblemonHelper;
import noppes.npcs.controllers.PixelmonHelper;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.mixin.LivingRenderer2Mixin;
import noppes.npcs.mixin.LivingRenderer3Mixin;

public class RenderCustomNpc<T extends EntityCustomNpc, M extends HumanoidModel<T>> extends RenderNPCInterface<T, M> {
   private float partialTicks;
   private LivingEntity entity;
   private EntityNPCInterface npc;
   private LivingEntityRenderer renderEntity;
   public M npcmodel;
   public Model otherModel;
   public HumanoidArmorLayer armorLayer;
   public List<RenderLayer<T, M>> npclayers = Lists.newArrayList();
   private boolean droppedScale = false;
   private RenderLayer renderLayer = new RenderLayer(null) {
      public void render(
         PoseStack mStack,
         MultiBufferSource typeBuffer,
         int lightmapUV,
         Entity p_225628_4_,
         float limbSwing,
         float limbSwingAmount,
         float partialTicks,
         float age,
         float netHeadYaw,
         float headPitch
      ) {
         if (RenderCustomNpc.this.npc.display.isShowingLayers()) {
            for (Object layer : ((LivingRenderer2Mixin)RenderCustomNpc.this.renderEntity).layers()) {
               ((RenderLayer)layer)
                  .render(mStack, typeBuffer, lightmapUV, RenderCustomNpc.this.entity, limbSwing, limbSwingAmount, partialTicks, age, netHeadYaw, headPitch);
            }
         }
      }
   };
   private final HumanoidModel renderModel;

   public RenderCustomNpc(Context manager, M model) {
      super(manager, model, 0.5F);
      this.npcmodel = model;
      this.addLayer(new CustomHeadLayer(this, manager.getModelSet(), manager.getItemInHandRenderer()));
      this.addLayer(new LayerHeadwear(this));
      this.addLayer(new LayerNpcCloak(this));
      this.addLayer(new LayerParts(this));
      this.addLayer(new ItemInHandLayer(this, manager.getItemInHandRenderer()));
      this.addLayer(new LayerGlow(this));
      HumanoidArmorLayer armorLayer = new HumanoidArmorLayer(
         this,
         new HumanoidModel(manager.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
         new HumanoidModel(manager.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)),
         manager.getModelManager()
      );
      this.addLayer(armorLayer);
      this.armorLayer = armorLayer;
      this.renderModel = new HumanoidModel(manager.bakeLayer(ModelLayers.PLAYER)) {
         public void renderToBuffer(PoseStack mStack, VertexConsumer iVertex, int lightmapUV, int packedOverlayIn, int color) {
            float red = ABGR32.red(color);
            float green = ABGR32.green(color);
            float blue = ABGR32.blue(color);
            float alpha = ABGR32.alpha(color);
            int colorr = RenderCustomNpc.this.npc.display.getTint();
            if (colorr < 16777215) {
               red = colorr >> 16 & 0xFF;
               green = colorr >> 8 & 0xFF;
               blue = colorr & 0xFF;
            }

            RenderCustomNpc.this.otherModel
               .renderToBuffer(mStack, iVertex, lightmapUV, packedOverlayIn, ABGR32.color((int)alpha, (int)blue, (int)green, (int)red));
         }

         public void setupAnim(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            if (RenderCustomNpc.this.otherModel instanceof EntityModel em) {
               em.setupAnim(
                  RenderCustomNpc.this.entity,
                  limbSwing,
                  limbSwingAmount,
                  ((LivingRenderer3Mixin)RenderCustomNpc.this.renderEntity)
                     .callGetBob(RenderCustomNpc.this.entity, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true)),
                  netHeadYaw,
                  headPitch
               );
            }
         }

         public void prepareMobModel(Entity npc, float animationPos, float animationSpeed, float partialTicks) {
            if (PixelmonHelper.isPixelmon(RenderCustomNpc.this.entity)) {
               Model pixModel = (Model)PixelmonHelper.getModel(RenderCustomNpc.this.entity);
               if (pixModel != null) {
                  RenderCustomNpc.this.otherModel = pixModel;
                  PixelmonHelper.setupModel(RenderCustomNpc.this.entity, pixModel);
               }
            }

            if (RenderCustomNpc.this.otherModel instanceof HumanoidModel bm) {
               bm.swimAmount = ((EntityCustomNpc)npc).getSwimAmount(partialTicks);
               bm.crouching = RenderCustomNpc.this.npcmodel.crouching;
            }

            if (RenderCustomNpc.this.otherModel instanceof EntityModel em) {
               em.riding = RenderCustomNpc.this.entity.isPassenger() && RenderCustomNpc.this.entity.getVehicle() != null;
               em.young = RenderCustomNpc.this.entity.isBaby();
               em.attackTime = RenderCustomNpc.this.getAttackAnim((EntityCustomNpc)npc, partialTicks);
               em.prepareMobModel(RenderCustomNpc.this.entity, animationPos, animationSpeed, partialTicks);
            }
         }
      };
   }

   public Vec3 getRenderOffset(T npc, float partialTicks) {
      float xOffset = 0.0F;
      float yOffset = npc.currentAnimation == 0 ? npc.ais.bodyOffsetY / 10.0F - 0.5F : 0.0F;
      float zOffset = 0.0F;
      if (npc.isAlive()) {
         if (npc.isSleeping()) {
            xOffset = (float)(-Math.cos(Math.toRadians(180 - npc.ais.orientation)));
            zOffset = (float)(-Math.sin(Math.toRadians(npc.ais.orientation)));
            yOffset += 0.14F;
         } else if (npc.currentAnimation == 1 || npc.isPassenger()) {
            yOffset -= 0.5F - npc.modelData.getLegsY() * 0.8F;
         } else if (npc.isCrouching()) {
            yOffset = (float)(yOffset - 0.125);
         }
      }

      return new Vec3(xOffset, yOffset * (npc.display.getSize() / 5.0F), zOffset);
   }

   void hideParts() {
      if (this.npc instanceof EntityCustomNpc) {
         ModelData data = ModelData.get((EntityCustomNpc)this.npc);
         this.npcmodel.leftLeg.visible = !data.hiddenParts.contains(BodyPart.LEFT_LEG);
         this.npcmodel.rightLeg.visible = !data.hiddenParts.contains(BodyPart.RIGHT_LEG);
         this.npcmodel.leftArm.visible = !data.hiddenParts.contains(BodyPart.LEFT_ARM);
         this.npcmodel.rightArm.visible = !data.hiddenParts.contains(BodyPart.RIGHT_ARM);
         this.npcmodel.body.visible = !data.hiddenParts.contains(BodyPart.BODY);
         this.npcmodel.head.visible = !data.hiddenParts.contains(BodyPart.HEAD);
         this.npcmodel.hat.visible = !data.hiddenParts.contains(BodyPart.HEAD);
         if (this.npcmodel instanceof PlayerModel playerModel) {
            playerModel.jacket.visible = !data.hiddenParts.contains(BodyPart.BODY);
            playerModel.leftSleeve.visible = !data.hiddenParts.contains(BodyPart.LEFT_ARM);
            playerModel.rightSleeve.visible = !data.hiddenParts.contains(BodyPart.RIGHT_ARM);
            playerModel.leftPants.visible = !data.hiddenParts.contains(BodyPart.LEFT_LEG);
            playerModel.rightPants.visible = !data.hiddenParts.contains(BodyPart.RIGHT_LEG);
         }
      }
   }

   public void render(T npc, float entityYaw, float partialTicks, PoseStack matrixStack, MultiBufferSource buffer, int packedLight) {
      this.npc = npc;
      this.partialTicks = partialTicks;
      Entity prevEntity = this.entity;
      this.entity = npc.modelData.getEntity(npc);
      if (prevEntity != null && this.entity == null) {
         this.model = this.npcmodel;
         this.renderEntity = null;
         this.layers.clear();
         this.layers.addAll(this.npclayers);
      }

      if (this.entity != null) {
         EntityRenderer render = this.entityRenderDispatcher.getRenderer(this.entity);
         if (npc.modelData.simpleRender) {
            this.renderEntity = null;
            matrixStack.pushPose();
            render.render(this.entity, entityYaw, partialTicks, matrixStack, buffer, packedLight);
            this.renderNameTag(npc, Component.empty(), matrixStack, buffer, packedLight, partialTicks);
            matrixStack.popPose();
            return;
         }

         if (render instanceof LivingEntityRenderer) {
            this.renderEntity = (LivingEntityRenderer)render;
            this.otherModel = this.renderEntity.getModel();
            if (CobblemonHelper.Enabled && CobblemonHelper.isPokemon(this.entity)) {
               this.otherModel = CobblemonHelper.getPokemonModel(this.entity);
            }

            this.model = this.renderModel;
            this.layers.clear();
            this.layers.add(this.renderLayer);
            this.layers.add(new LayerGlow(this));
            if (render instanceof RenderCustomNpc) {
               for (Object layer : ((LivingRenderer2Mixin)this.renderEntity).layers()) {
                  if (layer instanceof LayerPreRender) {
                     ((LayerPreRender)layer).preRender((EntityCustomNpc)this.entity);
                  }
               }
            }
         } else {
            this.renderEntity = null;
            this.entity = null;
            this.model = this.npcmodel;
            this.layers.clear();
            this.layers.addAll(this.npclayers);
         }
      } else {
         this.hideParts();

         for (RenderLayer<T, M> layer : this.layers) {
            if (layer instanceof LayerPreRender) {
               ((LayerPreRender)layer).preRender(npc);
            }
         }
      }

      this.npcmodel.rightArmPose = this.getPose(npc, npc.getMainHandItem());
      this.npcmodel.leftArmPose = this.getPose(npc, npc.getOffhandItem());
      super.render(npc, entityYaw, partialTicks, matrixStack, buffer, packedLight);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   protected RenderType getRenderType(T p_230496_1_, boolean p_230496_2_, boolean p_230496_3_, boolean p_230496_4_) {
      ResourceLocation resourcelocation = this.getTextureLocation(p_230496_1_);
      if (p_230496_2_ && this.model == this.renderModel) {
         return this.otherModel.renderType(resourcelocation);
      } else {
         return this.entity == null
            ? ((HumanoidModel)this.model).renderType(resourcelocation)
            : super.getRenderType(p_230496_1_, p_230496_2_, p_230496_3_, p_230496_4_);
      }
   }

   public ArmPose getPose(T npc, ItemStack item) {
      if (NoppesUtilServer.IsItemStackNull(item)) {
         return ArmPose.EMPTY;
      }

      if (npc.getUseItemRemainingTicks() > 0) {
         UseAnim enumaction = item.getUseAnimation();
         if (enumaction == UseAnim.BLOCK) {
            return ArmPose.BLOCK;
         }

         if (enumaction == UseAnim.BOW) {
            return ArmPose.BOW_AND_ARROW;
         }
      }

      return ArmPose.ITEM;
   }

   protected void scale(T npc, PoseStack matrixScale, float f) {
      if (this.renderEntity != null) {
         this.renderColor(npc);
         int size = npc.display.getSize();
         if (this.entity instanceof EntityNPCInterface) {
            ((EntityNPCInterface)this.entity).display.setSize(5);
         }

         EntityRenderer render = this.entityRenderDispatcher.getRenderer(this.entity);
         if (!npc.modelData.simpleRender && render instanceof LivingEntityRenderer) {
            ((LivingRenderer3Mixin)render).callScale(this.entity, matrixScale, this.partialTicks);
         }

         npc.display.setSize(size);
         matrixScale.scale(0.2F * npc.display.getSize(), 0.2F * npc.display.getSize(), 0.2F * npc.display.getSize());
      } else {
         super.scale(npc, matrixScale, f);
      }
   }
}

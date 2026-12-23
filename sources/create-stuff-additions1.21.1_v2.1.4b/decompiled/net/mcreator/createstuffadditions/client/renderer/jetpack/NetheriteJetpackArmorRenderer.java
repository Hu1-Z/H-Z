package net.mcreator.createstuffadditions.client.renderer.jetpack;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.foundation.mixin.accessor.EntityRenderDispatcherAccessor;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.mcreator.createstuffadditions.init.CreateSaModBlocks;
import net.mcreator.createstuffadditions.init.CreateSaModItems;
import net.mcreator.createstuffadditions.network.CreateSaModVariables;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public class NetheriteJetpackArmorRenderer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
   public NetheriteJetpackArmorRenderer(RenderLayerParent<T, M> renderer) {
      super(renderer);
   }

   public void render(
      PoseStack ms,
      MultiBufferSource buffer,
      int light,
      LivingEntity entity,
      float yaw,
      float pitch,
      float pt,
      float p_225628_8_,
      float p_225628_9_,
      float p_225628_10_
   ) {
      if (entity.getPose() != Pose.SLEEPING) {
         ItemStack item = entity.getItemBySlot(EquipmentSlot.CHEST);
         if (item != null) {
            if (item.getItem() == CreateSaModItems.NETHERITE_JETPACK_CHESTPLATE.get()) {
               if (this.getParentModel() instanceof HumanoidModel<?> model) {
                  VertexConsumer vc = buffer.getBuffer(Sheets.cutoutBlockSheet());
                  Vec3 mvVec = new Vec3(entity.xo - entity.getX(), 0.0, entity.zo - entity.getZ());
                  Vec3 lookDir = new Vec3(
                     entity.getViewVector(AnimationTickHolder.getPartialTicks()).normalize().x(),
                     0.0,
                     entity.getViewVector(AnimationTickHolder.getPartialTicks()).normalize().z()
                  );
                  float mov_angle = (float)(
                     -new Vec3(
                           lookDir.y() * mvVec.z() - mvVec.y() * lookDir.z(),
                           lookDir.z() * mvVec.x() - mvVec.z() * lookDir.x(),
                           lookDir.x() * mvVec.y() - mvVec.x() * lookDir.y()
                        )
                        .y()
                  );
                  float speed = -0.5F;
                  float propeller_speed = 0.0F;
                  if (((IFluidHandlerItem)item.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0
                     && ((IFluidHandlerItem)item.getCapability(FluidHandler.ITEM)).getFluidInTank(1).getAmount() > 0) {
                     speed = -0.5F
                        + (float)Math.round(
                              (
                                    ((IFluidHandlerItem)item.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount()
                                       + ((IFluidHandlerItem)item.getCapability(FluidHandler.ITEM)).getFluidInTank(1).getAmount()
                                 )
                                 / (CreateSaModVariables.MapVariables.get(entity.level()).gadgetCapacity * 10.0)
                                 * -1.0
                           )
                           * 4.0F;
                  }

                  if (((CustomData)item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)).copyTag().getBoolean("isFlying")
                     && ((IFluidHandlerItem)item.getCapability(FluidHandler.ITEM)).getFluidInTank(0).getAmount() > 0
                     && ((IFluidHandlerItem)item.getCapability(FluidHandler.ITEM)).getFluidInTank(1).getAmount() > 0) {
                     speed = 15.0F;
                     propeller_speed = 20.0F;
                  } else if (entity.onGround()) {
                     mov_angle = 0.0F;
                  }

                  SuperByteBuffer cogs = CachedBuffers.block(
                     (new Object() {
                           public BlockState with(BlockState _bs, String _property, int _newValue) {
                              Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty(_property);
                              return _prop instanceof IntegerProperty _ip && _prop.getPossibleValues().contains(_newValue)
                                 ? (BlockState)_bs.setValue(_ip, _newValue)
                                 : _bs;
                           }
                        })
                        .with(((Block)CreateSaModBlocks.PROPELLER_RENDER_PROP.get()).defaultBlockState(), "blockstate", 5)
                  );
                  ms.pushPose();
                  model.body.translateAndRotate(ms);
                  ms.translate(-0.5F, 0.625F, 1.0F);
                  ms.scale(1.0F, -1.0F, -1.0F);
                  cogs.translate(0.0F, -0.09375F, 0.8125F);
                  cogs.rotateX((float) (-Math.PI / 2));
                  ((SuperByteBuffer)((SuperByteBuffer)cogs.center()).rotateY((float) Math.PI)).uncenter();
                  ((SuperByteBuffer)((SuperByteBuffer)cogs.center()).rotateY(AngleHelper.rad(mov_angle * 50.0F))).uncenter();
                  cogs.disableDiffuse().light(light).renderInto(ms, vc);
                  ms.popPose();
                  cogs = CachedBuffers.block(
                     (new Object() {
                           public BlockState with(BlockState _bs, String _property, int _newValue) {
                              Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty(_property);
                              return _prop instanceof IntegerProperty _ip && _prop.getPossibleValues().contains(_newValue)
                                 ? (BlockState)_bs.setValue(_ip, _newValue)
                                 : _bs;
                           }
                        })
                        .with(((Block)CreateSaModBlocks.PROPELLER_RENDER_PROP.get()).defaultBlockState(), "blockstate", 3)
                  );
                  ms.pushPose();
                  model.body.translateAndRotate(ms);
                  ms.translate(-0.5F, 0.625F, 1.0F);
                  ms.scale(1.0F, -1.0F, -1.0F);
                  cogs.translate(0.0F, -0.09375F, 0.9375F);
                  cogs.rotateX((float) (-Math.PI / 2));
                  ((SuperByteBuffer)((SuperByteBuffer)cogs.center()).rotateY(AngleHelper.rad(mov_angle * 50.0F))).uncenter();
                  ((SuperByteBuffer)((SuperByteBuffer)cogs.center())
                        .rotateY(AngleHelper.rad(speed * AnimationTickHolder.getRenderTime(entity.level()) % 360.0F)))
                     .uncenter();
                  cogs.disableDiffuse().light(light).renderInto(ms, vc);
                  ms.popPose();
                  cogs = CachedBuffers.block(
                     (new Object() {
                           public BlockState with(BlockState _bs, String _property, int _newValue) {
                              Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty(_property);
                              return _prop instanceof IntegerProperty _ip && _prop.getPossibleValues().contains(_newValue)
                                 ? (BlockState)_bs.setValue(_ip, _newValue)
                                 : _bs;
                           }
                        })
                        .with(((Block)CreateSaModBlocks.PROPELLER_RENDER_PROP.get()).defaultBlockState(), "blockstate", 6)
                  );
                  ms.pushPose();
                  model.body.translateAndRotate(ms);
                  ms.translate(-0.5F, 0.625F, 1.0F);
                  ms.scale(1.0F, -1.0F, -1.0F);
                  cogs.translate(0.0F, -0.09375F, 1.04125F);
                  cogs.rotateX((float) (-Math.PI / 2));
                  ((SuperByteBuffer)((SuperByteBuffer)cogs.center()).rotateY((float) Math.PI)).uncenter();
                  ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)cogs.center()).rotateY(AngleHelper.rad(mov_angle * 50.0F)))
                        .translate(-0.315625F, 0.0F, 0.0F))
                     .uncenter();
                  ((SuperByteBuffer)((SuperByteBuffer)cogs.center())
                        .rotateZ(AngleHelper.rad(propeller_speed * AnimationTickHolder.getRenderTime(entity.level()) % 360.0F)))
                     .uncenter();
                  cogs.disableDiffuse().light(light).renderInto(ms, vc);
                  ms.popPose();
                  ms.pushPose();
                  model.body.translateAndRotate(ms);
                  ms.translate(-0.5F, 0.625F, 1.0F);
                  ms.scale(1.0F, -1.0F, -1.0F);
                  cogs.translate(0.0F, -0.09375F, 1.04125F);
                  cogs.rotateX((float) (-Math.PI / 2));
                  ((SuperByteBuffer)((SuperByteBuffer)cogs.center()).rotateY((float) Math.PI)).uncenter();
                  ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)cogs.center()).rotateY(AngleHelper.rad(mov_angle * 50.0F)))
                        .translate(0.315625F, 0.0F, 0.0F))
                     .uncenter();
                  ((SuperByteBuffer)((SuperByteBuffer)cogs.center())
                        .rotateZ(AngleHelper.rad(-propeller_speed * AnimationTickHolder.getRenderTime(entity.level()) % 360.0F)))
                     .uncenter();
                  cogs.disableDiffuse().light(light).renderInto(ms, vc);
                  ms.popPose();
               }
            }
         }
      }
   }

   public static void registerOnAll(EntityRenderDispatcher renderManager) {
      for (EntityRenderer<? extends Player> renderer : renderManager.getSkinMap().values()) {
         registerOn(renderer);
      }

      for (EntityRenderer<?> renderer : ((EntityRenderDispatcherAccessor)renderManager).create$getRenderers().values()) {
         registerOn(renderer);
      }
   }

   public static void registerOn(EntityRenderer<?> entityRenderer) {
      if (entityRenderer instanceof LivingEntityRenderer<?, ?> livingRenderer) {
         if (livingRenderer.getModel() instanceof HumanoidModel) {
            NetheriteJetpackArmorRenderer<?, ?> layer = new NetheriteJetpackArmorRenderer((RenderLayerParent<T, M>)livingRenderer);
            livingRenderer.addLayer(layer);
         }
      }
   }
}

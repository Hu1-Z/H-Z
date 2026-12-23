package com.raiiiden.packengine.neoforge;

import com.mojang.blaze3d.vertex.PoseStack;
import com.raiiiden.packengine.PackEngine;
import com.raiiiden.packengine.client.CameraAnimationHandler;
import com.raiiiden.packengine.client.armor.ArmorIcons;
import com.raiiiden.packengine.client.armor.PackEngineArmorModel;
import com.raiiiden.packengine.client.renderer.PackEngineItemRenderer;
import com.raiiiden.packengine.client.sound.PackEngineSoundManager;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.common.init.PackEngineItems;
import com.raiiiden.packengine.common.item.PackEngineItem;
import com.raiiiden.packengine.platform.PackEngineEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;

final class PackEngineNeoForgeClient {
   private PackEngineNeoForgeClient() {
   }

   static void init(IEventBus modBus) {
      modBus.addListener(event -> {
         if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            for (Pack pack : PackEngine.clientPacks(PackEngine.IconModels.SEPARATE_TRANSFORMS)) {
               event.addRepositorySource(consumer -> consumer.accept(pack));
            }
         }
      });
      modBus.addListener(event -> event.registerReloadListener((ResourceManagerReloadListener)manager -> PackEngineEvents.resourceReload()));
      modBus.addListener(PackEngineNeoForgeClient::registerItemRenderers);
      IEventBus bus = NeoForge.EVENT_BUS;
      bus.addListener(event -> PackEngineEvents.clientTickEnd());
      bus.addListener(event -> PackEngineEvents.renderTickEnd());
      bus.addListener(event -> PackEngineEvents.clientLogout());
      bus.addListener(event -> {
         if (event.getLevel().isClientSide()) {
            PackEngineEvents.clientLevelUnload();
         }
      });
      bus.addListener(event -> PackEngineSoundManager.captureChannel(event.getSound(), event.getChannel()));
      bus.addListener(event -> PackEngineSoundManager.captureChannel(event.getSound(), event.getChannel()));
      bus.addListener(event -> {
         if (CameraAnimationHandler.applies(event.getCamera())) {
            event.setPitch(event.getPitch() + CameraAnimationHandler.pitchOffset());
            event.setYaw(event.getYaw() + CameraAnimationHandler.yawOffset());
            event.setRoll(event.getRoll() + CameraAnimationHandler.rollOffset());
         }
      });
   }

   private static void registerItemRenderers(RegisterClientExtensionsEvent event) {
      for (final PackEngineItem item : PackEngineItems.getPackItems()) {
         event.registerItem(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
               if (this.renderer == null) {
                  this.renderer = new PackEngineNeoForgeClient.NeoForgeItemRenderer(item);
               }

               return this.renderer;
            }
         }, new Item[]{item});
      }

      for (final PackEngineArmorItem item : PackEngineItems.getArmorItems()) {
         event.registerItem(new IClientItemExtensions() {
            private PackEngineArmorModel model;
            private BlockEntityWithoutLevelRenderer renderer;

            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
               if (this.model == null) {
                  this.model = new PackEngineArmorModel(item);
               }

               return this.model.prepare(entity, stack);
            }

            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
               if (this.renderer == null) {
                  this.renderer = new PackEngineNeoForgeClient.ArmorItemRenderer();
               }

               return this.renderer;
            }
         }, new Item[]{item});
      }
   }

   static final class ArmorItemRenderer extends BlockEntityWithoutLevelRenderer {
      ArmorItemRenderer() {
         super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
      }

      public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
         ArmorIcons.renderByItem(stack, context, pose, buffers, light, overlay);
      }
   }

   static final class NeoForgeItemRenderer extends BlockEntityWithoutLevelRenderer {
      private final PackEngineItemRenderer renderer;

      NeoForgeItemRenderer(PackEngineItem item) {
         super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
         this.renderer = PackEngineItemRenderer.of(item);
      }

      public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
         this.renderer.renderByItem(stack, context, pose, buffers, light, overlay);
      }
   }
}

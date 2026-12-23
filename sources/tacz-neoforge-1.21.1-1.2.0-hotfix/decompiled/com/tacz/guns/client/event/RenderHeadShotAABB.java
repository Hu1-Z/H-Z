package com.tacz.guns.client.event;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.config.util.HeadShotAABBConfigRead;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent.Post;

@EventBusSubscriber(Dist.CLIENT)
public class RenderHeadShotAABB {
   @SubscribeEvent
   public static void onRenderEntity(Post<?, ?> event) {
      Minecraft minecraft = Minecraft.getInstance();
      boolean canRender = minecraft.getEntityRenderDispatcher().shouldRenderHitBoxes();
      if (canRender && !minecraft.showOnlyReducedInfo()) {
         if ((Boolean)RenderConfig.HEAD_SHOT_DEBUG_HITBOX.get()) {
            LivingEntity entity = event.getEntity();
            ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
            AABB aabb = HeadShotAABBConfigRead.getAABB(entityId);
            if (aabb == null) {
               float width = entity.getBbWidth();
               float eyeHeight = entity.getEyeHeight();
               aabb = new AABB(-width / 2.0F, eyeHeight - 0.25, -width / 2.0F, width / 2.0F, eyeHeight + 0.25, width / 2.0F).inflate(0.01);
            }

            VertexConsumer buffer = event.getMultiBufferSource().getBuffer(RenderType.lines());
            LevelRenderer.renderLineBox(event.getPoseStack(), buffer, aabb, 1.0F, 1.0F, 0.0F, 1.0F);
         }
      }
   }
}

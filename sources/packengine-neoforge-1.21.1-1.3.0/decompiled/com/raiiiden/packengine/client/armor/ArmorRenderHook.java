package com.raiiiden.packengine.client.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface ArmorRenderHook {
   @Nullable
   default String heldAnimation(ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity) {
      return null;
   }

   default Set<String> trackedBones(ArmorDefinition definition) {
      return Set.of();
   }

   @Nullable
   default Boolean hidden(ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, String bone) {
      return null;
   }

   default void afterRender(
      ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, Map<String, ArmorBonePose> poses, MultiBufferSource buffers, int light
   ) {
   }

   default float iconYaw(ArmorDefinition definition) {
      return 0.0F;
   }

   default ResourceLocation texture(ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, ResourceLocation texture) {
      return texture;
   }

   default VertexConsumer buffer(ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, VertexConsumer buffer) {
      return buffer;
   }

   default void bone(ArmorDefinition definition, GeoModel model, int bone, PoseStack poseStack) {
   }
}

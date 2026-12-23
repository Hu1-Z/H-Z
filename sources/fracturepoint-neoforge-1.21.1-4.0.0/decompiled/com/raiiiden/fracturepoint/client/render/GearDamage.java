package com.raiiiden.fracturepoint.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.raiiiden.packengine.client.armor.ArmorRenderHook;
import com.raiiiden.packengine.engine.geo.GeoModel;
import com.raiiiden.packengine.pack.definition.ArmorDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class GearDamage implements ArmorRenderHook {
   private final DentedBuffer dented = new DentedBuffer();
   private HoleMarks.@Nullable Marks marks;
   private boolean denting;

   GearDamage() {
   }

   public ResourceLocation texture(ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, ResourceLocation texture) {
      this.marks = HoleMarks.marks(definition, stack);
      this.denting = false;
      return this.marks != null && this.marks.painted() != null ? this.marks.painted() : texture;
   }

   public VertexConsumer buffer(ArmorDefinition definition, ItemStack stack, @Nullable LivingEntity entity, VertexConsumer buffer) {
      HoleMarks.Marks now = this.marks;
      this.marks = null;
      this.denting = now != null && now.dented();
      return this.denting ? this.dented.wrap(buffer, now.dents()) : buffer;
   }

   public void bone(ArmorDefinition definition, GeoModel model, int bone, PoseStack poseStack) {
      if (this.denting) {
         this.dented.bone(model, bone, poseStack);
      }
   }
}

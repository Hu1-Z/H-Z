package com.mrh0.createaddition.recipe.conditions;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.ICondition.IContext;

public record HasFluidTagCondition(TagKey<Fluid> tag) implements ICondition {
   public static final MapCodec<HasFluidTagCondition> CODEC = RecordCodecBuilder.mapCodec(
      builder -> builder.group(
            ResourceLocation.CODEC.xmap(loc -> TagKey.create(Registries.FLUID, loc), TagKey::location).fieldOf("fluidTag").forGetter(HasFluidTagCondition::tag)
         )
         .apply(builder, HasFluidTagCondition::new)
   );

   public HasFluidTagCondition(String location) {
      this(ResourceLocation.parse(location));
   }

   public HasFluidTagCondition(String namespace, String path) {
      this(ResourceLocation.fromNamespaceAndPath(namespace, path));
   }

   public HasFluidTagCondition(ResourceLocation tag) {
      this(TagKey.create(Registries.FLUID, tag));
   }

   public boolean test(IContext context) {
      return !context.getTag(this.tag).isEmpty();
   }

   public MapCodec<? extends ICondition> codec() {
      return CODEC;
   }

   @Override
   public String toString() {
      return "has_fluid_tag(\"" + this.tag.location() + "\")";
   }
}

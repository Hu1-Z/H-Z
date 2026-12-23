package snownee.kiwi.customization.item.loader;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;

public record ItemDefinitionProperties(Optional<ResourceLocation> colorProvider, ItemDefinitionProperties.PartialVanillaProperties vanillaProperties) {
   private static final ItemDefinitionProperties EMPTY;

   public static MapCodec<ItemDefinitionProperties> mapCodec() {
      return RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               ResourceLocation.CODEC.optionalFieldOf("color_provider").forGetter(ItemDefinitionProperties::colorProvider),
               ItemDefinitionProperties.PartialVanillaProperties.MAP_CODEC.forGetter(ItemDefinitionProperties::vanillaProperties)
            )
            .apply(instance, ItemDefinitionProperties::new)
      );
   }

   public static MapCodec<Optional<ItemDefinitionProperties>> mapCodecField() {
      return mapCodec().codec().optionalFieldOf("properties");
   }

   public static ItemDefinitionProperties empty() {
      return EMPTY;
   }

   public ItemDefinitionProperties merge(ItemDefinitionProperties templateProps) {
      return new ItemDefinitionProperties(or(this.colorProvider, templateProps.colorProvider), this.vanillaProperties.merge(templateProps.vanillaProperties));
   }

   private static <T> Optional<T> or(Optional<T> a, Optional<T> b) {
      return a.isPresent() ? a : b;
   }

   static {
      ItemDefinitionProperties.PartialVanillaProperties vanillaProperties = (ItemDefinitionProperties.PartialVanillaProperties)ItemDefinitionProperties.PartialVanillaProperties.MAP_CODEC
         .codec()
         .parse(JavaOps.INSTANCE, Map.of())
         .getOrThrow(e -> {
            throw new IllegalStateException("Failed to parse empty ItemDefinitionProperties: " + e);
         });
      EMPTY = new ItemDefinitionProperties(Optional.empty(), vanillaProperties);
   }

   public record PartialVanillaProperties(
      Optional<Integer> maxStackSize, Optional<Integer> maxDamage, Optional<ResourceKey<Item>> craftingRemainingItem, Optional<DataComponentMap> components
   ) {
      public static final MapCodec<ItemDefinitionProperties.PartialVanillaProperties> MAP_CODEC = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               Codec.intRange(1, 99).optionalFieldOf("stacks_to").forGetter(ItemDefinitionProperties.PartialVanillaProperties::maxStackSize),
               ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_damage").forGetter(ItemDefinitionProperties.PartialVanillaProperties::maxDamage),
               ResourceKey.codec(Registries.ITEM)
                  .optionalFieldOf("crafting_remaining_item")
                  .forGetter(ItemDefinitionProperties.PartialVanillaProperties::craftingRemainingItem),
               DataComponentMap.CODEC.optionalFieldOf("components").forGetter(ItemDefinitionProperties.PartialVanillaProperties::components)
            )
            .apply(instance, ItemDefinitionProperties.PartialVanillaProperties::new)
      );

      public ItemDefinitionProperties.PartialVanillaProperties merge(ItemDefinitionProperties.PartialVanillaProperties templateProps) {
         return new ItemDefinitionProperties.PartialVanillaProperties(
            ItemDefinitionProperties.or(this.maxStackSize, templateProps.maxStackSize),
            ItemDefinitionProperties.or(this.maxDamage, templateProps.maxDamage),
            ItemDefinitionProperties.or(this.craftingRemainingItem, templateProps.craftingRemainingItem),
            ItemDefinitionProperties.or(this.components, templateProps.components)
         );
      }
   }
}

package snownee.kiwi.customization.block.family;

import com.google.common.base.Preconditions;
import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.apache.commons.lang3.builder.ToStringBuilder;
import snownee.kiwi.util.codec.KCodecs;

public class BlockFamily {
   public static final Codec<BlockFamily> CODEC = ResourceLocation.CODEC.flatXmap($ -> {
      BlockFamily family = BlockFamilies.get($);
      return family == null ? DataResult.error(() -> "Block family " + $ + " not found") : DataResult.success(family);
   }, family -> {
      ResourceLocation id = BlockFamilies.getKey(family);
      return id == null ? DataResult.error(() -> "Block family " + family + " not registered") : DataResult.success(id);
   });
   public static final Codec<BlockFamily> DIRECT_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Codec.BOOL.optionalFieldOf("strict", false).forGetter($ -> true),
            ResourceKey.codec(Registries.BLOCK)
               .listOf()
               .optionalFieldOf("blocks", List.of())
               .forGetter($ -> $.blockHolders().stream().map(Reference::key).toList()),
            ResourceKey.codec(Registries.ITEM)
               .listOf()
               .optionalFieldOf("items", List.of())
               .forGetter($ -> $.itemHolders().stream().map(Reference::key).toList()),
            KCodecs.compactList(ResourceKey.codec(Registries.ITEM))
               .optionalFieldOf("exchange_inputs_in_viewer", List.of())
               .forGetter($ -> $.exchangeInputsInViewer().stream().map(Reference::key).toList()),
            Codec.BOOL.optionalFieldOf("stonecutter_exchange", false).forGetter(BlockFamily::stonecutterExchange),
            ResourceKey.codec(Registries.ITEM).optionalFieldOf("stonecutter_from").forGetter($ -> $.stonecutterSource().map(Reference::key)),
            Codec.intRange(1, 64).optionalFieldOf("stonecutter_from_multiplier", 1).forGetter(BlockFamily::stonecutterSourceMultiplier),
            BlockFamily.SwitchAttrs.CODEC.optionalFieldOf("switch", BlockFamily.SwitchAttrs.DISABLED).forGetter(BlockFamily::switchAttrs)
         )
         .apply(instance, BlockFamily::new)
   );
   private final List<Reference<Block>> blocks;
   private final List<Reference<Item>> items;
   private final List<Reference<Item>> exchangeInputsInViewer;
   private final boolean stonecutterExchange;
   private final Optional<Reference<Item>> stonecutterFrom;
   private final int stonecutterFromMultiplier;
   private final BlockFamily.SwitchAttrs switchAttrs;
   private Ingredient ingredient;
   private Ingredient ingredientInViewer;

   public BlockFamily(
      boolean strict,
      List<ResourceKey<Block>> blocks,
      List<ResourceKey<Item>> items,
      List<ResourceKey<Item>> exchangeInputsInViewer,
      boolean stonecutterExchange,
      Optional<ResourceKey<Item>> stonecutterFrom,
      int stonecutterFromMultiplier,
      BlockFamily.SwitchAttrs switchAttrs
   ) {
      this.blocks = blocks.stream().map($ -> {
         Optional<Reference<Block>> holder = BuiltInRegistries.BLOCK.getHolder($);
         if (strict) {
            Preconditions.checkArgument(holder.isPresent(), "Block %s not found", $);
         }

         return holder;
      }).filter(Optional::isPresent).map(Optional::get).toList();
      this.items = Stream.concat(
            this.blocks
               .stream()
               .map(Holder::value)
               .<Item>map(ItemLike::asItem)
               .filter(Predicate.not(Items.AIR::equals))
               .mapToInt(BuiltInRegistries.ITEM::getId)
               .distinct()
               .mapToObj(BuiltInRegistries.ITEM::getHolder)
               .map(Optional::orElseThrow),
            items.stream().map($ -> {
               Optional<Reference<Item>> holder = BuiltInRegistries.ITEM.getHolder($);
               if (strict) {
                  Preconditions.checkArgument(holder.isPresent(), "Item %s not found", $);
               }

               return holder;
            }).filter(Optional::isPresent).map(Optional::get)
         )
         .toList();
      this.exchangeInputsInViewer = exchangeInputsInViewer.stream().map($ -> {
         Optional<Reference<Item>> holder = BuiltInRegistries.ITEM.getHolder($);
         if (strict) {
            Preconditions.checkArgument(holder.isPresent(), "Item %s not found", $);
         }

         return holder;
      }).filter(Optional::isPresent).map(Optional::get).toList();
      this.stonecutterExchange = stonecutterExchange;
      this.stonecutterFrom = stonecutterFrom.<Optional<Reference<Item>>>map($ -> {
         Optional<Reference<Item>> holder = BuiltInRegistries.ITEM.getHolder($);
         if (strict) {
            Preconditions.checkArgument(holder.isPresent(), "Item %s not found", $);
         }

         return holder;
      }).filter(Optional::isPresent).map(Optional::get);
      this.stonecutterFromMultiplier = stonecutterFromMultiplier;
      this.switchAttrs = switchAttrs;
      Preconditions.checkArgument(!blocks.isEmpty() || !items.isEmpty(), "No entries found in family");
      Preconditions.checkArgument(this.blocks().distinct().count() == this.blocks.size(), "Duplicate blocks found in family %s", this);
      Preconditions.checkArgument(this.items().distinct().count() == this.items.size(), "Duplicate items found in family %s", this);
   }

   public List<Reference<Block>> blockHolders() {
      return this.blocks;
   }

   public List<Reference<Item>> itemHolders() {
      return this.items;
   }

   public List<Reference<Item>> exchangeInputsInViewer() {
      return this.exchangeInputsInViewer;
   }

   public Stream<Block> blocks() {
      return this.blocks.stream().map(Holder::value);
   }

   public boolean hasBlock(Block block) {
      return this.blocks.contains(block.builtInRegistryHolder());
   }

   public Stream<Item> items() {
      return this.items.stream().map(Holder::value);
   }

   public boolean hasItem(Item item) {
      return this.items.contains(item.builtInRegistryHolder());
   }

   public boolean stonecutterExchange() {
      return this.stonecutterExchange;
   }

   public Optional<Reference<Item>> stonecutterSource() {
      return this.stonecutterFrom;
   }

   public int stonecutterSourceMultiplier() {
      return this.stonecutterFromMultiplier;
   }

   public Ingredient stonecutterSourceIngredient() {
      return this.stonecutterFrom.<Ingredient>map(holder -> Ingredient.of(new ItemLike[]{(ItemLike)holder.value()})).orElse(Ingredient.EMPTY);
   }

   public BlockFamily.SwitchAttrs switchAttrs() {
      return this.switchAttrs;
   }

   protected Ingredient toIngredient(List<? extends Holder<Item>> items) {
      return Ingredient.of(items.stream().<Item>map(Holder::value).filter(item -> BlockFamilies.getConvertRatio(item) >= 1.0F).toArray(ItemLike[]::new));
   }

   public Ingredient ingredient() {
      if (this.ingredient == null) {
         this.ingredient = this.toIngredient(this.items);
      }

      return this.ingredient;
   }

   public Ingredient ingredientInViewer() {
      if (this.ingredientInViewer == null) {
         if (this.exchangeInputsInViewer.isEmpty()) {
            this.ingredientInViewer = this.ingredient();
         } else {
            this.ingredientInViewer = this.toIngredient(this.exchangeInputsInViewer);
         }
      }

      return this.ingredientInViewer;
   }

   public boolean contains(Item item) {
      return this.items.stream().anyMatch(h -> ((Item)h.value()).asItem() == item);
   }

   @Override
   public String toString() {
      return new ToStringBuilder(this).append("blocks", this.blocks).append("items", this.items).append("stonecutterFrom", this.stonecutterFrom).toString();
   }

   public record SwitchAttrs(boolean enabled, boolean cascading, boolean creativeOnly) {
      public static final Codec<BlockFamily.SwitchAttrs> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               Codec.BOOL.optionalFieldOf("enabled", true).forGetter(BlockFamily.SwitchAttrs::enabled),
               Codec.BOOL.optionalFieldOf("cascading", false).forGetter(BlockFamily.SwitchAttrs::cascading),
               Codec.BOOL.optionalFieldOf("creative_only", false).forGetter(BlockFamily.SwitchAttrs::creativeOnly)
            )
            .apply(instance, BlockFamily.SwitchAttrs::create)
      );
      public static final BlockFamily.SwitchAttrs DISABLED = new BlockFamily.SwitchAttrs(false, false, false);
      private static final Interner<BlockFamily.SwitchAttrs> INTERNER = Interners.newStrongInterner();

      public static BlockFamily.SwitchAttrs create(boolean enabled, boolean cascading, boolean creativeOnly) {
         if (!enabled) {
            Preconditions.checkArgument(!cascading, "Cascading switch must be disabled if switch is disabled");
            Preconditions.checkArgument(!creativeOnly, "Creative only switch must be disabled if switch is disabled");
            return DISABLED;
         } else {
            return (BlockFamily.SwitchAttrs)INTERNER.intern(new BlockFamily.SwitchAttrs(true, cascading, creativeOnly));
         }
      }
   }
}

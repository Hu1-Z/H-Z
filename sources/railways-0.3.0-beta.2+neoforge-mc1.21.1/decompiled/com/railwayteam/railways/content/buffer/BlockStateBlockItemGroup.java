package com.railwayteam.railways.content.buffer;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.cycle_menu.TagCycleHandlerClient;
import com.railwayteam.railways.content.cycle_menu.TagCycleHandlerServer;
import com.railwayteam.railways.multiloader.Env;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.tterrag.registrate.util.nullness.NonNullUnaryOperator;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlockStateBlockItemGroup<C, T extends BlockStateBlockItemGroup.IStyle<C> & Comparable<T>> {
   private static final CreateRegistrate REGISTRATE = Railways.registrate();
   private static final HashMap<ResourceLocation, BlockStateBlockItemGroup<?, ?>> ALL = new HashMap<>();
   private final C context;
   @NotNull
   private final Property<T> property;
   @NotNull
   private final T[] values;
   @NotNull
   private final BlockEntry<?> blockEntry;
   @NotNull
   private final TagKey<Item> cycleTag;
   @Nullable
   private final T excluded;
   @Nullable
   private final String tooltipTranslationKey;
   @NotNull
   private final NonNullUnaryOperator<ItemBuilder<BlockStateBlockItem<T>, CreateRegistrate>> itemTransformer;
   private final Map<T, ItemEntry<BlockStateBlockItem<T>>> items = new HashMap<>();

   public BlockStateBlockItemGroup(
      C context,
      @NotNull Property<T> property,
      @NotNull T[] values,
      @NotNull BlockEntry<?> blockEntry,
      @NotNull NonNullUnaryOperator<ItemBuilder<BlockStateBlockItem<T>, CreateRegistrate>> itemTransformer,
      @NotNull TagKey<Item> cycleTag
   ) {
      this(context, property, values, blockEntry, itemTransformer, cycleTag, null, null);
   }

   public BlockStateBlockItemGroup(
      C context,
      @NotNull Property<T> property,
      @NotNull T[] values,
      @NotNull BlockEntry<?> blockEntry,
      @NotNull NonNullUnaryOperator<ItemBuilder<BlockStateBlockItem<T>, CreateRegistrate>> itemTransformer,
      @NotNull TagKey<Item> cycleTag,
      @Nullable String tooltipTranslationKey
   ) {
      this(context, property, values, blockEntry, itemTransformer, cycleTag, null, tooltipTranslationKey);
   }

   public BlockStateBlockItemGroup(
      C context,
      @NotNull Property<T> property,
      @NotNull T[] values,
      @NotNull BlockEntry<?> blockEntry,
      @NotNull NonNullUnaryOperator<ItemBuilder<BlockStateBlockItem<T>, CreateRegistrate>> itemTransformer,
      @NotNull TagKey<Item> cycleTag,
      @Nullable T excluded,
      @Nullable String tooltipTranslationKey
   ) {
      this.context = context;
      this.property = property;
      this.values = values;
      this.blockEntry = blockEntry;
      this.itemTransformer = itemTransformer;
      this.cycleTag = cycleTag;
      this.excluded = excluded;
      this.tooltipTranslationKey = tooltipTranslationKey;
      this.register();
      ALL.put(blockEntry.getId(), this);
   }

   public static BlockStateBlockItemGroup<?, ?> get(ResourceLocation id) {
      return ALL.get(id);
   }

   public ItemEntry<BlockStateBlockItem<T>> get(T value) {
      return this.items.get(value);
   }

   public Iterable<ItemEntry<BlockStateBlockItem<T>>> getItems() {
      return Arrays.<BlockStateBlockItemGroup.IStyle>stream(this.values).map(x$0 -> this.get((T)x$0)).toList();
   }

   public void registerDefaultEntry(T value, ItemEntry<BlockStateBlockItem<T>> entry) {
      this.items.put(value, entry);
   }

   private void register() {
      TagCycleHandlerServer.CYCLE_TRACKER.registerCycle(this.cycleTag);
      TagCycleHandlerServer.CYCLE_TRACKER.scheduleRecompute();
      Env.CLIENT.runIfCurrent(() -> () -> {
         TagCycleHandlerClient.CYCLE_TRACKER.registerCycle(this.cycleTag);
         TagCycleHandlerClient.CYCLE_TRACKER.scheduleRecompute();
      });
      String tooltipKey = this.tooltipTranslationKey == null ? "block.railways.generic_radial" : this.tooltipTranslationKey;
      boolean primary = true;

      for (T v : this.values) {
         if (this.excluded != null && v == this.excluded) {
            primary = false;
         } else {
            this.items
               .put(
                  v,
                  ((ItemBuilder)((ItemBuilder)REGISTRATE.item(
                              v.getBlockId(this.context), BlockStateBlockItem.create(this.blockEntry::get, this.property, v, primary)
                           )
                           .lang(v.getLangName(this.context))
                           .onRegisterAfter(Registries.ITEM, i -> ItemDescription.useKey(i, tooltipKey)))
                        .transform(this.itemTransformer))
                     .tag(new TagKey[]{this.cycleTag})
                     .model((c, p) -> p.withExistingParent("item/" + c.getName(), v.getModel(this.context)))
                     .register()
               );
            primary = false;
         }
      }
   }

   public interface GroupedBlock {
   }

   public interface IStyle<T> {
      ResourceLocation getModel(T var1);

      String getBlockId(T var1);

      String getLangName(T var1);
   }
}

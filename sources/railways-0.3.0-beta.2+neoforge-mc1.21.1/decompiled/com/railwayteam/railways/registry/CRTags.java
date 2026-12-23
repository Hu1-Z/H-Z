package com.railwayteam.railways.registry;

import com.railwayteam.railways.util.TextUtils;
import java.util.function.BiConsumer;
import net.createmod.catnip.lang.Lang;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CRTags {
   public static <T> TagKey<T> optionalTag(Registry<T> registry, ResourceLocation id) {
      return TagKey.create(registry.key(), id);
   }

   public static void register() {
      CRTags.AllBlockTags.register();
      CRTags.AllItemTags.register();
   }

   public static void provideLangEntries(BiConsumer<String, String> consumer) {
      for (CRTags.AllBlockTags blockTag : CRTags.AllBlockTags.values()) {
         ResourceLocation loc = blockTag.tag.location();
         consumer.accept(
            "tag.block." + loc.getNamespace() + "." + loc.getPath().replace('/', '.'), TextUtils.titleCaseConversion(blockTag.name()).replace('_', ' ')
         );
      }

      for (CRTags.AllItemTags itemTag : CRTags.AllItemTags.values()) {
         if (itemTag != CRTags.AllItemTags.LONG_STACK) {
            ResourceLocation loc = itemTag.tag.location();
            consumer.accept(
               "tag.item." + loc.getNamespace() + "." + loc.getPath().replace('/', '.'), TextUtils.titleCaseConversion(itemTag.name().replace('_', ' '))
            );
         }
      }

      consumer.accept("tag.item.railways.long_stack", "Double Stack");
      consumer.accept("tag.item.forge.string", "String");
   }

   public enum AllBlockTags {
      SEMAPHORE_POLES,
      TRACK_CASING_BLACKLIST(CRTags.NameSpace.MOD, CRTags.NameSpace.MOD.optionalDefault, false),
      TRACK_CASING_WHITELIST(CRTags.NameSpace.MOD, CRTags.NameSpace.MOD.optionalDefault, false),
      CONDUCTOR_SPY_USABLE(CRTags.NameSpace.MOD, CRTags.NameSpace.MOD.optionalDefault, false),
      LOCOMETAL,
      LOCOMETAL_BOILERS;

      public final TagKey<Block> tag;
      public final boolean alwaysDatagen;

      AllBlockTags() {
         this(CRTags.NameSpace.MOD);
      }

      AllBlockTags(CRTags.NameSpace namespace) {
         this(namespace, namespace.optionalDefault, namespace.alwaysDatagenDefault);
      }

      AllBlockTags(CRTags.NameSpace namespace, String path) {
         this(namespace, path, namespace.optionalDefault, namespace.alwaysDatagenDefault);
      }

      AllBlockTags(CRTags.NameSpace namespace, boolean optional, boolean alwaysDatagen) {
         this(namespace, null, optional, alwaysDatagen);
      }

      AllBlockTags(CRTags.NameSpace namespace, String path, boolean optional, boolean alwaysDatagen) {
         ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace.id, path == null ? Lang.asId(this.name()) : path);
         if (optional) {
            this.tag = CRTags.optionalTag(BuiltInRegistries.BLOCK, id);
         } else {
            this.tag = TagKey.create(Registries.BLOCK, id);
         }

         this.alwaysDatagen = alwaysDatagen;
      }

      public boolean matches(Block block) {
         return block.builtInRegistryHolder().is(this.tag);
      }

      public boolean matches(ItemStack stack) {
         return stack != null && stack.getItem() instanceof BlockItem blockItem && this.matches(blockItem.getBlock());
      }

      public boolean matches(BlockState state) {
         return state.is(this.tag);
      }

      public static void register() {
      }
   }

   public enum AllItemTags {
      CONDUCTOR_CAPS,
      PHANTOM_TRACK_REVEALING,
      DECO_COUPLERS,
      WOODEN_HEADSTOCKS,
      COPYCAT_HEADSTOCKS,
      FILLED_PAINT_PITCHERS,
      BINDING_AGENTS,
      PAINT_DRINK_BLOCKERS,
      PAINT_BRUSH_REPAIR_ITEMS,
      CABOOSESTYLE_STACK,
      LONG_STACK,
      COALBURNER_STACK,
      OILBURNER_STACK,
      STREAMLINED_STACK,
      WOODBURNER_STACK,
      NOT_TRAIN_FUEL;

      public final TagKey<Item> tag;
      public final boolean alwaysDatagen;

      AllItemTags() {
         this(CRTags.NameSpace.MOD);
      }

      AllItemTags(CRTags.NameSpace namespace) {
         this(namespace, namespace.optionalDefault, namespace.alwaysDatagenDefault);
      }

      AllItemTags(CRTags.NameSpace namespace, String path) {
         this(namespace, path, namespace.optionalDefault, namespace.alwaysDatagenDefault);
      }

      AllItemTags(CRTags.NameSpace namespace, boolean optional, boolean alwaysDatagen) {
         this(namespace, null, optional, alwaysDatagen);
      }

      AllItemTags(CRTags.NameSpace namespace, String path, boolean optional, boolean alwaysDatagen) {
         ResourceLocation id = ResourceLocation.fromNamespaceAndPath(namespace.id, path == null ? Lang.asId(this.name()) : path);
         if (optional) {
            this.tag = CRTags.optionalTag(BuiltInRegistries.ITEM, id);
         } else {
            this.tag = TagKey.create(Registries.ITEM, id);
         }

         this.alwaysDatagen = alwaysDatagen;
      }

      public boolean matches(Item item) {
         return item.builtInRegistryHolder().is(this.tag);
      }

      public boolean matches(ItemStack stack) {
         return stack.is(this.tag);
      }

      public static void register() {
      }
   }

   public enum NameSpace {
      MOD("railways", false, true);

      public final String id;
      public final boolean optionalDefault;
      public final boolean alwaysDatagenDefault;

      NameSpace(String id) {
         this(id, true, false);
      }

      NameSpace(String id, boolean optionalDefault, boolean alwaysDatagenDefault) {
         this.id = id;
         this.optionalDefault = optionalDefault;
         this.alwaysDatagenDefault = alwaysDatagenDefault;
      }
   }
}

package com.railwayteam.railways.registry;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.data.BuilderTransformers;
import com.railwayteam.railways.base.data.recipe.RailwaysRecipeProvider;
import com.railwayteam.railways.content.conductor.ConductorCapItem;
import com.railwayteam.railways.content.conductor.remote_lens.RemoteLensItem;
import com.railwayteam.railways.content.minecarts.MinecartJukebox;
import com.railwayteam.railways.content.minecarts.MinecartWorkbench;
import com.railwayteam.railways.content.palettes.PalettesColor;
import com.railwayteam.railways.content.palettes.painting.EmptyPaintPitcherItem;
import com.railwayteam.railways.content.palettes.painting.PaintBrushItem;
import com.railwayteam.railways.content.palettes.painting.PaintPitcherItem;
import com.railwayteam.railways.multiloader.CommonTags;
import com.railwayteam.railways.util.ColorUtils;
import com.railwayteam.railways.util.TextUtils;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyItem;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.providers.RegistrateRecipeProvider;
import com.tterrag.registrate.util.entry.ItemEntry;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.advancements.critereon.InventoryChangeTrigger.TriggerInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.vehicle.AbstractMinecart.Type;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;

public class CRItems {
   private static final CreateRegistrate REGISTRATE = Railways.registrate();
   public static final TagKey<Item> CONDUCTOR_CAPS = CRTags.AllItemTags.CONDUCTOR_CAPS.tag;
   public static final ItemEntry<? extends Item> ITEM_BENCHCART = makeMinecart("benchcart", () -> MinecartWorkbench.getWorkbenchType())
      .recipe(
         (ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, (ItemLike)ctx.get())
            .requires(Items.MINECART)
            .requires(CommonTags.WORKBENCH.tag)
            .unlockedBy("hasitem", TriggerInstance.hasItems(new ItemLike[]{Items.MINECART}))
            .save(prov)
      )
      .lang("Minecart with Workbench")
      .register();
   public static final ItemEntry<? extends Item> ITEM_JUKEBOXCART = makeMinecart("jukeboxcart", () -> MinecartJukebox.getJukeboxType())
      .recipe(
         (ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, (ItemLike)ctx.get())
            .requires(Items.MINECART)
            .requires(Items.JUKEBOX)
            .unlockedBy("hasitem", TriggerInstance.hasItems(new ItemLike[]{Items.MINECART}))
            .save(prov)
      )
      .lang("Minecart with Jukebox")
      .register();
   public static final ItemEntry<? extends RemoteLensItem> REMOTE_LENS = REGISTRATE.item("remote_lens", RemoteLensItem::new).lang("Remote Lens").register();
   public static final EnumMap<DyeColor, ItemEntry<ConductorCapItem>> ITEM_CONDUCTOR_CAP = new EnumMap<>(DyeColor.class);
   public static final EnumMap<DyeColor, ItemEntry<SequencedAssemblyItem>> ITEM_INCOMPLETE_CONDUCTOR_CAP = new EnumMap<>(DyeColor.class);
   public static final Map<TrackMaterial, ItemEntry<SequencedAssemblyItem>> ITEM_INCOMPLETE_TRACK = new HashMap<>();
   public static final ItemEntry<? extends PaintBrushItem> PAINT_BRUSH;
   public static final ItemEntry<? extends Item> EMPTY_PAINT_PITCHER;
   public static final ItemEntry<? extends PaintPitcherItem> SANDY_PITCHER;
   public static final List<ItemEntry<? extends PaintPitcherItem>> FILLED_PITCHERS;

   public static TagKey<Item> makeItemTag(String mod, String path) {
      return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(mod, path));
   }

   private static ItemBuilder<? extends Item, ?> makeMinecart(String name, Supplier<Type> typeSupplier) {
      return REGISTRATE.item(name, props -> new MinecartItem(typeSupplier.get(), props))
         .model((ctx, prov) -> ((ItemModelBuilder)prov.withExistingParent(name, prov.mcLoc("item/minecart"))).texture("layer0", prov.modLoc("item/" + name)));
   }

   public static Item woolByColor(DyeColor color) {
      return switch (color) {
         case WHITE -> Items.WHITE_WOOL;
         case ORANGE -> Items.ORANGE_WOOL;
         case MAGENTA -> Items.MAGENTA_WOOL;
         case LIGHT_BLUE -> Items.LIGHT_BLUE_WOOL;
         case YELLOW -> Items.YELLOW_WOOL;
         case LIME -> Items.LIME_WOOL;
         case PINK -> Items.PINK_WOOL;
         case GRAY -> Items.GRAY_WOOL;
         case LIGHT_GRAY -> Items.LIGHT_GRAY_WOOL;
         case CYAN -> Items.CYAN_WOOL;
         case PURPLE -> Items.PURPLE_WOOL;
         case BLUE -> Items.BLUE_WOOL;
         case BROWN -> Items.BROWN_WOOL;
         case GREEN -> Items.GREEN_WOOL;
         case RED -> Items.RED_WOOL;
         case BLACK -> Items.BLACK_WOOL;
         default -> throw new MatchException(null, null);
      };
   }

   private static ItemEntry<SequencedAssemblyItem> sequencedIngredient(String name) {
      return REGISTRATE.item(name, SequencedAssemblyItem::new).register();
   }

   private static List<ItemEntry<? extends PaintPitcherItem>> buildDyedPitchers() {
      List<ItemEntry<? extends PaintPitcherItem>> pitchers = new ArrayList<>();
      pitchers.add(SANDY_PITCHER);

      for (PalettesColor color : PalettesColor.values()) {
         if (!color.isNetherite()) {
            String colorName = color.getName();
            String colorReg = colorName.toLowerCase(Locale.ROOT);
            String colorDisplay = TextUtils.joinSpace(ColorUtils.coloredName(colorName), "Paint Pitcher");
            ItemEntry<? extends PaintPitcherItem> entry = ((ItemBuilder)REGISTRATE.item(colorReg + "_paint_pitcher", p -> PaintPitcherItem.create(p, color))
                  .transform(BuilderTransformers.paintPitcher()))
               .properties(p -> p.stacksTo(1))
               .tag(new TagKey[]{AllItemTags.UPRIGHT_ON_BELT.tag})
               .tag(new TagKey[]{CRTags.AllItemTags.FILLED_PAINT_PITCHERS.tag})
               .tag(new TagKey[]{CRTags.AllItemTags.NOT_TRAIN_FUEL.tag})
               .lang(colorDisplay)
               .register();
            pitchers.add(entry);
         }
      }

      return pitchers;
   }

   public static void register() {
   }

   static {
      for (DyeColor color : DyeColor.values()) {
         String colorName = TextUtils.titleCaseConversion(color.getName().replace("_", " "));
         String colorReg = color.getName().toLowerCase(Locale.ROOT);
         ITEM_INCOMPLETE_CONDUCTOR_CAP.put(
            color,
            REGISTRATE.item(colorReg + "_incomplete_conductor_cap", SequencedAssemblyItem::new)
               .model(
                  (dataGenContext, itemModelProvider) -> ((ItemModelBuilder)itemModelProvider.withExistingParent(
                        colorReg + "_incomplete_conductor_cap", itemModelProvider.modLoc("item/incomplete_conductor_cap")
                     ))
                     .texture("cap", itemModelProvider.modLoc("entity/caps/" + colorReg + "_conductor_cap"))
               )
               .lang("Incomplete " + colorName + " Conductor's Cap")
               .register()
         );
         ITEM_CONDUCTOR_CAP.put(
            color,
            REGISTRATE.item(colorReg + "_conductor_cap", p -> ConductorCapItem.create(p, color))
               .model(
                  (dataGenContext, itemModelProvider) -> ((ItemModelBuilder)itemModelProvider.withExistingParent(
                        colorReg + "_conductor_cap", itemModelProvider.modLoc("item/conductor_cap")
                     ))
                     .texture("cap", itemModelProvider.modLoc("entity/caps/" + colorReg + "_conductor_cap"))
               )
               .lang(colorName + " Conductor's Cap")
               .tag(new TagKey[]{CONDUCTOR_CAPS})
               .properties(p -> p.stacksTo(1))
               .recipe(
                  (ctx, prov) -> ShapelessRecipeBuilder.shapeless(RecipeCategory.COMBAT, (ItemLike)ctx.get())
                     .requires(CONDUCTOR_CAPS)
                     .requires(RailwaysRecipeProvider.Ingredients.dye(color))
                     .unlockedBy("hasitem", RegistrateRecipeProvider.has(CONDUCTOR_CAPS))
                     .save(prov, Railways.asResource("dying_existing_cap_" + colorReg))
               )
               .register()
         );
      }

      for (TrackMaterial material : TrackMaterial.allFromMod("railways")) {
         ITEM_INCOMPLETE_TRACK.put(
            material,
            REGISTRATE.item("track_incomplete_" + material.resourceName(), SequencedAssemblyItem::new)
               .model((c, p) -> p.generated(c, new ResourceLocation[]{Railways.asResource("item/track_incomplete/" + c.getName())}))
               .lang("Incomplete " + material.langName + " Track")
               .register()
         );
      }

      PAINT_BRUSH = REGISTRATE.item("paint_brush", PaintBrushItem::new).properties(p -> p.durability(250)).lang("Paint Brush").register();
      EMPTY_PAINT_PITCHER = REGISTRATE.item("empty_paint_pitcher", EmptyPaintPitcherItem::create)
         .lang("Empty Paint Pitcher")
         .tag(new TagKey[]{AllItemTags.UPRIGHT_ON_BELT.tag})
         .tag(new TagKey[]{CRTags.AllItemTags.NOT_TRAIN_FUEL.tag})
         .register();
      SANDY_PITCHER = ((ItemBuilder)REGISTRATE.item("sandy_paint_pitcher", p -> PaintPitcherItem.create(p, null)).transform(BuilderTransformers.paintPitcher()))
         .properties(p -> p.stacksTo(1))
         .tag(new TagKey[]{AllItemTags.UPRIGHT_ON_BELT.tag})
         .tag(new TagKey[]{CRTags.AllItemTags.FILLED_PAINT_PITCHERS.tag})
         .tag(new TagKey[]{CRTags.AllItemTags.NOT_TRAIN_FUEL.tag})
         .lang("Sandy Paint Pitcher")
         .register();
      FILLED_PITCHERS = buildDyedPitchers();
   }
}

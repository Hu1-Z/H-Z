package net.mehvahdjukaar.supplementaries.common.block.placeable_book;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.client.util.RenderUtil;
import net.mehvahdjukaar.moonlight.api.misc.MapRegistry;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

public class PlaceableBookManagerClient extends SimpleJsonResourceReloadListener {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   public static final PlaceableBookManagerClient INSTANCE = new PlaceableBookManagerClient();
   private static final MapRegistry<List<BookModelVisuals.VariantModelList>> bookVisuals = new MapRegistry("placeable_books_visuals");
   private static final ResourceLocation FALLBACK_VISUALS = Supplementaries.res("normal_book");
   private static final BookModelVisuals missingModel = new BookModelVisuals(
      RenderUtil.getStandaloneModelLocation(Supplementaries.res("special_models/block/books/book_brown")), -1, 0.0F, false
   );

   private PlaceableBookManagerClient() {
      super(GSON, "placeable_books_visuals");
   }

   protected void apply(Map<ResourceLocation, JsonElement> js, ResourceManager resourceManager, ProfilerFiller profiler) {
      bookVisuals.clear();
      DynamicOps<JsonElement> ops = JsonOps.INSTANCE;

      for (Entry<ResourceLocation, JsonElement> entry : js.entrySet()) {
         List<BookModelVisuals.VariantModelList> m = (List<BookModelVisuals.VariantModelList>)BookModelVisuals.VariantModelList.LIST_CODEC
            .parse(ops, entry.getValue())
            .getOrThrow();
         bookVisuals.register(entry.getKey(), m);
      }
   }

   private static List<BookModelVisuals> getFallbackModels() {
      List<BookModelVisuals.VariantModelList> list = (List<BookModelVisuals.VariantModelList>)bookVisuals.getValue(FALLBACK_VISUALS);
      return list != null && !list.isEmpty() ? list.getFirst().models() : List.of(missingModel);
   }

   public static List<BookModelVisuals> getValidModelsForBookItem(Provider level, ItemStack stack, boolean horizontal) {
      BookType type = PlaceableBookManager.get(stack.getItem(), horizontal, level);
      if (type == null) {
         Supplementaries.LOGGER.warn("No book type found for item: {}", stack.getItem());
         return getFallbackModels();
      }

      List<BookModelVisuals.VariantModelList> list = (List<BookModelVisuals.VariantModelList>)bookVisuals.getValue(type.bookVisuals());
      if (list != null && !list.isEmpty()) {
         BookModelVisuals.VariantModelList modelsList = null;

         for (BookModelVisuals.VariantModelList m : list) {
            if (m.matchesComponents(stack.getComponents())) {
               modelsList = m;
               break;
            }
         }

         if (modelsList == null) {
            Supplementaries.LOGGER.warn("No visuals matched for book item: {}", stack);
            return getFallbackModels();
         } else {
            return modelsList.models();
         }
      } else {
         Supplementaries.LOGGER.warn("No visuals found for book type: {}", type);
         return getFallbackModels();
      }
   }
}

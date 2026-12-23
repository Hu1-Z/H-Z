package sereneseasons.datagen;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelFile.UncheckedModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import sereneseasons.api.SSItems;
import sereneseasons.item.CalendarType;

public class SSItemModelProvider extends ItemModelProvider {
   public SSItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
      super(output, "sereneseasons", existingFileHelper);
   }

   protected void registerModels() {
      this.basicItem(SSItems.SS_ICON);
      this.registerCalendarModels();
   }

   private void registerCalendarModels() {
      ItemModelBuilder calendar = (ItemModelBuilder)((ItemModelBuilder)this.getBuilder(location("calendar").toString()))
         .parent(new UncheckedModelFile("item/generated"));
      ItemModelBuilder calendarNull = this.basicItem(location("calendar_null"));
      ModelFile[] calendarStandard = new ModelFile[12];
      ModelFile[] calendarTropical = new ModelFile[6];

      for (int i = 0; i < 12; i++) {
         String pathIndex = String.format("%02d", i);
         calendarStandard[i] = this.basicItem(location("calendar_" + pathIndex));
         if (i < 6) {
            calendarTropical[i] = this.basicItem(location("tropical_calendar_" + pathIndex));
         }
      }

      for (int i = 0; i < 12; i++) {
         calendar.override()
            .predicate(location("seasontype"), CalendarType.STANDARD.ordinal())
            .predicate(location("time"), i / 12.0F)
            .model(calendarStandard[i]);
      }

      for (int i = 0; i < 12; i++) {
         calendar.override()
            .predicate(location("seasontype"), CalendarType.TROPICAL.ordinal())
            .predicate(location("time"), i / 12.0F)
            .model(calendarTropical[(i + 3) / 2 % 6]);
      }

      calendar.override().predicate(location("seasontype"), CalendarType.NONE.ordinal()).predicate(location("time"), 0.0F).model(calendarNull);
   }

   private static ResourceLocation location(String name) {
      return ResourceLocation.fromNamespaceAndPath("sereneseasons", name);
   }
}

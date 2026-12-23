package com.sk89q.worldedit.command.argument;

import com.google.common.collect.ImmutableSetMultimap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.SetMultimap;
import java.util.Locale;
import javax.annotation.Nonnull;
import org.enginehub.piston.CommandManager;
import org.enginehub.piston.converter.ArgumentConverter;
import org.enginehub.piston.converter.MultiKeyConverter;
import org.enginehub.piston.inject.Key;

public class SelectorChoiceConverter {
   public static void register(CommandManager commandManager) {
      commandManager.registerConverter(Key.of(SelectorChoice.class), MultiKeyConverter.from(getBasicItems()));
      commandManager.registerConverter(Key.of(SelectorChoiceOrList.class), orListConverter());
   }

   private static ArgumentConverter<SelectorChoiceOrList> orListConverter() {
      SetMultimap<SelectorChoiceOrList, String> items = LinkedHashMultimap.create(getBasicItems());
      items.put(SelectorChoiceList.INSTANCE, "list");
      return MultiKeyConverter.from(ImmutableSetMultimap.copyOf(items), SelectorChoiceList.INSTANCE);
   }

   @Nonnull
   private static SetMultimap<SelectorChoice, String> getBasicItems() {
      SetMultimap<SelectorChoice, String> items = LinkedHashMultimap.create();

      for (SelectorChoice item : SelectorChoice.values()) {
         items.put(item, item.name().toLowerCase(Locale.ROOT));
      }

      items.put(SelectorChoice.CONVEX, "hull");
      items.put(SelectorChoice.CONVEX, "polyhedron");
      return items;
   }
}

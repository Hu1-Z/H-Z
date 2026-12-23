package dev.lopyluna.dndesires.register.helpers;

import com.simibubi.create.Create;
import com.simibubi.create.AllTags.AllItemTags;
import com.simibubi.create.content.logistics.box.PackageStyles.PackageStyle;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.ItemEntry;
import dev.lopyluna.dndesires.DnDesires;
import dev.lopyluna.dndesires.content.items.packages.BurstPackageItem;
import java.util.Locale;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;

public class ItemTransgender {
   public static ItemBuilder<BurstPackageItem, CreateRegistrate> burstPackageItem(PackageStyle style) {
      String size = "_" + style.width() + "x" + style.height();
      return DnDesires.REG
         .item(style.getItemId().getPath(), p -> new BurstPackageItem(p, style))
         .properties(p -> p.stacksTo(1))
         .tag(new TagKey[]{AllItemTags.PACKAGES.tag})
         .model(
            (c, p) -> {
               if (style.rare()) {
                  ((ItemModelBuilder)p.withExistingParent(c.getName(), Create.asResource("item/package/custom" + size)))
                     .texture("2", Create.asResource("item/package/" + style.type()));
               } else {
                  p.withExistingParent(c.getName(), Create.asResource("item/package/" + style.type() + size));
               }
            }
         )
         .lang((style.rare() ? "Rare" : style.type().substring(0, 1).toUpperCase(Locale.ROOT) + style.type().substring(1)) + " Package");
   }

   public static ItemEntry<Item> itemEntry(String name) {
      return DnDesires.REG.item(name, Item::new).register();
   }

   public static ItemEntry<Item> itemEntry(String name, String lang) {
      return DnDesires.REG.item(name, Item::new).lang(lang).register();
   }

   @SafeVarargs
   public static ItemEntry<Item> itemEntryTagged(String name, TagKey<Item>... tags) {
      return DnDesires.REG.item(name, Item::new).tag(tags).register();
   }

   @SafeVarargs
   public static ItemEntry<Item> itemEntryTagged(String name, String lang, TagKey<Item>... tags) {
      return DnDesires.REG.item(name, Item::new).tag(tags).lang(lang).register();
   }
}

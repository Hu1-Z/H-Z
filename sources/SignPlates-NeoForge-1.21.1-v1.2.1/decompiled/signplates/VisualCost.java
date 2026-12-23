package signplates;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class VisualCost {
   public static Item frame(int index) {
      PlateTint tint = PlateLayers.dyedFrame(index);
      if (tint != PlateTint.NONE) {
         return PlateStyle.dye(tint);
      }

      return switch (PlateLayers.FRAMES.get(index).id()) {
         case "iron" -> Items.IRON_INGOT;
         case "copper" -> Items.COPPER_INGOT;
         case "gold" -> Items.GOLD_INGOT;
         case "coal" -> Items.COAL;
         default -> Items.AIR;
      };
   }

   public static Item background(int index) {
      PlateLayers.Layer layer = PlateLayers.BACKGROUNDS.get(index);
      if (!layer.id().equals("none") && !layer.id().equals("iron")) {
         String texture = layer.texture();
         String namespace = texture.substring(0, texture.indexOf(58));
         String id = texture.substring(texture.indexOf(47) + 1);
         if (id.endsWith("_top")) {
            id = id.substring(0, id.length() - 4);
         }

         return (Item)BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(namespace, id));
      } else {
         return Items.AIR;
      }
   }

   public static List<VisualCost.Material> between(PlateAppearance applied, PlateAppearance draft) {
      LinkedHashMap<Item, Integer> cost = new LinkedHashMap<>();
      if (applied.background() != draft.background()) {
         add(cost, background(draft.background()), 1);
      }

      if (applied.frame() != draft.frame()) {
         add(cost, frame(draft.frame()), 1);
      }

      if (applied.tint() != draft.tint() && draft.tint() != PlateTint.NONE) {
         add(cost, PlateStyle.dye(draft.tint()), 1);
      }

      if (draft.glow() && !applied.glow()) {
         add(cost, Items.GLOW_INK_SAC, 1);
      }

      add(cost, Items.GLOWSTONE_DUST, lightCost(applied.light(), draft.light()));
      return cost.entrySet().stream().map(e -> new VisualCost.Material(e.getKey(), e.getValue())).toList();
   }

   public static int lightCost(int applied, int draft) {
      return applied == draft ? 0 : Math.max(0, PlateAppearance.LIGHT_LEVELS.indexOf(draft));
   }

   private static void add(Map<Item, Integer> cost, Item item, int count) {
      if (item != Items.AIR && count > 0) {
         cost.merge(item, count, Integer::sum);
      }
   }

   private VisualCost() {
   }

   public record Material(Item item, int amount) {
   }
}

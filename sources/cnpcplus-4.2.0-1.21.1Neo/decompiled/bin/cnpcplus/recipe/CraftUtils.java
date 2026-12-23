package bin.cnpcplus.recipe;

import bin.cnpcplus.config.CnpcPlusConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class CraftUtils {
   private CraftUtils() {
   }

   public static boolean matches(ItemStack playerStack, ItemStack required, boolean ignoreDamage, boolean ignoreNBT) {
      if (playerStack == null || required == null) {
         return false;
      }

      if (!playerStack.isEmpty() && !required.isEmpty()) {
         if (playerStack.getItem() != required.getItem()) {
            return false;
         }

         if (ignoreNBT) {
            return sameName(playerStack, required);
         }

         if (!ignoreDamage) {
            if (playerStack.getDamageValue() != required.getDamageValue()) {
               return false;
            }

            if (!required.getComponents().isEmpty()) {
               if (playerStack.getComponents().isEmpty()) {
                  return false;
               }

               if (!playerStack.getComponents().equals(required.getComponents())) {
                  return false;
               }
            }

            return true;
         } else {
            if (!sameName(playerStack, required)) {
               return false;
            }

            Map<String, List<String>> rules = getRecipeFuzzyRules();
            String itemId = BuiltInRegistries.ITEM.getKey(required.getItem()).toString();
            List<String> fields = rules.get(itemId);
            if (fields != null && !fields.isEmpty()) {
               CompoundTag tagPlayer = customTag(playerStack);
               CompoundTag tagRequired = customTag(required);
               if (tagPlayer != null && tagRequired != null) {
                  for (String field : fields) {
                     if (field != null && !field.isEmpty() && !tagPlayer.getString(field).equals(tagRequired.getString(field))) {
                        return false;
                     }
                  }

                  return true;
               } else {
                  return false;
               }
            } else {
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static boolean sameName(ItemStack a, ItemStack b) {
      return a.getHoverName().getString().equals(b.getHoverName().getString());
   }

   private static CompoundTag customTag(ItemStack stack) {
      CustomData data = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
      return data != null && !data.isEmpty() ? data.copyTag() : null;
   }

   public static Map<String, List<String>> getRecipeFuzzyRules() {
      String raw = (String)CnpcPlusConfig.RECIPE_FUZZY_MATCH_RULES.get();
      Map<String, List<String>> rules = new HashMap<>();
      if (raw != null && !raw.isBlank()) {
         for (String part : raw.split(";")) {
            if (part != null && !part.isBlank()) {
               String[] split = part.split("\\|", 2);
               if (split.length != 0 && !split[0].isBlank()) {
                  List<String> fields = new ArrayList<>();
                  if (split.length == 2 && !split[1].isBlank()) {
                     for (String field : split[1].split(",")) {
                        String trimmed = field.trim();
                        if (!trimmed.isEmpty()) {
                           fields.add(trimmed);
                        }
                     }
                  }

                  rules.put(split[0].trim(), fields);
               }
            }
         }

         return rules;
      } else {
         return rules;
      }
   }
}

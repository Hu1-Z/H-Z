package com.sk89q.worldedit.fabric;

import com.sk89q.worldedit.world.item.ItemType;
import com.sk89q.worldedit.world.registry.ItemCategoryRegistry;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.class_1792;
import net.minecraft.class_2960;
import net.minecraft.class_6862;
import net.minecraft.class_6880;
import net.minecraft.class_7924;
import net.minecraft.class_6885.class_6887;

public class FabricItemCategoryRegistry implements ItemCategoryRegistry {
   @Override
   public Set<ItemType> getCategorisedByName(String category) {
      return FabricWorldEdit.getRegistry(class_7924.field_41197)
         .method_40266(class_6862.method_40092(class_7924.field_41197, class_2960.method_60654(category)))
         .stream()
         .flatMap(class_6887::method_40239)
         .<class_1792>map(class_6880::comp_349)
         .map(FabricAdapter::adapt)
         .collect(Collectors.toSet());
   }
}

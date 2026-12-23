package com.sk89q.worldedit.fabric;

import com.sk89q.worldedit.world.block.BlockType;
import com.sk89q.worldedit.world.registry.BlockCategoryRegistry;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.class_2248;
import net.minecraft.class_2960;
import net.minecraft.class_6862;
import net.minecraft.class_6880;
import net.minecraft.class_7924;
import net.minecraft.class_6885.class_6887;

public class FabricBlockCategoryRegistry implements BlockCategoryRegistry {
   @Override
   public Set<BlockType> getCategorisedByName(String category) {
      return FabricWorldEdit.getRegistry(class_7924.field_41254)
         .method_40266(class_6862.method_40092(class_7924.field_41254, class_2960.method_60654(category)))
         .stream()
         .flatMap(class_6887::method_40239)
         .<class_2248>map(class_6880::comp_349)
         .map(FabricAdapter::adapt)
         .collect(Collectors.toSet());
   }
}

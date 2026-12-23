package net.conczin.immersive_furniture.client.model;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public class MaterialRegistry {
   public static final MaterialRegistry INSTANCE = new MaterialRegistry();
   private volatile Map<ResourceLocation, MaterialSource> materials;

   public void sync() {
      this.materials = null;
   }

   public Map<ResourceLocation, MaterialSource> getMaterials() {
      Map<ResourceLocation, MaterialSource> current = this.materials;
      if (current == null) {
         current = scan();
         this.materials = current;
      }

      return current;
   }

   private static Map<ResourceLocation, MaterialSource> scan() {
      Map<ResourceLocation, MaterialSource> materials = new HashMap<>();

      for (Block block : BuiltInRegistries.BLOCK) {
         BlockState state = block.defaultBlockState();
         if (state.getRenderShape() == RenderShape.MODEL) {
            try {
               MaterialSource source = MaterialSource.create(state);
               if (source != null) {
                  materials.put(source.location(), source);
               }
            } catch (Throwable var5) {
            }
         }
      }

      return Map.copyOf(materials);
   }
}

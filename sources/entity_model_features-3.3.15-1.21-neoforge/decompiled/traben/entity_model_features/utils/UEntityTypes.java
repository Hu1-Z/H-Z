package traben.entity_model_features.utils;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntityType;

public abstract class UEntityTypes {
   public static BlockEntityType<?> BED = BlockEntityType.BED;
   public static BlockEntityType<?> CHEST = BlockEntityType.CHEST;
   public static BlockEntityType<?> TRAPPED_CHEST = BlockEntityType.TRAPPED_CHEST;
   public static BlockEntityType<?> ENDER_CHEST = BlockEntityType.ENDER_CHEST;
   public static BlockEntityType<?> SHULKER_BOX = BlockEntityType.SHULKER_BOX;
   public static BlockEntityType<?> BELL = BlockEntityType.BELL;
   public static BlockEntityType<?> SIGN = BlockEntityType.SIGN;
   public static BlockEntityType<?> DECORATED_POT = BlockEntityType.DECORATED_POT;
   public static BlockEntityType<?> ENCHANTING_TABLE = BlockEntityType.ENCHANTING_TABLE;
   public static BlockEntityType<?> LECTERN = BlockEntityType.LECTERN;
   public static EntityType<?> SPECTRAL_ARROW = EntityType.SPECTRAL_ARROW;
   public static EntityType<?> BREEZE_WIND_CHARGE = EntityType.BREEZE_WIND_CHARGE;
   public static EntityType<?> VILLAGER = EntityType.VILLAGER;
   public static EntityType<?> HORSE = EntityType.HORSE;
   public static EntityType<?> BLAZE = EntityType.BLAZE;

   public static String getSpecifiedModel(BlockEntityType<?> type) {
      if (ENCHANTING_TABLE.equals(type)) {
         return "enchanting_book";
      } else if (LECTERN.equals(type)) {
         return "lectern_book";
      } else if (CHEST.equals(type)) {
         return "chest";
      } else if (ENDER_CHEST.equals(type)) {
         return "ender_chest";
      } else if (TRAPPED_CHEST.equals(type)) {
         return "trapped_chest";
      } else if (type.builtInRegistryHolder() != null && type.builtInRegistryHolder().unwrapKey().isPresent()) {
         ResourceLocation id = ((ResourceKey)type.builtInRegistryHolder().unwrapKey().get()).location();
         return id.getNamespace().equals("minecraft") ? id.getPath() : id.getNamespace() + ":" + id.getPath();
      } else {
         return "";
      }
   }

   public static String getSpecifiedModel(EntityType<?> type) {
      return "";
   }
}

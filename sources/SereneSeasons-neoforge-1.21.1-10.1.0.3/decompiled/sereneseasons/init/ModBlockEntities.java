package sereneseasons.init;

import java.util.function.BiConsumer;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import sereneseasons.api.SSBlockEntities;
import sereneseasons.api.SSBlocks;
import sereneseasons.block.entity.SeasonSensorBlockEntity;

public class ModBlockEntities {
   public static void registerBlockEntities(BiConsumer<ResourceLocation, BlockEntityType<?>> func) {
      SSBlockEntities.SEASON_SENSOR = register(func, "season_sensor", Builder.of(SeasonSensorBlockEntity::new, new Block[]{SSBlocks.SEASON_SENSOR}));
   }

   private static <T extends BlockEntity> BlockEntityType<?> register(BiConsumer<ResourceLocation, BlockEntityType<?>> func, String name, Builder<T> builder) {
      BlockEntityType<T> type = builder.build(Util.fetchChoiceType(References.BLOCK_ENTITY, name));
      func.accept(ResourceLocation.fromNamespaceAndPath("sereneseasons", name), type);
      return type;
   }
}

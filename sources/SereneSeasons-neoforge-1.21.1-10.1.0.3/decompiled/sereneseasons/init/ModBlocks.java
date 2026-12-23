package sereneseasons.init;

import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import sereneseasons.api.SSBlocks;
import sereneseasons.block.SeasonSensorBlock;

public class ModBlocks {
   public static void registerBlocks(BiConsumer<ResourceLocation, Block> func) {
      SSBlocks.SEASON_SENSOR = register(func, new SeasonSensorBlock(Properties.of().strength(0.2F).sound(SoundType.STONE)), "season_sensor");
   }

   private static Block register(BiConsumer<ResourceLocation, Block> func, Block block, String name) {
      func.accept(ResourceLocation.fromNamespaceAndPath("sereneseasons", name), block);
      return block;
   }
}

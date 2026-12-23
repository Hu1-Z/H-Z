package frontline.combat.fcp.init;

import frontline.combat.fcp.block.HescoBlock;
import frontline.combat.fcp.block.RearmStationBlock;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
   public static final DeferredRegister<Block> REGISTRY = DeferredRegister.create(Registries.BLOCK, "fcp");
   private static final float HESCO_HARDNESS = 2.0F;
   private static final float HESCO_BLAST_RESISTANCE = 12.0F;
   public static final DeferredHolder<Block, Block> HESCO_SAND = register(
      "hesco_sand", () -> new HescoBlock(14406560, Properties.of().mapColor(MapColor.SAND).strength(2.0F, 12.0F).sound(SoundType.SAND))
   );
   public static final DeferredHolder<Block, Block> HESCO_DIRT = register(
      "hesco_dirt", () -> new HescoBlock(8806467, Properties.of().mapColor(MapColor.DIRT).strength(2.0F, 12.0F).sound(SoundType.GRAVEL))
   );
   public static final DeferredHolder<Block, Block> REARM_STATION = register(
      "rearm_station", () -> new RearmStationBlock(Properties.of().mapColor(MapColor.METAL).strength(5.0F, 1200.0F).sound(SoundType.METAL))
   );

   private static DeferredHolder<Block, Block> register(String name, Supplier<Block> block) {
      DeferredHolder<Block, Block> registered = REGISTRY.register(name, block);
      ModItems.REGISTRY.register(name, () -> new BlockItem((Block)registered.get(), new net.minecraft.world.item.Item.Properties()));
      return registered;
   }
}

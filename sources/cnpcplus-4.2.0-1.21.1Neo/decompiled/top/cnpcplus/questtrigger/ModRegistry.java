package top.cnpcplus.questtrigger;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public final class ModRegistry {
   public static final Blocks BLOCKS = DeferredRegister.createBlocks("cnpcplus");
   public static final Items ITEMS = DeferredRegister.createItems("cnpcplus");
   public static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "cnpcplus");
   public static final DeferredBlock<BlockQuestTrigger> QUEST_TRIGGER = BLOCKS.register("quest_trigger", BlockQuestTrigger::new);
   public static final Supplier<BlockItem> QUEST_TRIGGER_ITEM = ITEMS.register(
      "quest_trigger", () -> new BlockItem((Block)QUEST_TRIGGER.get(), new Properties())
   );
   public static final Supplier<BlockEntityType<TileQuestTrigger>> TILE_QUEST_TRIGGER = TILES.register(
      "quest_trigger", () -> Builder.of(TileQuestTrigger::new, new Block[]{(Block)QUEST_TRIGGER.get()}).build(null)
   );

   private ModRegistry() {
   }

   public static void register(IEventBus bus) {
      BLOCKS.register(bus);
      ITEMS.register(bus);
      TILES.register(bus);
   }
}

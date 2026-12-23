package frontline.combat.fcp.init;

import frontline.combat.fcp.block.entity.RearmStationBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "fcp");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RearmStationBlockEntity>> REARM_STATION = REGISTRY.register(
      "rearm_station", () -> Builder.of(RearmStationBlockEntity::new, new Block[]{(Block)ModBlocks.REARM_STATION.get()}).build(null)
   );
}

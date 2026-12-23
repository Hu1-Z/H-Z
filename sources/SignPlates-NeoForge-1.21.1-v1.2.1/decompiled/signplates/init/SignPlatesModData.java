package signplates.init;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import signplates.PlateAppearance;
import signplates.block.PlateBlockEntity;

public final class SignPlatesModData {
   public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, "sign_plates");
   public static final DeferredHolder<DataComponentType<?>, DataComponentType<PlateAppearance>> APPEARANCE = COMPONENTS.register(
      "appearance", () -> DataComponentType.builder().persistent(PlateAppearance.CODEC).networkSynchronized(PlateAppearance.STREAM_CODEC).build()
   );
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "sign_plates");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlateBlockEntity>> PLATE = BLOCK_ENTITIES.register(
      "plate", () -> Builder.of(PlateBlockEntity::new, new Block[]{(Block)SignPlatesModBlocks.PLATE.get()}).build(null)
   );
}

package signplates.init;

import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;
import signplates.block.PlateBlock;

public final class SignPlatesModBlocks {
   public static final Blocks REGISTRY = DeferredRegister.createBlocks("sign_plates");
   public static final DeferredBlock<PlateBlock> PLATE = REGISTRY.register("sign_plate", PlateBlock::new);
}

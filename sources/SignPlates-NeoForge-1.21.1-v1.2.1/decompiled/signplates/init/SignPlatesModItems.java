package signplates.init;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;
import signplates.PlateAppearance;
import signplates.item.SignPlateBlockItem;

public final class SignPlatesModItems {
   public static final Items REGISTRY = DeferredRegister.createItems("sign_plates");
   public static final DeferredItem<SignPlateBlockItem> PLATE = REGISTRY.register(
      "sign_plate",
      () -> new SignPlateBlockItem(
         (Block)SignPlatesModBlocks.PLATE.get(), new Properties().component((DataComponentType)SignPlatesModData.APPEARANCE.get(), PlateAppearance.DEFAULT)
      )
   );
}

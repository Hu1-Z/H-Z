package signplates.init;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import signplates.PlateAppearance;
import signplates.PlateCatalog;
import signplates.PlateStyle;
import signplates.PlateTint;

public final class SignPlatesModTabs {
   public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "sign_plates");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> SIGN_PLATES_TAB = REGISTRY.register(
      "sign_plates_tab",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("item_group.sign_plates.sign_plates_tab"))
         .icon(() -> PlateStyle.stack(PlateAppearance.DEFAULT))
         .displayItems((parameters, output) -> {
            for (int s = 0; s < PlateCatalog.SYMBOLS.size(); s++) {
               output.accept(PlateStyle.stack(new PlateAppearance(s, 1, 1, PlateTint.NONE, false)));
            }
         })
         .build()
   );
}

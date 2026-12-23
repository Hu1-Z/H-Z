package signplates;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import signplates.init.SignPlatesModBlocks;
import signplates.init.SignPlatesModData;
import signplates.init.SignPlatesModItems;
import signplates.init.SignPlatesModTabs;
import signplates.menu.PlateEditPayload;
import signplates.menu.PlateEditorMenu;

@Mod("sign_plates")
public final class SignPlatesMod {
   public static final String MODID = "sign_plates";
   public static final Logger LOGGER = LogManager.getLogger(SignPlatesMod.class);

   public SignPlatesMod(IEventBus bus) {
      SignPlatesConfig.load();
      SignPlatesModBlocks.REGISTRY.register(bus);
      SignPlatesModItems.REGISTRY.register(bus);
      SignPlatesModData.COMPONENTS.register(bus);
      SignPlatesModData.BLOCK_ENTITIES.register(bus);
      SignPlatesModTabs.REGISTRY.register(bus);
      PlateEditorMenu.REGISTRY.register(bus);
      bus.addListener(
         event -> event.registrar("designer5").playToServer(PlateEditPayload.TYPE, PlateEditPayload.CODEC, (payload, context) -> context.enqueueWork(() -> {
            Player player = context.player();
            if (player.containerMenu instanceof PlateEditorMenu menu && menu.containerId == payload.containerId()) {
               menu.applyVisuals(player, payload.appearance());
            }
         }))
      );
   }
}

package snownee.kiwi.contributor;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import snownee.kiwi.AbstractModule;
import snownee.kiwi.Kiwi;
import snownee.kiwi.KiwiClientConfig;
import snownee.kiwi.ModContext;
import snownee.kiwi.config.ConfigHandler;
import snownee.kiwi.config.KiwiConfigManager;
import snownee.kiwi.contributor.client.CosmeticLayer;
import snownee.kiwi.contributor.client.gui.CosmeticScreen;
import snownee.kiwi.contributor.network.CSetCosmeticPacket;
import snownee.kiwi.contributor.network.SSyncCosmeticPacket;
import snownee.kiwi.loader.event.InitEvent;
import snownee.kiwi.network.KPacketSender;
import snownee.kiwi.util.KUtil;

public class ContributorsClient extends AbstractModule {
   private static int hold;

   @Override
   protected void init(InitEvent event) {
      event.enqueueWork(() -> {
         IEventBus eventBus = Objects.requireNonNull(ModContext.get("kiwi").modContainer.getEventBus());
         eventBus.addListener(e -> {
            for (Model skin : e.getSkins()) {
               if (e.getSkin(skin) instanceof PlayerRenderer renderer) {
                  CosmeticLayer layer = new CosmeticLayer(renderer);
                  CosmeticLayer.ALL_LAYERS.add(layer);
                  renderer.addLayer(layer);
               }
            }
         });
         NeoForge.EVENT_BUS.addListener(e -> changeCosmetic());
         NeoForge.EVENT_BUS.addListener(e -> clear());
         NeoForge.EVENT_BUS.addListener(e -> onKeyInput(Minecraft.getInstance()));
      });
   }

   public static void onKeyInput(Minecraft mc) {
      if (KiwiClientConfig.cosmeticScreenKeybind && mc.screen == null && mc.player != null && mc.isWindowActive()) {
         boolean K = InputConstants.isKeyDown(mc.getWindow().getWindow(), 75);
         if (K && !Screen.hasAltDown() && !Screen.hasControlDown() && !Screen.hasShiftDown()) {
            if (++hold == 30) {
               CosmeticScreen screen = new CosmeticScreen();
               mc.setScreen(screen);
            }
         } else {
            hold = 0;
         }
      }
   }

   public static void changeCosmetic() {
      ResourceLocation id = KUtil.RL(KiwiClientConfig.contributorCosmetic);
      if (id != null && id.getPath().isEmpty()) {
         id = null;
      }

      ResourceLocation cosmetic = id;
      Contributors.canPlayerUseCosmetic(getPlayerName(), cosmetic).thenAccept(bl -> {
         if (!bl) {
            ConfigHandler cfg = KiwiConfigManager.getHandler(KiwiClientConfig.class);
            KiwiClientConfig.contributorCosmetic = "";
            cfg.save();
         } else {
            KPacketSender.sendToServer(new CSetCosmeticPacket(cosmetic));
            if (cosmetic == null) {
               Contributors.PLAYER_COSMETICS.remove(getPlayerName());
            } else {
               Contributors.PLAYER_COSMETICS.put(getPlayerName(), cosmetic);
               Kiwi.LOGGER.info("Enabled contributor effect: {}", cosmetic);
            }

            CosmeticLayer.ALL_LAYERS.forEach(l -> l.getCache().invalidate(getPlayerName()));
         }
      });
   }

   public static void changeCosmetic(SSyncCosmeticPacket changes) {
      if (changes.add().isEmpty() && changes.remove().isEmpty()) {
         clear();
      } else {
         Contributors.PLAYER_COSMETICS.putAll(changes.add());

         for (String s : changes.remove()) {
            Contributors.PLAYER_COSMETICS.remove(s);
         }

         CosmeticLayer.ALL_LAYERS.forEach(l -> {
            l.getCache().invalidateAll(changes.add().keySet());
            l.getCache().invalidateAll(changes.remove());
         });
      }
   }

   public static void clear() {
      Contributors.PLAYER_COSMETICS.clear();
      CosmeticLayer.ALL_LAYERS.forEach(l -> l.getCache().invalidateAll());
   }

   private static String getPlayerName() {
      return Minecraft.getInstance().getUser().getName();
   }
}

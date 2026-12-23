package snownee.kiwi.util;

import com.google.common.base.Preconditions;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.loader.Platform;
import snownee.kiwi.util.client.SmartKey;

public class ClientProxy {
   public static final boolean clothConfig = Platform.isModLoaded("cloth-config");

   public static void registerColors(ClientProxy.Context context, List<Pair<Block, BlockColor>> blocksToAdd, List<Pair<Item, ItemColor>> itemsToAdd) {
      IEventBus modEventBus = context.modEventBus();
      if (!blocksToAdd.isEmpty()) {
         modEventBus.addListener(event -> {
            for (Pair<Block, BlockColor> pair : blocksToAdd) {
               event.register((BlockColor)pair.getSecond(), new Block[]{(Block)pair.getFirst()});
            }
         });
      }

      if (!itemsToAdd.isEmpty()) {
         modEventBus.addListener(event -> {
            for (Pair<Item, ItemColor> pair : itemsToAdd) {
               event.register((ItemColor)pair.getSecond(), new ItemLike[]{(ItemLike)pair.getFirst()});
            }
         });
      }
   }

   public static void pushScreen(Minecraft mc, Screen screen) {
      mc.pushGuiLayer(screen);
   }

   @Nullable
   public static Slot getSlotUnderMouse(AbstractContainerScreen<?> containerScreen) {
      return containerScreen.getSlotUnderMouse();
   }

   public static void afterRegisterSmartKey(SmartKey smartKey) {
      Preconditions.checkNotNull(smartKey);
      IEventBus forgeEventBus = NeoForge.EVENT_BUS;
      forgeEventBus.addListener(event -> smartKey.tick());
      forgeEventBus.addListener(event -> {
         if (smartKey.matchesMouse(event.getButton()) && smartKey.setDownWithResult(true)) {
            event.setCanceled(true);
         }
      });
      forgeEventBus.addListener(event -> {
         if (smartKey.matchesMouse(event.getButton()) && smartKey.setDownWithResult(false)) {
            event.setCanceled(true);
         }
      });
      forgeEventBus.addListener(event -> {
         if (smartKey.matches(event.getKeyCode(), event.getScanCode()) && smartKey.setDownWithResult(true)) {
            event.setCanceled(true);
         }
      });
      forgeEventBus.addListener(event -> {
         if (smartKey.matches(event.getKeyCode(), event.getScanCode()) && smartKey.setDownWithResult(false)) {
            event.setCanceled(true);
         }
      });
   }

   public record Context(boolean loading, IEventBus modEventBus) {
   }
}

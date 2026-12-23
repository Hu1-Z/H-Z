package ru.liko.warbornrenewed.client;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import ru.liko.warbornrenewed.content.item.RebBackpackItem;
import ru.liko.warbornrenewed.network.NetworkHandler;
import ru.liko.warbornrenewed.network.RebBackpackTogglePacket;
import top.theillusivec4.curios.api.CuriosApi;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "warbornrenewed", value = Dist.CLIENT)
public class RebBackpackToggleHandler {
   @SubscribeEvent
   public static void onKeyInput(Key event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null) {
         if (KeyBindings.REB_BACKPACK_TOGGLE.consumeClick()) {
            handleToggle(player);
         }
      }
   }

   private static void handleToggle(LocalPlayer player) {
      if (ModList.get().isLoaded("curios")) {
         ItemStack backpack = findEquippedRebBackpack(player);
         if (!backpack.isEmpty()) {
            boolean newState = !RebBackpackItem.isRebEnabled(backpack);
            RebBackpackItem.setRebEnabled(backpack, newState);
            NetworkHandler.sendToServer(new RebBackpackTogglePacket(newState));
         }
      }
   }

   private static ItemStack findEquippedRebBackpack(LocalPlayer player) {
      return CuriosApi.getCuriosInventory(player)
         .map(inv -> inv.getStacksHandler("back"))
         .filter(Optional::isPresent)
         .map(Optional::get)
         .map(handler -> handler.getStacks())
         .map(stacks -> {
            for (int i = 0; i < stacks.getSlots(); i++) {
               ItemStack stack = stacks.getStackInSlot(i);
               if (!stack.isEmpty() && stack.getItem() instanceof RebBackpackItem) {
                  return stack;
               }
            }

            return ItemStack.EMPTY;
         })
         .orElse(ItemStack.EMPTY);
   }
}

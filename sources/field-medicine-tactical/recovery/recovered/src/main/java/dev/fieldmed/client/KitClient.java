package dev.fieldmed.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import dev.fieldmed.HealthNetwork;
import dev.fieldmed.Kit;
import dev.fieldmed.Pockets;
import dev.fieldmed.Remains;
import java.util.ArrayList;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public final class KitClient {
   private static final KeyMapping PICKUP = new KeyMapping("fieldmed.key.collect", Type.KEYSYM, 74, "fieldmed.key.category");
   static final int TEXT = -1775380;
   static final int MUTED = -5852742;
   static final int GOLD = -8413263;

   static boolean enabled() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gameMode != null && mc.player != null) {
         GameType mode = mc.gameMode.getPlayerMode();
         return mode == GameType.ADVENTURE || mode == GameType.SURVIVAL && FieldMedicineClient.condition().getBoolean("kit");
      } else {
         return false;
      }
   }

   static void send(String operation) {
      CompoundTag tag = new CompoundTag();
      tag.putString("op", operation);
      PacketDistributor.sendToServer(new HealthNetwork.KitAction(tag), new CustomPacketPayload[0]);
   }

   static void register(IEventBus bus) {
      Kit.localMode = KitClient::enabled;
      BackRifleClient.register();
      bus.addListener((net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event) -> event.register(PICKUP));
      bus.addListener((net.neoforged.neoforge.client.event.RegisterMenuScreensEvent event) -> event.register(Kit.MENU.get(), KitScreen::new));
      bus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers event) -> {
         event.registerEntityRenderer(Kit.BAG.get(), RemainsRenderer::new);
         event.registerEntityRenderer(Kit.BODY.get(), RemainsRenderer::new);
      });
      IEventBus game = NeoForge.EVENT_BUS;
      game.addListener(TacticalExternalScreens::opening);
      game.addListener((net.neoforged.neoforge.client.event.ScreenEvent.Opening event) -> {
         if (event.getNewScreen() instanceof InventoryScreen && enabled()) {
            event.setCanceled(true);
            send("open");
         }
      });
      game.addListener((net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre event) -> {
         if (enabled() && (event.getName().equals(VanillaGuiLayers.PLAYER_HEALTH) || event.getName().equals(VanillaGuiLayers.FOOD_LEVEL))) {
            event.setCanceled(true);
         }

         if (Pockets.FP && event.getName().equals(ResourceLocation.fromNamespaceAndPath("fracturepoint", "plates"))) {
            event.setCanceled(true);
         }
      });
      game.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event) -> {
         BackRifleClient.tick();
         Minecraft mc = Minecraft.getInstance();

         while (PICKUP.consumeClick()) {
            if (mc.player != null && mc.screen == null && !mc.player.isCreative() && !mc.player.isSpectator()) {
               Entity target = Kit.target(mc.player, enabled());
               if (target != null) {
                  CompoundTag tag = new CompoundTag();
                  tag.putString("op", "take");
                  tag.putInt("target", target.getId());
                  PacketDistributor.sendToServer(new HealthNetwork.KitAction(tag), new CustomPacketPayload[0]);
               }
            }
         }
      });
      game.addListener(
         (net.neoforged.neoforge.client.event.RenderGuiEvent.Post event) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.screen == null && !mc.options.hideGui && !mc.player.isCreative() && !mc.player.isSpectator()) {
               Entity target = Kit.target(mc.player, enabled());
               GuiGraphics g = event.getGuiGraphics();
               if (target instanceof ItemEntity item) {
                  tooltip(g, item.getItem(), g.guiWidth() / 2 + 8, g.guiHeight() / 2 + 10);
               }

               if (target != null) {
                  g.drawCenteredString(
                     mc.font,
                     "[" + PICKUP.getTranslatedKeyMessage().getString() + "] " + (target instanceof Remains ? "Обыскать мешок" : "Подобрать"),
                     g.guiWidth() / 2,
                     g.guiHeight() / 2 - 23,
                     -8413263
                  );
               }
            }
         }
      );
   }

   static void tooltip(GuiGraphics g, ItemStack stack, int x, int y) {
      Minecraft mc = Minecraft.getInstance();
      ArrayList<Component> lines = new ArrayList<>(Screen.getTooltipFromItem(mc, stack));
      if (Pockets.group(stack) >= 0) {
         for (ItemStack item : Pockets.preview(stack)) {
            if (!item.isEmpty()) {
               lines.add(Component.literal("  " + item.getCount() + " × ").append(item.getHoverName()).withStyle(ChatFormatting.GRAY));
            }
         }
      }

      g.renderTooltip(mc.font, lines, stack.getTooltipImage(), stack, x, y);
   }

   static void tabs(GuiGraphics g, int x, int y, boolean inventory, int mx, int my) {
      TacticalUi.tabs(g, x, y, inventory ? 0 : 1, mx, my);
   }

   static void vitals(GuiGraphics g, Player player, CompoundTag state) {
      TacticalUi.vitals(g, player, state);
   }
}

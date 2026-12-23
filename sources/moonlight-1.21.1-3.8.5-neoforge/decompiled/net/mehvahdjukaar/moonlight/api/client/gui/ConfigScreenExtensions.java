package net.mehvahdjukaar.moonlight.api.client.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class ConfigScreenExtensions {
   private static final Map<String, List<ConfigScreenExtensions.Overlay>> OVERLAYS = new HashMap<>();
   private static final Map<String, ConfigScreenExtensions.Showcase> SHOWCASES = new HashMap<>();
   private static final Map<ResourceLocation, Supplier<ItemStack>> ICON_OVERRIDES = new HashMap<>();
   private static final Map<String, List<ConfigScreenExtensions.FooterLink>> LINKS = new HashMap<>();
   private static final Map<String, List<ConfigScreenExtensions.FooterButtonEntry>> FOOTER_BUTTONS = new HashMap<>();

   public static void registerOverlay(String modId, ConfigScreenExtensions.Overlay overlay) {
      OVERLAYS.computeIfAbsent(modId, k -> new ArrayList<>()).add(overlay);
   }

   @Internal
   public static List<ConfigScreenExtensions.Overlay> overlaysFor(String modId) {
      return OVERLAYS.getOrDefault(modId, List.of());
   }

   public static void registerShowcase(String modId, ConfigScreenExtensions.Showcase showcase) {
      SHOWCASES.put(modId, showcase);
   }

   @Internal
   @Nullable
   public static ConfigScreenExtensions.Showcase showcaseFor(String modId) {
      return SHOWCASES.get(modId);
   }

   public static void registerIcon(ResourceLocation id, Supplier<ItemStack> stack) {
      ICON_OVERRIDES.put(id, stack);
   }

   @Internal
   @Nullable
   public static Supplier<ItemStack> iconOverride(ResourceLocation id) {
      return ICON_OVERRIDES.get(id);
   }

   public static void registerLink(String modId, net.mehvahdjukaar.moonlight.api.client.gui.widget.MediaButton.MediaIcon icon, String url) {
      LINKS.computeIfAbsent(modId, k -> new ArrayList<>()).add(new ConfigScreenExtensions.FooterLink(icon, url));
   }

   @Internal
   public static List<ConfigScreenExtensions.FooterLink> linksFor(String modId) {
      return LINKS.getOrDefault(modId, List.of());
   }

   public static void registerFooterButton(String modId, ConfigScreenExtensions.Side side, ConfigScreenExtensions.FooterButton factory) {
      FOOTER_BUTTONS.computeIfAbsent(modId, k -> new ArrayList<>()).add(new ConfigScreenExtensions.FooterButtonEntry(side, factory));
   }

   @Internal
   public static List<ConfigScreenExtensions.FooterButtonEntry> footerButtonsFor(String modId) {
      return FOOTER_BUTTONS.getOrDefault(modId, List.of());
   }

   @Internal
   public static boolean hasFooterExtras(String modId) {
      return !linksFor(modId).isEmpty() || !footerButtonsFor(modId).isEmpty();
   }

   @FunctionalInterface
   public interface FooterButton {
      Button create(Screen var1, int var2, int var3);
   }

   public record FooterButtonEntry(ConfigScreenExtensions.Side side, ConfigScreenExtensions.FooterButton factory) {
   }

   public record FooterLink(net.mehvahdjukaar.moonlight.api.client.gui.widget.MediaButton.MediaIcon icon, String url) {
   }

   public interface Overlay {
      void render(GuiGraphics var1, ConfigScreenExtensions.Panel var2, int var3, int var4, float var5);

      default boolean mouseClicked(ConfigScreenExtensions.Panel panel, double mouseX, double mouseY, int button) {
         return false;
      }
   }

   public record Panel(Screen screen, int left, int top, int right, int bottom) {
   }

   @FunctionalInterface
   public interface Showcase {
      AbstractWidget create(String var1, int var2, int var3, int var4, int var5);

      default boolean replacesCarousel() {
         return true;
      }
   }

   public enum Side {
      LEFT,
      RIGHT;
   }
}

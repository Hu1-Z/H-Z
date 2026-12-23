package bincnpc.gun.api.client;

import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class DrawerApi {
   public static final int VERSION = 2;
   public static final ResourceLocation INVENTORY = ResourceLocation.fromNamespaceAndPath("cnpcgun", "inventory");
   public static final ResourceLocation GUN = ResourceLocation.fromNamespaceAndPath("cnpcgun", "gun");
   public static final ResourceLocation BLADE = ResourceLocation.fromNamespaceAndPath("cnpcgun", "blade");
   private static final Map<ResourceLocation, DrawerApi.Drawer> DRAWERS = new LinkedHashMap<>();
   private static final Map<ResourceLocation, DrawerApi.Page> PAGES = new LinkedHashMap<>();

   private DrawerApi() {
   }

   public static void registerDrawer(ResourceLocation id, Component title) {
      Objects.requireNonNull(id);
      Objects.requireNonNull(title);
      if (!builtin(id) && !DRAWERS.containsKey(id)) {
         DRAWERS.put(id, new DrawerApi.Drawer(id, title.copy()));
      } else {
         throw new IllegalArgumentException("duplicate drawer: " + id);
      }
   }

   public static void registerPage(ResourceLocation id, ResourceLocation drawer, Component title, Function<DrawerApi.Context, Screen> factory) {
      registerPage(id, drawer, title, factory, false);
   }

   public static void registerDialogPage(ResourceLocation id, ResourceLocation drawer, Component title, Function<DrawerApi.Context, Screen> factory) {
      registerPage(id, drawer, title, factory, true);
   }

   private static void registerPage(ResourceLocation id, ResourceLocation drawer, Component title, Function<DrawerApi.Context, Screen> factory, boolean dialog) {
      Objects.requireNonNull(id);
      Objects.requireNonNull(drawer);
      Objects.requireNonNull(title);
      Objects.requireNonNull(factory);
      if (!builtin(drawer) && !DRAWERS.containsKey(drawer)) {
         throw new IllegalArgumentException("unknown drawer: " + drawer);
      }

      if (PAGES.containsKey(id)) {
         throw new IllegalArgumentException("duplicate page: " + id);
      }

      PAGES.put(id, new DrawerApi.Page(id, drawer, title.copy(), factory, dialog));
   }

   private static boolean builtin(ResourceLocation id) {
      return INVENTORY.equals(id) || GUN.equals(id) || BLADE.equals(id);
   }

   public static List<DrawerApi.Drawer> drawers() {
      return List.copyOf(DRAWERS.values());
   }

   public static List<DrawerApi.Page> pages(ResourceLocation drawer) {
      return PAGES.values().stream().filter(page -> page.drawer().equals(drawer)).toList();
   }

   public record Context(UUID npcId, JsonObject snapshot, Consumer<Screen> openDialog, Runnable closeDialog, Runnable closePage) {
      public Context {
         snapshot = snapshot.deepCopy();
      }

      public JsonObject snapshot() {
         return this.snapshot.deepCopy();
      }
   }

   public record Drawer(ResourceLocation id, Component title) {
   }

   public record Page(ResourceLocation id, ResourceLocation drawer, Component title, Function<DrawerApi.Context, Screen> factory, boolean dialog) {
   }
}

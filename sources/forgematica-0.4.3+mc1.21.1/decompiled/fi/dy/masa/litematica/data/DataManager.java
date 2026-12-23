package fi.dy.masa.litematica.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.gui.GuiConfigs;
import fi.dy.masa.litematica.materials.MaterialListBase;
import fi.dy.masa.litematica.materials.MaterialListHudRenderer;
import fi.dy.masa.litematica.render.infohud.InfoHud;
import fi.dy.masa.litematica.scheduler.TaskScheduler;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;
import fi.dy.masa.litematica.schematic.projects.SchematicProjectsManager;
import fi.dy.masa.litematica.schematic.transmit.SchematicBufferManager;
import fi.dy.masa.litematica.schematic.verifier.SchematicVerifier;
import fi.dy.masa.litematica.selection.AreaSelectionSimple;
import fi.dy.masa.litematica.selection.SelectionManager;
import fi.dy.masa.litematica.tool.ToolMode;
import fi.dy.masa.litematica.tool.ToolModeData;
import fi.dy.masa.litematica.util.SchematicWorldRefresher;
import fi.dy.masa.litematica.util.ToBooleanFunction;
import fi.dy.masa.malilib.gui.interfaces.IDirectoryCache;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.InventoryUtils;
import fi.dy.masa.malilib.util.JsonUtils;
import fi.dy.masa.malilib.util.LayerRange;
import fi.dy.masa.malilib.util.StringUtils;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class DataManager implements IDirectoryCache {
   private static final DataManager INSTANCE = new DataManager();
   private static final Map<String, File> LAST_DIRECTORIES = new HashMap<>();
   private static final ArrayList<ToBooleanFunction<Component>> CHAT_LISTENERS = new ArrayList<>();
   public static ResourceLocation CARPET_HELLO = ResourceLocation.fromNamespaceAndPath("carpet", "hello");
   private static ItemStack toolItem = new ItemStack(Items.STICK);
   private ItemStack toolItemComponents = null;
   private static GuiConfigs.ConfigGuiTab configGuiTab = GuiConfigs.ConfigGuiTab.GENERIC;
   private static boolean createPlacementOnLoad = true;
   private static boolean canSave;
   private static boolean isCarpetServer;
   private static boolean hasServuxServer;
   private static long clientTickStart;
   private boolean hasIntegratedServer = false;
   private final SelectionManager selectionManager = new SelectionManager();
   private final SchematicPlacementManager schematicPlacementManager = new SchematicPlacementManager();
   private final SchematicProjectsManager schematicProjectsManager = new SchematicProjectsManager();
   private final SchematicBufferManager schematicBufferManager = new SchematicBufferManager();
   private LayerRange renderRange = new LayerRange(SchematicWorldRefresher.INSTANCE);
   private ToolMode operationMode = ToolMode.SCHEMATIC_PLACEMENT;
   private AreaSelectionSimple areaSimple = new AreaSelectionSimple(true);
   @Nullable
   private MaterialListBase materialList;

   private DataManager() {
   }

   public static DataManager getInstance() {
      return INSTANCE;
   }

   public void reset(boolean isLogout) {
      if (isLogout) {
         Litematica.debugLog("DataManager#reset() - log-out");
         this.hasIntegratedServer = false;
         this.toolItemComponents = null;
      } else {
         Litematica.debugLog("DataManager#reset() - dimension change or log-in");
      }
   }

   public static IDirectoryCache getDirectoryCache() {
      return INSTANCE;
   }

   public static void onClientTickStart() {
      clientTickStart = System.nanoTime();
   }

   public static long getClientTickStartTime() {
      return clientTickStart;
   }

   public void onWorldPre(@Nonnull RegistryAccess registryManager) {
      Litematica.debugLog("DataManager#onWorldPre()");
      this.setToolItemComponents(Configs.Generic.TOOL_ITEM_COMPONENTS.getStringValue(), registryManager);
   }

   public static ItemStack getToolItem() {
      return toolItem;
   }

   public boolean hasToolItemComponents() {
      return this.toolItemComponents != null;
   }

   public ItemStack getToolItemComponents() {
      return this.toolItemComponents;
   }

   public static void setIsCarpetServer(boolean isCarpetServer) {
      DataManager.isCarpetServer = isCarpetServer;
   }

   public static boolean isCarpetServer() {
      return isCarpetServer;
   }

   public static void setHasServuxServer(boolean hasServuxServer) {
      DataManager.hasServuxServer = hasServuxServer;
   }

   public static boolean hasServuxServer() {
      return hasServuxServer;
   }

   public boolean hasIntegratedServer() {
      return this.hasIntegratedServer;
   }

   public void setHasIntegratedServer(boolean toggle) {
      this.hasIntegratedServer = toggle;
   }

   public static void addChatListener(ToBooleanFunction<Component> listener) {
      synchronized (CHAT_LISTENERS) {
         CHAT_LISTENERS.add(listener);
      }
   }

   public static void removeChatListener(ToBooleanFunction<Component> listener) {
      synchronized (CHAT_LISTENERS) {
         CHAT_LISTENERS.remove(listener);
      }
   }

   public static void clearChatListeners() {
      synchronized (CHAT_LISTENERS) {
         CHAT_LISTENERS.clear();
      }
   }

   public static boolean onChatMessage(Component text) {
      synchronized (CHAT_LISTENERS) {
         boolean cancel = false;

         for (ToBooleanFunction<Component> listener : CHAT_LISTENERS) {
            cancel |= listener.applyAsBoolean(text);
         }

         return cancel;
      }
   }

   public static boolean getCreatePlacementOnLoad() {
      return createPlacementOnLoad;
   }

   public static void setCreatePlacementOnLoad(boolean create) {
      createPlacementOnLoad = create;
   }

   public static GuiConfigs.ConfigGuiTab getConfigGuiTab() {
      return configGuiTab;
   }

   public static void setConfigGuiTab(GuiConfigs.ConfigGuiTab tab) {
      configGuiTab = tab;
   }

   public static SelectionManager getSelectionManager() {
      return getInstance().selectionManager;
   }

   public static SchematicPlacementManager getSchematicPlacementManager() {
      return getInstance().schematicPlacementManager;
   }

   public static SchematicProjectsManager getSchematicProjectsManager() {
      return getInstance().schematicProjectsManager;
   }

   public static SchematicBufferManager getSchematicBufferManager() {
      return getInstance().schematicBufferManager;
   }

   @Nullable
   public static MaterialListBase getMaterialList() {
      return getInstance().materialList;
   }

   public static void setMaterialList(@Nullable MaterialListBase materialList) {
      MaterialListBase old = getInstance().materialList;
      if (old != null) {
         MaterialListHudRenderer renderer = old.getHudRenderer();
         if (renderer.getShouldRenderCustom()) {
            renderer.toggleShouldRender();
            InfoHud.getInstance().removeInfoHudRenderer(renderer, false);
         }
      }

      getInstance().materialList = materialList;
   }

   public static ToolMode getToolMode() {
      return getInstance().operationMode;
   }

   public static void setToolMode(ToolMode mode) {
      getInstance().operationMode = mode;
   }

   public static LayerRange getRenderLayerRange() {
      return getInstance().renderRange;
   }

   public static AreaSelectionSimple getSimpleArea() {
      return getInstance().areaSimple;
   }

   @Nullable
   public File getCurrentDirectoryForContext(String context) {
      return LAST_DIRECTORIES.get(context);
   }

   public void setCurrentDirectoryForContext(String context, File dir) {
      LAST_DIRECTORIES.put(context, dir);
   }

   public static void load() {
      getInstance().loadPerDimensionData();
      File file = getCurrentStorageFile(true);
      JsonElement element = JsonUtils.parseJsonFile(file);
      if (element != null && element.isJsonObject()) {
         LAST_DIRECTORIES.clear();
         JsonObject root = element.getAsJsonObject();
         if (JsonUtils.hasObject(root, "last_directories")) {
            JsonObject obj = root.get("last_directories").getAsJsonObject();

            for (Entry<String, JsonElement> entry : obj.entrySet()) {
               String name = entry.getKey();
               JsonElement el = entry.getValue();
               if (el.isJsonPrimitive()) {
                  File dir = new File(el.getAsString());
                  if (dir.exists() && dir.isDirectory()) {
                     LAST_DIRECTORIES.put(name, dir);
                  }
               }
            }
         }

         if (JsonUtils.hasString(root, "config_gui_tab")) {
            try {
               configGuiTab = GuiConfigs.ConfigGuiTab.valueOf(root.get("config_gui_tab").getAsString());
            } catch (Exception var9) {
            }

            if (configGuiTab == null) {
               configGuiTab = GuiConfigs.ConfigGuiTab.GENERIC;
            }
         }

         createPlacementOnLoad = JsonUtils.getBooleanOrDefault(root, "create_placement_on_load", true);
      }

      canSave = true;
   }

   public static void save() {
      save(false);
   }

   public static void save(boolean forceSave) {
      if (canSave || forceSave) {
         getInstance().savePerDimensionData();
         JsonObject root = new JsonObject();
         JsonObject objDirs = new JsonObject();

         for (Entry<String, File> entry : LAST_DIRECTORIES.entrySet()) {
            objDirs.add(entry.getKey(), new JsonPrimitive(entry.getValue().getAbsolutePath()));
         }

         root.add("last_directories", objDirs);
         root.add("create_placement_on_load", new JsonPrimitive(createPlacementOnLoad));
         root.add("config_gui_tab", new JsonPrimitive(configGuiTab.name()));
         File file = getCurrentStorageFile(true);
         JsonUtils.writeJsonToFile(root, file);
         canSave = false;
      }
   }

   public static void clear() {
      TaskScheduler.getInstanceClient().clearTasks();
      SchematicVerifier.clearActiveVerifiers();
      getSchematicPlacementManager().clear();
      getSchematicProjectsManager().clear();
      getSelectionManager().clear();
      setMaterialList(null);
      clearChatListeners();
      InfoHud.getInstance().reset();
      setIsCarpetServer(false);
      setHasServuxServer(false);
   }

   private void savePerDimensionData() {
      this.schematicProjectsManager.saveCurrentProject();
      JsonObject root = this.toJson();
      root.add("block_entities", EntitiesDataStorage.getInstance().toJson());
      File file = getCurrentStorageFile(false);
      JsonUtils.writeJsonToFile(root, file);
   }

   private void loadPerDimensionData() {
      this.selectionManager.clear();
      this.schematicPlacementManager.clear();
      this.schematicProjectsManager.clear();
      this.materialList = null;
      File file = getCurrentStorageFile(false);
      JsonElement element = JsonUtils.parseJsonFile(file);
      if (element != null && element.isJsonObject()) {
         JsonObject root = element.getAsJsonObject();
         this.fromJson(root);
         if (JsonUtils.hasObject(root, "block_entities")) {
            EntitiesDataStorage.getInstance().fromJson(JsonUtils.getNestedObject(root, "block_entities", false));
         }
      }
   }

   private void fromJson(JsonObject obj) {
      if (JsonUtils.hasObject(obj, "selections")) {
         this.selectionManager.loadFromJson(obj.get("selections").getAsJsonObject());
      }

      if (JsonUtils.hasObject(obj, "placements")) {
         this.schematicPlacementManager.loadFromJson(obj.get("placements").getAsJsonObject());
      }

      if (JsonUtils.hasObject(obj, "schematic_projects_manager")) {
         this.schematicProjectsManager.loadFromJson(obj.get("schematic_projects_manager").getAsJsonObject());
      }

      if (JsonUtils.hasObject(obj, "render_range")) {
         this.renderRange = LayerRange.createFromJson(JsonUtils.getNestedObject(obj, "render_range", false), SchematicWorldRefresher.INSTANCE);
      }

      if (JsonUtils.hasString(obj, "operation_mode")) {
         try {
            this.operationMode = ToolMode.valueOf(obj.get("operation_mode").getAsString());
         } catch (Exception var3) {
         }

         if (this.operationMode == null) {
            this.operationMode = ToolMode.AREA_SELECTION;
         }
      }

      if (JsonUtils.hasObject(obj, "area_simple")) {
         this.areaSimple = AreaSelectionSimple.fromJson(obj.get("area_simple").getAsJsonObject());
      }

      if (JsonUtils.hasObject(obj, "tool_mode_data")) {
         this.toolModeDataFromJson(obj.get("tool_mode_data").getAsJsonObject());
      }
   }

   private JsonObject toJson() {
      JsonObject obj = new JsonObject();
      obj.add("selections", this.selectionManager.toJson());
      obj.add("placements", this.schematicPlacementManager.toJson());
      obj.add("schematic_projects_manager", this.schematicProjectsManager.toJson());
      obj.add("operation_mode", new JsonPrimitive(this.operationMode.name()));
      obj.add("render_range", this.renderRange.toJson());
      obj.add("area_simple", this.areaSimple.toJson());
      obj.add("tool_mode_data", this.toolModeDataToJson());
      return obj;
   }

   private JsonObject toolModeDataToJson() {
      JsonObject obj = new JsonObject();
      obj.add("delete", ToolModeData.DELETE.toJson());
      return obj;
   }

   private void toolModeDataFromJson(JsonObject obj) {
      if (JsonUtils.hasObject(obj, "delete")) {
         ToolModeData.DELETE.fromJson(obj.get("delete").getAsJsonObject());
      }
   }

   public static File getDefaultBaseSchematicDirectory() {
      return FileUtils.getCanonicalFileIfPossible(new File(FileUtils.getMinecraftDirectoryAsPath().toFile(), "schematics"));
   }

   public static File getCurrentConfigDirectory() {
      return new File(FileUtils.getConfigDirectoryAsPath().toFile(), "litematica");
   }

   public static File getSchematicsBaseDirectory() {
      File dir;
      if (Configs.Generic.CUSTOM_SCHEMATIC_BASE_DIRECTORY_ENABLED.getBooleanValue()) {
         dir = new File(Configs.Generic.CUSTOM_SCHEMATIC_BASE_DIRECTORY.getStringValue());
      } else {
         dir = getDefaultBaseSchematicDirectory();
      }

      if (!dir.exists() && !dir.mkdirs()) {
         Litematica.LOGGER.warn("Failed to create the schematic directory '{}'", dir.getAbsolutePath());
      }

      return dir;
   }

   public static Path getSchematicTransmitDirectory() {
      Path dir = getSchematicsBaseDirectory().toPath().resolve("transmit");
      if (!Files.exists(dir) || !Files.isDirectory(dir)) {
         try {
            if (Files.exists(dir)) {
               Files.delete(dir);
            }

            Files.createDirectory(dir);
            Litematica.LOGGER.warn("getSchematicTransmitDirectory(): Created schematic transmit directory '{}'", dir.toAbsolutePath().toString());
         } catch (Exception err) {
            Litematica.LOGGER.error("Failed to create the schematic transmit directory '{}'; {}", dir.toAbsolutePath().toString(), err.getLocalizedMessage());
         }
      }

      if (!Files.isDirectory(dir)) {
         Litematica.LOGGER.error("Failed to create the schematic transmit directory '{}'", dir.toAbsolutePath().toString());
      }

      if (!Files.isWritable(dir)) {
         Litematica.LOGGER.error("Schematic transmit directory '{}'; is not writeable.", dir.toAbsolutePath().toString());
      }

      Litematica.debugLog("getSchematicTransmitDirectory(): Schematic transmit directory debug '{}'", dir.toAbsolutePath().toString());
      return dir;
   }

   public static File getAreaSelectionsBaseDirectory() {
      String name = StringUtils.getWorldOrServerName();
      File dir;
      if (Configs.Generic.AREAS_PER_WORLD.getBooleanValue() && name != null) {
         dir = FileUtils.getCanonicalFileIfPossible(
            new File(new File(new File(getCurrentConfigDirectory(), "area_selections_per_world"), name), "area_selections")
         );
      } else {
         dir = FileUtils.getCanonicalFileIfPossible(new File(getCurrentConfigDirectory(), "area_selections"));
      }

      if (!dir.exists() && !dir.mkdirs()) {
         Litematica.LOGGER.warn("Failed to create the area selections base directory '{}'", dir.getAbsolutePath());
      }

      return dir;
   }

   private static File getCurrentStorageFile(boolean globalData) {
      File dir = getCurrentConfigDirectory();
      if (!dir.exists() && !dir.mkdirs()) {
         Litematica.LOGGER.warn("Failed to create the config directory '{}'", dir.getAbsolutePath());
      }

      return new File(dir, StringUtils.getStorageFileName(globalData, "litematica_", ".json", "default"));
   }

   public static void setToolItem(String itemNameIn) {
      toolItem = InventoryUtils.getItemStackFromString(itemNameIn);
      if (toolItem == null) {
         toolItem = new ItemStack(Items.STICK);
         Configs.Generic.TOOL_ITEM.setValueFromString(BuiltInRegistries.ITEM.getKey(Items.STICK).toString());
      }
   }

   public void setToolItemComponents(String toolItemString, @Nonnull RegistryAccess registryManager) {
      if (!registryManager.equals(RegistryAccess.EMPTY) && !toolItemString.isEmpty() && !toolItemString.equals("empty")) {
         this.toolItemComponents = InventoryUtils.getItemStackFromString(toolItemString, registryManager);
      } else {
         this.toolItemComponents = null;
      }

      if (this.toolItemComponents == null) {
         Configs.Generic.TOOL_ITEM_COMPONENTS.setValueFromString("empty");
      }
   }
}

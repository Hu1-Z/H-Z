package fi.dy.masa.litematica;

import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.data.EntitiesDataStorage;
import fi.dy.masa.litematica.event.InputHandler;
import fi.dy.masa.litematica.event.KeyCallbacks;
import fi.dy.masa.litematica.event.RenderHandler;
import fi.dy.masa.litematica.event.ServerListener;
import fi.dy.masa.litematica.event.WorldLoadListener;
import fi.dy.masa.litematica.gui.GuiConfigs;
import fi.dy.masa.litematica.render.infohud.StatusInfoRenderer;
import fi.dy.masa.litematica.scheduler.ClientTickHandler;
import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.event.InputEventHandler;
import fi.dy.masa.malilib.event.RenderEventHandler;
import fi.dy.masa.malilib.event.ServerHandler;
import fi.dy.masa.malilib.event.TickHandler;
import fi.dy.masa.malilib.event.WorldLoadHandler;
import fi.dy.masa.malilib.interfaces.IInitializationHandler;
import fi.dy.masa.malilib.interfaces.IRenderer;
import fi.dy.masa.malilib.registry.Registry;
import fi.dy.masa.malilib.util.data.ModInfo;
import net.minecraft.client.Minecraft;

public class InitHandler implements IInitializationHandler {
   public void registerModHandlers() {
      ConfigManager.getInstance().registerConfigHandler("litematica", new Configs());
      Registry.CONFIG_SCREEN.registerConfigScreenFactory(new ModInfo("litematica", "Litematica", GuiConfigs::new));
      EntitiesDataStorage.getInstance().onGameInit();
      InputEventHandler.getKeybindManager().registerKeybindProvider(InputHandler.getInstance());
      InputEventHandler.getInputManager().registerKeyboardInputHandler(InputHandler.getInstance());
      InputEventHandler.getInputManager().registerMouseInputHandler(InputHandler.getInstance());
      IRenderer renderer = new RenderHandler();
      RenderEventHandler.getInstance().registerGameOverlayRenderer(renderer);
      RenderEventHandler.getInstance().registerWorldLastRenderer(renderer);
      ServerHandler.getInstance().registerServerHandler(new ServerListener());
      TickHandler.getInstance().registerClientTickHandler(new ClientTickHandler());
      TickHandler.getInstance().registerClientTickHandler(EntitiesDataStorage.getInstance());
      WorldLoadListener listener = new WorldLoadListener();
      WorldLoadHandler.getInstance().registerWorldLoadPreHandler(listener);
      WorldLoadHandler.getInstance().registerWorldLoadPostHandler(listener);
      KeyCallbacks.init(Minecraft.getInstance());
      StatusInfoRenderer.init();
      DataManager.getAreaSelectionsBaseDirectory();
      DataManager.getSchematicsBaseDirectory();
   }
}

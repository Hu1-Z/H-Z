package fi.dy.masa.malilib.event;

import fi.dy.masa.malilib.config.ConfigManager;
import fi.dy.masa.malilib.interfaces.IInitializationDispatcher;
import fi.dy.masa.malilib.interfaces.IInitializationHandler;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.ApiStatus.Internal;

public class InitializationHandler implements IInitializationDispatcher {
   private static final InitializationHandler INSTANCE = new InitializationHandler();
   private final List<IInitializationHandler> handlers = new ArrayList<>();

   public static IInitializationDispatcher getInstance() {
      return INSTANCE;
   }

   @Override
   public void registerInitializationHandler(IInitializationHandler handler) {
      if (!this.handlers.contains(handler)) {
         this.handlers.add(handler);
      }
   }

   @Internal
   public void onGameInitDone() {
      if (!this.handlers.isEmpty()) {
         for (IInitializationHandler handler : this.handlers) {
            handler.registerModHandlers();
         }
      }

      ((ConfigManager)ConfigManager.getInstance()).loadAllConfigs();
      InputEventHandler.getKeybindManager().updateUsedKeys();
   }
}

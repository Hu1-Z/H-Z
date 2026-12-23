package fi.dy.masa.malilib.event;

import fi.dy.masa.malilib.interfaces.IServerListener;

public interface IServerManager {
   void registerServerHandler(IServerListener var1);

   void unregisterServerHandler(IServerListener var1);
}

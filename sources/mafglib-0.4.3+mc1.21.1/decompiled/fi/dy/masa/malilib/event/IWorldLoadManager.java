package fi.dy.masa.malilib.event;

import fi.dy.masa.malilib.interfaces.IWorldLoadListener;

public interface IWorldLoadManager {
   void registerWorldLoadPreHandler(IWorldLoadListener var1);

   void unregisterWorldLoadPreHandler(IWorldLoadListener var1);

   void registerWorldLoadPostHandler(IWorldLoadListener var1);

   void unregisterWorldLoadPostHandler(IWorldLoadListener var1);
}

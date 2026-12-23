package fi.dy.masa.malilib.gui.interfaces;

import java.io.File;
import javax.annotation.Nullable;

public interface IDirectoryCache {
   @Nullable
   File getCurrentDirectoryForContext(String var1);

   void setCurrentDirectoryForContext(String var1, File var2);
}

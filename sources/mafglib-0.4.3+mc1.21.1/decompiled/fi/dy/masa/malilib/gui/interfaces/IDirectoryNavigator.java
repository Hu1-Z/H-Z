package fi.dy.masa.malilib.gui.interfaces;

import java.io.File;

public interface IDirectoryNavigator {
   File getCurrentDirectory();

   void switchToDirectory(File var1);

   void switchToParentDirectory();

   void switchToRootDirectory();
}

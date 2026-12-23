package net.kreezcraft.mobsunscreen.platform.services;

import java.util.List;

public interface IPlatformHelper {
   boolean printIDs();

   boolean protectAllMobs();

   List<? extends String> mobsToProtect();

   List<? extends String> modsToProtect();
}

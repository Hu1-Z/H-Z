package fi.dy.masa.malilib.interfaces;

import java.util.List;
import net.minecraft.client.Minecraft;

public interface IClientCommandListener {
   String getCommand();

   boolean execute(List<String> var1, Minecraft var2);
}

package tocraft.craftedcore.data;

import java.util.Set;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public interface PlayerDataProvider {
   void craftedcore$writeTag(String var1, Tag var2);

   Set<String> craftedcore$keySet();

   Tag craftedcore$readTag(String var1);
}

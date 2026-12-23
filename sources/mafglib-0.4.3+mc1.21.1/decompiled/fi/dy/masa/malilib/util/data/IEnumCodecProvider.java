package fi.dy.masa.malilib.util.data;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.ApiStatus.Experimental;

@Experimental
public interface IEnumCodecProvider extends StringRepresentable {
   int getIndex();

   String getStringValue();
}

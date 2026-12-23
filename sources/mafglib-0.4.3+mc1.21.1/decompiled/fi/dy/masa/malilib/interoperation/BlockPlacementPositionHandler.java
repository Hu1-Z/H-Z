package fi.dy.masa.malilib.interoperation;

import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import org.apache.http.annotation.Experimental;

@Experimental
public class BlockPlacementPositionHandler {
   protected final ArrayList<IBlockPlacementPositionProvider> providers = new ArrayList<>();

   public void registerPositionProvider(IBlockPlacementPositionProvider provider) {
      if (!this.providers.contains(provider)) {
         this.providers.add(provider);
      }
   }

   public void unregisterPositionProvider(IBlockPlacementPositionProvider provider) {
      this.providers.remove(provider);
   }

   @Nullable
   public BlockPos getCurrentPlacementPosition() {
      if (!this.providers.isEmpty()) {
         for (IBlockPlacementPositionProvider provider : this.providers) {
            BlockPos pos = provider.getPlacementPosition();
            if (pos != null) {
               return pos;
            }
         }
      }

      return null;
   }
}

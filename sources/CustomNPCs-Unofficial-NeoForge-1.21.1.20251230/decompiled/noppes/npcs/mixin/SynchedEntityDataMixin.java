package noppes.npcs.mixin;

import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.DataItem;
import noppes.npcs.client.ISynchedEntityData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(SynchedEntityData.class)
public class SynchedEntityDataMixin implements ISynchedEntityData {
   @Shadow
   @Final
   private DataItem<?>[] itemsById;

   @Override
   public List<DataItem<?>> getAll() {
      List<DataItem<?>> list = null;

      for (DataItem<?> dataitem : this.itemsById) {
         if (list == null) {
            list = Lists.newArrayList();
         }

         list.add(new DataItem(dataitem.getAccessor(), dataitem.value()));
      }

      return list;
   }
}

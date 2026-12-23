package com.tacz.guns.api.modifier;

import com.tacz.guns.resource.modifier.AttachmentCacheProperty;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.apache.commons.lang3.StringUtils;

public interface IAttachmentModifier<T, K> {
   String getId();

   default String getOptionalFields() {
      return "";
   }

   default List<String> getOptionalFieldList() {
      String optionalField = this.getOptionalFields();
      return StringUtils.isEmpty(optionalField) ? Collections.emptyList() : Collections.singletonList(optionalField);
   }

   JsonProperty<T> readJson(String var1);

   CacheValue<K> initCache(ItemStack var1, GunData var2);

   void eval(List<T> var1, CacheValue<K> var2);

   @OnlyIn(Dist.CLIENT)
   default List<IAttachmentModifier.DiagramsData> getPropertyDiagramsData(ItemStack gunItem, GunData gunData, AttachmentCacheProperty cacheProperty) {
      return Collections.emptyList();
   }

   @OnlyIn(Dist.CLIENT)
   default int getDiagramsDataSize() {
      return 0;
   }

   @OnlyIn(Dist.CLIENT)
   record DiagramsData(
      double defaultPercent,
      double modifierPercent,
      Number modifier,
      String titleKey,
      String positivelyString,
      String negativeString,
      String defaultString,
      boolean positivelyBetter
   ) {
   }
}

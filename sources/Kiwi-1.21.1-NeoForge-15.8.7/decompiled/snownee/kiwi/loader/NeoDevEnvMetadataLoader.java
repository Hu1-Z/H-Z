package snownee.kiwi.loader;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.modscan.ModAnnotation.EnumHolder;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.ModFileScanData.AnnotationData;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Type;
import snownee.kiwi.KiwiAnnotationData;
import snownee.kiwi.KiwiModule;
import snownee.kiwi.build.KiwiMetadata;
import snownee.kiwi.build.KiwiMetadataParser;
import snownee.kiwi.config.KiwiConfig;
import snownee.kiwi.network.KiwiPacket;

public record NeoDevEnvMetadataLoader(String modId) implements Function<KiwiMetadataParser, KiwiMetadata> {
   @Nullable
   public KiwiMetadata apply(KiwiMetadataParser parser) {
      IModFileInfo modFileInfo = ModList.get().getModFileById(this.modId);
      if (modFileInfo == null) {
         return null;
      }

      Type KIWI_MODULE = Type.getType(KiwiModule.class);
      Type KIWI_CONFIG = Type.getType(KiwiConfig.class);
      Type KIWI_PACKET = Type.getType(KiwiPacket.class);
      Type OPTIONAL_MODULE = Type.getType(KiwiModule.Optional.class);
      Type LOADING_CONDITION = Type.getType(KiwiModule.LoadingCondition.class);
      Map<String, List<KiwiAnnotationData>> map = Maps.newHashMap();
      map.put("conditions", Lists.newArrayList());
      map.put("optionals", Lists.newArrayList());
      map.put("modules", Lists.newArrayList());
      map.put("packets", Lists.newArrayList());
      map.put("configs", Lists.newArrayList());

      for (AnnotationData annotationData : modFileInfo.getFile().getScanResult().getAnnotations()) {
         Type annotationType = annotationData.annotationType();
         if (KIWI_MODULE.equals(annotationType)) {
            map.get("modules").add(map(annotationData));
         } else if (KIWI_CONFIG.equals(annotationType)) {
            map.get("configs").add(map(annotationData));
         } else if (OPTIONAL_MODULE.equals(annotationType)) {
            map.get("optionals").add(map(annotationData));
         } else if (LOADING_CONDITION.equals(annotationType)) {
            KiwiAnnotationData mapped = map(annotationData);
            String methodName = annotationData.memberName();
            int p = methodName.indexOf(40);
            if (p <= 0) {
               throw new IllegalArgumentException();
            }

            methodName = methodName.substring(0, p);
            mapped.getData().put("method", methodName);
            map.get("conditions").add(mapped);
         } else if (KIWI_PACKET.equals(annotationType)) {
            map.get("packets").add(map(annotationData));
         }
      }

      return new KiwiMetadata(map, false);
   }

   private static KiwiAnnotationData map(AnnotationData data) {
      Map<String, Object> annotationData = Maps.newHashMap();

      for (Entry<String, Object> e : data.annotationData().entrySet()) {
         if (e.getValue() instanceof EnumHolder) {
            annotationData.put(e.getKey(), ((EnumHolder)e.getValue()).value());
         } else {
            annotationData.put(e.getKey(), e.getValue());
         }
      }

      KiwiAnnotationData kiwiAnnotationData = new KiwiAnnotationData();
      kiwiAnnotationData.setTarget(data.clazz().getClassName());
      kiwiAnnotationData.setData(annotationData);
      return kiwiAnnotationData;
   }
}

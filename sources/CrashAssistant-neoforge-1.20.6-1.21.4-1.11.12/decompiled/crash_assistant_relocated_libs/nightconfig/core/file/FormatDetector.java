package crash_assistant_relocated_libs.nightconfig.core.file;

import crash_assistant_relocated_libs.nightconfig.core.ConfigFormat;
import crash_assistant_relocated_libs.nightconfig.core.utils.StringUtils;
import java.io.File;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class FormatDetector {
   private static final Map<String, Supplier<ConfigFormat<?>>> registry = new ConcurrentHashMap<>();

   public static void registerExtension(String fileExtension, ConfigFormat<?> format) {
      registry.put(fileExtension, () -> format);
   }

   public static void registerExtension(String fileExtension, Supplier<ConfigFormat<?>> formatSupplier) {
      registry.put(fileExtension, formatSupplier);
   }

   public static ConfigFormat<?> detect(File file) {
      return detectByName(file.getName());
   }

   public static ConfigFormat<?> detect(Path file) {
      return detectByName(file.getFileName().toString());
   }

   public static ConfigFormat<?> detectByName(String fileName) {
      List<String> splitted = StringUtils.split(fileName, '.');
      String fileExtension = splitted.get(splitted.size() - 1);
      Supplier<ConfigFormat<?>> supplier = registry.get(fileExtension);
      return supplier == null ? null : supplier.get();
   }

   private static void tryLoad(String className) {
      try {
         Class.forName(className);
      } catch (ClassNotFoundException var2) {
      }
   }

   private FormatDetector() {
   }

   static {
      tryLoad("crash_assistant_relocated_libs.nightconfig.toml.TomlFormat");
      tryLoad("crash_assistant_relocated_libs.nightconfig.hocon.HoconFormat");
      tryLoad("crash_assistant_relocated_libs.nightconfig.json.JsonFormat");
      tryLoad("crash_assistant_relocated_libs.nightconfig.yaml.YamlFormat");
   }
}

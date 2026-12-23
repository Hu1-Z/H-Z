package crash_assistant_relocated_libs.nightconfig.core.file;

import crash_assistant_relocated_libs.nightconfig.core.Config;
import crash_assistant_relocated_libs.nightconfig.core.ConfigFormat;
import java.nio.file.Path;

public class FileConfigBuilder extends GenericBuilder<Config, FileConfig> {
   FileConfigBuilder(Path file, ConfigFormat<? extends Config> format) {
      super(file, format);
   }

   @Override
   protected FileConfig buildAutosave(FileConfig chain) {
      return new AutosaveFileConfig<>(chain);
   }

   @Override
   protected FileConfig buildNormal(FileConfig chain) {
      return chain;
   }
}

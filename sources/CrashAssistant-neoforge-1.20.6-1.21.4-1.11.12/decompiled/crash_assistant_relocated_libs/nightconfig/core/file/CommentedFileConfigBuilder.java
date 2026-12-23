package crash_assistant_relocated_libs.nightconfig.core.file;

import crash_assistant_relocated_libs.nightconfig.core.CommentedConfig;
import crash_assistant_relocated_libs.nightconfig.core.ConfigFormat;
import java.nio.file.Path;

public final class CommentedFileConfigBuilder extends GenericBuilder<CommentedConfig, CommentedFileConfig> {
   CommentedFileConfigBuilder(Path file, ConfigFormat<? extends CommentedConfig> format) {
      super(file, format);
   }

   protected CommentedFileConfig buildAutosave(FileConfig chain) {
      return new AutosaveCommentedFileConfig(this.getConfig(), chain);
   }

   protected CommentedFileConfig buildNormal(FileConfig chain) {
      return new SimpleCommentedFileConfig(this.getConfig(), chain);
   }
}

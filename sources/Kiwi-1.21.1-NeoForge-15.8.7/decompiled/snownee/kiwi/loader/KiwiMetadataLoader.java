package snownee.kiwi.loader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Function;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.build.KiwiMetadata;
import snownee.kiwi.build.KiwiMetadataParser;

public record KiwiMetadataLoader(String modId) implements Function<KiwiMetadataParser, KiwiMetadata> {
   @Nullable
   public KiwiMetadata apply(KiwiMetadataParser parser) {
      String name = "/%s.kiwi.yaml".formatted(this.modId);
      Path p = ModList.get().getModFileById(this.modId).getFile().findResource(new String[]{name});

      try (InputStream is = Files.newInputStream(p)) {
         return parser.load(is);
      } catch (IOException e) {
         return null;
      }
   }
}

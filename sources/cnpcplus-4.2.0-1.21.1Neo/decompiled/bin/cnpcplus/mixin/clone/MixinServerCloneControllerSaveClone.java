package bin.cnpcplus.mixin.clone;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import noppes.npcs.controllers.ServerCloneController;
import noppes.npcs.shared.common.util.LogWriter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ServerCloneController.class, remap = false)
public class MixinServerCloneControllerSaveClone {
   @Redirect(method = "saveClone", at = @At(value = "INVOKE", target = "Ljava/io/File;renameTo(Ljava/io/File;)Z", remap = false))
   private boolean cnpcplus$robustRename(File from, File to) {
      if (from.renameTo(to)) {
         return true;
      }

      to.delete();
      if (from.renameTo(to)) {
         return true;
      }

      try {
         Files.copy(from.toPath(), to.toPath(), StandardCopyOption.REPLACE_EXISTING);
         from.delete();
         return true;
      } catch (Exception e) {
         LogWriter.error("Clone save fallback copy failed: " + to.getAbsolutePath(), e);
         return false;
      }
   }
}

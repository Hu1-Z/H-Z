package fi.dy.masa.malilib.util;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.interfaces.IDirectoryNavigator;
import fi.dy.masa.malilib.interfaces.IStringConsumerFeedback;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.annotation.Nullable;

public record FileCopier(Path file, @Nullable IDirectoryNavigator navigator, boolean feedback) implements IStringConsumerFeedback {
   @Override
   public boolean setString(String string) {
      if (!string.isEmpty() && this.file() != null) {
         Path dir = this.file().getParent();
         Path newFile = dir.resolve(FileNameUtils.generateSafeFileName(string)).normalize();
         if (this.file().getFileName().equals(newFile.getFileName())) {
            InfoUtils.showGuiOrActionBarMessage(
               Message.MessageType.ERROR,
               "malilib.message.error.failed_to_copy_file.destination_exists",
               this.file().toAbsolutePath(),
               newFile.toAbsolutePath()
            );
            MaLiLib.LOGGER.warn("FileCopier: Failed to copy file '{}'; Destination is the same.", this.file().toAbsolutePath());
            return true;
         }

         if (!Files.exists(this.file())) {
            InfoUtils.showGuiOrActionBarMessage(
               Message.MessageType.ERROR, "malilib.message.error.file_or_directory_does_not_exist", this.file().toAbsolutePath()
            );
            MaLiLib.LOGGER.warn("FileCopier: Failed to copy file '{}'; Source does not exist.", this.file().toAbsolutePath());
            return false;
         }

         label33:
         if (!Files.exists(newFile)) {
            try {
               Files.copy(this.file(), newFile);
            } catch (Exception err) {
               InfoUtils.showGuiOrActionBarMessage(
                  Message.MessageType.ERROR,
                  "malilib.message.error.failed_to_copy_file.exception",
                  this.file().toAbsolutePath(),
                  newFile.toAbsolutePath(),
                  err.getLocalizedMessage()
               );
               MaLiLib.debugLog("FileCopier: Exception copying file '{}'; {}", this.file().toAbsolutePath(), err.getLocalizedMessage());
               return false;
            }

            if (this.feedback()) {
               InfoUtils.showGuiOrActionBarMessage(Message.MessageType.SUCCESS, "malilib.message.file_copied", this.file().getFileName(), newFile.getFileName());
            }

            MaLiLib.debugLog("FileCopier: Copied file '{}' -> '{}'", this.file().toAbsolutePath(), newFile.toAbsolutePath());
            return true;
         } else {
            if (!GuiBase.isShiftDown()) {
               InfoUtils.showGuiOrActionBarMessage(
                  Message.MessageType.ERROR,
                  "malilib.message.error.failed_to_copy_file.destination_exists",
                  this.file().toAbsolutePath(),
                  newFile.toAbsolutePath()
               );
               MaLiLib.debugLog("FileCopier: Failed to copy file '{}'; Destination file exists.", this.file().toAbsolutePath());
               return false;
            }

            try {
               Files.delete(newFile);
               break label33;
            } catch (Exception err) {
               InfoUtils.showGuiOrActionBarMessage(Message.MessageType.ERROR, "malilib.error.failed_to_delete_file", this.file().toAbsolutePath());
               MaLiLib.debugLog("FileCopier: Failed to delete file '{}'; {}", this.file().toAbsolutePath(), err.getLocalizedMessage());
               return false;
            }
         }
      } else {
         InfoUtils.showGuiOrActionBarMessage(Message.MessageType.ERROR, "malilib.message.error.invalid_file_or_directory");
         MaLiLib.LOGGER.warn("FileCopier: Failed to copy file; File is invalid/empty.");
         return false;
      }
   }
}

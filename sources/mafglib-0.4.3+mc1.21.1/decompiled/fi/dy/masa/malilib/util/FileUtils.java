package fi.dy.masa.malilib.util;

import fi.dy.masa.malilib.MaLiLib;
import fi.dy.masa.malilib.config.value.FileWriteType;
import fi.dy.masa.malilib.util.game.wrap.GameWrap;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;

public class FileUtils {
   public static final Predicate<Path> DIRECTORY_FILTER = FileUtils::isRegularDirectory;
   public static final Predicate<Path> ALWAYS_FALSE_FILEFILTER = p -> false;
   public static final Predicate<Path> ANY_FILE_FILEFILTER = x$0 -> Files.isRegularFile(x$0);
   public static final Predicate<Path> JSON_FILEFILTER = f -> Files.isRegularFile(f) && f.getFileName().toString().endsWith(".json");

   @Deprecated(forRemoval = true)
   public static File getConfigDirectory() {
      return new File(GameWrap.getClient().gameDirectory, "config");
   }

   @Deprecated(forRemoval = true)
   public static File getMinecraftDirectory() {
      return GameWrap.getClient().gameDirectory;
   }

   public static Path getConfigDirectoryAsPath() {
      return GameWrap.getClient().gameDirectory.toPath().resolve("config");
   }

   public static Path getMinecraftDirectoryAsPath() {
      return GameWrap.getClient().gameDirectory.toPath();
   }

   public static Path getRootDirectory() {
      return Paths.get("/");
   }

   public static long size(Path file) {
      try {
         return Files.size(file);
      } catch (Exception e) {
         return 0L;
      }
   }

   public static long getMTime(Path file) {
      try {
         return Files.getLastModifiedTime(file).toMillis();
      } catch (Exception e) {
         return 0L;
      }
   }

   public static boolean createDirectoriesIfMissing(Path dir) {
      return createDirectoriesIfMissing(dir, MaLiLib.LOGGER::warn);
   }

   public static boolean createDirectoriesIfMissing(Path dir, @Nullable Consumer<String> messageConsumer) {
      try {
         if (!Files.isDirectory(dir)) {
            Files.createDirectories(dir);
         }
      } catch (Exception e) {
         if (messageConsumer != null) {
            messageConsumer.accept(StringUtils.translate("malilib.message.error.failed_to_create_directory", dir.toAbsolutePath()));
         }

         return false;
      }

      return Files.isDirectory(dir);
   }

   public static boolean createFile(Path file) {
      return createFile(file, MaLiLib.LOGGER::warn);
   }

   public static boolean createFile(Path file, Consumer<String> messageConsumer) {
      try {
         Files.createFile(file);
         return true;
      } catch (Exception e) {
         if (messageConsumer != null) {
            messageConsumer.accept(StringUtils.translate("malilib.message.error.failed_to_create_file", file.toAbsolutePath()));
         }

         return false;
      }
   }

   public static boolean copy(Path srcFile, Path dstFile) {
      return copy(srcFile, dstFile, true);
   }

   public static boolean copy(Path srcFile, Path dstFile, boolean overwrite) {
      return copy(srcFile, dstFile, overwrite, MaLiLib.LOGGER::warn);
   }

   public static boolean copy(Path srcFile, Path dstFile, boolean overwrite, Consumer<String> messageConsumer) {
      try {
         if (overwrite) {
            Files.copy(srcFile, dstFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.COPY_ATTRIBUTES);
         } else if (Files.exists(dstFile)) {
            messageConsumer.accept(StringUtils.translate("malilib.message.error.file_or_directory_already_exists", dstFile.toAbsolutePath()));
         } else {
            Files.copy(srcFile, dstFile, StandardCopyOption.COPY_ATTRIBUTES);
         }

         return true;
      } catch (Exception e) {
         messageConsumer.accept(
            StringUtils.translate("malilib.message.error.failed_to_copy_file_with_message", srcFile.toAbsolutePath(), dstFile.toAbsolutePath(), e.getMessage())
         );
         return false;
      }
   }

   public static boolean move(Path srcFile, Path dstFile) {
      return move(srcFile, dstFile, true);
   }

   public static boolean move(Path srcFile, Path dstFile, boolean overwrite) {
      return move(srcFile, dstFile, overwrite, MaLiLib.LOGGER::warn);
   }

   public static boolean move(Path srcFile, Path dstFile, boolean overwrite, Consumer<String> messageConsumer) {
      try {
         if (overwrite) {
            Files.move(srcFile, dstFile, StandardCopyOption.REPLACE_EXISTING);
         } else if (Files.exists(dstFile)) {
            messageConsumer.accept(StringUtils.translate("malilib.message.error.file_or_directory_already_exists", dstFile.toAbsolutePath()));
         } else {
            Files.move(srcFile, dstFile);
         }

         return true;
      } catch (Exception e) {
         messageConsumer.accept(StringUtils.translate("malilib.message.error.failed_to_move_file", srcFile.toAbsolutePath(), dstFile.toAbsolutePath()));
         return false;
      }
   }

   public static boolean delete(Path file) {
      return delete(file, MaLiLib.LOGGER::warn);
   }

   public static boolean delete(Path file, Consumer<String> messageConsumer) {
      try {
         Files.delete(file);
         return true;
      } catch (Exception e) {
         messageConsumer.accept(StringUtils.translate("malilib.message.error.failed_to_delete_file", file.toAbsolutePath()));
         return false;
      }
   }

   public static boolean canWriteToFileAsPath(Path dir, String fileName, boolean canOverwrite) {
      if (!Files.isDirectory(dir)) {
         return false;
      }

      Path file = dir.resolve(fileName);
      return !Files.exists(file) || canOverwrite && Files.isRegularFile(file) && Files.isWritable(file);
   }

   public static boolean canWriteToFile(File dir, String fileName, boolean canOverwrite) {
      if (dir.exists() && dir.isDirectory()) {
         File file = new File(dir, fileName);
         return !file.exists() || canOverwrite && file.isFile() && file.canWrite();
      } else {
         return false;
      }
   }

   public static File getCanonicalFileIfPossible(File file) {
      try {
         File fileCan = file.getCanonicalFile();
         if (fileCan != null) {
            file = fileCan;
         }
      } catch (IOException var2) {
      }

      return file;
   }

   public static String getJoinedTrailingPathElements(File file, File rootPath, int maxStringLength, String separator) {
      String path = "";
      if (maxStringLength <= 0) {
         return "...";
      }

      while (file != null) {
         String name = file.getName();
         if (!path.isEmpty()) {
            path = name + separator + path;
         } else {
            path = name;
         }

         int len = path.length();
         if (len > maxStringLength) {
            path = "... " + path.substring(len - maxStringLength, len);
            break;
         }

         if (file.equals(rootPath)) {
            break;
         }

         file = file.getParentFile();
      }

      return path;
   }

   public static String getJoinedTrailingPathElements(Path file, Path rootPath, int maxStringLength, String separator) {
      StringBuilder path = new StringBuilder();
      if (maxStringLength <= 0) {
         return "...";
      }

      while (file != null) {
         String name = file.getFileName().toString();
         if (path.length() != 0) {
            path.insert(0, name + separator);
         } else {
            path = new StringBuilder(name);
         }

         int len = path.length();
         if (len > maxStringLength) {
            path = new StringBuilder("... " + path.substring(len - maxStringLength, len));
            break;
         }

         if (file.equals(rootPath)) {
            break;
         }

         file = file.getParent();
      }

      return path.toString();
   }

   @Deprecated(forRemoval = true)
   public static String generateSafeFileName(String name) {
      return FileNameUtils.generateSafeFileName(name);
   }

   @Deprecated(forRemoval = true)
   public static String getNameWithoutExtension(String name) {
      int i = name.lastIndexOf(".");
      return i != -1 ? name.substring(0, i) : name;
   }

   public static boolean writeDataToFile(Path file, Consumer<BufferedWriter> dataWriter, FileWriteType writeType) {
      Path dir = file.getParent();
      if (dir != null && !createDirectoriesIfMissing(dir)) {
         return false;
      }

      if (dir == null) {
         dir = Paths.get(".");
      }

      if (writeType == FileWriteType.NORMAL_WRITE || Files.isSymbolicLink(file)) {
         return writeDataToExactFile(file, dataWriter);
      }

      if (writeType == FileWriteType.TEMP_AND_RENAME) {
         Path fileTmp = dir.resolve(file.getFileName() + ".tmp");
         if (Files.exists(fileTmp)) {
            fileTmp = dir.resolve(UUID.randomUUID() + ".tmp");
         }

         return writeDataToExactFile(fileTmp, dataWriter) && move(fileTmp, file);
      } else {
         return false;
      }
   }

   public static boolean writeDataToExactFile(Path file, Consumer<BufferedWriter> dataWriter) {
      try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
         dataWriter.accept(writer);
         writer.close();
         return true;
      } catch (Exception e) {
         MaLiLib.LOGGER.warn("Failed to write to file '{}'", file.toAbsolutePath(), e);
         return false;
      }
   }

   public static boolean isRegularDirectory(Path file) {
      String name = file.getFileName() + "";
      return Files.isDirectory(file) && !name.equals(".") && !name.equals("..");
   }

   public static boolean isCurrentOrParentDirectory(Path file) {
      String name = file.getFileName() + "";
      return Files.isDirectory(file) && (name.equals(".") || name.equals(".."));
   }

   public static List<Path> getDirectoryContents(Path dir, Predicate<Path> filter, boolean sortByName) {
      List<Path> list = new ArrayList<>();

      try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
         for (Path file : stream) {
            if (filter.test(file)) {
               list.add(file);
            }
         }

         if (sortByName) {
            list.sort(Comparator.comparing(Path::getFileName));
         }
      } catch (Exception var9) {
      }

      return list;
   }

   public static Path getUnusedFileName(Path dir, String fileNameFormatString, int startNumber) {
      int id = startNumber;

      Path file;
      do {
         String name = String.format(fileNameFormatString, id);
         file = dir.resolve(name);
         id++;
      } while (Files.exists(file));

      return file;
   }

   @Nullable
   public static String getRelativePath(Path dir, Path file) {
      try {
         return dir.relativize(file).toString();
      } catch (Exception ignore) {
         return null;
      }
   }

   public static List<Path> getSubDirectories(Path dir) {
      return getDirectoryContents(dir, FileUtils::isRegularDirectory, true);
   }

   public static boolean isDirectoryEmpty(Path dir) {
      try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
         for (Path file : stream) {
            if (!isCurrentOrParentDirectory(file)) {
               return false;
            }
         }
      } catch (Exception var7) {
      }

      return true;
   }

   public static List<Path> getDirsForRootPath(Path dir, Path root) {
      List<Path> dirs = new ArrayList<>();

      while (dir != null && dir.startsWith(root)) {
         dirs.add(dir);
         if (root.equals(dir)) {
            break;
         }

         dir = dir.getParent();
      }

      return dirs;
   }

   public static List<Path> getSiblingDirs(Path dir) {
      List<Path> dirs = new ArrayList<>();
      Path parent = dir.getParent();
      if (parent != null) {
         dirs.addAll(getSubDirectories(parent));
         dirs.sort(Comparator.comparing(Path::getFileName));
      }

      return dirs;
   }

   public static boolean copyFilesToDirectory(Collection<Path> files, Path destinationDir, Consumer<String> messageConsumer) {
      boolean success = true;

      for (Path file : files) {
         if (!copyFileToDirectory(file, destinationDir, messageConsumer)) {
            success = false;
         }
      }

      return success;
   }

   public static boolean copyFileToDirectory(Path sourceFile, Path destinationDir, Consumer<String> messageConsumer) {
      Path destinationFile = destinationDir.resolve(sourceFile.getFileName());
      return copyFile(sourceFile, destinationFile, messageConsumer);
   }

   public static boolean copyFile(Path sourceFile, Path destinationFile, Consumer<String> messageConsumer) {
      if (!Files.exists(sourceFile)) {
         return false;
      }

      if (Files.exists(destinationFile)) {
         String msg = StringUtils.translate(
            "malilib.message.error.failed_to_copy_file.destination_exists", sourceFile.toAbsolutePath().toString(), destinationFile.toAbsolutePath().toString()
         );
         messageConsumer.accept(msg);
         return false;
      }

      try {
         Files.copy(sourceFile, destinationFile, StandardCopyOption.COPY_ATTRIBUTES);
         return true;
      } catch (Exception e) {
         String msg = StringUtils.translate(
            "malilib.message.error.failed_to_copy_file", sourceFile.toAbsolutePath().toString(), destinationFile.toAbsolutePath().toString()
         );
         messageConsumer.accept(msg);
         messageConsumer.accept(e.getMessage());
         return false;
      }
   }

   public static boolean moveFilesToDirectory(Collection<Path> files, Path destinationDir, Consumer<String> messageConsumer) {
      boolean success = true;

      for (Path file : files) {
         if (!moveFileToDirectory(file, destinationDir, messageConsumer)) {
            success = false;
         }
      }

      return success;
   }

   public static boolean moveFileToDirectory(Path sourceFile, Path destinationDir, Consumer<String> messageConsumer) {
      Path destinationFile = destinationDir.resolve(sourceFile.getFileName());
      return moveFile(sourceFile, destinationFile, messageConsumer);
   }

   public static boolean moveFile(Path sourceFile, Path destinationFile, Consumer<String> messageConsumer) {
      if (!Files.exists(sourceFile)) {
         return false;
      }

      if (Files.exists(destinationFile)) {
         String msg = StringUtils.translate(
            "malilib.message.error.failed_to_move_file.destination_exists", sourceFile.toAbsolutePath().toString(), destinationFile.toAbsolutePath().toString()
         );
         messageConsumer.accept(msg);
         return false;
      }

      try {
         Files.move(sourceFile, destinationFile);
         return true;
      } catch (Exception e) {
         String msg = StringUtils.translate(
            "malilib.message.error.failed_to_move_file", sourceFile.toAbsolutePath().toString(), destinationFile.toAbsolutePath().toString()
         );
         messageConsumer.accept(msg);
         messageConsumer.accept(e.getMessage());
         return false;
      }
   }

   public static boolean renameFile(Path sourceFile, Path destinationFile, Consumer<String> messageConsumer) {
      if (!Files.exists(sourceFile)) {
         return false;
      }

      if (Files.exists(destinationFile)) {
         messageConsumer.accept(
            StringUtils.translate(
               "malilib.message.error.failed_to_rename_file.exists", sourceFile.toAbsolutePath().toString(), destinationFile.toAbsolutePath().toString()
            )
         );
         return false;
      }

      try {
         return move(sourceFile, destinationFile);
      } catch (Exception e) {
         messageConsumer.accept(
            StringUtils.translate(
               "malilib.message.error.failed_to_rename_file.exception",
               sourceFile.toAbsolutePath().toString(),
               destinationFile.toAbsolutePath().toString(),
               e.getMessage()
            )
         );
         return false;
      }
   }

   public static boolean renameFileToName(Path oldFile, String newName, Consumer<String> messageConsumer) {
      if (FileNameUtils.doesFileNameContainIllegalCharacters(newName)) {
         String key = "malilib.message.error.illegal_characters_in_file_name";
         messageConsumer.accept(StringUtils.translate(key, newName));
         return false;
      }

      String oldName = oldFile.getFileName().toString();
      int indexExt = oldName.lastIndexOf(46);
      String ext = indexExt > 0 ? oldName.substring(indexExt) : null;
      if (ext != null && !newName.endsWith(ext)) {
         newName = newName + ext;
      }

      Path dir = oldFile.getParent();
      if (dir == null) {
         dir = Paths.get(".");
      }

      Path newFile = dir.resolve(newName);
      if (!Files.exists(newFile)) {
         if (move(oldFile, newFile)) {
            return true;
         }

         String key = "malilib.message.error.file_rename.rename_failed";
         messageConsumer.accept(StringUtils.translate(key, oldName, newName));
      } else {
         String key = "malilib.message.error.failed_to_rename_file.exists";
         messageConsumer.accept(StringUtils.translate(key, oldName, newName));
      }

      return false;
   }

   public static boolean deleteFiles(Collection<Path> files, Consumer<String> messageConsumer) {
      boolean success = true;

      for (Path file : files) {
         if (Files.isDirectory(file)) {
            String key = "malilib.message.error.failed_to_delete_file_is_dir";
            messageConsumer.accept(StringUtils.translate(key, file.getFileName().toString()));
            success = false;
         } else {
            try {
               if (!Files.deleteIfExists(file)) {
                  String key = "malilib.message.error.failed_to_delete_file";
                  messageConsumer.accept(StringUtils.translate(key, file.getFileName().toString()));
                  success = false;
               }
            } catch (Exception e) {
               String key = "malilib.message.error.failed_to_delete_file";
               messageConsumer.accept(StringUtils.translate(key, file.getFileName().toString()));
               messageConsumer.accept(e.getMessage());
               success = false;
            }
         }
      }

      return success;
   }

   @Nullable
   public static String readFileAsString(Path file, int maxFileSize) {
      if (Files.isReadable(file) && (maxFileSize == -1 || size(file) <= maxFileSize)) {
         try {
            return String.join("\n", Files.readAllLines(file));
         } catch (Exception var3) {
         }
      }

      return null;
   }

   public static boolean writeStringToFile(String str, Path file, boolean override) {
      Path dir = file.getParent();
      if (dir == null) {
         dir = Paths.get(".");
      }

      if (!Files.isDirectory(dir)) {
         return false;
      }

      if (!Files.exists(file) || override && Files.isWritable(file)) {
         try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write(str);
            writer.close();
            return true;
         } catch (Exception e) {
            MaLiLib.LOGGER.warn("Failed to write string to file '{}'", file.toAbsolutePath(), e);
         }
      }

      return false;
   }
}

package com.sk89q.worldedit.extent.clipboard.io;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.Set;

public interface ClipboardFormat {
   String getName();

   Set<String> getAliases();

   ClipboardReader getReader(InputStream inputStream) throws IOException;

   ClipboardWriter getWriter(OutputStream outputStream) throws IOException;

   default boolean isFormat(File file) {
      try (InputStream stream = Files.newInputStream(file.toPath())) {
         return this.isFormat(stream);
      } catch (IOException e) {
         return false;
      }
   }

   default boolean isFormat(InputStream inputStream) {
      return false;
   }

   String getPrimaryFileExtension();

   Set<String> getFileExtensions();
}

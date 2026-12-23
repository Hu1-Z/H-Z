package com.euphoriapatches.euphoria_patcher.io;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileOperations {
   public static String readFileAsString(Path filePath) {
      if (filePath != null && Files.exists(filePath)) {
         try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(Files.readAllBytes(filePath))).toString();
         } catch (IOException e) {
            return null;
         }
      } else {
         return null;
      }
   }
}

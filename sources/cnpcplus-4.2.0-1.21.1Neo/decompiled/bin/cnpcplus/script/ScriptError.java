package bin.cnpcplus.script;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.script.ScriptException;
import net.minecraft.nbt.CompoundTag;

public record ScriptError(int line, String sourceHash, String message) {
   public static final String KEY = "CNPCPlusScriptError";
   private static final Pattern LOCATION = Pattern.compile("(?:<eval>|<script>|<stdin>):(\\d+)(?::\\d+)?|at line number\\s+(\\d+)");

   public static ScriptError from(String source, Throwable error) {
      if (source != null && error != null) {
         Throwable cause = error;

         for (int i = 0; cause != null && i < 16; cause = cause.getCause()) {
            if (cause instanceof ScriptException scriptError && scriptError.getLineNumber() > 0) {
               String message = scriptError.toString();
               return new ScriptError(scriptError.getLineNumber(), hash(source), message.substring(0, Math.min(512, message.length())));
            }

            i++;
         }

         StringWriter output = new StringWriter();
         error.printStackTrace(new PrintWriter(output));
         return parse(source, output.toString());
      } else {
         return null;
      }
   }

   public static ScriptError parse(String source, String output) {
      if (source != null && output != null) {
         Matcher matcher = LOCATION.matcher(output);
         if (!matcher.find()) {
            return null;
         }

         try {
            int line = Integer.parseInt(matcher.group(1) == null ? matcher.group(2) : matcher.group(1));
            if (line < 1) {
               return null;
            }

            String message = output.lines().filter(s -> !s.isBlank()).findFirst().orElse("");
            return new ScriptError(line, hash(source), message.substring(0, Math.min(512, message.length())));
         } catch (NumberFormatException ignored) {
            return null;
         }
      } else {
         return null;
      }
   }

   public boolean matches(String source) {
      return this.sourceHash.equals(hash(source));
   }

   public int[] range(String source) {
      if (!this.matches(source)) {
         return null;
      }

      int start = 0;

      for (int i = 1; i < this.line; i++) {
         int newline = source.indexOf(10, start);
         if (newline < 0) {
            return null;
         }

         start = newline + 1;
      }

      int end = source.indexOf(10, start);
      return new int[]{start, end < 0 ? source.length() : end};
   }

   public CompoundTag save() {
      CompoundTag tag = new CompoundTag();
      tag.putInt("Line", this.line);
      tag.putString("SourceHash", this.sourceHash);
      tag.putString("Message", this.message);
      return tag;
   }

   public static ScriptError load(CompoundTag tag) {
      int line = tag.getInt("Line");
      String hash = tag.getString("SourceHash");
      String message = tag.getString("Message");
      return line >= 1 && line <= 1000000 && hash.matches("[0-9a-f]{64}") && message.length() <= 512 ? new ScriptError(line, hash, message) : null;
   }

   public static String hash(String source) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(source.getBytes(StandardCharsets.UTF_8)));
      } catch (NoSuchAlgorithmException impossible) {
         throw new IllegalStateException(impossible);
      }
   }
}

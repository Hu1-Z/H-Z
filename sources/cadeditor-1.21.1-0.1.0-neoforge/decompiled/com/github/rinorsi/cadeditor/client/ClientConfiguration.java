package com.github.rinorsi.cadeditor.client;

import com.github.franckyi.guapi.api.util.DebugMode;
import com.github.rinorsi.cadeditor.PlatformUtil;
import com.github.rinorsi.cadeditor.client.debug.DebugLog;
import com.github.rinorsi.cadeditor.client.util.texteditor.SyntaxHighlightingPreset;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ClientConfiguration {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path OLD_CLIENT_CONFIG_FILE = PlatformUtil.getConfigDir().resolve("ibeeditor-client.json");
   private static final Path CLIENT_CONFIG_FILE = PlatformUtil.getConfigDir().resolve("cadeditor-client.json");
   public static ClientConfiguration INSTANCE;
   private static boolean changed;
   private final int version = 0;
   private int editorScale = -1;
   private String guapiTheme = "vanilla";
   private DebugMode guapiDebugMode = DebugMode.NONE;
   private int selectionScreenMaxItems = 100;
   private String lastSeenUpdateLogVersion = "";
   private String syntaxHighlightingPreset = SyntaxHighlightingPreset.LEGACY.id();

   private ClientConfiguration() {
   }

   public int getEditorScale() {
      return this.editorScale;
   }

   public void setEditorScale(int editorScale) {
      if (this.editorScale != editorScale) {
         this.editorScale = editorScale;
         changed = true;
      }
   }

   public String getGuapiTheme() {
      return this.guapiTheme;
   }

   public void setGuapiTheme(String guapiTheme) {
      if (!this.guapiTheme.equals(guapiTheme)) {
         this.guapiTheme = guapiTheme;
         changed = true;
      }
   }

   public DebugMode getGuapiDebugMode() {
      return this.guapiDebugMode == null ? DebugMode.NONE : this.guapiDebugMode;
   }

   public void setGuapiDebugMode(DebugMode guapiDebugMode) {
      DebugMode sanitized = guapiDebugMode == null ? DebugMode.NONE : guapiDebugMode;
      if (this.guapiDebugMode != sanitized) {
         this.guapiDebugMode = sanitized;
         changed = true;
         DebugLog.modeChanged(sanitized);
      }
   }

   public int getSelectionScreenMaxItems() {
      return this.selectionScreenMaxItems;
   }

   public void setSelectionScreenMaxItems(int selectionScreenMaxItems) {
      if (this.selectionScreenMaxItems != selectionScreenMaxItems) {
         this.selectionScreenMaxItems = selectionScreenMaxItems;
         changed = true;
      }
   }

   public String getLastSeenUpdateLogVersion() {
      return this.lastSeenUpdateLogVersion;
   }

   public void setLastSeenUpdateLogVersion(String lastSeenUpdateLogVersion) {
      String sanitized = lastSeenUpdateLogVersion == null ? "" : lastSeenUpdateLogVersion;
      if (!sanitized.equals(this.lastSeenUpdateLogVersion)) {
         this.lastSeenUpdateLogVersion = sanitized;
         changed = true;
      }
   }

   public SyntaxHighlightingPreset getSyntaxHighlightingPreset() {
      return SyntaxHighlightingPreset.byId(this.syntaxHighlightingPreset);
   }

   public void setSyntaxHighlightingPreset(SyntaxHighlightingPreset preset) {
      SyntaxHighlightingPreset resolved = preset == null ? SyntaxHighlightingPreset.LEGACY : preset;
      if (!resolved.id().equals(this.syntaxHighlightingPreset)) {
         this.syntaxHighlightingPreset = resolved.id();
         changed = true;
      }
   }

   public static void load() {
      Path source = null;
      if (Files.exists(CLIENT_CONFIG_FILE)) {
         source = CLIENT_CONFIG_FILE;
      } else if (Files.exists(OLD_CLIENT_CONFIG_FILE)) {
         source = OLD_CLIENT_CONFIG_FILE;
      }

      if (source != null) {
         try (Reader r = Files.newBufferedReader(source)) {
            INSTANCE = (ClientConfiguration)GSON.fromJson(r, ClientConfiguration.class);
            LOGGER.info("客户端配置已加载");
         } catch (IOException | JsonSyntaxException e) {
            LOGGER.error("加载客户端配置时出错", e);
            INSTANCE = new ClientConfiguration();
         }

         if (source.equals(OLD_CLIENT_CONFIG_FILE)) {
            changed = true;
            save();

            try {
               Files.deleteIfExists(OLD_CLIENT_CONFIG_FILE);
            } catch (IOException var4) {
            }
         }
      } else {
         LOGGER.info("生成默认客户端配置");
         INSTANCE = new ClientConfiguration();
         changed = true;
         save();
      }

      INSTANCE.normalize();
      DebugLog.modeChanged(INSTANCE.getGuapiDebugMode());
      if (INSTANCE.lastSeenUpdateLogVersion == null) {
         INSTANCE.lastSeenUpdateLogVersion = "";
      }
   }

   public static void save() {
      if (changed) {
         try (Writer w = Files.newBufferedWriter(CLIENT_CONFIG_FILE)) {
            GSON.toJson(INSTANCE, w);
            changed = false;
            LOGGER.info("客户端配置已保存");
         } catch (IOException e) {
            LOGGER.error("保存客户端配置时出错", e);
         }
      }
   }

   private void normalize() {
      if (this.version != 0) {
         LOGGER.warn("Unsupported client configuration version {}, falling back to defaults when needed", this.version);
      }

      if (this.guapiDebugMode == null) {
         this.guapiDebugMode = DebugMode.NONE;
      }

      if (this.syntaxHighlightingPreset == null || this.syntaxHighlightingPreset.isBlank()) {
         this.syntaxHighlightingPreset = SyntaxHighlightingPreset.LEGACY.id();
      }
   }
}

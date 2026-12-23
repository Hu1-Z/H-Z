package dev.kostromdan.mods.crash_assistant.common_config.scripts.script_utils;

import dev.kostromdan.mods.crash_assistant.common_config.lang.LanguageProvider;
import dev.kostromdan.mods.crash_assistant.common_config.lang.LinksProvider;
import dev.kostromdan.mods.crash_assistant.common_config.mod_list.Mod;
import java.util.ArrayList;
import java.util.List;

public class ScriptWarning {
   private final String message;
   private int priority = 10000;
   private String dontShowAgainKey = null;
   private String dontShowAgainCheckboxText = null;
   private int okDelay = 0;
   private Mod affectedMod = null;
   private boolean showRemoveButton = true;
   private boolean showDisableButton = true;
   private boolean showExplorerButton = true;
   private boolean showKillMinecraftButton = false;
   private boolean showModListDiffButton = false;
   private List<String[]> guideButtons = new ArrayList<>();

   public ScriptWarning(String message) {
      this.message = message;
   }

   public ScriptWarning withPriority(int priority) {
      this.priority = priority;
      return this;
   }

   public ScriptWarning withDontShowAgain(String configKey) {
      this.dontShowAgainKey = configKey;
      return this;
   }

   public ScriptWarning withCustomDontShowAgainCheckboxText(String checkboxText) {
      this.dontShowAgainCheckboxText = checkboxText;
      return this;
   }

   public ScriptWarning withOkDelay(int seconds) {
      this.okDelay = seconds;
      return this;
   }

   public ScriptWarning withModActions(Mod mod) {
      this.affectedMod = mod;
      return this;
   }

   public ScriptWarning withRemoveButton(boolean enable) {
      this.showRemoveButton = enable;
      return this;
   }

   public ScriptWarning withDisableButton(boolean enable) {
      this.showDisableButton = enable;
      return this;
   }

   public ScriptWarning withExplorerButton(boolean enable) {
      this.showExplorerButton = enable;
      return this;
   }

   public ScriptWarning withKillMinecraftButton(boolean enable) {
      this.showKillMinecraftButton = enable;
      return this;
   }

   public ScriptWarning withShowModListDiffButton() {
      this.showModListDiffButton = true;
      return this;
   }

   public ScriptWarning addGuideButton(String buttonText, String url) {
      this.guideButtons.add(new String[]{buttonText, url});
      return this;
   }

   public ScriptWarning withMemoryAllocationGuide() {
      return this.addGuideButton(LanguageProvider.get("gui.guide.memory_allocation"), LinksProvider.RAM_ALLOCATION_GUIDE.getLink());
   }

   public ScriptWarning withJvmArgsGuide() {
      return this.addGuideButton(LanguageProvider.get("gui.guide.jvm_args"), LinksProvider.JVM_ARGS_GUIDE.getLink());
   }

   public ScriptWarning withJavaVersionGuide() {
      return this.addGuideButton(LanguageProvider.get("gui.guide.java_version"), LinksProvider.JAVA_VERSION_GUIDE.getLink());
   }

   public String getMessage() {
      return this.message;
   }

   public int getPriority() {
      return this.priority;
   }

   public String getDontShowAgainKey() {
      return this.dontShowAgainKey;
   }

   public String getDontShowAgainCheckboxText() {
      return this.dontShowAgainCheckboxText;
   }

   public int getOkDelay() {
      return this.okDelay;
   }

   public Mod getAffectedMod() {
      return this.affectedMod;
   }

   public boolean isShowRemoveButton() {
      return this.showRemoveButton;
   }

   public boolean isShowDisableButton() {
      return this.showDisableButton;
   }

   public boolean isShowExplorerButton() {
      return this.showExplorerButton;
   }

   public boolean isShowKillMinecraftButton() {
      return this.showKillMinecraftButton;
   }

   public boolean isShowModListDiffButton() {
      return this.showModListDiffButton;
   }

   public List<String[]> getGuideButtons() {
      if (this.guideButtons == null) {
         this.guideButtons = new ArrayList<>();
      }

      return this.guideButtons;
   }
}

package com.tacz.guns.resource.convert;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class PackConversionPlan {
   public final String sourceVersion = "1.20.1";
   public final List<String> targetVersions = List.of("1.20.1", "1.21.1");
   public final String source;
   public int baseFiles;
   public int overlayFiles;
   public int convertedFields;
   public boolean targetFormatValidated;
   public boolean registryValidationDeferred;
   public String status = "checking";
   public String skipReason;
   public String rulesSource;
   public int convertedRecipes;
   public int skippedRecipes;
   public final Set<String> missingItemIds = new TreeSet<>();
   public final List<PackConversionPlan.SkippedFile> skippedFiles = new ArrayList<>();
   public final boolean gameValidated = false;
   public String output;
   public final List<PackConversionPlan.Diagnostic> diagnostics = new ArrayList<>();
   public final List<PackConversionPlan.ChangedField> changedFields = new ArrayList<>();
   public final List<String> generatedFiles = new ArrayList<>();
   private transient String currentFile = "";
   private final transient Set<String> deferredWarnings = new TreeSet<>();
   private transient int fileChangeStart;

   public PackConversionPlan(String source) {
      this.source = source;
   }

   public void error(String file, String path, String code, String message) {
      this.diagnostics.add(new PackConversionPlan.Diagnostic("error", file, path, code, message));
   }

   public void warn(String file, String path, String code, String message) {
      this.diagnostics.add(new PackConversionPlan.Diagnostic("warning", file.isEmpty() ? this.currentFile : file, path, code, message));
   }

   public void beginFile(String file) {
      this.currentFile = file;
      this.fileChangeStart = this.changedFields.size();
   }

   public void converted(String path, String action) {
      this.convertedFields++;
      this.changedFields.add(new PackConversionPlan.ChangedField(this.currentFile, path, action));
   }

   public void skipRecipe(String file, String path, String code, String message) {
      this.convertedFields = this.convertedFields - (this.changedFields.size() - this.fileChangeStart);
      this.changedFields.subList(this.fileChangeStart, this.changedFields.size()).clear();
      this.skippedRecipes++;
      this.skippedFiles.add(new PackConversionPlan.SkippedFile(file, path, code, message));
      this.diagnostics.add(new PackConversionPlan.Diagnostic("skipped", file, path, code, message));
   }

   public void deferItem(String id, String path) {
      this.registryValidationDeferred = true;
      this.missingItemIds.add(id);
      if (this.deferredWarnings.add(this.currentFile + "\n" + path + "\n" + id)) {
         this.warn("", path, "MISSING_ITEM_DEFERRED", "Preserved item ID not installed in this environment: " + id);
      }
   }

   public boolean isPartial() {
      return this.skippedRecipes > 0;
   }

   public void skip(String file, String path, String code, String message) {
      this.skipReason = message;
      this.diagnostics.add(new PackConversionPlan.Diagnostic("skipped", file, path, code, message));
   }

   public boolean isSkipped() {
      return this.skipReason != null;
   }

   public void finish() {
      this.status = this.hasErrors() ? "failed" : (this.isSkipped() ? "skipped" : (this.isPartial() ? "partial" : "complete"));
   }

   public boolean hasErrors() {
      return this.diagnostics.stream().anyMatch(d -> d.severity.equals("error"));
   }

   public record ChangedField(String file, String path, String action) {
   }

   public record Diagnostic(String severity, String file, String path, String code, String message) {
   }

   public record SkippedFile(String file, String path, String code, String message) {
   }
}

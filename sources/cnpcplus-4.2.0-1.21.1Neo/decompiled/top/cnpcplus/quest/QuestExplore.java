package top.cnpcplus.quest;

import java.util.BitSet;
import java.util.Locale;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import noppes.npcs.api.CustomNPCsException;
import noppes.npcs.api.handler.data.IQuestObjective;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.controllers.data.QuestData;
import noppes.npcs.quests.QuestInterface;

public final class QuestExplore extends QuestInterface {
   public static final String DEFAULT_PROGRESS_TEXT = "探索区域....吧！";
   public static final String COVERAGE_MODE_KEY = "CNPCPlusExploreHorizontalCoverage";
   public int x1;
   public int y1;
   public int z1;
   public int x2;
   public int y2;
   public int z2;
   public int requiredPercent = 50;
   public int viewDistance = 16;
   public String progressText = "探索区域....吧！";
   public boolean horizontalCoverage;
   public static final int MAX_CELLS = 1000000;

   public static boolean coordinateInputAllowed(String text) {
      return text.matches("-?[0-9]*");
   }

   public String getProgressText() {
      return this.progressText != null && !this.progressText.isBlank() ? this.progressText : "探索区域....吧！";
   }

   public void setProgressText(String text) {
      this.progressText = text != null && !text.isBlank() ? text : "探索区域....吧！";
   }

   public String coverageModeKey() {
      return this.horizontalCoverage ? "cnpcplus.quest.explore.coverage.horizontal" : "cnpcplus.quest.explore.coverage.volume";
   }

   public static String formatProgressLabel(String text, double percent) {
      String label = text != null && !text.isBlank() ? text : "探索区域....吧！";
      return label + ": " + String.format(Locale.ROOT, "%.2f%%", percent);
   }

   public void normalize() {
      int v = Math.min(this.x1, this.x2);
      this.x2 = Math.max(this.x1, this.x2);
      this.x1 = v;
      v = Math.min(this.y1, this.y2);
      this.y2 = Math.max(this.y1, this.y2);
      this.y1 = v;
      v = Math.min(this.z1, this.z2);
      this.z2 = Math.max(this.z1, this.z2);
      this.z1 = v;
      this.requiredPercent = Math.max(1, Math.min(80, this.requiredPercent));
      this.viewDistance = Math.max(1, Math.min(128, this.viewDistance));
   }

   public long cellCount(int minBuildY, int maxBuildY) {
      int minY = Math.max(Math.min(this.y1, this.y2), minBuildY);
      int maxY = Math.min(Math.max(this.y1, this.y2), maxBuildY - 1);
      if (maxY < minY) {
         return 0L;
      } else {
         long sx = Math.floorDiv((long)Math.max(this.x1, this.x2), 4) - Math.floorDiv((long)Math.min(this.x1, this.x2), 4) + 1L;
         long sy = Math.floorDiv((long)maxY, 4) - Math.floorDiv((long)minY, 4) + 1L;
         long sz = Math.floorDiv((long)Math.max(this.z1, this.z2), 4) - Math.floorDiv((long)Math.min(this.z1, this.z2), 4) + 1L;
         if (this.horizontalCoverage) {
            return sx > 1000000L / sz ? -1L : sx * sz;
         } else {
            return sx <= 1000000L / sy && sx * sy <= 1000000L / sz ? sx * sy * sz : -1L;
         }
      }
   }

   public void readAdditionalSaveData(Provider registries, CompoundTag tag) {
      this.x1 = tag.getInt("CNPCPlusExploreX1");
      this.y1 = tag.getInt("CNPCPlusExploreY1");
      this.z1 = tag.getInt("CNPCPlusExploreZ1");
      this.x2 = tag.getInt("CNPCPlusExploreX2");
      this.y2 = tag.getInt("CNPCPlusExploreY2");
      this.z2 = tag.getInt("CNPCPlusExploreZ2");
      this.requiredPercent = tag.contains("CNPCPlusExplorePercent") ? tag.getInt("CNPCPlusExplorePercent") : 50;
      this.viewDistance = tag.contains("CNPCPlusExploreDistance") ? tag.getInt("CNPCPlusExploreDistance") : 16;
      this.horizontalCoverage = tag.getBoolean("CNPCPlusExploreHorizontalCoverage");
      this.setProgressText(tag.getString("CNPCPlusExploreProgressText"));
      this.normalize();
   }

   public void addAdditionalSaveData(Provider registries, CompoundTag tag) {
      this.normalize();
      tag.putInt("CNPCPlusExploreX1", this.x1);
      tag.putInt("CNPCPlusExploreY1", this.y1);
      tag.putInt("CNPCPlusExploreZ1", this.z1);
      tag.putInt("CNPCPlusExploreX2", this.x2);
      tag.putInt("CNPCPlusExploreY2", this.y2);
      tag.putInt("CNPCPlusExploreZ2", this.z2);
      tag.putInt("CNPCPlusExplorePercent", this.requiredPercent);
      tag.putInt("CNPCPlusExploreDistance", this.viewDistance);
      tag.putBoolean("CNPCPlusExploreHorizontalCoverage", this.horizontalCoverage);
      tag.putString("CNPCPlusExploreProgressText", this.getProgressText());
   }

   public boolean isCompleted(Player player) {
      QuestData data = (QuestData)PlayerData.get(player).questData.activeQuests.get(this.questId);
      if (data != null && dimensionMatches(data, player.level().dimension().location().toString())) {
         long total = this.cellCount(player.level().getMinBuildHeight(), player.level().getMaxBuildHeight());
         return total > 0L && explored(data, total) * 100L >= total * this.requiredPercent;
      } else {
         return false;
      }
   }

   private static int explored(QuestData data, long total) {
      return data.quest.questInterface instanceof QuestExplore explore && !explore.progressModeMatches(data.extraData)
         ? 0
         : Math.min((int)Math.min(2147483647L, total), BitSet.valueOf(data.extraData.getLongArray("CNPCPlusExploreCells")).cardinality());
   }

   public boolean progressModeMatches(CompoundTag data) {
      return data.contains("CNPCPlusExploreHorizontalCoverage")
         ? data.getBoolean("CNPCPlusExploreHorizontalCoverage") == this.horizontalCoverage
         : !this.horizontalCoverage;
   }

   public void handleComplete(Player player) {
   }

   public IQuestObjective[] getObjectives(Player player) {
      return new IQuestObjective[]{new QuestExplore.ExploreObjective(player)};
   }

   static boolean dimensionMatches(QuestData data, String dimension) {
      String recorded = data.extraData.getString("CNPCPlusExploreDimension");
      return recorded.isEmpty() || recorded.equals(dimension);
   }

   private final class ExploreObjective implements IQuestObjective {
      private final Player player;

      private ExploreObjective(Player player) {
         this.player = player;
      }

      private double precisePercent() {
         QuestData data = (QuestData)PlayerData.get(this.player).questData.activeQuests.get(QuestExplore.this.questId);
         if (data != null && QuestExplore.dimensionMatches(data, this.player.level().dimension().location().toString())) {
            long total = QuestExplore.this.cellCount(this.player.level().getMinBuildHeight(), this.player.level().getMaxBuildHeight());
            return total <= 0L ? 0.0 : Math.min(100.0, QuestExplore.explored(data, total) * 10000.0 / (total * QuestExplore.this.requiredPercent));
         } else {
            return 0.0;
         }
      }

      private int percent() {
         return (int)this.precisePercent();
      }

      public int getProgress() {
         return this.percent();
      }

      public void setProgress(int value) {
         if (value < 0 || value > 100) {
            throw new CustomNPCsException("Progress has to be between 0 and 100", new Object[0]);
         }
      }

      public int getMaxProgress() {
         return 100;
      }

      public boolean isCompleted() {
         return this.precisePercent() >= 100.0;
      }

      public String getText() {
         return this.getMCText().getString();
      }

      public Component getMCText() {
         return Component.literal(QuestExplore.formatProgressLabel(QuestExplore.this.getProgressText(), this.precisePercent()));
      }
   }
}

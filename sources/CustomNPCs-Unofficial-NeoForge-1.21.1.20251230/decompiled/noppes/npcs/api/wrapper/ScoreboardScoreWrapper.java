package noppes.npcs.api.wrapper;

import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.ScoreAccess;
import noppes.npcs.api.IScoreboardScore;

public class ScoreboardScoreWrapper implements IScoreboardScore {
   private ScoreAccess score;
   private PlayerScoreEntry entry;

   public ScoreboardScoreWrapper(ScoreAccess score) {
      this.score = score;
   }

   public ScoreboardScoreWrapper(PlayerScoreEntry entry) {
      this.entry = entry;
   }

   @Override
   public int getValue() {
      return this.score != null ? this.score.get() : this.entry.value();
   }

   @Override
   public void setValue(int val) {
      if (this.score != null) {
         this.score.set(val);
      }
   }

   @Override
   public String getPlayerName() {
      return this.score != null ? this.score.display().getString() : this.entry.display().getString();
   }
}

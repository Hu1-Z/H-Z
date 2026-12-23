package top.npcpathfindinglegacy.tactics;

import java.util.function.IntUnaryOperator;

public final class TacticalTiming {
   private long maneuverUntil;
   private long retreatUntil;
   private long nextCycle;
   private long peekUntil;
   private long nextPeek;
   private boolean threatened;
   public boolean attackPhase = true;
   public double side = 1.0;
   public double rangeScale = 1.0;
   public double leadTicks = 2.0;

   public void update(long now, boolean attackIncoming, boolean closing, boolean fleeing, double health, IntUnaryOperator random) {
      if (now >= this.maneuverUntil || attackIncoming && !this.threatened) {
         this.side = random.applyAsInt(2) == 0 ? -1.0 : 1.0;
         this.rangeScale = 0.85 + random.applyAsInt(26) / 100.0;
         this.leadTicks = 1 + random.applyAsInt(4);
         this.attackPhase = !attackIncoming || health > 0.7 && random.applyAsInt(3) == 0;
         this.maneuverUntil = now + (!attackIncoming && !closing ? 22 + random.applyAsInt(34) : 12 + random.applyAsInt(18));
      }

      if (fleeing && health > 0.5) {
         this.retreatUntil = Math.min(this.retreatUntil, now);
      }

      this.threatened = attackIncoming;
   }

   public void contact(long now, double health, IntUnaryOperator random) {
      if (now >= this.nextCycle) {
         this.retreatUntil = now + 18L + random.applyAsInt(43) + (health < 0.4 ? 16 : 0);
         this.nextCycle = this.retreatUntil + 25L + random.applyAsInt(71);
      }
   }

   public boolean retreating(long now) {
      return now < this.retreatUntil;
   }

   public boolean peek(long now, boolean arrived, boolean hurt, IntUnaryOperator random) {
      if (hurt) {
         this.peekUntil = now;
         this.nextPeek = now + 25L + random.applyAsInt(41);
         return false;
      }

      if (arrived && now >= this.nextPeek) {
         this.peekUntil = now + 16L + random.applyAsInt(22);
         this.nextPeek = this.peekUntil + 25L + random.applyAsInt(41);
      }

      return now < this.peekUntil;
   }

   public void reset() {
      this.maneuverUntil = this.retreatUntil = this.nextCycle = this.peekUntil = this.nextPeek = 0L;
      this.threatened = false;
      this.attackPhase = true;
      this.side = this.rangeScale = 1.0;
      this.leadTicks = 2.0;
   }
}

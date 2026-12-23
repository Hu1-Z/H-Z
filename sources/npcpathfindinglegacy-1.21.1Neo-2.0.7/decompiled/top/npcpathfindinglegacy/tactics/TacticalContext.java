package top.npcpathfindinglegacy.tactics;

public record TacticalContext(
   WeaponRole role,
   double health,
   double enemyHealth,
   double distance,
   double range,
   int meleeRange,
   boolean visible,
   boolean recentHurt,
   boolean enemyFocused,
   int members,
   int slot,
   long time,
   int identity,
   double leaderHealth,
   boolean narrow,
   boolean rough,
   boolean attackPhase,
   double maneuverSide,
   double rangeScale
) {
   public TacticalContext(
      WeaponRole role,
      double health,
      double enemyHealth,
      double distance,
      double range,
      int meleeRange,
      boolean visible,
      boolean recentHurt,
      boolean enemyFocused,
      int members,
      int slot,
      long time,
      int identity,
      double leaderHealth,
      boolean narrow,
      boolean rough
   ) {
      this(
         role,
         health,
         enemyHealth,
         distance,
         range,
         meleeRange,
         visible,
         recentHurt,
         enemyFocused,
         members,
         slot,
         time,
         identity,
         leaderHealth,
         narrow,
         rough,
         true,
         (slot & 1) == 0 ? 1.0 : -1.0,
         1.0
      );
   }

   public double side() {
      return this.maneuverSide;
   }

   public double preferredRange() {
      return this.melee() ? 1.2 : Math.max(1.0, Math.min(Math.max(1.0, this.range - 1.0), Math.max(3.0, Math.min(18.0, this.range * 0.6)) * this.rangeScale));
   }

   public boolean melee() {
      return this.role == WeaponRole.MELEE || this.role == WeaponRole.HYBRID && this.distance <= this.meleeRange;
   }

   public double attackLateral(double amount) {
      return this.melee() ? Math.min(0.7, amount) : amount;
   }
}

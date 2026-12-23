package top.npcpathfindinglegacy.pathfinding;

public record CombatTactics(GridPos threat, boolean retreat, double minimumRange, double maximumRange) {
   public boolean ranged() {
      return !this.retreat && this.maximumRange > 0.0;
   }

   public boolean accepts(TerrainSnapshot terrain, GridPos position) {
      double distance = Math.sqrt(position.distanceSquared(this.threat));
      return this.ranged() && distance >= this.minimumRange && distance <= this.maximumRange && terrain.lineOfSight(position, this.threat);
   }

   public double proximityCost(GridPos position) {
      if (!this.retreat) {
         return 0.0;
      }

      double distance = Math.sqrt(position.distanceSquared(this.threat));
      return Math.max(0.0, 8.0 - distance) * 0.6;
   }

   public double heuristic(GridPos position) {
      double distance = Math.sqrt(position.distanceSquared(this.threat));
      return Math.max(0.0, Math.max(this.minimumRange - distance, distance - this.maximumRange));
   }
}

package top.npcpathfindinglegacy.pathfinding;

final class ParkourRecovery {
   private GridPos takeoff;

   void failed(GridPos from) {
      if (this.takeoff == null) {
         this.takeoff = from;
      }
   }

   boolean returning() {
      return this.takeoff != null;
   }

   GridPos target(GridPos chaseGoal) {
      return this.takeoff == null ? chaseGoal : this.takeoff;
   }

   void returned() {
      this.takeoff = null;
   }

   void reset() {
      this.takeoff = null;
   }
}

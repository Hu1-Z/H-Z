package top.npcpathfindinglegacy.pathfinding;

public record GridPos(int x, int y, int z) {
   public GridPos offset(int dx, int dy, int dz) {
      return new GridPos(this.x + dx, this.y + dy, this.z + dz);
   }

   public GridPos above() {
      return this.offset(0, 1, 0);
   }

   public GridPos below() {
      return this.offset(0, -1, 0);
   }

   public double distanceSquared(GridPos other) {
      double dx = (double)this.x - other.x;
      double dy = (double)this.y - other.y;
      double dz = (double)this.z - other.z;
      return dx * dx + dy * dy + dz * dz;
   }

   public int manhattan(GridPos other) {
      return Math.abs(this.x - other.x) + Math.abs(this.y - other.y) + Math.abs(this.z - other.z);
   }
}

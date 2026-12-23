package top.cnpcplus.roles;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.JobInterface;

public class JobTestProfession extends JobInterface {
   public String testMessage = "";

   public JobTestProfession(EntityNPCInterface npc) {
      super(npc);
   }

   public CompoundTag save(CompoundTag compound) {
      compound.putString("JobTestMessage", this.testMessage);
      return compound;
   }

   public void load(CompoundTag compound) {
      this.testMessage = compound.getString("JobTestMessage");
   }

   public int getType() {
      return 12;
   }
}

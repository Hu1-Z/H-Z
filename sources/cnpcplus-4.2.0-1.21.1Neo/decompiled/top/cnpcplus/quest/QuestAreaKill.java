package top.cnpcplus.quest;

import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.quests.QuestKill;

public final class QuestAreaKill extends QuestKill {
   public int x1;
   public int y1;
   public int z1;
   public int x2;
   public int y2;
   public int z2;

   public QuestAreaKill() {
      this.targets = new QuestAreaKill.AreaTargets(this.targets);
   }

   public void readAdditionalSaveData(Provider registries, CompoundTag tag) {
      super.readAdditionalSaveData(registries, tag);
      this.x1 = tag.getInt("CNPCPlusKillX1");
      this.y1 = tag.getInt("CNPCPlusKillY1");
      this.z1 = tag.getInt("CNPCPlusKillZ1");
      this.x2 = tag.getInt("CNPCPlusKillX2");
      this.y2 = tag.getInt("CNPCPlusKillY2");
      this.z2 = tag.getInt("CNPCPlusKillZ2");
      this.normalize();
      this.refreshTargets();
   }

   public void addAdditionalSaveData(Provider registries, CompoundTag tag) {
      super.addAdditionalSaveData(registries, tag);
      this.normalize();
      tag.putInt("CNPCPlusKillX1", this.x1);
      tag.putInt("CNPCPlusKillY1", this.y1);
      tag.putInt("CNPCPlusKillZ1", this.z1);
      tag.putInt("CNPCPlusKillX2", this.x2);
      tag.putInt("CNPCPlusKillY2", this.y2);
      tag.putInt("CNPCPlusKillZ2", this.z2);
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
   }

   public void refreshTargets() {
      this.targets = new QuestAreaKill.AreaTargets(new TreeMap<>(this.targets));
   }

   private boolean allowsCurrentVictim() {
      LivingEntity victim = QuestAreaKillContext.current();
      if (victim == null) {
         return true;
      }

      this.normalize();
      return victim.getBoundingBox().intersects(this.x1, this.y1, this.z1, this.x2 + 1.0, this.y2 + 1.0, this.z2 + 1.0);
   }

   private final class AreaTargets extends TreeMap<String, Integer> {
      private AreaTargets(Map<String, Integer> source) {
         super(source);
      }

      @Override
      public boolean containsKey(Object key) {
         return QuestAreaKill.this.allowsCurrentVictim() && super.containsKey(key);
      }
   }
}

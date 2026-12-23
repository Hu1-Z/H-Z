package top.cnpcplus.drop.fx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

public final class DropFxConfig {
   public String particleId = "";
   public final List<ShapePreset> shapes = new ArrayList<>();

   public DropFxConfig() {
   }

   public DropFxConfig(String particleId) {
      this.particleId = particleId;
   }

   public DropFxConfig copy() {
      DropFxConfig c = new DropFxConfig(this.particleId);

      for (ShapePreset p : this.shapes) {
         c.shapes.add(p.copy());
      }

      return c;
   }

   public String summary() {
      StringBuilder sb = new StringBuilder(this.particleId).append(":[");

      for (int i = 0; i < this.shapes.size(); i++) {
         if (i > 0) {
            sb.append(',');
         }

         sb.append(this.shapes.get(i).type.name());
      }

      return sb.append(']').toString();
   }

   public CompoundTag toNBT() {
      CompoundTag t = new CompoundTag();
      t.putString("ParticleId", this.particleId == null ? "" : this.particleId);
      ListTag list = new ListTag();

      for (ShapePreset p : this.shapes) {
         list.add(p.toNBT());
      }

      t.put("Shapes", list);
      return t;
   }

   public static DropFxConfig fromNBT(CompoundTag t) {
      DropFxConfig c = new DropFxConfig(t.getString("ParticleId"));
      ListTag list = t.getList("Shapes", 10);

      for (int i = 0; i < list.size(); i++) {
         c.shapes.add(ShapePreset.fromNBT(list.getCompound(i)).withDefaults());
      }

      return c;
   }
}

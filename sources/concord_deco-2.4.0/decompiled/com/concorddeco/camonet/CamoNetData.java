package com.concorddeco.camonet;

import com.concorddeco.network.CamoNetNetwork;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.world.phys.Vec3;

public class CamoNetData extends SavedData {
   private static final String NAME = "concord_deco_camo_nets";
   private static final float TEAR_REACH = 0.35F;
   private final List<DrapedNet> nets = new ArrayList<>();
   private final ServerLevel level;

   private CamoNetData(ServerLevel level) {
      this.level = level;
   }

   public static CamoNetData get(ServerLevel level) {
      return (CamoNetData)level.getDataStorage()
         .computeIfAbsent(new Factory(() -> new CamoNetData(level), (tag, registries) -> load(level, tag), null), "concord_deco_camo_nets");
   }

   public List<DrapedNet> nets() {
      return List.copyOf(this.nets);
   }

   public void remove(DrapedNet net) {
      if (this.nets.remove(net)) {
         this.changed();
      }
   }

   public void add(DrapedNet net) {
      this.nets.add(net);
      this.changed();
   }

   @Nullable
   public DrapedNet removeAt(BlockPos pos, Vec3 hit) {
      DrapedNet nearest = null;
      double best = 3.0;

      for (DrapedNet net : this.nets) {
         Axis u = DrapedNet.u(net.face());
         Axis v = DrapedNet.v(net.face());
         int bu = pos.get(u);
         int bv = pos.get(v);
         if (net.covers(bu, bv)) {
            int i = (bu - net.u0()) * 2 + 1;
            int j = (bv - net.v0()) * 2 + 1;
            if (net.has(i, j)) {
               double distance = Math.abs(net.height(i, j) - hit.get(net.face().getAxis()));
               if (distance < best) {
                  best = distance;
                  nearest = net;
               }
            }
         }
      }

      if (nearest != null) {
         this.nets.remove(nearest);
         this.changed();
      }

      return nearest;
   }

   public void broken(Collection<BlockPos> blocks) {
      boolean any = false;

      for (int n = 0; n < this.nets.size(); n++) {
         DrapedNet net = this.nets.get(n);
         if (restsOnAny(net, blocks)) {
            this.nets.remove(n--);
            this.level.playSound(null, blocks.iterator().next(), SoundEvents.WOOL_BREAK, SoundSource.BLOCKS, 0.8F, 0.7F);
            any = true;
         }
      }

      if (any) {
         this.changed();
      }
   }

   private static boolean restsOnAny(DrapedNet net, Collection<BlockPos> blocks) {
      Axis axisU = DrapedNet.u(net.face());
      Axis axisV = DrapedNet.v(net.face());
      int sign = net.face().getAxisDirection().getStep();

      for (BlockPos pos : blocks) {
         int bu = pos.get(axisU);
         int bv = pos.get(axisV);
         if (net.covers(bu, bv)) {
            float surface = sign > 0 ? pos.get(net.face().getAxis()) + 1 : -pos.get(net.face().getAxis());
            int i0 = (bu - net.u0()) * 2;
            int j0 = (bv - net.v0()) * 2;

            for (int j = j0; j <= j0 + 2; j++) {
               for (int i = i0; i <= i0 + 2; i++) {
                  if (net.has(i, j) && Math.abs(sign * net.height(i, j) - surface) <= 0.35F) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private void changed() {
      this.setDirty();
      CamoNetNetwork.sendAll(this.level, this.nets());
   }

   private static CamoNetData load(ServerLevel level, CompoundTag tag) {
      CamoNetData data = new CamoNetData(level);

      for (Tag entry : tag.getList("Nets", 10)) {
         data.nets.add(DrapedNet.load((CompoundTag)entry));
      }

      return data;
   }

   public CompoundTag save(CompoundTag tag, Provider registries) {
      ListTag list = new ListTag();

      for (DrapedNet net : this.nets) {
         list.add(net.save());
      }

      tag.put("Nets", list);
      return tag;
   }
}

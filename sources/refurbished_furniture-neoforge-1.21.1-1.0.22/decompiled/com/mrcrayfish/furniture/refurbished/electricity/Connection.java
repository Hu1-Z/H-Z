package com.mrcrayfish.furniture.refurbished.electricity;

import com.google.common.base.Objects;
import com.google.common.collect.Sets;
import com.google.common.collect.UnmodifiableIterator;
import java.lang.ref.WeakReference;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class Connection {
   private final Connection.Node a;
   private final Connection.Node b;
   private Integer hash;

   private Connection(BlockPos a, BlockPos b) {
      this.a = new Connection.Node(a);
      this.b = new Connection.Node(b);
   }

   public BlockPos getPosA() {
      return this.a.pos;
   }

   public BlockPos getPosB() {
      return this.b.pos;
   }

   @Nullable
   public IElectricityNode getNodeA(Level level) {
      return this.a.getElectricNode(level);
   }

   @Nullable
   public IElectricityNode getNodeB(Level level) {
      return this.b.getElectricNode(level);
   }

   public boolean isConnected(Level level) {
      return this.a.isValid(level) && this.b.isValid(level);
   }

   public boolean isPowered(Level level) {
      IElectricityNode a = this.a.getElectricNode(level);
      IElectricityNode b = this.b.getElectricNode(level);
      return a != null && a.isNodePowered() && b != null && b.isNodePowered();
   }

   public boolean isCrossingPowerableZone(Level level) {
      IElectricityNode a = this.a.getElectricNode(level);
      IElectricityNode b = this.b.getElectricNode(level);
      if (a != null && b != null) {
         Set<BlockPos> aPowerSources = a.getPowerSources();
         Set<BlockPos> bPowerSources = b.getPowerSources();
         if (!aPowerSources.equals(bPowerSources)) {
            Vec3 aPos = this.a.pos.getCenter();
            Vec3 bPos = this.b.pos.getCenter();
            UnmodifiableIterator var8 = Sets.symmetricDifference(aPowerSources, bPowerSources).iterator();

            while (var8.hasNext()) {
               BlockPos source = (BlockPos)var8.next();
               AABB box = ISourceNode.createPowerableZone(level, source);
               if (!box.contains(aPos) || !box.contains(bPos)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @Nullable
   public IElectricityNode getOtherNode(IElectricityNode node) {
      if (this.a.pos.equals(node.getNodePosition())) {
         return this.b.getElectricNode(node.getNodeLevel());
      } else {
         return this.b.pos.equals(node.getNodePosition()) ? this.a.getElectricNode(node.getNodeLevel()) : null;
      }
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else if (o != null && this.getClass() == o.getClass()) {
         Connection other = (Connection)o;
         return this.getMinPos().equals(other.getMinPos()) ? this.getMaxPos().equals(other.getMaxPos()) : false;
      } else {
         return false;
      }
   }

   @Override
   public int hashCode() {
      this.calculateHash();
      return this.hash;
   }

   private void calculateHash() {
      if (this.hash == null) {
         this.hash = Objects.hashCode(new Object[]{this.getMinPos(), this.getMaxPos()});
      }
   }

   private BlockPos getMinPos() {
      int c = this.a.pos.compareTo(this.b.pos);
      return c > 0 ? this.a.pos : this.b.pos;
   }

   private BlockPos getMaxPos() {
      int c = this.a.pos.compareTo(this.b.pos);
      return c > 0 ? this.b.pos : this.a.pos;
   }

   public static Connection of(BlockPos a, BlockPos b) {
      return new Connection(a, b);
   }

   private static class Node {
      private final BlockPos pos;
      private WeakReference<IElectricityNode> ref;
      private Connection.Node.Status status = Connection.Node.Status.ACTIVE;

      private Node(BlockPos pos) {
         this.pos = pos;
         this.ref = new WeakReference<>(null);
      }

      public boolean isValid(Level level) {
         this.updateStatus(level);
         return this.status.valid;
      }

      @Nullable
      public IElectricityNode getElectricNode(Level level) {
         this.updateStatus(level);
         return this.ref.get();
      }

      private void updateStatus(Level level) {
         IElectricityNode node = this.ref.get();
         if (node != null && node.isNodeValid()) {
            this.status = Connection.Node.Status.ACTIVE;
         } else {
            if (level.isLoaded(this.pos)) {
               LevelChunk chunk = level.getChunkAt(this.pos);
               if (chunk != null && chunk.getBlockEntities().get(this.pos) instanceof IElectricityNode found && found.isNodeValid()) {
                  this.ref = new WeakReference<>(found);
                  this.status = Connection.Node.Status.ACTIVE;
               } else {
                  this.ref.clear();
                  this.status = Connection.Node.Status.INVALID;
               }
            } else {
               this.ref.clear();
               this.status = Connection.Node.Status.UNDETERMINED;
            }
         }
      }

      public enum Status {
         ACTIVE(true),
         UNDETERMINED(true),
         INVALID(false);

         final boolean valid;

         Status(boolean valid) {
            this.valid = valid;
         }
      }
   }
}

package com.mrcrayfish.furniture.refurbished.electricity;

import com.mrcrayfish.furniture.refurbished.Constants;
import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public final class ElectricityTicker {
   private final Level level;
   private final Map<BlockPos, WeakReference<IModuleNode>> modules = new ConcurrentHashMap<>();
   private final Map<BlockPos, WeakReference<ISourceNode>> sources = new ConcurrentHashMap<>();

   public ElectricityTicker(Level level) {
      this.level = level;
   }

   public void addElectricityNode(IElectricityNode node) {
      if (node instanceof IModuleNode module) {
         this.modules.put(node.getNodePosition(), new WeakReference<>(module));
      } else if (node instanceof ISourceNode source) {
         this.sources.put(node.getNodePosition(), new WeakReference<>(source));
      }
   }

   public void earlyTick() {
      this.tickSet(this.modules, this::getModuleNode, IElectricityNode::earlyNodeTick);
      this.tickSet(this.sources, this::getSourceNode, IElectricityNode::earlyNodeTick);
   }

   public void tick() {
      this.tickSet(this.modules, this::getModuleNode, IModuleNode::moduleTick);
   }

   private <T extends IElectricityNode> void tickSet(Map<BlockPos, WeakReference<T>> nodes, Function<BlockPos, T> getter, BiConsumer<T, Level> ticker) {
      Iterator<BlockPos> it = nodes.keySet().iterator();

      while (it.hasNext()) {
         BlockPos pos = it.next();
         T node = (T)getter.apply(pos);
         if (node == null || !node.isNodeValid()) {
            Constants.LOG.debug("Stopping ticking node at {}", pos);
            it.remove();
         } else if (this.level.shouldTickBlocksAt(pos)) {
            ticker.accept(node, this.level);
         }
      }
   }

   @Nullable
   private <T extends IElectricityNode> T getElectricityNode(Map<BlockPos, WeakReference<T>> map, BlockPos pos, Function<BlockEntity, T> caster) {
      WeakReference<T> sourceRef = map.get(pos);
      if (sourceRef != null) {
         T node = (T)sourceRef.get();
         if (node == null && this.level.isLoaded(pos)) {
            node = (T)caster.apply(this.level.getBlockEntity(pos));
            if (node != null) {
               map.put(pos, new WeakReference<>(node));
            }
         }

         if (node != null && !node.getNodeOwner().isRemoved()) {
            return node;
         }
      }

      return null;
   }

   @Nullable
   private IModuleNode getModuleNode(BlockPos pos) {
      return this.getElectricityNode(this.modules, pos, entity -> entity instanceof IModuleNode node ? node : null);
   }

   @Nullable
   private ISourceNode getSourceNode(BlockPos pos) {
      return this.getElectricityNode(this.sources, pos, entity -> entity instanceof ISourceNode node ? node : null);
   }

   public static ElectricityTicker get(Level level) {
      return ((ElectricityTicker.Access)level).refurbishedFurniture$GetElectricityTicker();
   }

   public interface Access {
      ElectricityTicker refurbishedFurniture$GetElectricityTicker();
   }
}

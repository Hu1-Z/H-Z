package com.copycatsplus.copycats.foundation.copycat.model.kinetic;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlockEntity;
import com.copycatsplus.copycats.foundation.copycat.multistate.IMultiStateCopycatBlockEntity;
import dev.engine_room.flywheel.lib.instance.AbstractInstance;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public abstract class CopycatInstanceManager<B extends BlockEntity, R extends AbstractInstance> {
   protected final AbstractBlockEntityVisual<B> visual;
   protected final B blockEntity;
   protected Map<String, CopycatInstance<R>> copycatInstances = new HashMap<>();
   private ICopycatBlockEntity singleStateBE;
   private IMultiStateCopycatBlockEntity multiStateBE;

   public CopycatInstanceManager(AbstractBlockEntityVisual<B> visual, B blockEntity, String... keys) {
      this.visual = visual;
      this.blockEntity = blockEntity;
      if (this.blockEntity instanceof IMultiStateCopycatBlockEntity multi) {
         this.multiStateBE = multi;
      } else {
         if (!(this.blockEntity instanceof ICopycatBlockEntity single)) {
            throw new IllegalArgumentException("Block entity must implement either IMultiStateCopycatBlockEntity or ICopycatBlockEntity");
         }

         this.singleStateBE = single;
      }

      for (String key : keys) {
         this.addModel(key);
      }
   }

   private void addModel(String key) {
      CopycatInstance<R> newInstance = this.createInstance(key);
      newInstance.instance().setChanged();
      this.copycatInstances.put(key, newInstance);
   }

   private BlockState getMaterial(String key) {
      return this.singleStateBE != null ? this.singleStateBE.getMaterial() : this.multiStateBE.getMaterialItemStorage().getMaterialItem(key).material();
   }

   public void update(float pt) {
      for (Entry<String, CopycatInstance<R>> entry : this.copycatInstances.entrySet()) {
         KineticCopycatRenderData renderData = entry.getValue().renderData();
         if (renderData.state().equalsState(this.blockEntity.getBlockState()) && renderData.material().equals(this.getMaterial(entry.getKey()))) {
            this.updateInstance(entry.getValue());
         } else {
            entry.getValue().instance().delete();
            CopycatInstance<R> newInstance = this.createInstance(entry.getKey());
            entry.setValue(newInstance);
            newInstance.instance().setChanged();
            this.visual.updateLight(pt);
         }
      }
   }

   public void forEach(Consumer<CopycatInstance<R>> consumer) {
      this.copycatInstances.values().forEach(consumer);
   }

   public abstract void updateInstance(CopycatInstance<R> var1);

   public abstract CopycatInstance<R> createInstance(String var1);
}

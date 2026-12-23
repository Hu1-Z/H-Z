package snownee.kiwi.datagen;

import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable.Builder;
import snownee.kiwi.KiwiModuleContainer;
import snownee.kiwi.KiwiModules;

public abstract class KiwiBlockLoot extends FabricBlockLootTableProvider {
   protected final ResourceLocation moduleId;
   private final List<Block> knownBlocks;
   private final Map<Class<?>, Function<Block, Builder>> handlers = Maps.newIdentityHashMap();
   private final Set<Block> added = Sets.newHashSet();
   private Function<Block, Builder> defaultHandler;

   protected KiwiBlockLoot(ResourceLocation moduleId, FabricDataOutput dataOutput, CompletableFuture<Provider> registryLookup) {
      super(dataOutput, registryLookup);
      this.moduleId = moduleId;
      KiwiModuleContainer container = Objects.requireNonNull(KiwiModules.get(moduleId));
      this.knownBlocks = container.getRegistries(Registries.BLOCK);
   }

   protected <T extends Block> void handle(Class<T> clazz, Function<T, Builder> handler) {
      this.handlers.put(clazz, handler);
   }

   protected void handleDefault(Function<Block, Builder> handler) {
      this.defaultHandler = handler;
   }

   public void generate() {
      this.addTables();

      for (Block block : this.knownBlocks) {
         if (!this.added.contains(block)) {
            this.added.add(block);
            Function<Block, Builder> handler = this.handlers.get(block.getClass());
            if (handler == null) {
               handler = this.defaultHandler;
            }

            if (handler != null) {
               Builder builder = handler.apply(block);
               if (builder != null) {
                  this.add(block, builder);
               }
            }
         }
      }
   }

   protected abstract void addTables();

   public void add(Block block, Builder builder) {
      super.add(block, builder);
      this.added.add(block);
   }

   public List<Block> getKnownBlocks() {
      return this.knownBlocks;
   }

   public String getName() {
      return super.getName() + " - " + this.moduleId;
   }
}

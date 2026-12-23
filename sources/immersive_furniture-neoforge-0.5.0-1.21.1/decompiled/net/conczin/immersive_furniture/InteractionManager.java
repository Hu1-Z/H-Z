package net.conczin.immersive_furniture;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.conczin.immersive_furniture.block.BaseFurnitureBlock;
import net.conczin.immersive_furniture.block.FurnitureProxyBlock;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class InteractionManager {
   public static final InteractionManager INSTANCE = new InteractionManager();
   private final Map<UUID, InteractionManager.Interaction> interactions = new ConcurrentHashMap<>();

   public void addInteraction(Entity entity, BlockPos pos, FurnitureData.PoseOffset offset) {
      this.interactions.put(entity.getUUID(), new InteractionManager.Interaction(pos, offset));
   }

   public InteractionManager.Interaction getInteraction(LivingEntity entity) {
      InteractionManager.Interaction interaction = this.interactions.get(entity.getUUID());
      if (interaction != null) {
         Optional<BlockPos> sleepingPos = entity.getSleepingPos();
         if (sleepingPos.isPresent() && !sleepingPos.get().equals(interaction.pos)) {
            this.clearInteraction(entity);
            return null;
         }

         Level level = entity.level();
         if (isFurnitureBed(level, interaction.pos())) {
            return interaction;
         }

         this.clearInteraction(entity);
      }

      return null;
   }

   public static boolean isFurnitureBed(Level level, BlockPos pos) {
      Block block = level.getBlockState(pos).getBlock();
      return block instanceof BaseFurnitureBlock || block instanceof FurnitureProxyBlock;
   }

   public void clearInteraction(Entity entity) {
      this.interactions.remove(entity.getUUID());
   }

   public void clearInteraction() {
      this.interactions.clear();
   }

   public record Interaction(BlockPos pos, FurnitureData.PoseOffset offset) {
   }
}

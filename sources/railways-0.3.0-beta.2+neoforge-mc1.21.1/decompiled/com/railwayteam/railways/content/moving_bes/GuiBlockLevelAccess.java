package com.railwayteam.railways.content.moving_bes;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class GuiBlockLevelAccess implements ContainerLevelAccess {
   private final Level level;
   private final AbstractContraptionEntity abstractContraptionEntity;
   private final BlockPos blockPos;

   public GuiBlockLevelAccess(Level level, AbstractContraptionEntity abstractContraptionEntity, BlockPos blockPos) {
      this.level = level;
      this.abstractContraptionEntity = abstractContraptionEntity;
      this.blockPos = blockPos;
   }

   @NotNull
   public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> levelPosConsumer) {
      return Optional.of(
         levelPosConsumer.apply(this.level, BlockPos.containing(this.abstractContraptionEntity.toGlobalVector(Vec3.atCenterOf(this.blockPos), 1.0F)))
      );
   }
}

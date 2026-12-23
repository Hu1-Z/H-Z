package com.railwayteam.railways.content.custom_bogeys.special.invisible;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.trains.bogey.BogeyVisual;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

public class InvisibleBogeyVisual implements BogeyVisual {
   public InvisibleBogeyVisual(VisualizationContext ctx, float partialTick, boolean inContraption) {
   }

   public void update(CompoundTag bogeyData, float wheelAngle, PoseStack poseStack) {
   }

   public void hide() {
   }

   public void updateLight(int packedLight) {
   }

   public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
   }

   public void delete() {
   }
}

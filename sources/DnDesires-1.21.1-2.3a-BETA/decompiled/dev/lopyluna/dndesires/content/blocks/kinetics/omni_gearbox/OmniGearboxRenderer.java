package dev.lopyluna.dndesires.content.blocks.kinetics.omni_gearbox;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import java.util.HashMap;
import java.util.Map;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class OmniGearboxRenderer extends KineticBlockEntityRenderer<OmniGearboxBE> {
   public OmniGearboxRenderer(Context context) {
      super(context);
   }

   protected void renderSafe(OmniGearboxBE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
      Level level = be.getLevel();
      if (level != null) {
         BlockPos pos = be.getBlockPos();
         BlockState state = be.getBlockState();
         float time = AnimationTickHolder.getRenderTime(level);
         Map<Direction, PartialModel> panels = new HashMap<>();
         panels.put(Direction.UP, DesiresPartialModels.TOP_PANEL);
         panels.put(Direction.DOWN, DesiresPartialModels.BOTTOM_PANEL);
         panels.put(Direction.NORTH, DesiresPartialModels.NORTH_PANEL);
         panels.put(Direction.EAST, DesiresPartialModels.EAST_PANEL);
         panels.put(Direction.SOUTH, DesiresPartialModels.SOUTH_PANEL);
         panels.put(Direction.WEST, DesiresPartialModels.WEST_PANEL);
         Map<Direction, Boolean> shafts = new HashMap<>();
         shafts.put(Direction.UP, (Boolean)state.getValue(OmniGearboxBlock.UP_SHAFT));
         shafts.put(Direction.DOWN, (Boolean)state.getValue(OmniGearboxBlock.DOWN_SHAFT));
         shafts.put(Direction.NORTH, (Boolean)state.getValue(OmniGearboxBlock.NORTH_SHAFT));
         shafts.put(Direction.EAST, (Boolean)state.getValue(OmniGearboxBlock.EAST_SHAFT));
         shafts.put(Direction.SOUTH, (Boolean)state.getValue(OmniGearboxBlock.SOUTH_SHAFT));
         shafts.put(Direction.WEST, (Boolean)state.getValue(OmniGearboxBlock.WEST_SHAFT));

         for (Direction direction : Iterate.directions) {
            if (shafts.get(direction)) {
               Axis axis = direction.getAxis();
               SuperByteBuffer shaft = CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, direction);
               float speed = be.getSpeed();
               float offset = getRotationOffsetForPosition(be, pos, axis);
               float angle = time * speed * 3.0F / 10.0F % 360.0F;
               angle += offset;
               angle = angle / 180.0F * (float) Math.PI;
               kineticRotationTransform(shaft, be, axis, angle, light);
               shaft.renderInto(ms, buffer.getBuffer(RenderType.solid()));
            } else {
               CachedBuffers.partial(panels.get(direction), state)
                  .light(LevelRenderer.getLightColor(level, pos))
                  .renderInto(ms, buffer.getBuffer(RenderType.solid()));
            }
         }
      }
   }
}

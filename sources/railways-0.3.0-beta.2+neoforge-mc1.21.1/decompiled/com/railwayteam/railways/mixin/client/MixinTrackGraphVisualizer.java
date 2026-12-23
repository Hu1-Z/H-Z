package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.mixin_interfaces.ISwitchDisabledEdge;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackGraphVisualizer;
import net.createmod.catnip.outliner.Outliner;
import net.createmod.catnip.outliner.Outline.OutlineParams;
import net.createmod.catnip.theme.Color;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TrackGraphVisualizer.class, remap = false)
public class MixinTrackGraphVisualizer {
   @Unique
   private static boolean railways$isEnabled = false;

   @ModifyExpressionValue(method = "visualiseSignalEdgeGroups", at = @At(value = "CONSTANT", args = "floatValue=64f"))
   private static float fixYOffsetForMonorailTracks(float original, @Local TrackEdge edge) {
      return edge.getTrackMaterial() == CRTrackMaterials.MONORAIL ? 4.7F : original;
   }

   @Inject(method = "debugViewGraph", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;<init>(DDD)V", ordinal = 1, remap = true))
   private static void saveEdge(TrackGraph graph, boolean extended, CallbackInfo ci, @Local TrackEdge edge) {
      railways$isEnabled = ((ISwitchDisabledEdge)edge.getEdgeData()).isEnabled();
   }

   @ModifyExpressionValue(
      method = "debugViewGraph",
      at = @At(value = "FIELD", opcode = 180, target = "Lcom/simibubi/create/content/trains/graph/TrackGraph;color:Lnet/createmod/catnip/theme/Color;")
   )
   private static Color railways$replaceColor(Color original) {
      return railways$isEnabled ? original : Color.RED;
   }

   @WrapOperation(
      method = {"visualiseSignalEdgeGroups", "debugViewGraph"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/createmod/catnip/outliner/Outliner;showLine(Ljava/lang/Object;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;"
      ),
      require = 0,
      remap = true
   )
   private static OutlineParams railways$offsetLineVisualization(Outliner instance, Object slot, Vec3 start, Vec3 end, Operation<OutlineParams> original) {
      double offset = (Double)CRConfigs.client().trackOverlayOffset.get();
      return (OutlineParams)original.call(new Object[]{instance, slot, start.add(0.0, offset, 0.0), end.add(0.0, offset, 0.0)});
   }

   @WrapOperation(
      method = {"visualiseSignalEdgeGroups", "debugViewGraph"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/createmod/catnip/outliner/Outliner;showAABB(Ljava/lang/Object;Lnet/minecraft/world/phys/AABB;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;"
      ),
      require = 0,
      remap = true
   )
   private static OutlineParams railways$offsetAABBVisualization(Outliner instance, Object slot, AABB aabb, Operation<OutlineParams> original) {
      double offset = (Double)CRConfigs.client().trackOverlayOffset.get();
      return (OutlineParams)original.call(new Object[]{instance, slot, aabb.move(0.0, offset, 0.0)});
   }

   @WrapOperation(
      method = {"visualiseSignalEdgeGroups", "debugViewGraph"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/createmod/catnip/outliner/Outliner;showItem(Ljava/lang/Object;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/item/ItemStack;)Lnet/createmod/catnip/outliner/Outline$OutlineParams;"
      ),
      require = 0,
      remap = true
   )
   private static OutlineParams railways$offsetAABBVisualization(
      Outliner instance, Object slot, Vec3 pos, ItemStack itemStack, Operation<OutlineParams> original
   ) {
      double offset = (Double)CRConfigs.client().trackOverlayOffset.get();
      return (OutlineParams)original.call(new Object[]{instance, slot, pos.add(0.0, offset, 0.0), itemStack});
   }
}

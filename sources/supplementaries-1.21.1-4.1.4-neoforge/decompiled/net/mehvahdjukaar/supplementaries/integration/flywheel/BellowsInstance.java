package net.mehvahdjukaar.supplementaries.integration.flywheel;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.material.Material;
import dev.engine_room.flywheel.api.visual.DynamicVisual.Context;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.material.CutoutShaders;
import dev.engine_room.flywheel.lib.material.SimpleMaterial;
import dev.engine_room.flywheel.lib.model.part.InstanceTree;
import dev.engine_room.flywheel.lib.model.part.ModelTrees;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import java.util.function.Consumer;
import net.mehvahdjukaar.supplementaries.client.ModMaterials;
import net.mehvahdjukaar.supplementaries.common.block.blocks.BellowsBlock;
import net.mehvahdjukaar.supplementaries.common.block.tiles.BellowsBlockTile;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class BellowsInstance extends AbstractBlockEntityVisual<BellowsBlockTile> implements SimpleDynamicVisual {
   private static final Material MATERIAL = SimpleMaterial.builder()
      .cutout(CutoutShaders.ONE_TENTH)
      .texture(TextureAtlas.LOCATION_BLOCKS)
      .mipmap(false)
      .backfaceCulling(false)
      .build();
   private final InstanceTree instances;
   private final InstanceTree center;
   private final InstanceTree top;
   private final InstanceTree bottom;
   private final InstanceTree leather;
   private final Matrix4f initialPose;
   private float lastProgress = Float.NaN;

   public BellowsInstance(VisualizationContext ctx, BellowsBlockTile blockEntity, float partialTick) {
      super(ctx, blockEntity, partialTick);
      this.instances = InstanceTree.create(this.instancerProvider(), ModelTrees.of(ClientRegistry.BELLOWS_MODEL, ModMaterials.BELLOWS_MATERIAL, MATERIAL));
      this.leather = this.instances.child("leather");
      this.top = this.instances.child("top");
      this.bottom = this.instances.child("bottom");
      this.center = this.instances.child("center");
      this.initialPose = this.createInitialPose();
   }

   private Matrix4f createInitialPose() {
      BlockPos visualPosition = this.getVisualPosition();
      Quaternionf rotation = this.getDirection().getRotation();
      return new Matrix4f()
         .translate(visualPosition.getX(), visualPosition.getY(), visualPosition.getZ())
         .translate(0.5F, 0.5F, 0.5F)
         .scale(0.9995F)
         .rotate(rotation)
         .scale(1.0F, -1.0F, -1.0F)
         .translate(0.0F, -1.0F, 0.0F);
   }

   public void beginFrame(Context context) {
      float dh = ((BellowsBlockTile)this.blockEntity).getHeight(context.partialTick());
   }

   protected void _delete() {
      this.instances.delete();
   }

   public void updateLight(float v) {
      int packedLight = this.computePackedLight();
      this.instances.traverse(instance -> instance.light(packedLight).setChanged());
   }

   private Direction getDirection() {
      return (Direction)this.blockState.getValue(BellowsBlock.FACING);
   }

   public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
      this.instances.traverse(consumer);
   }
}

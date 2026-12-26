package dev.hz.blood;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Blood-only shape: visible snow, not the lower walking collision. Never mutates world physics. */
public final class SnowSurface {
    private static final VoxelShape[] LAYERS = new VoxelShape[9];
    static {
        LAYERS[0] = Shapes.empty();
        for (int i=1;i<=8;i++) LAYERS[i] = Shapes.box(0,0,0,1,i/8.0,1);
    }
    private SnowSurface() {}
    static int layers(BlockState state) {
        if (state.getBlock() instanceof SnowLayerBlock && state.hasProperty(SnowLayerBlock.LAYERS))
            return state.getValue(SnowLayerBlock.LAYERS);
        // SRM optional snow layers on fences/walls use their own 0..8 integer property.
        for (var property : state.getProperties()) {
            if (property instanceof IntegerProperty p && p.getName().equals("layers")
                    && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getNamespace().equals("snowrealmagic")) {
                return Math.clamp(state.getValue(p),0,8);
            }
        }
        return 0;
    }
    public static VoxelShape surface(BlockState state, VoxelShape collision) {
        int n=layers(state);
        return n<=0 ? collision : visibleLayer(collision,n,state.getBlock()==Blocks.SNOW);
    }
    // Geometry independent of the loader's registries: also exercised by the headless CI test.
    static VoxelShape visibleLayer(VoxelShape collision, int n, boolean vanilla) {
        if(n<=0)return collision;
        // Vanilla snow has no additional geometry; avoid repeated shape unions for every ray.
        if(vanilla)return LAYERS[n];
        return Shapes.or(collision,LAYERS[n]);
    }
    public static ClipContext flightContext(ClipContext original) {
        return new ClipContext(original.getFrom(),original.getTo(),ClipContext.Block.COLLIDER,ClipContext.Fluid.ANY,CollisionContext.empty()){
            @Override public VoxelShape getBlockShape(BlockState state,BlockGetter level,BlockPos pos){
                return SnowSurface.surface(state,super.getBlockShape(state,level,pos));
            }
        };
    }
    /** FieldMedicine's server ray must keep its original entity context and NONE fluid policy. */
    public static ClipContext medicalDripContext(ClipContext original) {
        return new ClipContext(original.getFrom(),original.getTo(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty()){
            @Override public VoxelShape getBlockShape(BlockState state,BlockGetter level,BlockPos pos){
                return SnowSurface.surface(state,original.getBlockShape(state,level,pos));
            }
            @Override public VoxelShape getFluidShape(FluidState state,BlockGetter level,BlockPos pos){
                return original.getFluidShape(state,level,pos);
            }
        };
    }
    public static VoxelShape collision(BlockState state, BlockGetter level, BlockPos pos) {
        return surface(state,state.getCollisionShape(level,pos));
    }
}

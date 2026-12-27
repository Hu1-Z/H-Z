package dev.hz.blood;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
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
    private static boolean isSnowRealMagic(BlockState state,String path) {
        var id=BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id.getNamespace().equals("snowrealmagic") && id.getPath().equals(path);
    }
    public static VoxelShape surface(BlockState state, BlockGetter level, BlockPos pos, VoxelShape collision) {
        // Snow Real Magic 12.2.8 has dedicated blocks with NO "layers" property:
        // their outline is the visible snow cap, while collision is deliberately bare.
        // On a stair the two top planes are y+0.625 and y+1.125; never flatten it.
        if(isSnowRealMagic(state,"slab") || isSnowRealMagic(state,"stairs"))
            return state.getShape(level,pos);
        int n=layers(state);
        return n<=0 ? collision : visibleLayer(collision,n,state.getBlock()==Blocks.SNOW);
    }
    /** The top face of a snow-covered upper stair may be inside the air block above it. */
    public static BlockPos faceOwner(BlockGetter level,BlockPos guessed,Direction direction,Vec3 point) {
        if(direction!=Direction.UP)return guessed;
        double localY=point.y-guessed.getY();
        // Vast majority of ordinary blood hits cannot belong to an overhanging stair.
        if(localY<0.0 || localY>0.17)return guessed;
        BlockPos below=guessed.below();
        BlockState stair=level.getBlockState(below);
        if(!isSnowRealMagic(stair,"stairs"))return guessed;
        BlockState upper=level.getBlockState(guessed);
        // Keep real upper surfaces (including a separate snow layer) and do not paint through solids.
        if(!upper.isAir() && !collision(upper,level,guessed).isEmpty())return guessed;
        return matchesRaisedTop(stair.getShape(level,below),below,point) ? below : guessed;
    }
    static boolean matchesRaisedTop(VoxelShape outline,BlockPos owner,Vec3 point) {
        double localY=point.y-owner.getY();
        if(localY<1.0 || localY>1.25)return false;
        // Exact X/Z column; a lower step is not a valid owner for an upper-step hit.
        double x=Math.clamp(point.x,owner.getX()+0.001,owner.getX()+0.999);
        double z=Math.clamp(point.z,owner.getZ()+0.001,owner.getZ()+0.999);
        BlockHitResult top=outline.clip(new Vec3(x,owner.getY()+1.6,z),new Vec3(x,owner.getY()-0.01,z),owner);
        return top!=null && top.getDirection()==Direction.UP && top.getLocation().y>owner.getY()+1.001
                // Short blood-flight rays may first collide from inside the protruding snow.
                // Accept the cap's actual thickness, but never a hit above it (apart from epsilon).
                && point.y<=top.getLocation().y+0.035;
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
                return SnowSurface.surface(state,level,pos,super.getBlockShape(state,level,pos));
            }
        };
    }
    /** FieldMedicine's server ray must keep its original entity context and NONE fluid policy. */
    public static ClipContext medicalDripContext(ClipContext original) {
        return new ClipContext(original.getFrom(),original.getTo(),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,CollisionContext.empty()){
            @Override public VoxelShape getBlockShape(BlockState state,BlockGetter level,BlockPos pos){
                return SnowSurface.surface(state,level,pos,original.getBlockShape(state,level,pos));
            }
            @Override public VoxelShape getFluidShape(FluidState state,BlockGetter level,BlockPos pos){
                return original.getFluidShape(state,level,pos);
            }
        };
    }
    public static VoxelShape collision(BlockState state, BlockGetter level, BlockPos pos) {
        return surface(state,level,pos,state.getCollisionShape(level,pos));
    }
}

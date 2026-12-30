package dev.hz.undead;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

final class SecurityBlock extends BaseEntityBlock {
    enum Kind { SMALL(9,false), LARGE(27,true), DOOR(0,true);
        final int slots; final boolean tall;
        Kind(int slots,boolean tall){this.slots=slots;this.tall=tall;}
    }
    private static final MapCodec<SecurityBlock> SMALL_CODEC=simpleCodec(p->new SecurityBlock(Kind.SMALL,p));
    private static final MapCodec<SecurityBlock> LARGE_CODEC=simpleCodec(p->new SecurityBlock(Kind.LARGE,p));
    private static final MapCodec<SecurityBlock> DOOR_CODEC=simpleCodec(p->new SecurityBlock(Kind.DOOR,p));
    static final DirectionProperty FACING=BlockStateProperties.HORIZONTAL_FACING;
    static final EnumProperty<DoubleBlockHalf> HALF=BlockStateProperties.DOUBLE_BLOCK_HALF;
    static final BooleanProperty OPEN=BlockStateProperties.OPEN;
    static final BooleanProperty DAMAGED=BooleanProperty.create("damaged");
    final Kind kind;
    SecurityBlock(Kind kind,Properties props){
        super(props);this.kind=kind;
        registerDefaultState(stateDefinition.any().setValue(FACING,Direction.NORTH).setValue(HALF,DoubleBlockHalf.LOWER).setValue(OPEN,false).setValue(DAMAGED,false));
    }
    @Override public MapCodec<SecurityBlock> codec(){return switch(kind){case SMALL->SMALL_CODEC;case LARGE->LARGE_CODEC;case DOOR->DOOR_CODEC;};}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block,BlockState> b){b.add(FACING,HALF,OPEN,DAMAGED);}
    @Override protected RenderShape getRenderShape(BlockState state){return RenderShape.MODEL;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){
        return state.getValue(HALF)==DoubleBlockHalf.LOWER?new SecurityEntity(pos,state):null;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        BlockPos pos=c.getClickedPos();
        if(kind.tall&&(pos.getY()>=c.getLevel().getMaxBuildHeight()-1||
            !c.getLevel().getBlockState(pos.above()).canBeReplaced(c)))return null;
        return defaultBlockState().setValue(FACING,c.getHorizontalDirection().getOpposite());
    }
    String placementError(ServerLevel l,BlockPos pos,ServerPlayer p,Direction facing){
        if(!Hearths.overworld(l))return "Сейфы и стальные двери доступны только в обычном мире.";
        HearthData data=HearthData.get(l);
        BlockPos hearth=data.claimAt(pos),upper=kind.tall?data.claimAt(pos.above()):hearth;
        if(!java.util.Objects.equals(hearth,upper))return "Обе части блока должны находиться в одной территории.";
        if(hearth==null&&kind!=Kind.DOOR&&!p.hasPermissions(2))return "Сейф устанавливается только на территории вашего Очага (вне базы — только администраторы).";
        if(hearth!=null&&data.raidActive(hearth,l.getGameTime()))return "Новые замки нельзя ставить во время рейда.";
        if(hearth!=null&&!p.getUUID().equals(data.owner(hearth)))return "Устанавливать замки здесь может только владелец Очага.";
        String zones=BuildZones.placement(l,pos,defaultBlockState().setValue(FACING,facing));
        if(zones==null&&kind.tall)zones=BuildZones.placement(l,pos.above(),defaultBlockState().setValue(FACING,facing).setValue(HALF,DoubleBlockHalf.UPPER));
        if(zones==null&&kind==Kind.DOOR)zones=BuildZones.doorPlacement(l,pos,facing);
        return zones;
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        if(level instanceof ServerLevel l&&placer instanceof ServerPlayer p&&level.getBlockEntity(pos) instanceof SecurityEntity lock){
            lock.initialize(p, HearthData.get(l).claimAt(pos));
            if(kind.tall)level.setBlock(pos.above(),state.setValue(HALF,DoubleBlockHalf.UPPER),3);
        }
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext ctx){
        Direction d=s.getValue(FACING);
        if(kind!=Kind.DOOR){
            int h=kind==Kind.SMALL?13:16;
            return switch(d){case NORTH->box(1,0,0,15,h,15);case EAST->box(1,0,1,16,h,15);
                case SOUTH->box(1,0,1,15,h,16);default->box(0,0,1,15,h,15);};
        }
        if(s.getValue(OPEN))d=d.getClockWise();
        return switch(d){case NORTH->box(0,0,0,16,16,3);case EAST->box(13,0,0,16,16,16);
            case SOUTH->box(0,0,13,16,16,16);default->box(0,0,0,3,16,16);};
    }
    @Override protected void tick(BlockState state,ServerLevel level,BlockPos pos,RandomSource random){
        if(state.getValue(HALF)==DoubleBlockHalf.LOWER&&level.getBlockEntity(pos) instanceof SecurityEntity lock)
            lock.tickSecurity(level);
    }
    static BlockPos bottom(BlockPos p,BlockState s){return s.getValue(HALF)==DoubleBlockHalf.UPPER?p.below():p;}
    static SecurityEntity lockAt(Level l,BlockPos pos){
        if(!l.hasChunkAt(pos))return null;
        BlockState s=l.getBlockState(pos);
        if(!(s.getBlock() instanceof SecurityBlock))return null;
        BlockPos bottom=bottom(pos,s);
        if(!l.hasChunkAt(bottom)||!(l.getBlockEntity(bottom) instanceof SecurityEntity lock))return null;
        return lock.getBlockState().is(s.getBlock())?lock:null;
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level level,BlockPos pos,Player player,InteractionHand hand,BlockHitResult hit){
        if(stack.is(UndeadItems.CHARGE.get())&&hand==InteractionHand.MAIN_HAND){
            if(player instanceof ServerPlayer p&&!RaidCharges.start(p,stack,RaidEquipmentRules.Charge.C4,hit))
                Hearths.tell(p,"Здесь нельзя установить заряд.");
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        RaidRules.Tool tool=Raids.tool(stack);
        if(tool==null||hand!=InteractionHand.MAIN_HAND)return super.useItemOn(stack,s,level,pos,player,hand,hit);
        if(level instanceof ServerLevel&&player instanceof ServerPlayer p){
            SecurityEntity lock=lockAt(level,pos);if(lock!=null)Raids.start(p,lock,stack,tool,hit);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level level,BlockPos p,Player player,BlockHitResult hit){
        if(level instanceof ServerLevel&&player instanceof ServerPlayer sp){
            SecurityEntity lock=lockAt(level,p);
            if(lock!=null&&lock.validNear(sp))lock.openKeypad(sp);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!next.is(this)){
            if(!level.isClientSide){
                if(old.getValue(HALF)==DoubleBlockHalf.LOWER && level.getBlockEntity(pos) instanceof SecurityEntity lock)lock.removedFromWorld();
                if(kind.tall){
                    boolean upper=old.getValue(HALF)==DoubleBlockHalf.UPPER;
                    BlockPos other=upper?pos.below():pos.above();
                    BlockState neighbor=level.getBlockState(other);
                    if(neighbor.is(this)&&neighbor.getValue(HALF)!=old.getValue(HALF))level.removeBlock(other,false);
                }
            }
            super.onRemove(old,level,pos,next,moving);
        }
    }
}


package dev.hz.undead;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.PistonEvent;

/** Fixed to the installation facing, not the animated OPEN property. */
final class BuildZones {
    record Box(BlockPos min,BlockPos max,boolean clear){}
    static List<Box> doorBoxes(BlockPos door,Direction facing){
        var out=new ArrayList<Box>(4);Direction left=facing.getClockWise();
        for(Direction side:List.of(facing,facing.getOpposite())){
            BlockPos a=door.relative(side).relative(left,-2),b=door.relative(side,2).relative(left,2).above();
            out.add(new Box(new BlockPos(Math.min(a.getX(),b.getX()),a.getY(),Math.min(a.getZ(),b.getZ())),
                new BlockPos(Math.max(a.getX(),b.getX()),b.getY(),Math.max(a.getZ(),b.getZ())),false));
            BlockPos clear=door.relative(side);out.add(new Box(clear,clear.above(),true));
        }
        return out;
    }
    static Box hearthBox(BlockPos hearth){return new Box(hearth.offset(-1,0,-1),hearth.offset(1,1,1),true);}
    static boolean contains(Box box,BlockPos p){
        return p.getX()>=box.min.getX()&&p.getX()<=box.max.getX()&&p.getY()>=box.min.getY()&&p.getY()<=box.max.getY()
            &&p.getZ()>=box.min.getZ()&&p.getZ()<=box.max.getZ();
    }
    static boolean steel(BlockState state){return state.getBlock() instanceof SecurityBlock security&&security.kind==SecurityBlock.Kind.DOOR;}
    static boolean solid(BlockState state){return state.isAir()==false;}
    static boolean prohibited(Box b,BlockState state){
        return b.clear?solid(state):steel(state)||ProtectionBlocks.tier(state)>=0;
    }
    static String hearthPlacement(ServerLevel l,BlockPos pos){
        for(BlockPos p:BlockPos.betweenClosed(pos.offset(-1,0,-1),pos.offset(1,1,1))){
            if(!l.hasChunkAt(p))return "Все клетки зоны Очага должны быть загружены.";
            if(!p.equals(pos)&&solid(l.getBlockState(p)))return "Очаг требует свободную площадку 3×3 высотой 2 блока.";
            if(p.getY()==pos.getY()&&!l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP))
                return "Под площадкой Очага 3×3 необходим сплошной пол.";
        }
        return null;
    }
    static String doorPlacement(ServerLevel l,BlockPos pos,Direction facing){
        for(Box box:doorBoxes(pos,facing))for(BlockPos p:BlockPos.betweenClosed(box.min,box.max)){
            if(!l.hasChunkAt(p))return "Все части зоны двери должны быть загружены.";
            if(prohibited(box,l.getBlockState(p)))return box.clear?"Освободите проход перед дверью и за ней.":"В зелёной зоне нельзя размещать укрепления и стальные двери.";
        }
        return null;
    }
    static String placement(ServerLevel l,BlockPos p,BlockState state){
        if(state.isAir())return null;
        HearthData data=HearthData.get(l);
        BlockPos h=data.claimAt(p);
        if(h!=null&&!p.equals(h)&&contains(hearthBox(h),p))return "Нельзя застраивать свободную зону Очага.";
        // Only 5×5×2 candidate lower door positions. No chunk generation or per-tick searches.
        for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)for(int y=-1;y<=0;y++){
            if(x==0&&z==0)continue;
            BlockPos door=p.offset(x,y,z);
            if(!l.hasChunkAt(door))continue;
            BlockState ds=l.getBlockState(door);
            if(!steel(ds)||ds.getValue(SecurityBlock.HALF)!=DoubleBlockHalf.LOWER)continue;
            for(Box b:doorBoxes(door,ds.getValue(SecurityBlock.FACING)))if(contains(b,p)&&prohibited(b,state))
                return b.clear?"Нельзя блокировать проход к стальной двери.":"В зелёной зоне нельзя ставить защитные блоки и стальные двери.";
        }
        return null;
    }
    private static String checkPlace(ServerLevel l,BlockPos p,BlockState state){
        if(!Hearths.overworld(l))return null;
        BlockPos h=HearthData.get(l).claimAt(p);
        if(h!=null&&HearthData.get(l).raidActive(h,l.getGameTime()))return "Строительство на базе запрещено во время рейда.";
        return placement(l,p,state);
    }
    static void place(BlockEvent.EntityPlaceEvent e){
        if(!(e.getLevel() instanceof ServerLevel l)||!Hearths.overworld(l))return;
        String error=checkPlace(l,e.getPos(),e.getPlacedBlock());
        if(error==null&&e instanceof BlockEvent.EntityMultiPlaceEvent multi)for(var snap:multi.getReplacedBlockSnapshots()){
            error=checkPlace(l,snap.getPos(),l.getBlockState(snap.getPos()));if(error!=null)break;
        }
        if(error!=null){e.setCanceled(true);if(e.getEntity() instanceof ServerPlayer p)Hearths.tell(p,error);}
    }
    static void breaking(BlockEvent.BreakEvent e){
        if(!(e.getLevel() instanceof ServerLevel l)||!Hearths.overworld(l))return;
        if(e.getPlayer().isCreative()&&e.getPlayer().hasPermissions(2))return;
        BlockPos h=HearthData.get(l).claimAt(e.getPos().above());
        if(h!=null&&e.getPos().getY()==h.getY()-1&&contains(hearthBox(h),e.getPos().above())){
            e.setCanceled(true);if(e.getPlayer() instanceof ServerPlayer p)Hearths.tell(p,"Пол под Очагом должен оставаться целым.");
        }
    }
    static void piston(PistonEvent.Pre e){
        if(!(e.getLevel() instanceof ServerLevel l)||!Hearths.overworld(l))return;
        var resolver=e.getStructureHelper();if(resolver==null||!resolver.resolve())return;
        Direction movement=resolver.getPushDirection();
        for(BlockPos p:resolver.getToPush()){
            BlockPos h=HearthData.get(l).claimAt(p);
            if(h!=null&&(HearthData.get(l).raidActive(h,l.getGameTime())||p.getY()==h.getY()-1&&contains(hearthBox(h),p.above()))){e.setCanceled(true);return;}
            if(checkPlace(l,p.relative(movement),l.getBlockState(p))!=null){e.setCanceled(true);return;}
        }
        for(BlockPos p:resolver.getToDestroy()){
            BlockPos h=HearthData.get(l).claimAt(p);
            if(h!=null&&(HearthData.get(l).raidActive(h,l.getGameTime())||p.getY()==h.getY()-1&&contains(hearthBox(h),p.above()))){e.setCanceled(true);return;}
        }
    }
}

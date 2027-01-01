package dev.hz.undead;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;

public final class HearthBlock extends AbstractFurnaceBlock {
    private static final MapCodec<HearthBlock> CODEC=simpleCodec(HearthBlock::new);
    private static final VoxelShape SHAPE=Shapes.or(box(2,4,2,14,13,14),box(6,13,6,10,16,10),
        box(2,0,2,4,4,4),box(12,0,2,14,4,4),box(2,0,12,4,4,14),box(12,0,12,14,4,14));
    HearthBlock(Properties properties){super(properties);}
    @Override public MapCodec<HearthBlock> codec(){return CODEC;}
    @Override protected VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context){return SHAPE;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new HearthEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide?null:createTickerHelper(type,Hearths.ENTITY.get(),HearthEntity::tick);
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState state,LivingEntity placer,ItemStack stack){
        if(level instanceof ServerLevel l && Hearths.overworld(l) && placer instanceof ServerPlayer player){
            if(Hearths.placementError(l,pos,player.getUUID())!=null||!HearthData.get(l).claim(pos,player.getUUID()))Hearths.tell(player,"Очаг не зарегистрирован. Проверьте владельца и границы.");
        }
    }
    @Override protected void openContainer(Level level,BlockPos pos,Player p){
        if(level instanceof ServerLevel l && p instanceof ServerPlayer player && Hearths.overworld(l)
            && level.getBlockEntity(pos) instanceof HearthEntity entity){
            if(entity.owner()==null){
                HearthData data=HearthData.get(l);
                String error=data.registered(pos)?(data.ownsAny(player.getUUID())?"У вас уже есть Очаг. В меню домашнего Очага выберите эту свободную цель по координатам: "+pos.toShortString()+". Расстояние не ограничено.":null):Hearths.placementError(l,pos,player.getUUID());
                if(error==null&&!data.registered(pos))error=BuildZones.hearthPlacement(l,pos);
                if(error!=null){Hearths.tell(player,error);return;}
                if(!HearthData.get(l).claim(pos,player.getUUID())){Hearths.tell(player,"Очаг недоступен: возможна бронь захватившей стороны.");return;}
                entity.clearTrust();
            }
            if(entity.canAccess(player)){player.openMenu(entity);entity.showInfo(player);}
            else entity.startCapture(player);
        }
    }
    @Override protected void onRemove(BlockState old,Level level,BlockPos pos,BlockState next,boolean moving){
        if(!next.is(this)){
            if(level instanceof ServerLevel l){
                if(level.getBlockEntity(pos) instanceof HearthEntity entity){
                    entity.cancelCapture("Очаг уничтожен.");
                    Containers.dropContents(level,pos,entity);
                    level.updateNeighbourForOutputSignal(pos,this);
                }
                HearthData.get(l).remove(pos);
            }
            level.removeBlockEntity(pos);
        }
    }
    @Override public void animateTick(BlockState state,Level level,BlockPos pos,RandomSource random){
        if(state.getValue(LIT)){
            if(random.nextInt(8)==0)level.playLocalSound(pos,SoundEvents.FURNACE_FIRE_CRACKLE,SoundSource.BLOCKS,0.6F,1.0F,false);
            level.addParticle(ParticleTypes.SMOKE,pos.getX()+0.5,pos.getY()+1.02,pos.getZ()+0.5,0,0.055,0);
        }
    }
}


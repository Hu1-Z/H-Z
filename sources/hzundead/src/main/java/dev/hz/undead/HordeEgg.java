package dev.hz.undead;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class HordeEgg extends Item {
    private static final int[] HEIGHTS={0,-1,1,-2,2,-3};
    private static final List<HordePlan.Offset> GROUP_OFFSETS=HordePlan.offsets(7);
    private static final List<HordePlan.Offset> SINGLE_OFFSETS=HordePlan.offsets(1);
    private final int horde;
    HordeEgg(int horde){super(new Item.Properties());this.horde=horde;}

    @Override public InteractionResult useOn(UseOnContext context){
        if(context.getLevel().isClientSide)return InteractionResult.SUCCESS;
        if(!(context.getLevel() instanceof ServerLevel level)||!(context.getPlayer() instanceof ServerPlayer player))return InteractionResult.FAIL;
        if(player.isSpectator()||!player.isAlive())return InteractionResult.FAIL;
        BlockPos origin=context.getClickedPos().relative(context.getClickedFace());
        if(!level.hasChunkAt(origin)||Sanctuary.inside(level,origin))return error(player,"safe");
        var planned=new ArrayList<Mob>();
        var members=HordePlan.members(horde);
        // No temporary mobs join the world during preflight. If a single
        // dependency is absent or location cannot fit the exact group, nothing spawns.
        for(String id:members){
            boolean infected=HordePlan.INFECTED.equals(id);
            ResourceLocation key=ResourceLocation.parse(infected?HordePlan.ZOMBIE:id);
            if(!BuiltInRegistries.ENTITY_TYPE.containsKey(key))return error(player,"missing",id);
            EntityType<?> type=BuiltInRegistries.ENTITY_TYPE.get(key);
            if(!(type.create(level) instanceof Mob mob))return error(player,"missing",id);
            if(infected)ZombieVariant.mark(mob);
            if(!place(level,mob,origin,planned,player))return error(player,"space");
            planned.add(mob);
        }
        // Keep ordinary zombies adult and unmodified by random jockey/equipment rules;
        // the native mutants and custom stalker get standard spawn initialization.
        for(Mob mob:planned)if(mob.getType()!=EntityType.ZOMBIE)
            mob.finalizeSpawn(level,level.getCurrentDifficultyAt(mob.blockPosition()),MobSpawnType.SPAWN_EGG,null);
        // Recheck actual dimensions after initialization.
        for(int i=0;i<planned.size();i++){
            Mob mob=planned.get(i);
            if(!valid(level,mob,origin,planned.subList(0,i)))return error(player,"space");
        }
        var added=new ArrayList<Mob>();
        for(Mob mob:planned){
            if(!level.addFreshEntity(mob)){
                for(Mob spawned:added)spawned.discard();
                return error(player,"cancelled");
            }
            added.add(mob);
        }
        if(!player.isCreative())context.getItemInHand().shrink(1);
        player.getCooldowns().addCooldown(this,10);
        player.displayClientMessage(Component.translatable("hint.hzundead.horde.spawned",planned.size()),true);
        return InteractionResult.CONSUME;
    }

    private boolean place(ServerLevel level,Mob mob,BlockPos origin,List<Mob> planned,ServerPlayer player){
        for(HordePlan.Offset offset:horde==0||horde==6?SINGLE_OFFSETS:GROUP_OFFSETS){
            for(int dy:HEIGHTS){
                BlockPos support=origin.offset(offset.x(),dy-1,offset.z());
                if(!level.hasChunkAt(support)||support.getY()<level.getMinBuildHeight()||support.getY()>=level.getMaxBuildHeight())continue;
                var shape=level.getBlockState(support).getCollisionShape(level,support);
                if(shape.isEmpty())continue;
                double y=support.getY()+shape.max(Direction.Axis.Y);
                mob.moveTo(support.getX()+.5,y,support.getZ()+.5,player.getYRot(),0);
                if(valid(level,mob,origin,planned))return true;
            }
        }
        return false;
    }

    private static boolean valid(ServerLevel level,Mob mob,BlockPos origin,List<Mob> planned){
        AABB box=mob.getBoundingBox();
        if(box.minY<level.getMinBuildHeight()||box.maxY>=level.getMaxBuildHeight()
            ||!level.getWorldBorder().isWithinBounds(box)
            ||!NightVision.loaded(level,new Vec3(box.minX,box.minY,box.minZ),new Vec3(box.maxX,box.maxY,box.maxZ))
            ||Sanctuary.inside(mob)||!Sanctuary.clear(level,Vec3.atCenterOf(origin),mob.position())
            ||!level.noCollision(mob,box)||level.containsAnyLiquid(box)
            ||level.noCollision(mob,box.move(0,-.08,0)))return false;
        // Don't scatter a horde across walls or onto the roof of the clicked room.
        Vec3 from=Vec3.atCenterOf(origin),to=mob.position().add(0,Math.min(.5,mob.getBbHeight()*.5),0);
        if(!NightVision.loaded(level,from,to)||level.clip(new ClipContext(from,to,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,mob)).getType()!=HitResult.Type.MISS)return false;
        // Exclude other living entities (noCollision is not sufficient for every mob).
        if(!level.getEntities(mob,box.inflate(.10),e->e instanceof net.minecraft.world.entity.LivingEntity && e.isAlive()).isEmpty())return false;
        for(Mob other:planned)if(other.getBoundingBox().inflate(.12).intersects(box))return false;
        for(double x:new double[]{box.minX+1e-4,box.maxX-1e-4})for(double z:new double[]{box.minZ+1e-4,box.maxZ-1e-4}){
            if(Sanctuary.inside(level,BlockPos.containing(x,box.minY,z)))return false;
        }
        return true;
    }

    private static InteractionResult error(ServerPlayer player,String key,Object... values){
        player.displayClientMessage(Component.translatable("hint.hzundead.horde."+key,values),true);return InteractionResult.FAIL;
    }

    @Override public void appendHoverText(ItemStack stack,TooltipContext context,List<Component> lines,TooltipFlag flag){
        int[] counts=HordePlan.counts(horde);
        for(int i=0;i<counts.length;i++)if(counts[i]>0)lines.add(Component.translatable("tooltip.hzundead.horde.member",
                counts[i],Component.translatable("tooltip.hzundead.horde.type."+i)));
        lines.add(Component.translatable("tooltip.hzundead.horde.use"));
    }
}

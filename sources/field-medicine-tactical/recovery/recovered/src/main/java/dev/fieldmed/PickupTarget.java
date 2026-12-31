package dev.fieldmed;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Same shared client/server four-block selection as Kit.target, but only
 * physical collision shapes block the interaction ray. Grass has no collider. */
public final class PickupTarget {
    private PickupTarget(){}
    public static Entity find(Player player,boolean includeItems){
        Vec3 eye=player.getEyePosition();
        Vec3 end=eye.add(player.getLookAngle().scale(4.0));
        HitResult block=player.level().clip(new ClipContext(eye,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
        if(block.getType()==HitResult.Type.BLOCK)end=block.getLocation();
        Entity best=null;
        double distance=eye.distanceToSqr(end);
        for(Entity candidate:player.level().getEntities(player,player.getBoundingBox().expandTowards(end.subtract(eye)).inflate(.4))){
            if(!candidate.isAlive()||!(candidate instanceof Remains remains&&!remains.body()||includeItems&&candidate instanceof ItemEntity))continue;
            AABB box=candidate.getBoundingBox().inflate(.15);
            Vec3 hit=box.contains(eye)?eye:box.clip(eye,end).orElse(null);
            if(hit!=null&&eye.distanceToSqr(hit)<=distance){best=candidate;distance=eye.distanceToSqr(hit);}
        }
        return best;
    }
}

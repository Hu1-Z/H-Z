package dev.hz.undead;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Keep the vanilla zombie identity, model, equipment layer and texture resolver (including TZP).
 * Persistent data changes behavior only. No replacement entity, no extra natural spawn. */
final class ZombieVariant {
    private static final String FLAG="hzundead_fast_infected";
    private static final ResourceLocation SPEED=ResourceLocation.fromNamespaceAndPath("hzundead","infected_speed");
    static final double BASE_SPEED=.36;
    private static final ResourceLocation BURST=ResourceLocation.fromNamespaceAndPath("hzundead","infected_burst");
    static void burst(Mob m,boolean active){
        var speed=m.getAttribute(Attributes.MOVEMENT_SPEED);if(speed==null)return;
        if(!active){speed.removeModifier(BURST);return;}
        if(speed.getModifier(BURST)==null)speed.addTransientModifier(new AttributeModifier(BURST,.022,AttributeModifier.Operation.ADD_VALUE));
    }
    private ZombieVariant(){}
    static boolean is(Mob m){return m.getType()==EntityType.ZOMBIE&&m.getPersistentData().getBoolean(FLAG);}
    static void mark(Mob m){if(m.getType()==EntityType.ZOMBIE)m.getPersistentData().putBoolean(FLAG,true);}
    static int kind(Mob m){return m.getType()!=EntityType.ZOMBIE?ZombieMix.OTHER:is(m)?ZombieMix.INFECTED:ZombieMix.NORMAL;}
    static void apply(Mob m){
        if(!is(m)||!(m instanceof Zombie z))return;
        // The variant is an adult, not a baby speed roll. Preserve health, weapon
        // damage and existing difficulty modifiers; adjust only locomotion.
        if(z.isBaby())z.setBaby(false);
        var speed=m.getAttribute(Attributes.MOVEMENT_SPEED);
        if(speed!=null){
            speed.removeModifier(SPEED);
            speed.addTransientModifier(new AttributeModifier(SPEED,BASE_SPEED-speed.getBaseValue(),AttributeModifier.Operation.ADD_VALUE));
        }
        z.setCanBreakDoors(false); // the region-aware siege goal owns the allowed door breaks
        var follow=m.getAttribute(Attributes.FOLLOW_RANGE);
        if(follow!=null&&follow.getBaseValue()<48)follow.setBaseValue(48);
    }
}

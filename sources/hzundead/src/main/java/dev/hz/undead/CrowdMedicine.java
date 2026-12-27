package dev.hz.undead;

import com.mojang.logging.LogUtils;
import dev.fieldmed.BodyPart;
import dev.fieldmed.FieldMedicine;
import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;

/** Read-only bridge to the pinned FieldMedicine limb state. No medical state mutations. */
final class CrowdMedicine {
    private static Method state,grade,enabled;
    private static boolean resolved,failed;
    static double effort(ServerPlayer player,boolean legs){
        if(failed)return 1;
        try{
            if(!resolved){
                state=FieldMedicine.class.getDeclaredMethod("state",ServerPlayer.class);
                grade=state.getReturnType().getDeclaredMethod("grade",BodyPart.class);
                enabled=FieldMedicine.class.getDeclaredMethod("enabled",ServerPlayer.class);
                if(!state.trySetAccessible()||!grade.trySetAccessible()||!enabled.trySetAccessible())
                    throw new IllegalStateException("FieldMedicine limb accessors inaccessible");
                resolved=true;
            }
            if(!Boolean.TRUE.equals(enabled.invoke(null,player)))return 1;
            Object health=state.invoke(null,player);
            return CrowdRules.effort(worst(health,BodyPart.ARMS),worst(health,BodyPart.LEGS),legs);
        }catch(ReflectiveOperationException|RuntimeException ex){
            failed=true;
            LogUtils.getLogger().error("HZUndead: FieldMedicine limb resistance unavailable; using neutral resistance.",ex);
            return 1;
        }
    }
    private static int worst(Object hp,BodyPart[] parts) throws ReflectiveOperationException{
        int worst=0;
        for(BodyPart limb:parts){
            int severity=switch(((Enum<?>)grade.invoke(hp,limb)).name()){
                case "GREY" -> 3;case "RED" -> 2;case "YELLOW" -> 1;default -> 0;
            };
            worst=Math.max(worst,severity);
        }
        return worst;
    }
}

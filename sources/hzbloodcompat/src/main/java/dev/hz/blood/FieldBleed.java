package dev.hz.blood;

import java.lang.reflect.Method;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

/** Read only the actual FieldMedicine value; do not infer bleeding from vanilla HP or modify state. */
final class FieldBleed {
    private static final Logger LOG=LogUtils.getLogger();
    private static Method state,bleed;
    private static boolean resolved,failed;
    private FieldBleed(){}
    static int level(ServerPlayer player) {
        if(!player.isAlive() || player.isCreative() || player.isSpectator())return 0;
        if(failed)return 0;
        try {
            if(!resolved){
                Class<?> medicine=Class.forName("dev.fieldmed.FieldMedicine");
                state=medicine.getDeclaredMethod("state",ServerPlayer.class);
                bleed=state.getReturnType().getDeclaredMethod("bleedLevel");
                if(bleed.getReturnType()!=int.class || !state.trySetAccessible() || !bleed.trySetAccessible())
                    throw new IllegalStateException("FieldMedicine bleed accessor is inaccessible");
                resolved=true;
            }
            return BleedPolicy.clamp((int)bleed.invoke(state.invoke(null,player)));
        }catch(ReflectiveOperationException|RuntimeException e){
            failed=true;
            LOG.error("H-Z Blood Compat could not read FieldMedicine 1.9.0-alpha.12 bleeding. Player sprays are disabled.",e);
            return 0;
        }
    }
}

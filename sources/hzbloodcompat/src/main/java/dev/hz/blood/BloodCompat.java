package dev.hz.blood;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod("hzbloodcompat")
public final class BloodCompat {
    public BloodCompat(IEventBus modBus) {
        modBus.addListener(BleedSync::register);
        modBus.addListener(TrailNetwork::register);
        var bus=NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST,BleedSync::tick);
        bus.addListener(EventPriority.LOWEST,BleedSync::afterDamage);
        bus.addListener(BleedSync::tracking);
        bus.addListener(BleedSync::login);
        bus.addListener(BleedSync::logout);
        bus.addListener(BleedSync::respawn);
        bus.addListener(BleedSync::dimension);
        bus.addListener(BleedSync::leave);
        bus.addListener(BleedSync::unload);
        bus.addListener(BleedSync::stop);
    }
}

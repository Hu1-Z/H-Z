package me.xjqsh.lrtactical;

import me.xjqsh.lrtactical.config.ClientConfig;
import me.xjqsh.lrtactical.config.CommonConfig;
import me.xjqsh.lrtactical.config.ServerConfig;
import me.xjqsh.lrtactical.init.ModAttachments;
import me.xjqsh.lrtactical.init.ModCustomTypes;
import me.xjqsh.lrtactical.init.ModEffects;
import me.xjqsh.lrtactical.init.ModEntities;
import me.xjqsh.lrtactical.init.ModItems;
import me.xjqsh.lrtactical.init.ModParticleTypes;
import me.xjqsh.lrtactical.init.ModSounds;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("lrtactical")
public class EquipmentMod {
   public static final String MOD_ID = "lrtactical";
   public static final Logger LOGGER = LogManager.getLogger("lrtactical");

   public EquipmentMod(IEventBus modEventBus, ModContainer container) {
      container.registerConfig(Type.CLIENT, ClientConfig.init());
      container.registerConfig(Type.COMMON, CommonConfig.init());
      container.registerConfig(Type.SERVER, ServerConfig.init());
      ModAttachments.TYPES.register(modEventBus);
      ModItems.TABS.register(modEventBus);
      ModItems.ITEMS.register(modEventBus);
      ModEntities.ENTITY_TYPES.register(modEventBus);
      ModParticleTypes.PARTICLE_TYPES.register(modEventBus);
      ModEffects.EFFECTS.register(modEventBus);
      ModCustomTypes.THROWABLE_TYPES.register(modEventBus);
      ModCustomTypes.MELEE_WEAPON_TYPES.register(modEventBus);
      ModSounds.SOUNDS.register(modEventBus);
   }
}

package me.xjqsh.lrtactical.resource;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.util.Collection;
import java.util.Map;
import java.util.function.Consumer;
import me.xjqsh.lrtactical.api.collision.ITargetFilter;
import me.xjqsh.lrtactical.item.consumable.ConsumableData;
import me.xjqsh.lrtactical.item.index.ConsumableIndex;
import me.xjqsh.lrtactical.item.index.MeleeWeaponIndex;
import me.xjqsh.lrtactical.item.index.ThrowableIndex;
import me.xjqsh.lrtactical.item.melee.AttributeData;
import me.xjqsh.lrtactical.item.melee.CombatData;
import me.xjqsh.lrtactical.item.throwable.area.EffectCloudThrowableData;
import me.xjqsh.lrtactical.network.DataType;
import me.xjqsh.lrtactical.network.NetworkHandler;
import me.xjqsh.lrtactical.network.message.SPackSyncMessage;
import me.xjqsh.lrtactical.resource.manager.ConsumableIndexManager;
import me.xjqsh.lrtactical.resource.manager.MeleeIndexManager;
import me.xjqsh.lrtactical.resource.manager.ThrowableIndexManager;
import me.xjqsh.lrtactical.resource.serializer.ParticleOptionsDeserializer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceLocation.Serializer;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@EventBusSubscriber
public class CommonAssetsManager implements ICommonResourceProvider {
   public static CommonAssetsManager INSTANCE;
   public static Gson GSON = new GsonBuilder()
      .registerTypeAdapter(ResourceLocation.class, new Serializer())
      .registerTypeAdapter(ConsumableData.RemoveEffectSelector.class, new ConsumableData.RemoveEffectSelector.Deserializer())
      .registerTypeAdapter(CombatData.class, new CombatData.Deserializer())
      .registerTypeAdapter(ITargetFilter.class, new ITargetFilter.Deserializer())
      .registerTypeAdapter(AttributeData.class, new AttributeData.Deserializer())
      .registerTypeAdapter(ParticleOptions.class, new ParticleOptionsDeserializer())
      .registerTypeAdapter(EffectCloudThrowableData.EffectData.class, new EffectCloudThrowableData.EffectDataDeSerializer())
      .create();
   public ThrowableIndexManager throwableIndexManager;
   public MeleeIndexManager meleeIndexManager;
   public ConsumableIndexManager consumableIndexManager;

   private CommonAssetsManager() {
   }

   public static ICommonResourceProvider get() {
      return INSTANCE == null ? CommonNetworkCache.INSTANCE : INSTANCE;
   }

   private void reloadAndRegister(Consumer<PreparableReloadListener> register) {
      this.consumableIndexManager = new ConsumableIndexManager(GSON);
      this.throwableIndexManager = new ThrowableIndexManager(GSON);
      this.meleeIndexManager = new MeleeIndexManager(GSON);
      register.accept(this.consumableIndexManager);
      register.accept(this.throwableIndexManager);
      register.accept(this.meleeIndexManager);
   }

   public Map<DataType, Map<ResourceLocation, String>> toNetwork() {
      Builder<DataType, Map<ResourceLocation, String>> builder = ImmutableMap.builder();
      builder.put(DataType.CONSUMABLE_INDEX, this.consumableIndexManager.getCache());
      builder.put(DataType.THROWABLE_INDEX, this.throwableIndexManager.getCache());
      builder.put(DataType.MELEE_INDEX, this.meleeIndexManager.getCache());
      return builder.build();
   }

   @Override
   public ConsumableIndex getConsumableIndex(ResourceLocation id) {
      return (ConsumableIndex)this.consumableIndexManager.getData(id);
   }

   @Override
   public Collection<ConsumableIndex> getConsumableIndexes() {
      return this.consumableIndexManager.getAllData().values();
   }

   @Override
   public ThrowableIndex<?, ?> getThrowableIndex(ResourceLocation id) {
      return (ThrowableIndex<?, ?>)this.throwableIndexManager.getData(id);
   }

   @Override
   public Collection<ThrowableIndex<?, ?>> getThrowableIndexes() {
      return this.throwableIndexManager.getAllData().values();
   }

   @Override
   public MeleeWeaponIndex<?> getMeleeIndex(ResourceLocation id) {
      return (MeleeWeaponIndex<?>)this.meleeIndexManager.getData(id);
   }

   @Override
   public Collection<MeleeWeaponIndex<?>> getMeleeIndexes() {
      return this.meleeIndexManager.getAllData().values();
   }

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      CommonAssetsManager commonAssetsManager = new CommonAssetsManager();
      commonAssetsManager.reloadAndRegister(event::addListener);
      INSTANCE = commonAssetsManager;
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      INSTANCE = null;
   }

   @SubscribeEvent
   public static void OnDatapackSync(OnDatapackSyncEvent event) {
      if (INSTANCE != null) {
         SPackSyncMessage msg = new SPackSyncMessage(INSTANCE.toNetwork());
         if (event.getPlayer() != null) {
            NetworkHandler.sendToClientPlayer(msg, event.getPlayer());
         } else {
            event.getPlayerList().getPlayers().forEach(player -> NetworkHandler.sendToClientPlayer(msg, player));
         }
      }
   }
}

package com.tacz.guns.resource;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.tacz.guns.api.vmlib.LuaGunLogicConstant;
import com.tacz.guns.api.vmlib.LuaLibrary;
import com.tacz.guns.crafting.GunSmithTableIngredient;
import com.tacz.guns.crafting.GunSmithTableRecipe;
import com.tacz.guns.crafting.result.GunSmithTableResult;
import com.tacz.guns.init.ModRecipe;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.network.message.ServerMessageSyncGunPack;
import com.tacz.guns.resource.filter.RecipeFilter;
import com.tacz.guns.resource.index.CommonAmmoIndex;
import com.tacz.guns.resource.index.CommonAttachmentIndex;
import com.tacz.guns.resource.index.CommonAttachmentVariantIndex;
import com.tacz.guns.resource.index.CommonBlockIndex;
import com.tacz.guns.resource.index.CommonGunIndex;
import com.tacz.guns.resource.index.CommonSlotAdapterIndex;
import com.tacz.guns.resource.manager.AttachmentDataManager;
import com.tacz.guns.resource.manager.AttachmentsTagManager;
import com.tacz.guns.resource.manager.CommonDataManager;
import com.tacz.guns.resource.manager.GunDataManager;
import com.tacz.guns.resource.manager.GunIndexManager;
import com.tacz.guns.resource.manager.INetworkCacheReloadListener;
import com.tacz.guns.resource.manager.LootInjectionManager;
import com.tacz.guns.resource.manager.RecipeFilterManager;
import com.tacz.guns.resource.manager.ScriptManager;
import com.tacz.guns.resource.network.CommonNetworkCache;
import com.tacz.guns.resource.network.DataType;
import com.tacz.guns.resource.pojo.AttachmentVariantIndexPOJO;
import com.tacz.guns.resource.pojo.SlotAdapterIndexPOJO;
import com.tacz.guns.resource.pojo.data.attachment.AttachmentData;
import com.tacz.guns.resource.pojo.data.attachment.SlotAdapterData;
import com.tacz.guns.resource.pojo.data.attachment.VariantData;
import com.tacz.guns.resource.pojo.data.block.BlockData;
import com.tacz.guns.resource.pojo.data.block.TabConfig;
import com.tacz.guns.resource.pojo.data.gun.BuiltInAttachment;
import com.tacz.guns.resource.pojo.data.gun.ExtraDamage;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.resource.pojo.data.gun.Ignite;
import com.tacz.guns.resource.pojo.data.loot.LootTableInjection;
import com.tacz.guns.resource.serialize.BuiltInAttachmentSerializer;
import com.tacz.guns.resource.serialize.CommonAmmoIndexSerializer;
import com.tacz.guns.resource.serialize.CommonAttachmentIndexSerializer;
import com.tacz.guns.resource.serialize.CommonBlockIndexSerializer;
import com.tacz.guns.resource.serialize.CommonGunIndexSerializer;
import com.tacz.guns.resource.serialize.DistanceDamagePairSerializer;
import com.tacz.guns.resource.serialize.GunSmithTableIngredientSerializer;
import com.tacz.guns.resource.serialize.GunSmithTableResultSerializer;
import com.tacz.guns.resource.serialize.IgniteSerializer;
import com.tacz.guns.resource.serialize.PairSerializer;
import com.tacz.guns.resource.serialize.Vec3Serializer;
import com.tacz.guns.util.AllowAttachmentTagMatcher;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceLocation.Serializer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent.UpdateCause;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;
import org.luaj.vm2.LuaTable;

@EventBusSubscriber
public class CommonAssetsManager implements ICommonResourceProvider {
   private static CommonAssetsManager INSTANCE;
   public static final Gson GSON = new GsonBuilder()
      .registerTypeAdapter(ResourceLocation.class, new Serializer())
      .registerTypeAdapter(Pair.class, new PairSerializer())
      .registerTypeAdapter(GunSmithTableIngredient.class, new GunSmithTableIngredientSerializer())
      .registerTypeAdapter(GunSmithTableResult.class, new GunSmithTableResultSerializer())
      .registerTypeAdapter(BuiltInAttachment.class, new BuiltInAttachmentSerializer())
      .registerTypeAdapter(ExtraDamage.DistanceDamagePair.class, new DistanceDamagePairSerializer())
      .registerTypeAdapter(Vec3.class, new Vec3Serializer())
      .registerTypeAdapter(Ignite.class, new IgniteSerializer())
      .registerTypeAdapter(RecipeFilter.class, new RecipeFilter.Deserializer())
      .registerTypeAdapter(CommonGunIndex.class, new CommonGunIndexSerializer())
      .registerTypeAdapter(CommonAmmoIndex.class, new CommonAmmoIndexSerializer())
      .registerTypeAdapter(CommonAttachmentIndex.class, new CommonAttachmentIndexSerializer())
      .registerTypeAdapter(CommonBlockIndex.class, new CommonBlockIndexSerializer())
      .registerTypeAdapter(TabConfig.class, new TabConfig.Deserializer())
      .create();
   private final List<INetworkCacheReloadListener> listeners = new ArrayList<>();
   private List<ServerMessageSyncGunPack> networkSyncMessages = List.of();
   private CommonDataManager<GunData> gunData;
   private CommonDataManager<AttachmentData> attachmentData;
   private CommonDataManager<VariantData> attachmentVariantData;
   private CommonDataManager<SlotAdapterData> slotAdapterData;
   private CommonDataManager<BlockData> blockData;
   private CommonDataManager<CommonAmmoIndex> ammoIndex;
   private CommonDataManager<CommonGunIndex> gunIndex;
   private CommonDataManager<CommonAttachmentIndex> attachmentIndex;
   private CommonDataManager<CommonAttachmentVariantIndex> attachmentVariantIndex;
   private CommonDataManager<CommonSlotAdapterIndex> slotAdapterIndex;
   private CommonDataManager<CommonBlockIndex> blockIndex;
   private RecipeFilterManager recipeFilterManager;
   private LootInjectionManager lootInjectionManager;
   private AttachmentsTagManager attachmentsTagManager;
   List<LuaLibrary> libList = List.of(new LuaGunLogicConstant());
   private final ScriptManager scriptManager = new ScriptManager(new FileToIdConverter("scripts", ".lua"), this.libList);
   public RecipeManager recipeManager;

   public void reloadAndRegister(Consumer<PreparableReloadListener> register) {
      this.gunData = this.register(new GunDataManager());
      this.attachmentData = this.register(new AttachmentDataManager());
      this.attachmentVariantData = this.register(
         new CommonDataManager<>(DataType.ATTACHMENT_VARIANT_DATA, VariantData.class, GSON, "data/attachment_variants", "AttachmentVariantDataLoader")
      );
      this.slotAdapterData = this.register(
         new CommonDataManager<>(DataType.SLOT_ADAPTER_DATA, SlotAdapterData.class, GSON, "data/slot_adapters", "SlotAdapterDataLoader")
      );
      this.attachmentsTagManager = this.register(new AttachmentsTagManager());
      this.recipeFilterManager = this.register(new RecipeFilterManager());
      this.lootInjectionManager = new LootInjectionManager();
      register.accept(this.lootInjectionManager);
      this.blockData = this.register(new CommonDataManager<>(DataType.BLOCK_DATA, BlockData.class, GSON, "data/blocks", "BlockDataLoader"));
      register.accept(this.scriptManager);
      this.ammoIndex = this.register(new CommonDataManager<>(DataType.AMMO_INDEX, CommonAmmoIndex.class, GSON, "index/ammo", "AmmoIndexLoader"));
      this.gunIndex = this.register(new GunIndexManager());
      this.attachmentIndex = this.register(
         new CommonDataManager<>(DataType.ATTACHMENT_INDEX, CommonAttachmentIndex.class, GSON, "index/attachments", "AttachmentIndexLoader")
      );
      this.attachmentVariantIndex = this.register(
         new CommonDataManager<CommonAttachmentVariantIndex>(
            DataType.ATTACHMENT_VARIANT_INDEX, CommonAttachmentVariantIndex.class, GSON, "index/attachment_variants", "AttachmentVariantIndexLoader"
         ) {
            protected CommonAttachmentVariantIndex parseJson(JsonElement element) {
               return CommonAttachmentVariantIndex.getInstance((AttachmentVariantIndexPOJO)this.getGson().fromJson(element, AttachmentVariantIndexPOJO.class));
            }
         }
      );
      this.slotAdapterIndex = this.register(
         new CommonDataManager<CommonSlotAdapterIndex>(
            DataType.SLOT_ADAPTER_INDEX, CommonSlotAdapterIndex.class, GSON, "index/slot_adapters", "SlotAdapterIndexLoader"
         ) {
            protected CommonSlotAdapterIndex parseJson(JsonElement element) {
               return CommonSlotAdapterIndex.getInstance((SlotAdapterIndexPOJO)this.getGson().fromJson(element, SlotAdapterIndexPOJO.class));
            }
         }
      );
      this.blockIndex = this.register(new CommonDataManager<>(DataType.BLOCK_INDEX, CommonBlockIndex.class, GSON, "index/blocks", "BlockIndexLoader"));
      this.listeners.forEach(register);
      register.accept(
         (barrier, resourceManager, preparationProfiler, reloadProfiler, backgroundExecutor, gameExecutor) -> barrier.wait(void.class).thenRunAsync(() -> {
            AllowAttachmentTagMatcher.resetCache();
            this.networkSyncMessages = ServerMessageSyncGunPack.createMessages(this.getNetworkCache());
         }, gameExecutor)
      );
   }

   private <T extends INetworkCacheReloadListener> T register(T listener) {
      this.listeners.add(listener);
      return listener;
   }

   public Map<DataType, Map<ResourceLocation, String>> getNetworkCache() {
      Builder<DataType, Map<ResourceLocation, String>> builder = ImmutableMap.builder();

      for (INetworkCacheReloadListener listener : this.listeners) {
         builder.put(listener.getType(), listener.getNetworkCache());
      }

      return builder.build();
   }

   @Nullable
   @Override
   public GunData getGunData(ResourceLocation id) {
      return this.gunData.getData(id);
   }

   @Nullable
   @Override
   public AttachmentData getAttachmentData(ResourceLocation id) {
      return this.attachmentData.getData(id);
   }

   @Nullable
   @Override
   public VariantData getAttachmentVariantData(ResourceLocation id) {
      return this.attachmentVariantData.getData(id);
   }

   @Nullable
   @Override
   public SlotAdapterData getSlotAdapterData(ResourceLocation id) {
      return this.slotAdapterData.getData(id);
   }

   @Nullable
   @Override
   public BlockData getBlockData(ResourceLocation id) {
      return this.blockData.getData(id);
   }

   @Nullable
   @Override
   public RecipeFilter getRecipeFilter(ResourceLocation id) {
      return this.recipeFilterManager.getFilter(id);
   }

   public List<LootTableInjection> getLootTableInjections(ResourceLocation lootTable) {
      return this.lootInjectionManager == null ? List.of() : this.lootInjectionManager.getInjections(lootTable);
   }

   @Nullable
   @Override
   public CommonGunIndex getGunIndex(ResourceLocation gunId) {
      return this.gunIndex.getData(gunId);
   }

   @Override
   public Set<Entry<ResourceLocation, CommonGunIndex>> getAllGuns() {
      return this.gunIndex.getAllData().entrySet();
   }

   @Nullable
   @Override
   public CommonAmmoIndex getAmmoIndex(ResourceLocation ammoId) {
      return this.ammoIndex.getData(ammoId);
   }

   @Override
   public Set<Entry<ResourceLocation, CommonAmmoIndex>> getAllAmmos() {
      return this.ammoIndex.getAllData().entrySet();
   }

   @Nullable
   @Override
   public CommonAttachmentIndex getAttachmentIndex(ResourceLocation attachmentId) {
      return this.attachmentIndex.getData(attachmentId);
   }

   @Nullable
   @Override
   public CommonAttachmentVariantIndex getAttachmentVariantIndex(ResourceLocation variantId) {
      return this.attachmentVariantIndex.getData(variantId);
   }

   @Nullable
   @Override
   public CommonSlotAdapterIndex getSlotAdapterIndex(ResourceLocation adapterId) {
      return this.slotAdapterIndex.getData(adapterId);
   }

   @Override
   public Set<Entry<ResourceLocation, CommonAttachmentIndex>> getAllAttachments() {
      return this.attachmentIndex.getAllData().entrySet();
   }

   @Override
   public Set<Entry<ResourceLocation, CommonAttachmentVariantIndex>> getAllAttachmentVariants() {
      return this.attachmentVariantIndex.getAllData().entrySet();
   }

   @Override
   public Set<Entry<ResourceLocation, CommonSlotAdapterIndex>> getAllSlotAdapters() {
      return this.slotAdapterIndex.getAllData().entrySet();
   }

   @Override
   public LuaTable getScript(ResourceLocation scriptId) {
      return this.scriptManager.getScript(scriptId);
   }

   @Nullable
   @Override
   public CommonBlockIndex getBlockIndex(ResourceLocation blockId) {
      return this.blockIndex.getData(blockId);
   }

   @Override
   public Set<Entry<ResourceLocation, CommonBlockIndex>> getAllBlocks() {
      return this.blockIndex.getAllData().entrySet();
   }

   @Override
   public Set<String> getAttachmentTags(ResourceLocation registryName) {
      return this.attachmentsTagManager.getAttachmentTags(registryName);
   }

   @Override
   public Set<String> getAllowAttachmentTags(ResourceLocation registryName) {
      return this.attachmentsTagManager.getAllowAttachmentTags(registryName);
   }

   @Nullable
   public static CommonAssetsManager getInstance() {
      return INSTANCE;
   }

   public static void clearInstance() {
      INSTANCE = null;
   }

   public static ICommonResourceProvider get() {
      return INSTANCE == null ? CommonNetworkCache.INSTANCE : INSTANCE;
   }

   @SubscribeEvent
   public static void onReload(AddReloadListenerEvent event) {
      CommonAssetsManager commonAssetsManager = new CommonAssetsManager();
      commonAssetsManager.reloadAndRegister(event::addListener);
      INSTANCE = commonAssetsManager;
      INSTANCE.recipeManager = event.getServerResources().getRecipeManager();
   }

   @SubscribeEvent
   public static void onReload(TagsUpdatedEvent event) {
      if (event.getUpdateCause() == UpdateCause.SERVER_DATA_LOAD && getInstance() != null && getInstance().recipeManager != null) {
         for (GunSmithTableRecipe recipe : getInstance()
            .recipeManager
            .getAllRecipesFor((RecipeType)ModRecipe.GUN_SMITH_TABLE_CRAFTING.get())
            .stream()
            .map(RecipeHolder::value)
            .toList()) {
            recipe.init(event.getRegistryAccess());
         }
      }
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      clearInstance();
   }

   @SubscribeEvent
   public static void OnDatapackSync(OnDatapackSyncEvent event) {
      CommonAssetsManager manager = getInstance();
      if (manager != null) {
         if (event.getPlayer() != null) {
            manager.networkSyncMessages.forEach(message -> NetworkHandler.sendToClientPlayer(message, event.getPlayer()));
         } else {
            event.getPlayerList()
               .getPlayers()
               .forEach(player -> manager.networkSyncMessages.forEach(message -> NetworkHandler.sendToClientPlayer(message, player)));
         }
      }
   }

   public static void reloadAllPack() {
      MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
      if (server != null) {
         PackRepository packrepository = server.getPackRepository();
         packrepository.reload();
         Collection<String> collection = packrepository.getSelectedIds();
         server.reloadResources(collection);
      }
   }
}

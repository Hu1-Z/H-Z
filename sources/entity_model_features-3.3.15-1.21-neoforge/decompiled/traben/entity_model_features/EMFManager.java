package traben.entity_model_features;

import it.unimi.dsi.fastutil.Pair;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackResources;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;
import traben.entity_model_features.config.EMFConfig;
import traben.entity_model_features.mod_compat.EBEConfigModifier;
import traben.entity_model_features.models.EMFModelHandler;
import traben.entity_model_features.models.EMFModelMappings;
import traben.entity_model_features.models.EMFModel_ID;
import traben.entity_model_features.models.EMFPartialArmor;
import traben.entity_model_features.models.animation.math.methods.emf.NBTMethod;
import traben.entity_model_features.models.animation.math.variables.factories.GlobalVariableFactory;
import traben.entity_model_features.models.animation.state.EMFState;
import traben.entity_model_features.models.jem_objects.EMFJemData;
import traben.entity_model_features.models.parts.EMFModelPartRoot;
import traben.entity_model_features.utils.EMFResourceCaching;
import traben.entity_model_features.utils.EMFUtils;
import traben.entity_model_features.utils.UEntityTypes;
import traben.entity_texture_features.ETF;
import traben.entity_texture_features.utils.ETFLruCache.UUIDInteger;

public class EMFManager {
   private static final Map<BlockEntityType<?>, String> EBETypes = Map.of(
      UEntityTypes.BED,
      "bed",
      UEntityTypes.CHEST,
      "chest",
      UEntityTypes.TRAPPED_CHEST,
      "chest",
      UEntityTypes.ENDER_CHEST,
      "chest",
      UEntityTypes.SHULKER_BOX,
      "shulker_box",
      UEntityTypes.BELL,
      "bell",
      UEntityTypes.SIGN,
      "sign",
      UEntityTypes.DECORATED_POT,
      "decorated_pot"
   );
   public static EMFModelPartRoot lastCreatedRootModelPart = null;
   private static EMFManager self = null;
   public final boolean IS_PHYSICS_MOD_INSTALLED;
   public final boolean IS_EBE_INSTALLED;
   public final UUIDInteger lastModelRuleOfEntity;
   public final UUIDInteger lastModelSuffixOfEntity;
   public final Map<String, Set<EMFModelPartRoot>> rootPartsPerEntityTypeForDebug = new ConcurrentHashMap<>();
   public final Set<EMFModel_ID> modelsAnnounced = new HashSet<>();
   public final Map<String, Set<EMFModelPartRoot>> rootPartsPerEntityTypeForVariation = new ConcurrentHashMap<>();
   public final Map<String, EMFJemData> cache_JemDataByFileName = new HashMap<>();
   public boolean anyJemLoaded = false;
   public final Map<String, Pair<EMFModel_ID, ModelLayerLocation>> cache_LayersByModelName = new ConcurrentHashMap<>();
   public final Set<String> EBE_JEMS_FOUND_LAST = new HashSet<>();
   private final Set<String> EBE_JEMS_FOUND = new HashSet<>();
   private final ArrayList<String> KNOWN_RESOURCEPACK_ORDER;
   public UUID entityForDebugPrint = null;
   public long entityRenderCount = 0L;
   public boolean isAnimationValidationPhase = false;
   public final ThreadLocal<String> currentSpecifiedModelLoading = ThreadLocal.withInitial(() -> "");
   public BlockEntityType<?> currentBlockEntityTypeLoading = null;
   public final List<Exception> loadingExceptions = new ArrayList<>();
   private final EMFModelHandler modelHandler = new EMFModelHandler(this);
   private static int managerInstanceHash = 0;
   private EMFPartialArmor armorParts = null;

   public EMFModelHandler getModelHandler() {
      return this.modelHandler;
   }

   public void receiveException(Exception exception) {
      if (exception != null && exception.getMessage() != null && !exception.getMessage().trim().equals("null")) {
         this.loadingExceptions.add(exception);
      }
   }

   private EMFManager() {
      this.IS_PHYSICS_MOD_INSTALLED = ETF.isThisModLoaded("physicsmod");
      this.IS_EBE_INSTALLED = ETF.isThisModLoaded("enhancedblockentities");
      this.lastModelRuleOfEntity = new UUIDInteger();
      this.lastModelRuleOfEntity.defaultReturnValue(0);
      this.lastModelSuffixOfEntity = new UUIDInteger();
      this.lastModelSuffixOfEntity.defaultReturnValue(0);
      this.KNOWN_RESOURCEPACK_ORDER = new ArrayList<>();
      managerInstanceHash++;
   }

   public static int getManagerInstanceHash() {
      return managerInstanceHash;
   }

   public static EMFManager getInstance() {
      if (self == null) {
         self = new EMFManager();
      }

      return self;
   }

   public static void resetInstance() {
      EMFUtils.log("Clearing data for reload.", false);
      EMF.config().loadFromFile();
      EMFModelMappings.UNKNOWN_MODEL_MAP_CACHE.clear();
      EMFResourceCaching.clearCache();
      NBTMethod.CACHE.clear();
      GlobalVariableFactory.clear();
      self = new EMFManager();
      EMFState.clear();
   }

   public boolean wasEBEModified() {
      return !this.EBE_JEMS_FOUND_LAST.isEmpty();
   }

   public ArrayList<String> getResourcePackList() {
      if (this.KNOWN_RESOURCEPACK_ORDER.isEmpty()) {
         for (PackResources pack : Minecraft.getInstance().getResourceManager().listPacks().toList()) {
            this.KNOWN_RESOURCEPACK_ORDER.add(pack.packId());
         }
      }

      return this.KNOWN_RESOURCEPACK_ORDER;
   }

   public void markEBEJemFoundIfRequired() {
      if (this.IS_EBE_INSTALLED && this.currentBlockEntityTypeLoading != null) {
         String ebeType = EBETypes.get(this.currentBlockEntityTypeLoading);
         if (ebeType != null) {
            this.EBE_JEMS_FOUND.add(ebeType);
         }
      }
   }

   public void modifyEBEIfRequired() {
      if (this.IS_EBE_INSTALLED && !this.EBE_JEMS_FOUND.isEmpty() && ((EMFConfig)EMF.config().getConfig()).allowEBEModConfigModify) {
         try {
            EBEConfigModifier.modifyEBEConfig(this.EBE_JEMS_FOUND);
         } catch (Exception | Error e) {
            EMFUtils.logWarn("EBE config modification issue: " + e);
            if (e instanceof Exception f) {
               EMFException.recordException(f);
            }
         }
      }

      this.EBE_JEMS_FOUND_LAST.clear();
      this.EBE_JEMS_FOUND_LAST.addAll(this.EBE_JEMS_FOUND);
      this.EBE_JEMS_FOUND.clear();
   }

   public void reloadEnd() {
      if (((EMFConfig)EMF.config().getConfig()).showReloadErrorToast && !this.loadingExceptions.isEmpty()) {
         try {
            ToastComponent toastManager = Minecraft.getInstance().getToasts();
            SystemToast.add(
               toastManager,
               SystemToastId.PERIODIC_NOTIFICATION,
               Component.translatable("entity_model_features.config.load_warn.1"),
               Component.translatable("entity_model_features.config.load_warn.3")
            );
         } catch (Exception var2) {
         }
      }
   }

   @Nullable
   public EMFPartialArmor getArmorParts() {
      if (this.armorParts == null) {
         this.armorParts = new EMFPartialArmor();
      }

      return this.armorParts;
   }
}

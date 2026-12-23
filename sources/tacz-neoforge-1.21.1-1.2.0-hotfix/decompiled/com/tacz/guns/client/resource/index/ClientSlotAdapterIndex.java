package com.tacz.guns.client.resource.index;

import com.google.common.base.Preconditions;
import com.tacz.guns.GunMod;
import com.tacz.guns.client.model.BedrockAttachmentModel;
import com.tacz.guns.client.model.DisplayGunModelInstance;
import com.tacz.guns.client.model.ExternalGunModel;
import com.tacz.guns.client.resource.ClientAssetLoadDispatcher;
import com.tacz.guns.client.resource.ClientAssetLoadTask;
import com.tacz.guns.client.resource.ClientAssetsManager;
import com.tacz.guns.client.resource.ExternalModelAssets;
import com.tacz.guns.client.resource.pojo.display.attachment.AttachmentDisplay;
import com.tacz.guns.client.resource.pojo.model.BedrockModelPOJO;
import com.tacz.guns.resource.index.CommonSlotAdapterIndex;
import com.tacz.guns.resource.pojo.SlotAdapterIndexPOJO;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

public class ClientSlotAdapterIndex {
   private final Object modelLoadLock = new Object();
   private Component name;
   private AttachmentDisplay display;
   @Nullable
   private BedrockAttachmentModel adapterModel;
   @Nullable
   private ResourceLocation modelTexture;
   private final ExternalModelAssets externalModels = new ExternalModelAssets();
   private final ClientAssetLoadTask<ExternalGunModel> externalModel = this.externalModels
      .add(
         () -> this.display.getModel(),
         this::bakeExternalModel,
         failure -> GunMod.LOGGER.warn("Failed to bake SBM slot adapter model {}", this.display.getModel(), failure)
      );
   @Nullable
   private Vector3f mountOffset;
   private volatile boolean modelsLoaded = false;
   private volatile boolean modelsLoadFailed = false;
   private volatile CompletableFuture<Void> warmUpTask = null;

   private ClientSlotAdapterIndex() {
   }

   public static ClientSlotAdapterIndex getInstance(CommonSlotAdapterIndex commonIndex) {
      ClientSlotAdapterIndex index = new ClientSlotAdapterIndex();
      SlotAdapterIndexPOJO pojo = commonIndex.getPojo();
      checkIndex(pojo, index);
      checkDisplay(pojo, index);
      return index;
   }

   private static void checkIndex(SlotAdapterIndexPOJO pojo, ClientSlotAdapterIndex index) {
      Preconditions.checkArgument(pojo != null, "index object file is empty");
      index.name = pojo.getName() == null ? Component.empty() : Component.translatable(pojo.getName());
   }

   private static void checkDisplay(SlotAdapterIndexPOJO pojo, ClientSlotAdapterIndex index) {
      ResourceLocation displayId = pojo.getDisplay();
      Preconditions.checkArgument(displayId != null, "index object missing display field");
      AttachmentDisplay display = ClientAssetsManager.INSTANCE.getSlotAdapterDisplay(displayId);
      Preconditions.checkArgument(display != null, "there is no corresponding display file");
      index.display = display;
      index.mountOffset = display.getMountOffset();
   }

   public void warmUp() {
      this.warmUpLegacyModels();
      this.externalModel.warmUp();
   }

   private void warmUpLegacyModels() {
      if (!this.modelsLoaded && !this.modelsLoadFailed && this.warmUpTask == null) {
         synchronized (this.modelLoadLock) {
            if (!this.modelsLoaded && !this.modelsLoadFailed && this.warmUpTask == null) {
               this.warmUpTask = CompletableFuture.runAsync(this::loadModelsIfNecessary, ClientAssetLoadDispatcher.executor());
               this.warmUpTask.whenComplete((unused, throwable) -> {
                  if (throwable != null) {
                     this.handleModelsLoadFailure(throwable);
                  }
               });
            }
         }
      }
   }

   private void ensureModelsLoaded() {
      if (!this.modelsLoaded && !this.modelsLoadFailed) {
         CompletableFuture<Void> task = this.warmUpTask;
         if (task == null) {
            try {
               this.loadModelsIfNecessary();
            } catch (Throwable throwable) {
               this.handleModelsLoadFailure(throwable);
            }
         } else {
            try {
               task.join();
            } catch (CompletionException exception) {
               this.handleModelsLoadFailure(exception.getCause() == null ? exception : exception.getCause());
            }
         }
      }
   }

   private void loadModelsIfNecessary() {
      if (!this.modelsLoaded) {
         synchronized (this.modelLoadLock) {
            if (!this.modelsLoaded) {
               this.adapterModel = ClientAttachmentIndex.getOrLoadAttachmentModel(this.display.getModel());
               this.modelTexture = this.display.getTexture();
               this.modelsLoaded = true;
            }
         }
      }
   }

   private void handleModelsLoadFailure(Throwable throwable) {
      boolean shouldLog = false;
      synchronized (this.modelLoadLock) {
         if (!this.modelsLoaded) {
            shouldLog = !this.modelsLoadFailed;
            this.warmUpTask = null;
            this.modelsLoadFailed = true;
         }
      }

      if (shouldLog) {
         GunMod.LOGGER.warn("Failed to load slot adapter model {}", this.display.getModel(), throwable);
      }
   }

   public Component getName() {
      return this.name;
   }

   @Nullable
   public BedrockAttachmentModel getAdapterModel() {
      this.ensureModelsLoaded();
      return this.adapterModel;
   }

   @Nullable
   public ExternalGunModel getExternalModel() {
      return this.externalModel.getIfReady();
   }

   @Nullable
   private ExternalGunModel bakeExternalModel() {
      if (this.modelsLoadFailed) {
         return null;
      }

      try {
         this.loadModelsIfNecessary();
      } catch (RuntimeException failure) {
         this.handleModelsLoadFailure(failure);
         return null;
      }

      if (this.adapterModel != null && this.display.getModel() != null) {
         BedrockModelPOJO source = ClientAssetsManager.INSTANCE.getBedrockModelPOJO(this.display.getModel());
         if (source == null) {
            return null;
         }

         Set<String> hiddenTextBones = this.display.getTextShows() == null ? Set.of() : Set.copyOf(this.display.getTextShows().keySet());
         return ExternalGunModel.bake(source, hiddenTextBones, DisplayGunModelInstance.Kind.ATTACHMENT);
      } else {
         return null;
      }
   }

   public ExternalModelAssets getExternalModels() {
      return this.externalModels;
   }

   @Nullable
   public ResourceLocation getModelTexture() {
      this.ensureModelsLoaded();
      return this.modelTexture;
   }

   @Nullable
   public Vector3f getMountOffset() {
      return this.mountOffset;
   }
}

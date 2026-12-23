package dev.rilith.swinginglanterns.client.ui.platform;

import dev.rilith.swinginglanterns.client.ui.core.UiPlatform;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatformHooks;
import dev.rilith.swinginglanterns.client.ui.core.UiTexture;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewBlock;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewCapabilities;
import dev.rilith.swinginglanterns.registry.AddonPassThrough;
import dev.rilith.swinginglanterns.util.LanternPlayerCollisionControl;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

public final class YarnLegacyPlatform implements UiPlatform {
   private final Minecraft minecraft;
   private final Runnable close;
   private final Consumer<String> openLink;
   private final Map<String, SoundEvent> sounds = new HashMap<>();
   private final Map<String, Boolean> textures = new HashMap<>();

   public YarnLegacyPlatform(Minecraft minecraft, Runnable close, Consumer<String> openLink) {
      this.minecraft = Objects.requireNonNull(minecraft, "minecraft");
      this.close = Objects.requireNonNull(close, "close");
      this.openLink = Objects.requireNonNull(openLink, "openLink");
   }

   @Override
   public long millis() {
      return Util.getMillis();
   }

   @Override
   public String languageCode() {
      String code = this.minecraft.getLanguageManager().getSelected();
      return code != null ? code : "en_us";
   }

   @Override
   public String tr(String key, Object... args) {
      return Component.translatable(key, args).getString();
   }

   @Override
   public boolean has(String key) {
      return key != null && Language.getInstance().has(key);
   }

   @Override
   public void playSound(String soundId, float pitch, float volume) {
      SoundEvent event = this.sounds.computeIfAbsent(soundId == null ? "" : soundId, YarnLegacyPlatform::resolveSound);
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(event, pitch, volume));
   }

   @Override
   public void openLink(String httpsUrl) {
      this.openLink.accept(httpsUrl);
   }

   @Override
   public boolean inWorld() {
      return this.minecraft.level != null;
   }

   @Override
   public Boolean lanternPassThroughStatus() {
      return this.inWorld() ? LanternPlayerCollisionControl.isServerSupportingPassThrough() : null;
   }

   @Override
   public Boolean addonPassThroughStatus(String typeId) {
      return this.inWorld() && typeId != null ? AddonPassThrough.letsPlayersThroughType(typeId, true) : null;
   }

   @Override
   public void rebuildChunks() {
      if (this.minecraft.level != null && this.minecraft.levelRenderer != null) {
         this.minecraft.levelRenderer.allChanged();
      }
   }

   @Override
   public boolean reducedMotion() {
      Double scale = (Double)this.minecraft.options.screenEffectScale().get();
      return scale != null && scale <= 0.0;
   }

   @Override
   public boolean hideLightningFlashes() {
      return Boolean.TRUE.equals(this.minecraft.options.hideLightningFlash().get());
   }

   @Override
   public String minecraftVersion() {
      return SharedConstants.getCurrentVersion().getName();
   }

   @Override
   public String loaderName() {
      return UiPlatformHooks.loaderName();
   }

   @Override
   public boolean textureExists(UiTexture t) {
      return t == null ? false : this.textures.computeIfAbsent(t.id(), id -> {
         ResourceLocation rid = ResourceLocation.tryParse(id);
         return rid != null && this.minecraft.getResourceManager().getResource(rid).isPresent();
      });
   }

   @Override
   public boolean itemExists(String id) {
      ResourceLocation rid = id == null ? null : ResourceLocation.tryParse(id);
      return rid != null && BuiltInRegistries.ITEM.containsKey(rid);
   }

   @Override
   public void narrate(String s) {
      if (s != null && !s.isEmpty()) {
         GameNarrator narrator = this.minecraft.getNarrator();
         if (narrator != null && narrator.isActive()) {
            narrator.sayNow(s);
         }
      }
   }

   @Override
   public Map<PreviewBlock, Object> previewStates() {
      return YarnLegacyPreviewStates.states();
   }

   @Override
   public PreviewCapabilities previewCapabilities() {
      return PreviewVersion.CAPABILITIES;
   }

   @Override
   public void close() {
      this.close.run();
   }

   @Override
   public int heldModifiers() {
      return (Screen.hasShiftDown() ? 1 : 0) | (Screen.hasControlDown() ? 2 : 0) | (Screen.hasAltDown() ? 4 : 0);
   }

   private static SoundEvent resolveSound(String id) {
      ResourceLocation rid = id.isEmpty() ? null : ResourceLocation.tryParse(id);
      SoundEvent event = rid != null ? (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(rid) : null;
      return event != null ? event : (SoundEvent)SoundEvents.UI_BUTTON_CLICK.value();
   }
}

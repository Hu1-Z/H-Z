package eu.ha3.presencefootsteps;

import eu.ha3.presencefootsteps.config.EntitySelector;
import eu.ha3.presencefootsteps.config.JsonFile;
import eu.ha3.presencefootsteps.config.VolumeOption;
import eu.ha3.presencefootsteps.sound.generator.Locomotion;
import java.nio.file.Path;
import net.minecraft.CrashReportCategory;
import net.minecraft.util.Mth;

public class PFConfig extends JsonFile {
   private int volume = 70;
   public VolumeOption clientPlayerVolume = new VolumeOption(this, 100);
   public VolumeOption otherPlayerVolume = new VolumeOption(this, 100);
   public VolumeOption hostileEntitiesVolume = new VolumeOption(this, 100);
   public VolumeOption passiveEntitiesVolume = new VolumeOption(this, 100);
   public int runningVolumeIncrease = 0;
   public VolumeOption wetSoundsVolume = new VolumeOption(this, 50);
   public VolumeOption foliageSoundsVolume = new VolumeOption(this, 100);
   private int maxSteppingEntities = 50;
   private boolean disabled = false;
   private boolean firstRun = true;
   private boolean multiplayer = true;
   private boolean global = true;
   private boolean footwear = true;
   private Locomotion stance = Locomotion.NONE;
   private EntitySelector targetEntities = EntitySelector.ALL;
   private final transient PresenceFootsteps pf;

   public PFConfig(Path file, PresenceFootsteps pf) {
      super(file);
      this.pf = pf;
   }

   public boolean toggleMultiplayer() {
      this.multiplayer = !this.multiplayer;
      this.save();
      return this.multiplayer;
   }

   public EntitySelector cycleTargetSelector() {
      this.targetEntities = EntitySelector.VALUES[(this.getEntitySelector().ordinal() + 1) % EntitySelector.VALUES.length];
      this.save();
      return this.targetEntities;
   }

   public Locomotion setLocomotion(Locomotion loco) {
      if (loco != this.getLocomotion()) {
         this.stance = loco;
         this.save();
         this.pf.engine.reload();
      }

      return loco;
   }

   public boolean isFirstRun() {
      return this.firstRun;
   }

   public void setNotFirstRun() {
      this.firstRun = false;
      this.save();
   }

   public Locomotion getLocomotion() {
      return this.stance == null ? Locomotion.NONE : this.stance;
   }

   public EntitySelector getEntitySelector() {
      return this.targetEntities == null ? EntitySelector.ALL : this.targetEntities;
   }

   public boolean getEnabledFootwear() {
      return this.footwear;
   }

   public boolean toggleFootwear() {
      this.footwear = !this.footwear;
      this.save();
      return this.footwear;
   }

   public boolean getEnabledMP() {
      return this.multiplayer;
   }

   public int getMaxSteppingEntities() {
      return Math.max(1, this.maxSteppingEntities);
   }

   public boolean toggleDisabled() {
      this.disabled = !this.disabled;
      this.save();
      this.pf.onEnabledStateChange(!this.disabled);
      return this.disabled;
   }

   public boolean setDisabled(boolean disabled) {
      if (disabled != this.disabled) {
         this.toggleDisabled();
      }

      return disabled;
   }

   public boolean getDisabled() {
      return this.disabled;
   }

   public boolean getEnabled() {
      return !this.disabled && this.getGlobalVolume() > 0;
   }

   public int getGlobalVolume() {
      return Mth.clamp(this.volume, 0, 100);
   }

   public int getRunningVolumeIncrease() {
      return Mth.clamp(this.runningVolumeIncrease, -100, 100);
   }

   public float setGlobalVolume(float volume) {
      volume = volumeScaleToInt(volume);
      if (this.volume != volume) {
         boolean wasEnabled = this.getEnabled();
         this.volume = (int)volume;
         this.save();
         if (this.getEnabled() != wasEnabled) {
            this.pf.onEnabledStateChange(this.getEnabled());
         }
      }

      return this.getGlobalVolume();
   }

   public float setRunningVolumeIncrease(float volume) {
      this.runningVolumeIncrease = volume > 97.0F ? 100 : (volume < -97.0F ? -100 : (int)volume);
      this.save();
      return this.getRunningVolumeIncrease();
   }

   public void populateCrashReport(CrashReportCategory section) {
      section.setDetail("Disabled", this.getDisabled());
      section.setDetail("Global Volume", this.volume);
      section.setDetail("User's Selected Stance", this.getLocomotion());
      section.setDetail("Target Selector", this.getEntitySelector());
      section.setDetail("Enabled Global", this.global);
      section.setDetail("Enabled Multiplayer", this.multiplayer);
   }

   private static int volumeScaleToInt(float volume) {
      return volume > 97.0F ? 100 : (volume < 3.0F ? 0 : (int)volume);
   }
}

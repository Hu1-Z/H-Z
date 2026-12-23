package com.github.rinorsi.cadeditor.client.screen.model.category.entity.player;

import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.BooleanEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.FloatEntryModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundPlayerAbilitiesPacket;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;

public class EntityPlayerAbilitiesCategoryModel extends EntityCategoryModel {
   private static final String ABILITIES_TAG = "abilities";
   private boolean invulnerable;
   private boolean mayFly;
   private boolean flying;
   private boolean mayBuild;
   private boolean instabuild;
   private float flySpeed;
   private float walkSpeed;

   public EntityPlayerAbilitiesCategoryModel(EntityEditorModel editor) {
      super(Component.translatable("cadeditor.gui.player_abilities"), editor);
   }

   @Override
   protected void setupEntries() {
      CompoundTag abilities = this.ensurePlayerTag().getCompound("abilities");
      this.invulnerable = abilities.getBoolean("invulnerable");
      this.mayFly = abilities.getBoolean("mayfly");
      this.flying = abilities.getBoolean("flying");
      this.mayBuild = !abilities.contains("mayBuild") || abilities.getBoolean("mayBuild");
      this.instabuild = abilities.getBoolean("instabuild");
      this.flySpeed = abilities.contains("flySpeed") ? abilities.getFloat("flySpeed") : 0.05F;
      this.walkSpeed = abilities.contains("walkSpeed") ? abilities.getFloat("walkSpeed") : 0.1F;
      this.getEntries()
         .add(new BooleanEntryModel(this, Component.translatable("cadeditor.gui.ability_invulnerable"), this.invulnerable, value -> this.invulnerable = value));
      this.getEntries().add(new BooleanEntryModel(this, Component.translatable("cadeditor.gui.ability_mayfly"), this.mayFly, value -> this.mayFly = value));
      this.getEntries().add(new BooleanEntryModel(this, Component.translatable("cadeditor.gui.ability_flying"), this.flying, value -> this.flying = value));
      this.getEntries()
         .add(new BooleanEntryModel(this, Component.translatable("cadeditor.gui.ability_may_build"), this.mayBuild, value -> this.mayBuild = value));
      this.getEntries()
         .add(new BooleanEntryModel(this, Component.translatable("cadeditor.gui.ability_instabuild"), this.instabuild, value -> this.instabuild = value));
      this.getEntries()
         .add(
            new FloatEntryModel(this, Component.translatable("cadeditor.gui.ability_walk_speed"), this.walkSpeed, value -> this.walkSpeed = clampSpeed(value))
         );
      this.getEntries()
         .add(new FloatEntryModel(this, Component.translatable("cadeditor.gui.ability_fly_speed"), this.flySpeed, value -> this.flySpeed = clampSpeed(value)));
   }

   @Override
   public void apply() {
      super.apply();
      CompoundTag data = this.ensurePlayerTag();
      CompoundTag abilities = new CompoundTag();
      abilities.putBoolean("invulnerable", this.invulnerable);
      abilities.putBoolean("mayfly", this.mayFly);
      abilities.putBoolean("flying", this.flying && this.mayFly);
      abilities.putBoolean("mayBuild", this.mayBuild);
      abilities.putBoolean("instabuild", this.instabuild);
      abilities.putFloat("walkSpeed", clampSpeed(this.walkSpeed));
      abilities.putFloat("flySpeed", clampSpeed(this.flySpeed));
      data.put("abilities", abilities);
      this.syncPlayerInstance();
   }

   private void syncPlayerInstance() {
      Player player = this.getEntity() instanceof Player p ? p : null;
      if (player != null) {
         Abilities abilities = player.getAbilities();
         abilities.invulnerable = this.invulnerable;
         abilities.mayfly = this.mayFly;
         abilities.flying = this.flying && this.mayFly;
         abilities.mayBuild = this.mayBuild;
         abilities.instabuild = this.instabuild;
         abilities.setWalkingSpeed(clampSpeed(this.walkSpeed));
         abilities.setFlyingSpeed(clampSpeed(this.flySpeed));
         player.onUpdateAbilities();
         if (player instanceof LocalPlayer localPlayer && localPlayer.connection != null) {
            localPlayer.connection.send(new ServerboundPlayerAbilitiesPacket(abilities));
         }
      }
   }

   private static float clampSpeed(float value) {
      return Math.max(0.0F, Math.min(value, 1.0F));
   }

   private CompoundTag ensurePlayerTag() {
      CompoundTag data = this.getData();
      if (data == null) {
         data = new CompoundTag();
         this.getContext().setTag(data);
      }

      return data;
   }
}

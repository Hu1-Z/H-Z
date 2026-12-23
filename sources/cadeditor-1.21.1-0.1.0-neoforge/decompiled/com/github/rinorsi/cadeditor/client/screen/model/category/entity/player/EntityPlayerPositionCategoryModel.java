package com.github.rinorsi.cadeditor.client.screen.model.category.entity.player;

import com.github.rinorsi.cadeditor.client.screen.model.EntityEditorModel;
import com.github.rinorsi.cadeditor.client.screen.model.category.entity.EntityCategoryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.DoubleEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.FloatEntryModel;
import com.github.rinorsi.cadeditor.client.screen.model.entry.IntegerEntryModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class EntityPlayerPositionCategoryModel extends EntityCategoryModel {
   private double posX;
   private double posY;
   private double posZ;
   private double motionX;
   private double motionY;
   private double motionZ;
   private float rotY;
   private float rotX;
   private int fireTicks;
   private int airTicks;
   private float fallDistance;

   public EntityPlayerPositionCategoryModel(EntityEditorModel editor) {
      super(Component.translatable("cadeditor.gui.player_position"), editor);
   }

   @Override
   protected void setupEntries() {
      this.readValues();
      this.getEntries().add(new DoubleEntryModel(this, Component.translatable("cadeditor.gui.player_pos_x"), this.posX, value -> this.posX = value));
      this.getEntries().add(new DoubleEntryModel(this, Component.translatable("cadeditor.gui.player_pos_y"), this.posY, value -> this.posY = value));
      this.getEntries().add(new DoubleEntryModel(this, Component.translatable("cadeditor.gui.player_pos_z"), this.posZ, value -> this.posZ = value));
      this.getEntries().add(new FloatEntryModel(this, Component.translatable("cadeditor.gui.player_rot_yaw"), this.rotY, value -> this.rotY = value));
      this.getEntries().add(new FloatEntryModel(this, Component.translatable("cadeditor.gui.player_rot_pitch"), this.rotX, value -> this.rotX = value));
      this.getEntries().add(new DoubleEntryModel(this, Component.translatable("cadeditor.gui.player_motion_x"), this.motionX, value -> this.motionX = value));
      this.getEntries().add(new DoubleEntryModel(this, Component.translatable("cadeditor.gui.player_motion_y"), this.motionY, value -> this.motionY = value));
      this.getEntries().add(new DoubleEntryModel(this, Component.translatable("cadeditor.gui.player_motion_z"), this.motionZ, value -> this.motionZ = value));
      this.getEntries()
         .add(new IntegerEntryModel(this, Component.translatable("cadeditor.gui.player_fire"), this.fireTicks, value -> this.fireTicks = Math.max(0, value)));
      this.getEntries()
         .add(new IntegerEntryModel(this, Component.translatable("cadeditor.gui.player_air"), this.airTicks, value -> this.airTicks = Math.max(0, value)));
      this.getEntries()
         .add(
            new FloatEntryModel(
               this, Component.translatable("cadeditor.gui.player_fall_distance"), this.fallDistance, value -> this.fallDistance = Math.max(0.0F, value)
            )
         );
   }

   @Override
   public void apply() {
      super.apply();
      this.writeValues();
      this.syncPlayerInstance();
   }

   private void readValues() {
      CompoundTag data = this.ensurePlayerTag();
      ListTag posList = data.getList("Pos", 6);
      if (posList.size() == 3) {
         this.posX = posList.getDouble(0);
         this.posY = posList.getDouble(1);
         this.posZ = posList.getDouble(2);
      }

      ListTag rotList = data.getList("Rotation", 5);
      if (rotList.size() == 2) {
         this.rotY = rotList.getFloat(0);
         this.rotX = rotList.getFloat(1);
      }

      ListTag motionList = data.getList("Motion", 6);
      if (motionList.size() == 3) {
         this.motionX = motionList.getDouble(0);
         this.motionY = motionList.getDouble(1);
         this.motionZ = motionList.getDouble(2);
      }

      this.fireTicks = data.getInt("Fire");
      this.airTicks = data.getInt("Air");
      this.fallDistance = data.contains("FallDistance", 5) ? data.getFloat("FallDistance") : 0.0F;
   }

   private void writeValues() {
      CompoundTag data = this.ensurePlayerTag();
      ListTag pos = new ListTag();
      pos.add(DoubleTag.valueOf(this.posX));
      pos.add(DoubleTag.valueOf(this.posY));
      pos.add(DoubleTag.valueOf(this.posZ));
      data.put("Pos", pos);
      ListTag rotation = new ListTag();
      rotation.add(FloatTag.valueOf(this.rotY));
      rotation.add(FloatTag.valueOf(this.rotX));
      data.put("Rotation", rotation);
      ListTag motion = new ListTag();
      motion.add(DoubleTag.valueOf(this.motionX));
      motion.add(DoubleTag.valueOf(this.motionY));
      motion.add(DoubleTag.valueOf(this.motionZ));
      data.put("Motion", motion);
      data.putInt("Fire", Math.max(0, this.fireTicks));
      data.putInt("Air", Math.max(0, this.airTicks));
      if (this.fallDistance > 0.0F) {
         data.putFloat("FallDistance", this.fallDistance);
      } else {
         data.remove("FallDistance");
      }
   }

   private void syncPlayerInstance() {
      if (this.getEntity() instanceof Player player) {
         player.setPos(this.posX, this.posY, this.posZ);
         player.setDeltaMovement(this.motionX, this.motionY, this.motionZ);
         player.setYRot(this.rotY);
         player.setXRot(this.rotX);
         player.setYHeadRot(this.rotY);
         player.setYBodyRot(this.rotY);
         player.setRemainingFireTicks(Math.max(0, this.fireTicks));
         player.setAirSupply(Math.max(0, this.airTicks));
         player.fallDistance = Math.max(0.0F, this.fallDistance);
      }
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

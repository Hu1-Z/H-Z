package noppes.npcs.client.gui.model;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.controllers.CobblemonHelper;
import noppes.npcs.controllers.PixelmonHelper;
import noppes.npcs.entity.EntityFakeLiving;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.client.gui.components.GuiButtonBiDirectional;
import noppes.npcs.shared.client.gui.components.GuiButtonNop;
import noppes.npcs.shared.client.gui.components.GuiButtonYesNo;
import noppes.npcs.shared.client.gui.components.GuiCustomScrollNop;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ICustomScrollListener;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;

public class GuiCreationExtra extends GuiCreationScreenInterface implements ICustomScrollListener, ITextfieldListener {
   private final String[] ignoredTags = new String[]{"CanBreakDoors", "Bred", "PlayerCreated", "HasReproduced"};
   private final String[] grimmsTags = new String[]{"DataSkin", "DataHair", "DataFace", "DataUniform", "DataGemstone", "DataVisor", "DataGloves", "DataCape"};
   private final String[] booleanTags = new String[0];
   private GuiCustomScrollNop scroll;
   private Map<String, GuiCreationExtra.GuiType> data = new HashMap<>();
   private GuiCreationExtra.GuiType selected;
   public int nextAvailableFieldId = 0;

   public GuiCreationExtra(EntityNPCInterface npc) {
      super(npc);
      this.active = 2;
   }

   @Override
   public void init() {
      super.init();
      if (this.entity != null) {
         this.data = this.getData(this.entity);
         if (this.scroll == null) {
            this.scroll = new GuiCustomScrollNop(this, 0);
            List<String> list = new ArrayList<>(this.data.keySet());
            this.scroll.setList(list);
            if (list.isEmpty()) {
               return;
            }

            this.scroll.setSelected(list.get(0));
         }

         this.selected = this.data.get(this.scroll.getSelected());
         if (this.selected != null) {
            this.scroll.guiLeft = this.guiLeft;
            this.scroll.guiTop = this.guiTop + 46;
            this.scroll.setSize(100, this.imageHeight - 74);
            this.addScroll(this.scroll);
            this.selected.init();
         }
      }
   }

   public Map<String, GuiCreationExtra.GuiType> getData(LivingEntity entity) {
      Map<String, GuiCreationExtra.GuiType> data = new HashMap<>();
      CompoundTag compound = this.getExtras(entity);

      for (String name : compound.getAllKeys()) {
         if (!this.isIgnored(name)) {
            Tag base = compound.get(name);
            if (name.equals("Age")) {
               data.put("Child", new GuiCreationExtra.GuiTypeBoolean("Child", entity.isBaby()));
            } else if (name.equals("Color") && base.getId() == 1) {
               data.put("Color", new GuiCreationExtra.GuiTypeByte("Color", compound.getByte("Color")));
            } else if (base.getId() == 3) {
               data.put(name, new GuiCreationExtra.GuiTypeInt(name, compound.getInt(name)));
            } else if (base.getId() == 1) {
               byte b = ((ByteTag)base).getAsByte();
               if (b == 0 || b == 1) {
                  if (this.playerdata.extra.contains(name)) {
                     b = this.playerdata.extra.getByte(name);
                  }

                  data.put(name, new GuiCreationExtra.GuiTypeBoolean(name, b == 1));
               }
            }
         }
      }

      if (PixelmonHelper.isPixelmon(entity)) {
         data.put("Model", new GuiCreationExtra.GuiTypePixelmon("Model"));
      }

      if (CobblemonHelper.isPokemon(entity)) {
         data.put("CobblemonModel", new GuiCreationExtra.GuiTypeCobblemon("CobblemonModel"));
      }

      if (entity.getEncodeId().equals("tgvstyle.Dog")) {
         data.put("Breed", new GuiCreationExtra.GuiTypeDoggyStyle("Breed"));
      }

      return data;
   }

   private boolean isIgnored(String tag) {
      for (String s : this.ignoredTags) {
         if (s.equals(tag)) {
            return true;
         }
      }

      return false;
   }

   private boolean isGrimms(String tag) {
      for (String s : this.grimmsTags) {
         if (s.equals(tag)) {
            return true;
         }
      }

      return false;
   }

   private void updateTexture() {
      LivingEntity entity = this.playerdata.getEntity(this.npc);
      EntityRenderer render = this.minecraft.getEntityRenderDispatcher().getRenderer(entity);
      this.npc.display.setSkinTexture(render.getTextureLocation(entity).toString());
   }

   private CompoundTag getExtras(LivingEntity entity) {
      CompoundTag fake = new CompoundTag();
      new EntityFakeLiving(entity.level()).addAdditionalSaveData(fake);
      CompoundTag compound = new CompoundTag();

      try {
         entity.addAdditionalSaveData(compound);
      } catch (Throwable var7) {
      }

      for (String name : fake.getAllKeys()) {
         compound.remove(name);
      }

      return compound;
   }

   @Override
   public void scrollClicked(double i, double j, int k, GuiCustomScrollNop scroll) {
      if (scroll.id == 0) {
         this.init();
      } else if (this.selected != null) {
         this.selected.scrollClicked(i, j, k, scroll);
      }
   }

   @Override
   public void buttonEvent(GuiButtonNop btn) {
      if (this.selected != null) {
         this.selected.buttonEvent(btn);
      }
   }

   @Override
   public void unFocused(GuiTextFieldNop textfield) {
      if (this.selected != null) {
         this.selected.unFocused(textfield);
      }
   }

   @Override
   public void scrollDoubleClicked(String selection, GuiCustomScrollNop scroll) {
   }

   abstract class GuiType {
      public String name;

      public GuiType(String name) {
         this.name = name;
      }

      public void init() {
      }

      public void buttonEvent(GuiButtonNop button) {
      }

      public void scrollClicked(double i, double j, int k, GuiCustomScrollNop scroll) {
      }

      public void unFocused(GuiTextFieldNop textfield) {
      }
   }

   class GuiTypeBoolean extends GuiCreationExtra.GuiType {
      private boolean bo;

      public GuiTypeBoolean(String name, boolean bo) {
         super(name);
         this.bo = bo;
      }

      @Override
      public void init() {
         GuiCreationExtra.this.addButton(
            new GuiButtonYesNo(GuiCreationExtra.this, 11, GuiCreationExtra.this.guiLeft + 120, GuiCreationExtra.this.guiTop + 50, 60, 20, this.bo)
         );
      }

      @Override
      public void buttonEvent(GuiButtonNop button) {
         if (button.id == 11) {
            this.bo = ((GuiButtonYesNo)button).getBoolean();
            if (this.name.equals("Child")) {
               GuiCreationExtra.this.playerdata.extra.putInt("Age", this.bo ? -24000 : 0);
               GuiCreationExtra.this.playerdata.clearEntity();
            } else {
               GuiCreationExtra.this.playerdata.extra.putBoolean(this.name, this.bo);
               GuiCreationExtra.this.playerdata.clearEntity();
               GuiCreationExtra.this.updateTexture();
            }
         }
      }
   }

   class GuiTypeByte extends GuiCreationExtra.GuiType {
      private byte b;

      public GuiTypeByte(String name, byte b) {
         super(name);
         this.b = b;
      }

      @Override
      public void init() {
         GuiCreationExtra.this.addButton(
            new GuiButtonBiDirectional(
               GuiCreationExtra.this,
               11,
               GuiCreationExtra.this.guiLeft + 120,
               GuiCreationExtra.this.guiTop + 45,
               50,
               20,
               new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15"},
               this.b
            )
         );
      }

      @Override
      public void buttonEvent(GuiButtonNop button) {
         if (button.id == 11) {
            GuiCreationExtra.this.playerdata.extra.putByte(this.name, (byte)button.getValue());
            GuiCreationExtra.this.playerdata.clearEntity();
            GuiCreationExtra.this.updateTexture();
         }
      }
   }

   class GuiTypeCobblemon extends GuiCreationExtra.GuiType {
      public GuiTypeCobblemon(String name) {
         super(name);
      }

      @Override
      public void init() {
         GuiCustomScrollNop scroll = new GuiCustomScrollNop(GuiCreationExtra.this, 1);
         scroll.setSize(120, 200);
         scroll.guiLeft = GuiCreationExtra.this.guiLeft + 120;
         scroll.guiTop = GuiCreationExtra.this.guiTop + 20;
         GuiCreationExtra.this.addScroll(scroll);
         scroll.setList(CobblemonHelper.getTypes());
         scroll.setSelected(CobblemonHelper.getType(GuiCreationExtra.this.entity).toString());
      }

      @Override
      public void scrollClicked(double i, double j, int k, GuiCustomScrollNop scroll) {
         String name = scroll.getSelected();
         GuiCreationExtra.this.playerdata.setExtra(GuiCreationExtra.this.entity, "CobblemonModel", name);
         GuiCreationExtra.this.updateTexture();
      }
   }

   class GuiTypeDoggyStyle extends GuiCreationExtra.GuiType {
      public GuiTypeDoggyStyle(String name) {
         super(name);
      }

      @Override
      public void init() {
         Enum breed = null;

         try {
            Method method = GuiCreationExtra.this.entity.getClass().getMethod("getBreedID");
            breed = (Enum)method.invoke(GuiCreationExtra.this.entity);
         } catch (Exception var3) {
         }

         GuiCreationExtra.this.addButton(
            new GuiButtonBiDirectional(
               GuiCreationExtra.this,
               11,
               GuiCreationExtra.this.guiLeft + 120,
               GuiCreationExtra.this.guiTop + 45,
               50,
               20,
               new String[]{
                  "0",
                  "1",
                  "2",
                  "3",
                  "4",
                  "5",
                  "6",
                  "7",
                  "8",
                  "9",
                  "10",
                  "11",
                  "12",
                  "13",
                  "14",
                  "15",
                  "16",
                  "17",
                  "18",
                  "19",
                  "20",
                  "21",
                  "22",
                  "23",
                  "24",
                  "25",
                  "26"
               },
               breed.ordinal()
            )
         );
      }

      @Override
      public void buttonEvent(GuiButtonNop button) {
         if (button.id == 11) {
            int breed = button.getValue();
            LivingEntity entity = GuiCreationExtra.this.playerdata.getEntity(GuiCreationExtra.this.npc);
            GuiCreationExtra.this.playerdata.setExtra(entity, "breed", button.getValue() + "");
            GuiCreationExtra.this.updateTexture();
         }
      }
   }

   class GuiTypeInt extends GuiCreationExtra.GuiType {
      private int initVal;
      private int fieldId;

      public GuiTypeInt(String name, int b) {
         super(name);
         this.initVal = b;
         this.fieldId = GuiCreationExtra.this.nextAvailableFieldId++;
      }

      @Override
      public void init() {
         GuiTextFieldNop field = new GuiTextFieldNop(
            11, GuiCreationExtra.this, GuiCreationExtra.this.guiLeft + 120, GuiCreationExtra.this.guiTop + 45, 50, 20, this.initVal + ""
         );
         field.setNumbersOnly();
         GuiCreationExtra.this.addTextField(field);
      }

      @Override
      public void unFocused(GuiTextFieldNop textfield) {
         if (textfield.id == 11) {
            GuiCreationExtra.this.playerdata.extra.putInt(this.name, textfield.getInteger());
            GuiCreationExtra.this.playerdata.clearEntity();
            GuiCreationExtra.this.updateTexture();
         }
      }
   }

   class GuiTypePixelmon extends GuiCreationExtra.GuiType {
      public GuiTypePixelmon(String name) {
         super(name);
      }

      @Override
      public void init() {
         GuiCustomScrollNop scroll = new GuiCustomScrollNop(GuiCreationExtra.this, 1);
         scroll.setSize(120, 200);
         scroll.guiLeft = GuiCreationExtra.this.guiLeft + 120;
         scroll.guiTop = GuiCreationExtra.this.guiTop + 20;
         GuiCreationExtra.this.addScroll(scroll);
         scroll.setList(PixelmonHelper.getPixelmonList());
         scroll.setSelected(PixelmonHelper.getName(GuiCreationExtra.this.entity));
      }

      @Override
      public void scrollClicked(double i, double j, int k, GuiCustomScrollNop scroll) {
         String name = scroll.getSelected();
         GuiCreationExtra.this.playerdata.setExtra(GuiCreationExtra.this.entity, "name", name);
         GuiCreationExtra.this.updateTexture();
      }
   }
}

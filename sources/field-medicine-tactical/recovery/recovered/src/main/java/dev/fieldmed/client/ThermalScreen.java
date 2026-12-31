package dev.fieldmed.client;

import dev.fieldmed.Climate;
import dev.fieldmed.HealthNetwork;
import dev.fieldmed.ThermalSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.neoforge.network.PacketDistributor;

final class ThermalScreen extends Screen {
   private static final String[] GROUPS = new String[]{"block", "entity", "biome", "climate", "gear"};
   private final Screen parent;
   private CompoundTag rules;
   private int tab;
   private int preset;
   private int left;
   private int top;
   private int span;
   private EditBox id;
   private EditBox amount;
   private Button keyButton;
   private Button choice;
   private Button save;
   private Button reset;
   private String result = "";

   ThermalScreen(Screen var1) {
      super(Component.translatable("fieldmed.temp.settings"));
      this.parent = var1;
   }

   private static Component label(String var0, Object... var1) {
      return Component.translatable("fieldmed.admin." + var0, var1);
   }

   private Button button(int var1, int var2, int var3, Component var4, Runnable var5) {
      return (Button)this.addRenderableWidget(Button.builder(var4, var1x -> var5.run()).bounds(this.left + var1, this.top + var2, var3, 18).build());
   }

   protected void init() {
      this.span = Math.min(356, this.width - 28);
      this.left = (this.width - this.span) / 2;
      this.top = (this.height - 216) / 2;

      for (int var1 = 0; var1 < GROUPS.length; var1++) {
         int var2 = var1;
         int var3 = this.span * var1 / GROUPS.length;
         Button var4 = this.button(var3, 24, this.span * (var1 + 1) / GROUPS.length - var3 - 1, label(GROUPS[var1]), () -> {
            this.tab = var2;
            this.result = "";
            this.rebuildWidgets();
         });
         var4.active = this.tab != var1;
      }

      this.id = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left + 23, this.top + 63, this.span - 46, 18, label("identifier")));
      this.id.setMaxLength(256);
      this.id.visible = this.tab < 3;
      this.keyButton = this.button(22, 63, this.span - 44, Component.empty(), () -> this.cycle(1));
      this.keyButton.visible = !this.id.visible;
      this.button(0, 63, 19, Component.literal("<"), () -> this.cycle(-1));
      this.button(this.span - 19, 63, 19, Component.literal(">"), () -> this.cycle(1));
      this.amount = (EditBox)this.addRenderableWidget(new EditBox(this.font, this.left + 1, this.top + 105, this.span - 2, 18, label("value")));
      this.amount.setMaxLength(12);
      this.amount.visible = this.tab >= 2;
      this.choice = this.button(0, 105, this.span, Component.empty(), () -> {
         this.preset = (this.preset + 1) % ThermalSource.values().length;
         this.refreshChoice();
      });
      this.choice.visible = this.tab < 2;
      this.save = this.button(0, 158, this.span / 2 - 2, label("save"), () -> this.send(false));
      this.reset = this.button(this.span / 2 + 2, 158, this.span - this.span / 2 - 2, label("reset"), () -> this.send(true));
      this.button(0, 188, this.span, label("back"), this::onClose);
      this.id.setResponder(var1x -> this.refreshValue());
      this.id.setValue(this.currentTarget());
      this.refreshValue();
      if (this.rules == null) {
         PacketDistributor.sendToServer(new HealthNetwork.Configure(new CompoundTag()), new CustomPacketPayload[0]);
      }
   }

   private String currentTarget() {
      LocalPlayer var1 = this.minecraft.player;
      if (var1 == null) {
         return "";
      } else {
         if (this.tab == 0) {
            Item var3;
            if ((var3 = var1.getMainHandItem().getItem()) instanceof BlockItem) {
               BlockItem var6 = (BlockItem)var3;
               return BuiltInRegistries.BLOCK.getKey(var6.getBlock()).toString();
            }

            HitResult var5 = this.minecraft.hitResult;
            if (this.minecraft.hitResult instanceof BlockHitResult) {
               BlockHitResult var4 = (BlockHitResult)var5;
               if (var4.getType() == Type.BLOCK) {
                  return BuiltInRegistries.BLOCK.getKey(var1.level().getBlockState(var4.getBlockPos()).getBlock()).toString();
               }
            }
         }

         if (this.tab == 1) {
            HitResult var7 = this.minecraft.hitResult;
            if (this.minecraft.hitResult instanceof EntityHitResult) {
               EntityHitResult var2 = (EntityHitResult)var7;
               return BuiltInRegistries.ENTITY_TYPE.getKey(var2.getEntity().getType()).toString();
            }
         }

         if (this.tab == 2) {
            return var1.level().getBiome(var1.blockPosition()).unwrapKey().map(var0 -> var0.location().toString()).orElse("");
         } else if (this.tab == 3) {
            return Climate.SNOWY.name();
         } else {
            return this.tab == 4 ? "warmer" : "";
         }
      }
   }

   private void cycle(int var1) {
      if (this.rules != null) {
         ArrayList var2 = new ArrayList();
         if (this.tab == 3) {
            Climate[] var6;
            for (Climate var3 : var6 = Climate.values()) {
               var2.add(var3.name());
            }
         } else if (this.tab == 4) {
            var2.addAll(List.of("warmer", "snowball"));
         } else {
            var2.add(this.currentTarget());
            this.rules.getCompound(GROUPS[this.tab]).getAllKeys().stream().sorted().filter(var1x -> !var2.contains(var1x)).forEach(var2::add);
         }

         int var7 = Math.floorMod(var2.indexOf(this.id.getValue()) + var1, var2.size());
         this.id.setValue((String)var2.get(var7));
         this.result = "";
      }
   }

   private void refreshValue() {
      this.save.active = this.reset.active = this.rules != null;
      if (this.rules != null) {
         String var1 = this.id.getValue().trim();
         CompoundTag var2 = this.rules.getCompound(GROUPS[this.tab]);
         String var3 = var2.getString(var1);
         if (this.tab < 2) {
            this.preset = var3.isEmpty() ? 0 : ThermalSource.valueOf(var3).ordinal();
            this.refreshChoice();
         } else {
            if (this.tab == 3 && !var1.isEmpty()) {
               this.keyButton.setMessage(label(var1));
               if (var3.isEmpty()) {
                  var3 = String.format(Locale.ROOT, "%.2f", (double)Climate.valueOf(var1).rate / 100.0);
               }
            }

            if (this.tab == 4) {
               this.keyButton.setMessage(Component.translatable("item.fieldmed." + var1));
            }

            this.amount.setValue(var3);
         }
      }
   }

   private void refreshChoice() {
      ThermalSource var1 = ThermalSource.values()[this.preset];
      String var2 = String.format(Locale.ROOT, "%+.1f", (double)var1.hundredthsPerHalfMinute / 100.0);
      Object var3 = var1.radius == 0 ? label("contact") : Component.literal("R " + var1.radius);
      this.choice.setMessage(label("source", label(var1.name()), var3, var2));
   }

   private void send(boolean var1) {
      if (this.rules != null) {
         CompoundTag var2 = new CompoundTag();
         var2.putInt("revision", this.rules.getInt("revision"));
         var2.putString("group", GROUPS[this.tab]);
         var2.putString("key", this.id.getValue().trim());
         var2.putString("value", this.tab < 2 ? ThermalSource.values()[this.preset].name() : this.amount.getValue().trim());
         var2.putBoolean("remove", var1);
         PacketDistributor.sendToServer(new HealthNetwork.Configure(var2), new CustomPacketPayload[0]);
         this.save.active = this.reset.active = false;
      }
   }

   void receive(CompoundTag var1) {
      this.rules = var1.getCompound("thermalRules");
      this.result = var1.getString("result");
      if (this.result.equals("invalid")) {
         this.save.active = this.reset.active = true;
      } else {
         this.refreshValue();
      }
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      var1.fill(0, 0, this.width, this.height, -1643639536);
      var1.fill(this.left - 9, this.top - 3, this.left + this.span + 9, this.top + 216, -15524572);
      var1.renderOutline(this.left - 9, this.top - 3, this.span + 18, 219, -13285810);
      var1.fill(this.left - 9, this.top - 3, this.left + this.span + 9, this.top - 1, -8922113);
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      super.render(var1, var2, var3, var4);
      var1.drawString(this.font, this.title, this.left, this.top + 7, -1576719, false);
      var1.drawString(this.font, label(this.tab < 3 ? "identifier" : GROUPS[this.tab]), this.left, this.top + 49, -6508618, false);
      var1.drawString(this.font, label(this.tab < 2 ? "preset" : (this.tab == 4 ? "limit" : "rate")), this.left, this.top + 92, -6508618, false);
      Component var5 = label(this.result.isEmpty() ? "hint_" + GROUPS[this.tab] : this.result);
      int var6 = this.result.isEmpty() ? -6508618 : (this.result.equals("saved") ? -7544143 : -28033);
      var1.drawWordWrap(this.font, var5, this.left, this.top + 131, this.span, var6);
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }

   public boolean isPauseScreen() {
      return false;
   }
}

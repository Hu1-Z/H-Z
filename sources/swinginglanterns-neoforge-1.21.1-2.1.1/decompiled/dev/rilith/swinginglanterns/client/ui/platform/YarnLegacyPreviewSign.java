package dev.rilith.swinginglanterns.client.ui.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.HangingSignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;

public final class YarnLegacyPreviewSign extends HangingSignBlockEntity {
   private SignText text = new SignText();
   private String line;

   public YarnLegacyPreviewSign(BlockState state) {
      super(BlockPos.ZERO, state);
   }

   void setLine(String line) {
      String wanted = line != null ? line : "";
      if (!wanted.equals(this.line)) {
         this.line = wanted;
         this.text = new SignText().setMessage(1, Component.literal(wanted));
      }
   }

   public SignText getFrontText() {
      return this.text;
   }

   public SignText getBackText() {
      return this.text;
   }
}

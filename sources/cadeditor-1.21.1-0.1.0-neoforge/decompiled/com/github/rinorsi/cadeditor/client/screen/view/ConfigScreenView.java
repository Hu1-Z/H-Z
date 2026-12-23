package com.github.rinorsi.cadeditor.client.screen.view;

import com.github.franckyi.guapi.api.GuapiHelper;
import com.github.franckyi.guapi.api.node.Node;
import com.github.rinorsi.cadeditor.common.ModTexts;

public class ConfigScreenView extends CategoryEntryScreenView {
   @Override
   public void build() {
      super.build();
      this.getCancelButton().setLabel(ModTexts.CLOSE);
      this.getCancelButton().setPrefWidth(150);
      this.getDoneButton().setLabel(ModTexts.SAVE);
      this.getDoneButton().setPrefWidth(150);
   }

   @Override
   protected Node createHeader() {
      return GuapiHelper.label(ModTexts.title(ModTexts.SETTINGS.copy())).textAlign(GuapiHelper.CENTER).prefHeight(20);
   }
}

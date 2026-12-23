package top.cnpcplus.lines;

import noppes.npcs.controllers.data.Line;
import top.cnpcplus.text.StyledText;
import top.cnpcplus.text.TextStyles;

public final class ArrayLine extends Line {
   public SoundArray sounds = new SoundArray();

   public static ArrayLine of(Line line) {
      if (line instanceof ArrayLine array) {
         return array;
      } else {
         ArrayLine out = new ArrayLine();
         out.setText(line.getText());
         out.setSound(line.getSound());
         out.setShowText(line.getShowText());
         out.styled(TextStyles.get(line, "Spans", line.getText()).legacy());
         return out;
      }
   }

   public String getSound() {
      return this.sounds.first();
   }

   public void setSound(String value) {
      this.sounds.single(value);
   }

   public StyledText styled() {
      return TextStyles.get(this, "Spans", this.getText());
   }

   public void styled(StyledText value) {
      this.setText(value.text());
      TextStyles.put(this, "Spans", value);
   }

   public ArrayLine copy() {
      ArrayLine copy = new ArrayLine();
      copy.setText(this.getText());
      copy.setShowText(this.getShowText());
      copy.sounds = this.sounds.copy();
      copy.styled(this.styled());
      return copy;
   }

   public Line forPlayback() {
      Line copy = new Line(this.getText());
      copy.setShowText(this.getShowText());
      copy.setSound(this.sounds.choose());
      TextStyles.put(copy, "Spans", this.styled());
      return copy;
   }
}

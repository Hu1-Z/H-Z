package noppes.npcs.api.overlay;

public interface ILabel extends IOverlayComponent {
   String getText();

   ILabel setText(String var1);

   ILabel setCentered(boolean var1);

   boolean isCentered();

   float getScale();

   void setScale(float var1);
}

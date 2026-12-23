package fi.dy.masa.malilib.interfaces;

import fi.dy.masa.malilib.util.PositionUtils;

public interface ICoordinateValueModifier {
   boolean modifyValue(PositionUtils.CoordinateType var1, int var2);

   boolean setValueFromString(PositionUtils.CoordinateType var1, String var2);
}

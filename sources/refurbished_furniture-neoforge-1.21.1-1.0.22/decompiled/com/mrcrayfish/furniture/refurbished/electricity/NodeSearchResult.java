package com.mrcrayfish.furniture.refurbished.electricity;

import java.util.List;

public record NodeSearchResult(boolean overloaded, List<IElectricityNode> nodes) {
}

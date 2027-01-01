package dev.hz.items;
import java.util.*;
public final class CatalogTest {
    public static void main(String[] args){
        var seen=new HashSet<String>();var counts=new EnumMap<ItemCatalog.Category,Integer>(ItemCatalog.Category.class);
        for(var e:ItemCatalog.ENTRIES){if(!seen.add(e.id())||!e.id().matches("[a-z0-9_]+"))throw new AssertionError(e);counts.merge(e.category(),1,Integer::sum);}
        if(seen.size()!=38||!counts.equals(Map.of(ItemCatalog.Category.BUILD,5,ItemCatalog.Category.HOUSEHOLD,6,ItemCatalog.Category.MECHANICAL,3,ItemCatalog.Category.ELECTRONIC,5,ItemCatalog.Category.VALUABLE,4,ItemCatalog.Category.TROPHY,9,ItemCatalog.Category.MONEY,6)))throw new AssertionError(counts);
        System.out.println("38 unique stable HZItems IDs and exact group sizes");
    }
}

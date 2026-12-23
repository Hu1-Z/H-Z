package com.railwayteam.railways.mixin_interfaces;

import com.railwayteam.railways.content.switches.TrackSwitch;
import com.railwayteam.railways.content.switches.TrackSwitchBlock;
import com.simibubi.create.content.trains.graph.TrackEdge;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.signal.TrackEdgePoint;
import java.util.Map;
import java.util.Optional;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import org.jetbrains.annotations.ApiStatus.Internal;

public interface IGenerallySearchableNavigation {
   void railways$searchGeneral(double var1, boolean var3, IGenerallySearchableNavigation.PointTest var4);

   void railways$searchGeneral(double var1, double var3, boolean var5, IGenerallySearchableNavigation.PointTest var6);

   Pair<TrackSwitch, Pair<Boolean, Optional<TrackSwitchBlock.SwitchState>>> railways$findNearestApproachableSwitch(boolean var1);

   @Internal
   class FrontierEntry implements Comparable<IGenerallySearchableNavigation.FrontierEntry> {
      public double distance;
      public int penalty;
      public TrackNode node1;
      public TrackNode node2;
      public TrackEdge edge;

      public FrontierEntry(double distance, int penalty, TrackNode node1, TrackNode node2, TrackEdge edge) {
         this.distance = distance;
         this.penalty = penalty;
         this.node1 = node1;
         this.node2 = node2;
         this.edge = edge;
      }

      public int compareTo(IGenerallySearchableNavigation.FrontierEntry o) {
         return Double.compare(this.distance + this.penalty, o.distance + o.penalty);
      }
   }

   @FunctionalInterface
   @Internal
   interface PointTest {
      boolean test(
         double var1, double var3, Map<TrackEdge, Pair<Boolean, Couple<TrackNode>>> var5, Pair<Couple<TrackNode>, TrackEdge> var6, TrackEdgePoint var7
      );
   }
}

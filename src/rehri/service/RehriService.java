package src.rehri.service;

import java.time.LocalDate;
import java.util.List;
import src.rehri.data.SightingSource;
import src.rehri.data.SimulatedSightingSource;
import src.rehri.engine.RoundLearner;
import src.rehri.model.Sighting;
import src.rehri.structures.ArrivalNode;
import src.rehri.structures.ArrivalTree;
import src.rehri.structures.RoundList;
import src.rehri.structures.RoundNode;
import src.rehri.data.JdbcSightingSource;

// this does the work
// the window only asks this class for answers
public class RehriService {
    private static final int NUMBER_OF_VENDORS = 6;
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 23);   //or whatever is the date today

    private final RoundLearner learner = new RoundLearner();
    private final List<Sighting> sightings;

    public RehriService() {
        // simulating 28 days of sightings till yesterday from the database
        SightingSource source = new JdbcSightingSource();
        sightings = source.load();
    }

    public RoundList getRound(int vendorId, boolean weekend) {
        return learner.learn(sightings, vendorId, weekend);
    }

    // who comes to this zone between start and end minutes of the day?
    public List<ArrivalNode> getArrivals(int zoneId, boolean weekend, int start, int end) {
        ArrivalTree tree = new ArrivalTree();

        for (int vendorId = 1; vendorId <= NUMBER_OF_VENDORS; vendorId++) {
            RoundList round = getRound(vendorId, weekend);
            RoundNode stop = round.getHead();

            if (stop == null) {
                continue;    // no pattern for this vendor
            }
            do {
                if (stop.zoneId == zoneId) {
                    tree.add(stop.usualMinute, vendorId, stop.confidence);
                }
                stop = stop.next;
            } while (stop != round.getHead());
        }
        return tree.findBetween(start, end);
    }

    public void report(int vendorId, int zoneId, int hour, int minute) {
        int reporterId = 1;    // no login yet
        Sighting sighting = new Sighting(vendorId, zoneId, TODAY.atTime(hour, minute), reporterId);
        sightings.add(sighting);
    }

    public int countSightings() {
        return sightings.size();
    }
}

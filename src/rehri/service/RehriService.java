package src.rehri.service;

import java.time.LocalDate;
import java.util.List;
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
    private static final LocalDate TODAY = LocalDate.now();

    private final RoundLearner learner = new RoundLearner();
    private final List<Sighting> sightings;
    private final JdbcSightingSource source = new JdbcSightingSource();

    public RehriService() {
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
        source.save(sighting);       // to save it in MySQL
        sightings.add(sighting);     // keep the list in memory up to date
    }

    public void setListed(int vendorId, boolean listed) {
        source.setListed(vendorId, listed);   // change the database
        sightings.clear();                    // empty the old list
        sightings.addAll(source.load());      // read it again
    }

    public void deleteNewestReport() {
        source.deleteNewest();             // deleting it in MySQL
        sightings.clear();                 
        sightings.addAll(source.load());   // emptying the old list and reading it again
    }

    public int countSightings() {
        return sightings.size();
    }
}

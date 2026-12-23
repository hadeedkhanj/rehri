package src.rehri.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import src.rehri.model.Sighting;
import src.rehri.structures.RoundList;
import src.rehri.structures.RoundNode;

// turns many sightings into one vendor's round
// learns about their rounds as well when it collects minutes of where they were usually spotted
public class RoundLearner {
    private static final int NUMBER_OF_ZONES = 5;
    private static final int MINIMUM_REPORTS = 3;    // fewer than this is not a pattern so min reports should be 3
    private static final int CLOSE_MINUTES = 15;     //close to the usual time // within 15 minutes is close

    public RoundList learn(List<Sighting> sightings, int vendorId, boolean forWeekend) {
        List<RoundNode> stops = new ArrayList<>();

        // checking every zone to see if this vendor comes here usually or not
        for (int zoneId = 1; zoneId <= NUMBER_OF_ZONES; zoneId++) {
            List<Integer> minutes = collectMinutes(sightings, vendorId, zoneId, forWeekend);

            // Too few reports (maybe wrong ones), so skip this zone
            if (minutes.size() < MINIMUM_REPORTS) {
                continue;
            }

            int usualMinute = findMiddleTime(minutes);
            int confidence = findConfidence(minutes, usualMinute);
            stops.add(new RoundNode(zoneId, usualMinute, confidence));
        }

        // The round must be in time order
        sortByTime(stops);

        // Copy the sorted stops into the circular list
        RoundList round = new RoundList();
        for (RoundNode stop : stops) {
            round.add(stop.zoneId, stop.usualMinute, stop.confidence);
        }
        return round;
    }

    // gets the times this vendor was seen in this zone
    private List<Integer> collectMinutes(List<Sighting> sightings, int vendorId, int zoneId, boolean forWeekend) {

        List<Integer> minutes = new ArrayList<>();

        for (Sighting sighting : sightings) {
            boolean sameVendor = sighting.getVendorId() == vendorId;
            boolean sameZone = sighting.getZoneId() == zoneId;
            boolean sameDayType = sighting.isWeekend() == forWeekend;

            // Keep the time only if all three match
            if (sameVendor && sameZone && sameDayType) {
                minutes.add(sighting.getMinuteOfDay());
            }
        }
        return minutes;
    }

    // Sort the times and take the one in the middle (the median)
    private int findMiddleTime(List<Integer> minutes) {
        Collections.sort(minutes);
        int middlePosition = minutes.size() / 2;
        return minutes.get(middlePosition);
    }

    // what percent of the reports were close to the usual time?
    // an example is that 4 reports close out of 5 gives 4 * 100 / 5 = 80
    private int findConfidence(List<Integer> minutes, int usualMinute) {
        int closeReports = 0;

        for (int minute : minutes) {
            // Math.abs will remove the minus sign so early and late count the same
            int difference = Math.abs(minute - usualMinute);

            if (difference <= CLOSE_MINUTES) {
                closeReports++;
            }
        }
        return closeReports * 100 / minutes.size();
    }

    // used bubble sorting here to swap neighbours that are in the wrong order
    private void sortByTime(List<RoundNode> stops) {
        for (int pass = 0; pass < stops.size() - 1; pass++) {
            for (int i = 0; i < stops.size() - 1 - pass; i++) {
                RoundNode first = stops.get(i);
                RoundNode second = stops.get(i + 1);

                if (first.usualMinute > second.usualMinute) {
                    stops.set(i, second);
                    stops.set(i + 1, first);
                }
            }
        }
    }
}

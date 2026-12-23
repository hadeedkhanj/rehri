package src.rehri;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import src.rehri.Sighting;



// simulating data since i dont have actual data right now 
public class SimulatedSightingSource implements SightingSource {

    // {vendorId, zoneId, usual minute of day}

    private static final int[][] STOPS = {
        {1,1,960}, {1,2,1020}, {1,3,1095},
        {2,3,600}, {2,4,660},  {2,5,750},
        {3,2,840}, {3,1,930},  {3,5,1050},
        {4,4,540}, {4,2,630},  {4,1,720},
        {5,5,900}, {5,3,990},  {5,4,1080},
        {6,1,660}, {6,4,780},  {6,2,1140}
    };

    private final LocalDate lastDay;
    private final int days;
    private final long seed;

    public SimulatedSightingSource(LocalDate lastDay, int days, long seed) {
        this.lastDay = lastDay;
        this.days = days;
        this.seed = seed;
    }

    @Override
    public List<Sighting> load() {
        Random random = new Random(seed);   // same seed = same data
        List<Sighting> result = new ArrayList<>();

        for (int back = days - 1; back >= 0; back--) {
            LocalDate date = lastDay.minusDays(back);
            boolean weekend = date.getDayOfWeek() == DayOfWeek.SATURDAY
                    || date.getDayOfWeek() == DayOfWeek.SUNDAY;

            for (int vendor = 1; vendor <= 6; vendor++) {
                if (random.nextDouble() < 0.15) continue;   // skipped the day

                for (int[] stop : STOPS) {
                    if (stop[0] != vendor) continue;

                    int zone = stop[1];
                    if (random.nextDouble() < 0.05) {       // wrong report
                        zone = 1 + random.nextInt(5);
                    }
                    int minute = stop[2] + (weekend ? 60 : 0)
                            + random.nextInt(31) - 15;      // +- 15 min
                    LocalDateTime time = date.atStartOfDay().plusMinutes(minute);
                    int reporter = 1 + random.nextInt(8);

                    result.add(new Sighting(vendor, zone, time, reporter));
                }
            }
        }
        return result;
    }
}

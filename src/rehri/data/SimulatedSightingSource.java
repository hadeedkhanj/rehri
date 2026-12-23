package src.rehri.data;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import src.rehri.model.Sighting;

// making fake sightings, because i dont have real reports yet
public class SimulatedSightingSource implements SightingSource {

    // each row is like: {vendor ID, zone ID, usual minute of the day}
    // the time is read like this: 4:00 pm (16 * 60 = 960)
    private static final int[][] USUAL_STOPS = {
        {1, 1, 960}, {1, 2, 1020}, {1, 3, 1095},
        {2, 3, 600}, {2, 4, 660},  {2, 5, 750},
        {3, 2, 840}, {3, 1, 930},  {3, 5, 1050},
        {4, 4, 540}, {4, 2, 630},  {4, 1, 720},
        {5, 5, 900}, {5, 3, 990},  {5, 4, 1080},
        {6, 1, 660}, {6, 4, 780},  {6, 2, 1140}
    };

    private static final int NUMBER_OF_ZONES = 5;
    private static final int NUMBER_OF_REPORTERS = 8;

    private final LocalDate lastDay;
    private final int numberOfDays;
    private final Random random;

    public SimulatedSightingSource(LocalDate lastDay, int numberOfDays, int startingNumber) {
        this.lastDay = lastDay;
        this.numberOfDays = numberOfDays;
        // the same starting number gives the same "random" data on every run
        this.random = new Random(startingNumber);
    }

    @Override
    public List<Sighting> load() {
        List<Sighting> sightings = new ArrayList<>();

        // go from the oldest day up to the last day
        for (int daysAgo = numberOfDays - 1; daysAgo >= 0; daysAgo--) {
            LocalDate date = lastDay.minusDays(daysAgo);
            addSightingsForDay(date, sightings);
        }
        return sightings;
    }

    private void addSightingsForDay(LocalDate date, List<Sighting> sightings) {
        for (int[] stop : USUAL_STOPS) {

            // 15 out of 100 times, nobody sees the vendor at this stop
            // if its 15 or below we dont consider it a sighting
            if (chance(15)) {
                continue;
            }

            int vendorId = stop[0];
            int zoneId = stop[1];
            int minute = stop[2];

            // 5 out of 100 reports name a random zone (a wrong report)
            //so we choose between 1 and the total number of zones
            if (chance(5)) {
                zoneId = randomBetween(1, NUMBER_OF_ZONES);
            }

            // Vendors come later on weekends
            if (isWeekend(date)) {
                minute = minute + 60;
            }

            // Vendors are never exactly on time: up to 15 minutes early or late
            // add a num between -15 and 15 for eta   //newjeans reference 
            int delay = randomBetween(-15, 15);
            minute = minute + delay;

            LocalDateTime time = date.atStartOfDay().plusMinutes(minute);
            int reporterId = randomBetween(1, NUMBER_OF_REPORTERS);

            Sighting sighting = new Sighting(vendorId, zoneId, time, reporterId);
            sightings.add(sighting);
        }
    }

    // true percent times out of 100
    private boolean chance(int percent) {
        int number = random.nextInt(100);   // gives 0 to 99
        return number < percent;
    }

    // a random whole number from lowest to highest which also includes both
    private int randomBetween(int lowest, int highest) {
        int howManyChoices = highest - lowest + 1;
        return lowest + random.nextInt(howManyChoices);
    }

    private boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }
}

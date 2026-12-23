package src.rehri;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import src.rehri.data.SimulatedSightingSource;
import src.rehri.data.SightingSource;
import src.rehri.engine.RoundLearner;
import src.rehri.model.Sighting;
import src.rehri.structures.ArrivalNode;
import src.rehri.structures.ArrivalTree;
import src.rehri.structures.RoundList;
import src.rehri.structures.RoundNode;
import src.rehri.model.Names;

// this will be the menu
public class ConsoleApp {
    private static final int NUMBER_OF_VENDORS = 6;
    private static final int NUMBER_OF_ZONES = 5;
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 23);

    private final Scanner scanner = new Scanner(System.in);
    private final RoundLearner learner = new RoundLearner();
    private final List<Sighting> sightings;

    public ConsoleApp() {
        // 28 days of simulated sightings until yesterday (minused 1 day)
        SightingSource source = new SimulatedSightingSource(TODAY.minusDays(1), 28, 42);
        sightings = source.load();
    }

    public static void main(String[] args) {
        ConsoleApp app = new ConsoleApp();
        app.run();
    }

    // menu keeps on showing until user presses 41
    private void run() {
        int choice = 0;

        while (choice != 4) {
            System.out.println();
            System.out.println("===== REHRI (simulated data) =====");
            System.out.println("1. Who is coming to my zone?");
            System.out.println("2. Show a vendor's round");
            System.out.println("3. Report a sighting");
            System.out.println("4. Exit");
            choice = askNumber("Choose", 1, 4);

            if (choice == 1) {
                showArrivals();
            } else if (choice == 2) {
                showRound();
            } else if (choice == 3) {
                reportSighting();
            }
        }
    }

    // this is the range check for the number 
    // take string as input and convert to integer
    private int askNumber(String question, int lowest, int highest) {
        while (true) {
            System.out.print(question + " (" + lowest + "-" + highest + "): ");
            String text = scanner.nextLine().trim();

            try {
                int number = Integer.parseInt(text);
                if (number >= lowest && number <= highest) {
                    return number;
                }
            } catch (NumberFormatException error) {
                // a number wasnt entered
            }
            System.out.println("please enter a valid number");
        }
    }

    private boolean askWeekend() {
        int answer = askNumber("1 = weekday, 2 = weekend", 1, 2);
        return answer == 2;
    }

    // turns the minutes into proper time format 
    // an example is converting 602 into something like 11:02
    private String formatTime(int minuteOfDay) {
        int hour = minuteOfDay / 60;       // whole hours
        int minute = minuteOfDay % 60;     // minutes left over
        return String.format("%02d:%02d", hour, minute);
    }

    private void showArrivals() {
        printNames(Names.ZONES);
        int zoneId = askNumber("Zone", 1, NUMBER_OF_ZONES);
        boolean weekend = askWeekend();
        int hour = askNumber("From which hour", 0, 23);

        ArrivalTree tree = buildTree(zoneId, weekend);

        // Search a two hour window
        int start = hour * 60;       // hours to minutes
        int end = start + 120;       // 120 minutes later
        List<ArrivalNode> arrivals = tree.findBetween(start, end);

        if (arrivals.isEmpty()) {
            System.out.println("Nobody is expected in the next 2 hours");
        }
        for (ArrivalNode arrival : arrivals) {
            System.out.println(Names.vendor(arrival.vendorId) + " at about "
                    + formatTime(arrival.minute)
                    + " (confidence " + arrival.confidence + "%)");
        }
    }

    // puts every vendor's stop in this zone into one AVL tree
    private ArrivalTree buildTree(int zoneId, boolean weekend) {
        ArrivalTree tree = new ArrivalTree();

        for (int vendorId = 1; vendorId <= NUMBER_OF_VENDORS; vendorId++) {
            RoundList round = learner.learn(sightings, vendorId, weekend);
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
        return tree;
    }

    private void showRound() {
        printNames(Names.VENDORS);
        int vendorId = askNumber("Vendor", 1, NUMBER_OF_VENDORS);
        boolean weekend = askWeekend();

        RoundList round = learner.learn(sightings, vendorId, weekend);
        RoundNode stop = round.getHead();

        if (stop == null) {
            System.out.println("No pattern yet");
            return;
        }
        do {
            System.out.println(Names.zone(stop.zoneId) + " at about " + formatTime(stop.usualMinute)
             + " (confidence " + stop.confidence + "%)");
            stop = stop.next;
        } while (stop != round.getHead());
    }

    // a new report is added and the next search learns from it too
    private void reportSighting() {
        printNames(Names.VENDORS);
        int vendorId = askNumber("Vendor", 1, NUMBER_OF_VENDORS);
        printNames(Names.ZONES);
        int zoneId = askNumber("Zone", 1, NUMBER_OF_ZONES);
        int hour = askNumber("Hour", 0, 23);
        int minute = askNumber("Minute", 0, 59);

        int reporterId = 1;    // no login yet, so one default reporter
        Sighting sighting = new Sighting(vendorId, zoneId,
                TODAY.atTime(hour, minute), reporterId);
        sightings.add(sighting);

        System.out.println("The sighting has been saved\n Total sightings: " + sightings.size());
    }

    // prints each name with the number to type
    private void printNames(String[] names) {
        for (int index = 0; index < names.length; index++) {
            int id = index + 1;     // list positions start at 0 and ids at 1 so index + 1
            System.out.println(id + ". " + names[index]);
        }
    }
}

package src.rehri;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import src.rehri.model.*;
import src.rehri.data.*;
import src.rehri.structures.*;
import src.rehri.engine.*;



public class Main {
    public static void main(String[] args) {

        //just for testing

        // 1st test after the models
        Zone gate = new Zone(1, "College Gate");   // ill rename to the real local zones later
        Vendor kulfi = new Vendor(1, "Kulfi wala", Category.FOOD, List.of("kulfi"), true);
        Vendor shoes = new Vendor(2, "Shoe stall", Category.CLOTHES_SHOES, List.of("shoes"), true);

        Sighting s = new Sighting(1, 1, LocalDateTime.of(2026, 12, 14, 17, 20), 101);

        System.out.println(gate + " | " + kulfi + " | " + shoes);
        System.out.println(s + " -> minute of day " + s.getMinuteOfDay());


        //second test after the sighting simulation

        SightingSource source = new SimulatedSightingSource(LocalDate.of(2026, 12, 22), 28, 42);
        List<Sighting> all = source.load();
        System.out.println("Sightings: " + all.size());

        //third test for the round list to get the zone id of the node

        RoundList round = new RoundList();
        round.add(1, 960, 80);
        round.add(2, 1020, 70);
        round.add(3, 1095, 60);

        RoundNode nextStop = round.findNextStop(1000);
        System.out.println("Next zone: " + nextStop.zoneId);    // expect 2

        RoundNode lateStop = round.findNextStop(1200);
        System.out.println("After 8 pm: " + lateStop.zoneId);   // expect 1


        // fourth test after creating the engine
        RoundLearner learner = new RoundLearner();
        RoundList learned = learner.learn(all, 1, false);   // for all sightings, vendor 1, weekdays
        learned.print(); //zone x at minute y with confidence z

    }
}

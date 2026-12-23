package src.rehri.model;

// names for our rehri walay
public class Names {
    // position 0 is zone 1, position 1 is zone 2 and so on..
    public static final String[] ZONES = {
        "Chinnar Road", "Jadoon Plaza Phase 2", "Dhamtour Mour", "University Road", "Main Bazaar"
    };

    // position 0 is vendor 1 and so on
    public static final String[] VENDORS = {
        "Kulfi Wala", "Chaat Wala", "Sabzi Wala",
        "Shoes Wala", "Challi/Sitte Wala", "Thrift Jackets"
    };

    // example: zone(1) gives "Chinnar Road (1)"
    public static String zone(int zoneId) {
        return ZONES[zoneId - 1] + " (" + zoneId + ")";
    }

    public static String vendor(int vendorId) {
        return VENDORS[vendorId - 1] + " (" + vendorId + ")";
    }
}

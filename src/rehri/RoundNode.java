package src.rehri;

public class RoundNode {
    int zoneId;
    int usualMinute;   // minute of the day, for example 960 = 4:00 pm
    int confidence;    // 0 to 100
    RoundNode next;    // the stop that comes after this one

    public RoundNode(int zoneId, int usualMinute, int confidence) {
        this.zoneId = zoneId;
        this.usualMinute = usualMinute;
        this.confidence = confidence;
        this.next = null;
    }
}

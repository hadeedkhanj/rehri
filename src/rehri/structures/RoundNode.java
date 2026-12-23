package src.rehri.structures;

public class RoundNode {
    public int zoneId;
    public int usualMinute;   // minute of the day, for example 960 = 4:00 pm
    public int confidence;    // 0 to 100
    public RoundNode next;    // the stop that comes after this one

    public RoundNode(int zoneId, int usualMinute, int confidence) {
        this.zoneId = zoneId;
        this.usualMinute = usualMinute;
        this.confidence = confidence;
        this.next = null;
    }
}

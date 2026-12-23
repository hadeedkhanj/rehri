package src.rehri.structures;

// the node has one expected arrival: which vendor comes and when does he come
public class ArrivalNode {
    public int minute;          // the tree is ordered by this
    public int vendorId;
    public int confidence;
    public int height = 1;      
    public ArrivalNode left;    // earlier times
    public ArrivalNode right;   // later times

    public ArrivalNode(int minute, int vendorId, int confidence) {
        this.minute = minute;
        this.vendorId = vendorId;
        this.confidence = confidence;
    }
}

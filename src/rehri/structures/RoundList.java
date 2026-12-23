package src.rehri.structures;

//a circular linked list because vendor round repeats every day and after the last step we go back to the first

public class RoundList {
    private RoundNode head;   // first stop
    private RoundNode tail;   // last stop

    // adding a stop at the end
    //stops will be added in time order
    public void add(int zoneId, int usualMinute, int confidence) {
        RoundNode newNode = new RoundNode(zoneId, usualMinute, confidence);

        //making the list circular and inserting the node
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        tail.next = head;       
    }

    // the first stop at or after the given time
    public RoundNode findNextStop(int currentMinute) {
        if (head == null) {
            return null;
        }
        RoundNode current = head;
        do {
            if (current.usualMinute >= currentMinute) {    // if arrival is now or later // is this stop still to come?
                return current;
            }
            current = current.next;
        } while (current != head);   // stop after one full circle

        return head;   // all stops have passed, so the next is tomorrow's first
    }

    public void print() {
        if (head == null) {
            System.out.println("No pattern yet");
            return;
        }
        RoundNode current = head;
        do {
            System.out.println("Zone " + current.zoneId + " at minute " + current.usualMinute + " with confidence " + current.confidence);
            current = current.next;
        } while (current != head);
    }

    public RoundNode getHead() {
        return head;
    }

    
}

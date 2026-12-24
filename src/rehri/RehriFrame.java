package src.rehri;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import src.rehri.service.RehriService;
import src.rehri.structures.ArrivalNode;
import src.rehri.structures.RoundList;
import src.rehri.structures.RoundNode;
import src.rehri.model.Names;
import src.rehri.data.ReportQueries;

// this is the window
// it only reads choices and shows results
public class RehriFrame extends JFrame {
    private final RehriService service = new RehriService();

    public RehriFrame() {
        super("Rehri");

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Find", createFindTab());
        tabs.addTab("Vendor round", createRoundTab());
        tabs.addTab("Report", createReportTab());
        tabs.addTab("Statistics", createStatisticsTab());
        tabs.addTab("Vendors", createVendorsTab());
        add(tabs);

        setSize(480, 360);
        setLocationRelativeTo(null);               // centre of the screen
        setDefaultCloseOperation(EXIT_ON_CLOSE);   // closing ends the program
    }

    private JPanel createFindTab() {
        JComboBox<String> zoneBox = createNameBox(Names.ZONES);
        JComboBox<String> dayBox = createDayBox();
        JComboBox<Integer> hourBox = createNumberBox(0, 23);
        hourBox.setSelectedItem(10);
        JTextArea output = createOutput();
        JButton button = new JButton("Who is coming?");

        button.addActionListener(event -> {
            int zoneId = zoneBox.getSelectedIndex() + 1;
            boolean weekend = dayBox.getSelectedIndex() == 1;
            int hour = (Integer) hourBox.getSelectedItem();
            int start = hour * 60;    // hours to minutes
            int end = start + 120;    // two hours later

            List<ArrivalNode> arrivals = service.getArrivals(zoneId, weekend, start, end);

            output.setText("");
            if (arrivals.isEmpty()) {
                output.setText("Nobody is expected in these 2 hours");
            }
            for (ArrivalNode arrival : arrivals) {
                output.append(Names.vendor(arrival.vendorId) + " at about " + formatTime(arrival.minute)
                + " (confidence " + arrival.confidence + "%)\n");
            }
        });

        JPanel form = createForm();
        addRow(form, "Zone", zoneBox);
        addRow(form, "Day", dayBox);
        addRow(form, "From hour", hourBox);
        return createTab(form, button, output);
    }

    private JPanel createRoundTab() {
        JComboBox<String> vendorBox = createNameBox(Names.VENDORS);
        JComboBox<String> dayBox = createDayBox();
        JTextArea output = createOutput();
        JButton button = new JButton("Show round");

        button.addActionListener(event -> {
            int vendorId = vendorBox.getSelectedIndex() + 1;
            boolean weekend = dayBox.getSelectedIndex() == 1;

            RoundList round = service.getRound(vendorId, weekend);
            RoundNode stop = round.getHead();

            output.setText("");
            if (stop == null) {
                output.setText("No pattern yet");
                return;
            }
            do {
                output.append(Names.zone(stop.zoneId) + " at about "
                        + formatTime(stop.usualMinute)
                        + " (confidence " + stop.confidence + "%)\n");
                stop = stop.next;
            } while (stop != round.getHead());
        });

        JPanel form = createForm();
        addRow(form, "Vendor", vendorBox);
        addRow(form, "Day", dayBox);
        return createTab(form, button, output);
    }

    private JPanel createReportTab() {
        JComboBox<String> vendorBox = createNameBox(Names.VENDORS);
        JComboBox<String> zoneBox = createNameBox(Names.ZONES);
        JComboBox<Integer> hourBox = createNumberBox(0, 23);
        JComboBox<Integer> minuteBox = createNumberBox(0, 59);
        JTextArea output = createOutput();
        JButton button = new JButton("Save sighting");

        button.addActionListener(event -> {
            int vendorId = vendorBox.getSelectedIndex() + 1;
            int zoneId = zoneBox.getSelectedIndex() + 1;
            int hour = (Integer) hourBox.getSelectedItem();
            int minute = (Integer) minuteBox.getSelectedItem();

            service.report(vendorId, zoneId, hour, minute);
            output.setText("Saved!\n Total sightings: " + service.countSightings());
        });

        JPanel form = createForm();
        addRow(form, "Vendor", vendorBox);
        addRow(form, "Zone", zoneBox);
        addRow(form, "Hour", hourBox);
        addRow(form, "Minute", minuteBox);

        JButton deleteButton = new JButton("Delete newest report");

        // runs when the button is clicked
        deleteButton.addActionListener(event -> {
            service.deleteNewestReport();
            output.setText("Deleted!\n Total sightings: " + service.countSightings());
        });

        form.add(new JLabel(""));    // empty left cell
        form.add(deleteButton);

        return createTab(form, button, output);
    }

    private JPanel createVendorsTab() {
        JComboBox<String> vendorBox = createNameBox(Names.VENDORS);
        JComboBox<String> choiceBox = new JComboBox<>();
        choiceBox.addItem("Show");   // position 0
        choiceBox.addItem("Hide");   // position 1
        JTextArea output = createOutput();
        JButton button = new JButton("Apply");

        button.addActionListener(event -> {
            int vendorId = vendorBox.getSelectedIndex() + 1;
            boolean listed = choiceBox.getSelectedIndex() == 0;
            service.setListed(vendorId, listed);
            output.setText("Done");
        });

        JPanel form = createForm();
        addRow(form, "Vendor", vendorBox);
        addRow(form, "Visibility", choiceBox);
        return createTab(form, button, output);
    }

    // helper functions that are used by all 3 tabs

    private JPanel createStatisticsTab() {
        ReportQueries queries = new ReportQueries();
        JTextArea output = createOutput();
        JButton button = new JButton("Show busiest zones");

        // when clicked, ask the database and show the answer
        button.addActionListener(event -> output.setText(queries.busiestZones()));

        return createTab(createForm(), button, output);
    }

    private JComboBox<Integer> createNumberBox(int lowest, int highest) {
        JComboBox<Integer> box = new JComboBox<>();
        for (int number = lowest; number <= highest; number++) {
            box.addItem(number);
        }
        return box;
    }

    private JComboBox<String> createDayBox() {
        JComboBox<String> box = new JComboBox<>();
        box.addItem("Weekday");
        box.addItem("Weekend");
        return box;
    }

    // A dropdown filled with names
    private JComboBox<String> createNameBox(String[] names) {
        JComboBox<String> box = new JComboBox<>();
        for (int index = 0; index < names.length; index++) {
            int id = index + 1;    // list positions start at 0, our IDs at 1
            box.addItem(names[index] + " (" + id + ")");
        }
        return box;
    }

    private JTextArea createOutput() {
        JTextArea output = new JTextArea();
        output.setEditable(false);
        return output;
    }

    // grid with two columns: label on the left and box on the right
    private JPanel createForm() {
        return new JPanel(new GridLayout(0, 2, 8, 8));
    }

    private void addRow(JPanel form, String text, JComboBox<?> box) {
        form.add(new JLabel(text));
        form.add(box);
    }

    // form on top, button under it, results below
    private JPanel createTab(JPanel form, JButton button, JTextArea output) {
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.add(form, BorderLayout.CENTER);
        top.add(button, BorderLayout.SOUTH);

        JPanel tab = new JPanel(new BorderLayout(8, 8));
        tab.add(top, BorderLayout.NORTH);
        tab.add(new JScrollPane(output), BorderLayout.CENTER);
        return tab;
    }

    private String formatTime(int minuteOfDay) {
        int hour = minuteOfDay / 60;
        int minute = minuteOfDay % 60;
        return String.format("%02d:%02d", hour, minute);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RehriFrame frame = new RehriFrame();
            frame.setVisible(true);
        });
    }
}

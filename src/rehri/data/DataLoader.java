package src.rehri.data;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

import src.rehri.model.Sighting;

// it copies the simulated sightings into the sighting table
public class DataLoader {

    public static void main(String[] args) throws Exception {
        try (Connection connection = Database.connect()) {

            // stop if the table already has rows, so we never load twice
            if (countSightings(connection) > 0) {
                System.out.println("Data is already loaded");
                return;
            }

            // this is inserting all the sightings in the database
            SightingSource source = new SimulatedSightingSource(LocalDate.of(2026, 12, 22), 28, 42);
            insertAll(connection, source.load());

            System.out.println("Sightings in database: " + countSightings(connection));
        }
    }

    private static int countSightings(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM sighting")) {
            result.next();               // move to the only row
            return result.getInt(1);     // read its first column
        }
    }

    private static void insertAll(Connection connection, List<Sighting> sightings) throws Exception {
        // each ? is a blank that we fill in below
        String sql = "INSERT INTO sighting (vendor_id, zone_id, reporter_id, seen_at) VALUES (?, ?, ?, ?)";

        // transaction: nothing is saved until commit()
        connection.setAutoCommit(false);

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Sighting sighting : sightings) {
                statement.setInt(1, sighting.getVendorId());
                statement.setInt(2, sighting.getZoneId());
                statement.setInt(3, sighting.getReporterId());
                statement.setTimestamp(4, Timestamp.valueOf(sighting.getTime()));
                statement.addBatch();        // put this row in the queue
            }
            statement.executeBatch();        // send all the queued rows
            connection.commit();             // save them permanently
        }
    }
}

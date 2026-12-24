package src.rehri.data;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import src.rehri.model.Sighting;

// reads the sightings from MySQL
public class JdbcSightingSource implements SightingSource {

    @Override
    public List<Sighting> load() {
        List<Sighting> sightings = new ArrayList<>();
        String sql = "SELECT vendor_id, zone_id, reporter_id, seen_at FROM sighting ORDER BY seen_at";

        try {
            Connection connection = Database.connect();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(sql);

            // one iteration is one row of the table
            while (result.next()) {
                int vendorId = result.getInt("vendor_id");
                int zoneId = result.getInt("zone_id");
                int reporterId = result.getInt("reporter_id");
                LocalDateTime time = result.getTimestamp("seen_at").toLocalDateTime();

                // turning that row into a java object
                sightings.add(new Sighting(vendorId, zoneId, time, reporterId));
            }
            connection.close();
        } catch (Exception error) {

            throw new RuntimeException("Could not read sightings", error);
        }

        System.out.println("Read " + sightings.size() + " sightings from MySQL");
        return sightings;
    }
}

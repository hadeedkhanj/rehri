package src.rehri.data;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.sql.PreparedStatement;

import src.rehri.model.Sighting;

// reads the sightings from MySQL
public class JdbcSightingSource implements SightingSource {

    @Override
    public List<Sighting> load() {
        List<Sighting> sightings = new ArrayList<>();
            String sql = "SELECT sighting.vendor_id, zone_id, reporter_id, seen_at FROM sighting "
                + "JOIN vendor ON sighting.vendor_id = vendor.vendor_id "
                + "WHERE vendor.listed = TRUE "
                + "ORDER BY seen_at";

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

    // adds one new row to the sighting table
    public void save(Sighting sighting) {
        
        String sql = "INSERT INTO sighting (vendor_id, zone_id, reporter_id, seen_at) VALUES (?, ?, ?, ?)";

        try {
            Connection connection = Database.connect();
            PreparedStatement statement = connection.prepareStatement(sql);

            // filling the blanks
            statement.setInt(1, sighting.getVendorId());
            statement.setInt(2, sighting.getZoneId());
            statement.setInt(3, sighting.getReporterId());
            statement.setObject(4, sighting.getTime());

            statement.executeUpdate();   // running the insert
            connection.close();
        } catch (Exception error) {
            throw new RuntimeException("Could not save the sighting", error);
        }
    }

    // removes the newest row of the sighting table
    public void deleteNewest() {
        String sql = "DELETE FROM sighting ORDER BY sighting_id DESC LIMIT 1";

        try {
            Connection connection = Database.connect();
            Statement statement = connection.createStatement();
            statement.executeUpdate(sql);
            connection.close();
        } catch (Exception error) {
            throw new RuntimeException("Could not delete the sighting", error);
        }
    }

        // changes one vendor's listed value
        // whether they want to be visible or not
    public void setListed(int vendorId, boolean listed) {
        String sql = "UPDATE vendor SET listed = ? WHERE vendor_id = ?";

        try {
            Connection connection = Database.connect();
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setBoolean(1, listed);    // first ?
            statement.setInt(2, vendorId);      // second ?
            statement.executeUpdate();
            connection.close();
        } catch (Exception error) {
            throw new RuntimeException("Could not update the vendor", error);
        }
    }
}

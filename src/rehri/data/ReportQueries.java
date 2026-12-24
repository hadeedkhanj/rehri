package src.rehri.data;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

// questions we ask the database
public class ReportQueries {

    // how many sightings has each zone had? busiest first
    public String busiestZones() {
        String sql = "SELECT zone.name, COUNT(*) AS total "
                   + "FROM sighting "
                   + "JOIN zone ON sighting.zone_id = zone.zone_id "
                   + "GROUP BY zone.zone_id, zone.name "
                   + "ORDER BY total DESC";
        String text = "";

        try {
            Connection connection = Database.connect();
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery(sql);

            // add one line of text for each row
            while (result.next()) {
                text = text + result.getString("name") + ": " + result.getInt("total") + " sightings\n";
            }
            connection.close();
        } catch (Exception error) {
            throw new RuntimeException("Could not run the report", error);
        }
        return text;
    }
}

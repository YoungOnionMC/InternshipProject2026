package io.github.YoungOnionMC;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SchemaSetup {

    public static void setup(Connection conn) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement("CREATE TABLE IF NOT EXISTS docking_table (" +
                "id VARCHAR(255) UNIQUE NOT NULL," +
                "ship_id VARCHAR(8)," +
                "port VARCHAR(255)," +
                "cargo_manifest VARCHAR(255) []," +
                "crew_count INT," +
                "arrival_time TIMESTAMP," +
                "prev_ports VARCHAR(255) []," +
                "suspicious BOOLEAN NOT NULL," +
                "last_update TIMESTAMP NOT NULL," +
                "partial_data BOOLEAN NOT NULL)");

        boolean result = stmt.execute();
        if(result) {
            var resultSet = stmt.getResultSet();
        } else {
            int count = stmt.getUpdateCount();
        }

        stmt = conn.prepareStatement("CREATE TABLE IF NOT EXISTS sus_table (" +
                "id VARCHAR(255) UNIQUE NOT NULL," +
                "safe INT NOT NULL," +
                "sus INT NOT NULL," +
                "last_update TIMESTAMP NOT NULL)");

        result = stmt.execute();
        if(result) {
            var resultSet = stmt.getResultSet();
        } else {
            int count = stmt.getUpdateCount();
        }

        stmt = conn.prepareStatement("SELECT * from sus_table");
        result = stmt.execute();
        if(result) {
            var resultSet = stmt.getResultSet();
            while(resultSet.next()) {
                Classifier.portSusMap.put(resultSet.getString(1),
                        new Classifier.Suspectibility(resultSet.getInt(2), resultSet.getInt(3), resultSet.getDate(4)));
            }
            resultSet.close();
        }
        stmt.close();
    }
}

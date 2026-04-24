package io.github.YoungOnionMC;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.lettuce.core.KeyValue;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;

import java.sql.Array;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {
    static final String POSTGRES_URL = "jdbc:postgresql://localhost:5432/postgres";
    static final String USER = "postgres";
    static final String PASSWORD = "my_27_postGRES!";

    static Connection conn = null;

    public static void main(String[] args) {
        try {
            conn = DriverManager.getConnection(POSTGRES_URL, USER, PASSWORD);
            if(conn != null) {
                SchemaSetup.setup(conn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        var pool = Executors.newScheduledThreadPool(1).scheduleAtFixedRate(Main::writeClassificationMap, 0, 5, TimeUnit.SECONDS);

        while (true) {
            try (RedisClient redisClient = RedisClient.create("redis://localhost:6379")) {
                try (var redisConn = redisClient.connect()) {
                    processRedisData(redisConn);
                }
            }
        }
    }

    static void writeClassificationMap() {
        if (conn != null) {

            // todo: stuff for syncing the sus map
        }
    }

    static void processRedisData(StatefulRedisConnection<String, String> connection) {
        var syncCommands = connection.sync();

        KeyValue<String, String> messages = syncCommands.brpop(0, "docking_request_queue");
        if(messages != null) {
            String rawJSON = messages.getValue();
            ObjectMapper mapper = new ObjectMapper();
            try {
                var dockingReq = mapper.readValue(rawJSON, DockingRequest.class);
                Classifier.classify(dockingReq);

                var stmt = conn.prepareStatement("INSERT INTO docking_table VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
                if (dockingReq.shipID() != null && dockingReq.timestamp() != null) {
                    String dockID = dockingReq.shipID() + "-" + dockingReq.timestamp();
                    stmt.setString(1, dockID);
                } else {
                    // todo generate unique id if either are null
                }
                if (dockingReq.shipID() != null) {
                    stmt.setString(2, dockingReq.shipID());
                }
                if (dockingReq.portID() != null) {
                    stmt.setString(3, dockingReq.portID());
                }
                if (dockingReq.cargo() != null) {
                    var cargoArray = conn.createArrayOf("varchar", dockingReq.cargo().toArray());
                    stmt.setArray(4, cargoArray);
                }
                if (dockingReq.crewCount() != 0) {
                    stmt.setInt(5, dockingReq.crewCount());
                }
                if (dockingReq.timestamp() != null) {
                    java.sql.Date sqlDate = new java.sql.Date(dockingReq.timestamp().getTime());
                    stmt.setDate(6, sqlDate);
                }
                if (dockingReq.prevPorts() != null) {
                    var portArray = conn.createArrayOf("varchar", dockingReq.prevPorts().toArray());
                    stmt.setArray(7, portArray);
                }

                boolean partialData = dockingReq.shipID() == null || dockingReq.prevPorts() == null || dockingReq.cargo() == null ||
                        dockingReq.crewCount() == 0 || dockingReq.timestamp() == null || dockingReq.portID() == null;
                stmt.setBoolean(8, partialData);

                stmt.execute();

            } catch (JsonProcessingException | SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
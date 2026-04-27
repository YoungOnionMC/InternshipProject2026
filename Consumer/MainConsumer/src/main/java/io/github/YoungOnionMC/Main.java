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
import java.time.Instant;
import java.time.LocalTime;
import java.util.Date;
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
            if (conn != null) {
                SchemaSetup.setup(conn);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // todo read existing table record when first starting up

        var pool = Executors.newScheduledThreadPool(1).scheduleAtFixedRate(Main::writeClassificationMap, 0, 5, TimeUnit.SECONDS);


        try (RedisClient redisClient = RedisClient.create("redis://localhost:6379")) {
            try (var redisConn = redisClient.connect()) {
                processRedisData(redisConn);
            }
        }

    }

    static void writeClassificationMap() {
        if (conn != null) {
            try {
                var insertStmt = conn.prepareStatement("INSERT INTO sus_table VALUES (?, ?, ?, ?)");
                var deleteStmt = conn.prepareStatement("DELETE FROM sus_table WHERE id = ?");
                for(var kv : Classifier.portSusMap.entrySet()) {
                    var now = Date.from(Instant.now());
                    var name = kv.getKey();
                    var classification = kv.getValue();

                    insertStmt.setString(1, name);
                    insertStmt.setInt(2, classification.safe());
                    insertStmt.setInt(3, classification.suspicious());
                    insertStmt.setTimestamp(4, new java.sql.Timestamp(now.getTime()));

                    deleteStmt.setString(1, name);

                    deleteStmt.execute();
                    insertStmt.execute();
                }
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    static void processRedisData(StatefulRedisConnection<String, String> connection) {
        var syncCommands = connection.sync();
        while (true) {
            if (syncCommands.llen("docking_request_queue") == 0) continue;
            KeyValue<String, String> messages = syncCommands.brpop(0, "docking_request_queue");
            if (messages != null) {
                String rawJSON = messages.getValue();
                ObjectMapper mapper = new ObjectMapper();
                try {
                    var dockingReq = mapper.readValue(rawJSON, DockingRequest.class);
                    boolean suspicious = Classifier.classify(dockingReq);

                    var stmt = conn.prepareStatement("INSERT INTO docking_table VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
                    if (dockingReq.shipID() == null) {
                        continue;
                    }
                    String dockID;
                    if (dockingReq.timestamp() != null) {
                        dockID = dockingReq.shipID() + "-" + dockingReq.timestamp();
                    } else {
                        dockID = dockingReq.shipID() + "-" + LocalTime.now();
                    }
                    stmt.setString(1, dockID);
                    stmt.setString(2, dockingReq.shipID());
                    if (dockingReq.portID() != null) {
                        stmt.setString(3, dockingReq.portID());
                    } else {
                        stmt.setString(3, null);
                    }
                    if (dockingReq.cargo() != null) {
                        var cargoArray = conn.createArrayOf("varchar", dockingReq.cargo().toArray());
                        stmt.setArray(4, cargoArray);
                    } else {
                        stmt.setArray(4, null);
                    }
                    if (dockingReq.crewCount() != 0) {
                        stmt.setInt(5, dockingReq.crewCount());
                    } else {
                        stmt.setInt(5, 0);
                    }
                    if (dockingReq.timestamp() != null) {
                        java.sql.Date sqlDate = new java.sql.Date(dockingReq.timestamp().getTime());
                        stmt.setDate(6, sqlDate);
                    } else {
                        stmt.setDate(6, null);
                    }
                    if (dockingReq.prevPorts() != null) {
                        var portArray = conn.createArrayOf("varchar", dockingReq.prevPorts().toArray());
                        stmt.setArray(7, portArray);
                    } else {
                        stmt.setArray(7, null);
                    }

                    stmt.setBoolean(8, suspicious);

                    var now = Date.from(Instant.now());
                    stmt.setTimestamp(9, new java.sql.Timestamp(now.getTime()));

                    boolean partialData = dockingReq.prevPorts() == null || dockingReq.cargo() == null ||
                            dockingReq.crewCount() == 0 || dockingReq.timestamp() == null || dockingReq.portID() == null;
                    stmt.setBoolean(10, partialData);

                    stmt.execute();

                } catch (JsonProcessingException | SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
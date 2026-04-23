package io.github.YoungOnionMC;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.lettuce.core.KeyValue;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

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

        try (RedisClient redisClient = RedisClient.create("redis://localhost:6379")) {
            try (var redisConn = redisClient.connect()) {
                processRedisData(redisConn);
            }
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

                System.out.println(dockingReq.crewCount());
            } catch (JsonProcessingException e) {
                e.printStackTrace();
            }
        }
    }
}
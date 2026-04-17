package io.github.YoungOnionMC;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.lettuce.core.KeyValue;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;

import java.util.List;

public class Main {
    public static void main(String[] args) {

        try (RedisClient redisClient = RedisClient.create("redis://localhost:6379")) {
            try (var conn = redisClient.connect()) {
                processRedisData(conn);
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
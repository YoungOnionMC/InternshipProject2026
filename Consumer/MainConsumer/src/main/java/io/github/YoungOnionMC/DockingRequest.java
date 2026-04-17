package io.github.YoungOnionMC;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Date;
import java.util.List;

public record DockingRequest(@JsonProperty("ship_id") String shipID,
                             @JsonProperty("port") String portID,
                             @JsonProperty("cargo_manifest") List<String> cargo,
                             @JsonProperty("crew_count") int crewCount,
                             @JsonProperty("arrival_time") Date timestamp,
                             @JsonProperty("prev_ports") List<String> prevPorts) {
}

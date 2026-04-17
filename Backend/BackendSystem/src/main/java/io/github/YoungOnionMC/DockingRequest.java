package io.github.YoungOnionMC;

import java.util.Date;
import java.util.List;

public record DockingRequest(String shipID, String portID, List<String> cargo, int crewCount, Date timestamp, List<String> prevPorts) {
}

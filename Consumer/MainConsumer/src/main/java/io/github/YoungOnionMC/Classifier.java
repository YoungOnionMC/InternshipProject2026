package io.github.YoungOnionMC;

import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;

public class Classifier {
    public static Map<String, Float> cargoScoring = new HashMap<>(){};

    static {
        cargoScoring.put("water", 0.01f);
        cargoScoring.put("medicine", 0.01f);
        cargoScoring.put("minerals", 0.05f);
        cargoScoring.put("dark_matter", 0.2f);
        cargoScoring.put("spice", 0.15f);
        cargoScoring.put("ions", 0.13f);
        cargoScoring.put("inhabitants", 0.07f);
    }

    public record Suspectibility(int safe, int suspicious, Date timestamp) {}

    static HashMap<String, Suspectibility> portSusMap = new HashMap<>();

    public static boolean classify(DockingRequest dockingReq) {

        float score = 0.0f;


        String portID = dockingReq.portID();
        // classify ships going to already suspicious ports as more suspicious
        if (portSusMap.containsKey(portID)) {
            float sus_ratio = (float) portSusMap.get(portID).suspicious / (portSusMap.get(portID).suspicious + portSusMap.get(portID).safe);
            score += (sus_ratio > 0.1f ? 0.15f : -0.05f);
        }
        // or with high or low crew counts
        score += Math.abs(25 - dockingReq.crewCount()) * 0.010f;
        // or if they have no cargo....
        if (dockingReq.cargo() == null) {
            return score > 0.3f;
        }

        for (var cargo : dockingReq.cargo()) {
            score += cargoScoring.get(cargo);
        }

        final float finalScore = score;
        if(!portSusMap.containsKey(portID)) {
            if (portID == null) {
                portID = "Missing Port";
                score = 1.0f;
                portSusMap.put(portID, new Suspectibility(0, 1, Date.from(Instant.now())));
            } else {
                portSusMap.put(portID, new Suspectibility(finalScore <= 0.4f ? 1 : 0, finalScore > 0.4f ? 1 : 0, Date.from(Instant.now())));
            }
        } else {
            if (portID == null) {
                portSusMap.computeIfPresent("Missing Port", (k, suspectibility) ->
                        new Suspectibility(suspectibility.safe() ,
                                suspectibility.suspicious() + 1,
                                Date.from(Instant.now())));
            } else {
                portSusMap.computeIfPresent(portID, (k, suspectibility) ->
                        new Suspectibility(suspectibility.safe() + (finalScore <= 0.4f ? 1 : 0),
                                suspectibility.suspicious() + (finalScore > 0.4f ? 1 : 0),
                                Date.from(Instant.now())));
            }
        }
        return score > 0.4f;
    }
}

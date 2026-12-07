package rescue.service;

import rescue.model.RescueIncident;

public class PriorityCalculator {
    public String calculate(RescueIncident incident) {
        int score = 0;
        score += incident.getAnimal().basePriorityPoints();

        switch (incident.getCondition()) {
            case RescueIncident.INJURED:   score += 4; break;
            case RescueIncident.TRAPPED:   score += 3; break;
            case RescueIncident.DISPLACED: score += 2; break;
            case RescueIncident.ABANDONED: score += 1; break;
        }

        if (incident.isImmediateDanger()) score += 5;
        score += Math.min(incident.getNumberOfAnimals(), 5);

        String loc = incident.getLocation().toLowerCase();
        if (loc.contains("roof") || loc.contains("high") || loc.contains("bridge")) score += 2;
        if (loc.contains("road") || loc.contains("traffic")) score += 3;

        if (score >= 12) return "CRITICAL";
        if (score >= 8)  return "HIGH";
        if (score >= 4)  return "MEDIUM";
        return "LOW";
    }
}
package fr.utcapitole.demo.service;

import org.springframework.stereotype.Service;

@Service
public class BadgeService {

    /**
     * Levels by 20-point steps, clamped to Level 6:
     * 0  -> 1, 20 -> 2, 40 -> 3, 60 -> 4, 80 -> 5, 100+ -> 6
     */
    public int levelFor(int score) {
        if (score < 0) score = 0;
        int level = (score / 20) + 1;
        return Math.min(level, 6);
    }
}

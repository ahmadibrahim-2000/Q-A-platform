package fr.utcapitole.demo.service;

import fr.utcapitole.demo.entities.User;
import fr.utcapitole.demo.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ScoreService {
    private final UserRepository userRepository;

    public ScoreService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public void addPoints(String username, int points) {
        User u = userRepository.findById(username)
                .orElseThrow(() -> new IllegalArgumentException("Unknown user: " + username));
        u.addScore(points); // dirty-checking will persist the change
        // no explicit save() needed in a @Transactional JPA context, but safe either way:
        userRepository.save(u);
    }
}

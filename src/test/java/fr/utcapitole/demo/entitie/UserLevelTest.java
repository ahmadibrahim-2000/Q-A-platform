package fr.utcapitole.demo.entitie;

import fr.utcapitole.demo.entities.User;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class UserLevelTest {

    private static User u(int score) {
        User x = new User();
        x.setUsername("x");
        x.setPassword("{noop}x");
        x.setRoles("ROLE_USER");
        x.setScore(score);
        return x;
    }

    @Test
    void level_mapping_by_score() {
        assertThat(u(0).getLevel()).isEqualTo(1);
        assertThat(u(1).getLevel()).isEqualTo(1);

        assertThat(u(20).getLevel()).isEqualTo(2);
        assertThat(u(39).getLevel()).isEqualTo(2);

        assertThat(u(40).getLevel()).isEqualTo(3);
        assertThat(u(59).getLevel()).isEqualTo(3);

        assertThat(u(60).getLevel()).isEqualTo(4);
        assertThat(u(79).getLevel()).isEqualTo(4);

        assertThat(u(80).getLevel()).isEqualTo(5);
        assertThat(u(99).getLevel()).isEqualTo(5);

        assertThat(u(100).getLevel()).isEqualTo(6);
        assertThat(u(1000).getLevel()).isEqualTo(6);
        assertThat(u(-5).getLevel()).isEqualTo(1); // clamp negatives
    }
}

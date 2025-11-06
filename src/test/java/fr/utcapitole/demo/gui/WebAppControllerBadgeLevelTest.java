package fr.utcapitole.demo.gui;

import fr.utcapitole.demo.entities.User;
import fr.utcapitole.demo.repositories.*;
import fr.utcapitole.demo.service.ScoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WebAppController.class)
@AutoConfigureMockMvc(addFilters = false) // avoid 302 to /login in this slice test
class WebAppControllerBadgeLevelMvcTest {

    @Autowired private MockMvc mvc;

    @MockBean private CategoryRepository categoryRepository;
    @MockBean private QuestionRepository questionRepository;
    @MockBean private UserRepository userRepository;
    @MockBean private AnswerRepository answerRepository;
    @MockBean private ScoreService scoreService; // controller dep

    private static User u(String name, int score) {
        User user = new User();
        user.setUsername(name);
        user.setPassword("{noop}x");
        user.setRoles("ROLE_USER");
        user.setScore(score);
        return user;
    }

    @Test
    void home_shows_level_labels_next_to_scores() throws Exception {
        when(userRepository.findTop10ByScoreGreaterThanOrderByScoreDesc(0))
                .thenReturn(List.of(
                        u("u0", 0),    // Level 1
                        u("u20", 20),  // Level 2
                        u("u40", 40),  // Level 3
                        u("u60", 60),  // Level 4
                        u("u80", 80),  // Level 5
                        u("u100", 100) // Level 6
                ));
        when(categoryRepository.findAll()).thenReturn(List.of());

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(containsString("u0")))
                .andExpect(content().string(containsString("Level 1")))
                .andExpect(content().string(containsString("u20")))
                .andExpect(content().string(containsString("Level 2")))
                .andExpect(content().string(containsString("u40")))
                .andExpect(content().string(containsString("Level 3")))
                .andExpect(content().string(containsString("u60")))
                .andExpect(content().string(containsString("Level 4")))
                .andExpect(content().string(containsString("u80")))
                .andExpect(content().string(containsString("Level 5")))
                .andExpect(content().string(containsString("u100")))
                .andExpect(content().string(containsString("Level 6")));
    }
}

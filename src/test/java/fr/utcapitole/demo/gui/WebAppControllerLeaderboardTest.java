package fr.utcapitole.demo.gui;

import fr.utcapitole.demo.entities.User;
import fr.utcapitole.demo.repositories.*;
import fr.utcapitole.demo.service.ScoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;


import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(WebAppController.class)
@AutoConfigureMockMvc(addFilters = false)
class WebAppControllerLeaderboardTest {

    @Autowired private MockMvc mvc;

    // Controller dependencies
    @MockBean private CategoryRepository categoryRepository;
    @MockBean private QuestionRepository questionRepository;
    @MockBean private UserRepository userRepository;
    @MockBean private AnswerRepository answerRepository;
    @MockBean private ScoreService scoreService; // present even if not used in home()

    private static User u(String name, int score) {
        User user = new User();
        user.setUsername(name);
        user.setPassword("{noop}x"); // irrelevant for this test
        user.setRoles("ROLE_USER");
        user.setScore(score);
        return user;
    }

    @Test
    void home_shows_top_contributors_descending_by_score() throws Exception {
        // Given users with scores
        var pierre = u("pierre", 30);
        var john   = u("john_doe", 5);
        var alice  = u("alice", 12);

        // Repository returns already-ordered list (method enforces order)
        when(userRepository.findTop10ByScoreGreaterThanOrderByScoreDesc(0))
                .thenReturn(List.of(pierre, alice, john));

        // (Categories can be empty for this test)
        when(categoryRepository.findAll()).thenReturn(List.of());

        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(model().attributeExists("topContributors"))
                .andExpect(model().attribute("topContributors", hasSize(3)))
                // order matters: pierre (30), alice (12), john (5)
                .andExpect(model().attribute("topContributors", contains(
                        hasProperty("username", is("pierre")),
                        hasProperty("username", is("alice")),
                        hasProperty("username", is("john_doe"))
                )));
    }
}

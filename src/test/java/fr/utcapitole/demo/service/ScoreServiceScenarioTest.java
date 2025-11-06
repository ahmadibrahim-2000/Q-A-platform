package fr.utcapitole.demo.service;

import fr.utcapitole.demo.entities.*;
import fr.utcapitole.demo.repositories.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import(ScoreService.class)
class ScoreServiceScenarioTest {

    @Autowired UserRepository userRepository;
    @Autowired CategoryRepository categoryRepository;
    @Autowired QuestionRepository questionRepository;
    @Autowired AnswerRepository answerRepository;
    @Autowired ScoreService scoreService;

    @Test
    void points_are_awarded_for_participation_actions() {
        // Background users
        User john = new User();
        john.setUsername("john_doe");
        john.setPassword("{noop}admin");
        john.setRoles("ROLE_USER");
        userRepository.save(john);

        User pierre = new User();
        pierre.setUsername("pierre");
        pierre.setPassword("{noop}admin");
        pierre.setRoles("ROLE_USER");
        userRepository.save(pierre);

        User system = new User();
        system.setUsername("system");
        system.setPassword("{noop}admin");
        system.setRoles("ROLE_USER");
        userRepository.save(system);

        // Category for the question
        Category cat = new Category();
        cat.setId("spring");
        categoryRepository.save(cat);

        // john_doe asks a question -> +5
        Question q = new Question();
        q.setTitle("How does Spring Boot handle beans?");
        q.setContent("curious");
        q.setAuthor("john_doe");
        q.setCategory(cat);
        questionRepository.save(q);
        scoreService.addPoints("john_doe", 5);

        assertThat(userRepository.findById("john_doe").orElseThrow().getScore()).isEqualTo(5);

        // pierre answers -> +10
        Answer a = new Answer();
        a.setQuestion(q);
        a.setAuthor("pierre");
        a.setContent("It uses dependency injection.");
        a.setResolving(false);
        answerRepository.save(a);
        scoreService.addPoints("pierre", 10);

        assertThat(userRepository.findById("pierre").orElseThrow().getScore()).isEqualTo(10);

        // john marks pierre's answer as correct -> +20 to pierre; mark resolved
        a.setResolving(true);
        answerRepository.save(a);
        scoreService.addPoints("pierre", 20);

        assertThat(userRepository.findById("pierre").orElseThrow().getScore()).isEqualTo(30);
        assertThat(answerRepository.findById(a.getId()).orElseThrow().isResolving()).isTrue();
    }
}

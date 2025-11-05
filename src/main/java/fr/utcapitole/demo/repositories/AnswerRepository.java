package fr.utcapitole.demo.repositories;

import fr.utcapitole.demo.entities.Answer;
import fr.utcapitole.demo.entities.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnswerRepository extends JpaRepository<Answer, Integer> {
    List<Answer> findByQuestionOrderByCreatedAtAsc(Question question);
    List<Answer> findByQuestionAndResolvingTrue(Question question);
}
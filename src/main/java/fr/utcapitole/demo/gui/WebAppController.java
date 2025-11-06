package fr.utcapitole.demo.gui;

import fr.utcapitole.demo.entities.Category;
import fr.utcapitole.demo.entities.Question;
import fr.utcapitole.demo.repositories.CategoryRepository;
import fr.utcapitole.demo.repositories.QuestionRepository;
import fr.utcapitole.demo.repositories.UserRepository;
import fr.utcapitole.demo.service.ScoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import fr.utcapitole.demo.entities.Answer;
import fr.utcapitole.demo.repositories.AnswerRepository;
import fr.utcapitole.demo.gui.dto.AnswerForm;

import java.security.Principal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Controller
public class WebAppController {
    private final CategoryRepository categoryRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final AnswerRepository answerRepository;
    private final ScoreService scoreService;

    public WebAppController(CategoryRepository categoryRepository,
                            QuestionRepository questionRepository,
                            UserRepository userRepository,
                            AnswerRepository answerRepository,
                            ScoreService scoreService) {
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.answerRepository = answerRepository;
        this.scoreService = scoreService;
    }

    @GetMapping(value = "/")
    public String home(final ModelMap model) {
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("topContributors",
                userRepository.findTop10ByScoreGreaterThanOrderByScoreDesc(0));
        return "home";
    }

    @GetMapping(value = "/questions/ask")
    public String ask(final ModelMap model) {
        Question question = new Question();
        question.setCategory(new Category(""));
        model.addAttribute("categories", categoryRepository.findAll());
        model.addAttribute("question", question);
        return "question-new";
    }

    @PostMapping(value = "/questions/ask")
    public String askPost(@ModelAttribute Question question, final ModelMap model, Principal principal) {
        question.setAuthor(principal.getName());
        question.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        if ("".equals(question.getCategory().getId())) {
            question.setCategory(null);
        }
        question = questionRepository.save(question);

        // +POINTS: asking a question awards +5 to the author
        scoreService.addPoints(principal.getName(), 5);

        model.addAttribute("question", question);
        return "redirect:/questions/" + question.getId();
    }

    @GetMapping(value = "/questions/{id}")
    public String question(final ModelMap model, @PathVariable int id, Principal principal) {
        Question q = questionRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("question", q);
        var answers = answerRepository.findByQuestionOrderByCreatedAtAsc(q);
        model.addAttribute("answers", answers);
        model.addAttribute("resolved", answers.stream().anyMatch(Answer::isResolving));
        model.addAttribute("isOwner", principal != null && q.getAuthor() != null && q.getAuthor().equals(principal.getName()));
        model.addAttribute("answerForm", new AnswerForm());
        return "question";
    }

    @PostMapping("/questions/{qid}/answers/{aid}/resolve")
    public String resolveAnswer(@PathVariable int qid, @PathVariable int aid, Principal principal) {
        var q = questionRepository.findById(qid).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (principal == null || q.getAuthor() == null || !q.getAuthor().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        var a = answerRepository.findById(aid).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (a.getQuestion() == null || a.getQuestion().getId() != qid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var list = answerRepository.findByQuestionOrderByCreatedAtAsc(q);
        for (var other : list) {
            other.setResolving(other.getId() == a.getId());
        }
        answerRepository.saveAll(list);

        // +POINTS: marking correct awards +20 to the answer's author
        scoreService.addPoints(a.getAuthor(), 20);

        return "redirect:/questions/" + qid;
    }

    @GetMapping("/questions/")
    public String listQuestions(ModelMap model) {
        model.addAttribute("questions", questionRepository.findAll());
        return "questions";
    }

    @GetMapping("/questions/category/{id}")
    public String listQuestionsByCategory(@PathVariable String id, ModelMap model) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("category", category);
        model.addAttribute("questions", questionRepository.findByCategory(category));
        return "questions-category";
    }

    @GetMapping("/questions/author/{author}")
    public String listQuestionsByAuthor(@PathVariable String author, ModelMap model) {
        userRepository.findByUsername(author).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("author", author);
        model.addAttribute("questions", questionRepository.findByAuthor(author));
        return "questions-author";
    }

    @PostMapping("/questions/{id}/answer")
    public String postAnswer(@PathVariable int id, @ModelAttribute("answerForm") AnswerForm form, Principal principal) {
        var q = questionRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        var a = new Answer();
        a.setQuestion(q);
        a.setAuthor(principal.getName());
        a.setContent(form.getContent());
        a.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        answerRepository.save(a);

        // +POINTS: posting an answer awards +10 to the answer author
        scoreService.addPoints(principal.getName(), 10);

        return "redirect:/questions/" + id;
    }
}

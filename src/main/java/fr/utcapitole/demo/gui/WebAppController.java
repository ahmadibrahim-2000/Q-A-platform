package fr.utcapitole.demo.gui;

import fr.utcapitole.demo.entities.Category;
import fr.utcapitole.demo.entities.Question;
import fr.utcapitole.demo.repositories.CategoryRepository;
import fr.utcapitole.demo.repositories.QuestionRepository;
import fr.utcapitole.demo.repositories.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Controller
public class WebAppController {
    private final CategoryRepository categoryRepository;
    private QuestionRepository questionRepository;
    private UserRepository userRepository;

    public WebAppController(CategoryRepository categoryRepository, QuestionRepository questionRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
    }

    @GetMapping(value = "/")
    public String home(final ModelMap model) {
        model.addAttribute("categories", categoryRepository.findAll());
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
        model.addAttribute("question", question);
        return "redirect:/questions/" + question.getId();
    }

    @GetMapping(value = "/questions/{id}")
    public String question(final ModelMap model, @PathVariable int id) {
        Question q = questionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("question", q);
        return "question";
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
   
}


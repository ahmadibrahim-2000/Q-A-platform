package fr.utcapitole.demo.gui;

import fr.utcapitole.demo.entities.Answer;
import fr.utcapitole.demo.entities.Category;
import fr.utcapitole.demo.entities.Message;
import fr.utcapitole.demo.entities.Question;
import fr.utcapitole.demo.gui.dto.AnswerForm;
import fr.utcapitole.demo.repositories.AnswerRepository;
import fr.utcapitole.demo.repositories.CategoryRepository;
import fr.utcapitole.demo.repositories.QuestionRepository;
import fr.utcapitole.demo.repositories.UserRepository;
import fr.utcapitole.demo.service.ScoreService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ModelMap;
import org.springframework.web.server.ResponseStatusException;

import java.lang.reflect.Field;
import java.security.Principal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class WebAppControllerTest {

    @Mock
    CategoryRepository categoryRepository;

    @Mock
    QuestionRepository questionRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    AnswerRepository answerRepository;

    @Mock
    private Principal principal;
    @Mock private ScoreService scoreService;


    private WebAppController controller;

    @BeforeEach
    void setUp() {
        controller = new WebAppController(categoryRepository, questionRepository, userRepository, answerRepository, scoreService   );
    }

    // Tests for "New question" feature
    @Test
    void askGetShouldPopulateModel() {
        List<Category> categories = Arrays.asList(new Category("spring"), new Category("java"));
        when(categoryRepository.findAll()).thenReturn(categories);

        ModelMap model = new ModelMap();
        String view = controller.ask(model);

        assertEquals("question-new", view);
        assertSame(categories, model.get("categories"));
        assertNotNull(model.get("question"));
        Question q = (Question) model.get("question");
        assertNotNull(q.getCategory());
        assertEquals("", q.getCategory().getId());
    }

    @Test
    void askPostWithCategoryShouldSaveAndRedirect() throws Exception {
        ModelMap model = new ModelMap();
        Question q = new Question();
        q.setTitle("What is Spring?");
        q.setContent("Content");
        q.setCategory(new Category("spring"));

        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn("john_doe");

        when(questionRepository.save(any(Question.class))).thenAnswer(invocation -> {
            Question arg = invocation.getArgument(0);
            Field idField = Message.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.setInt(arg, 1);
            return arg;
        });

        String view = controller.askPost(q, model, principal);

        assertEquals("redirect:/questions/1", view);
        assertEquals("john_doe", q.getAuthor());
        assertNotNull(q.getCreatedAt());
        verify(questionRepository, times(1)).save(any(Question.class));
    }

    @Test
    void askPostwithEmptyCategoryShouldSetCategoryToNullBeforeSave() throws Exception {
        ModelMap model = new ModelMap();
        Question q = new Question();
        q.setTitle("What is Spring?");
        q.setContent("Content");
        q.setCategory(new Category(""));

        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn("john_doe");

        ArgumentCaptor<Question> captor = ArgumentCaptor.forClass(Question.class);
        when(questionRepository.save(captor.capture())).thenAnswer(invocation -> {
            Question arg = invocation.getArgument(0);
            Field idField = Message.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.setInt(arg, 2);
            return arg;
        });

        String view = controller.askPost(q, model, principal);

        assertEquals("redirect:/questions/2", view);
        Question saved = captor.getValue();
        assertNull(saved.getCategory());
    }

    @Test
    void questionFoundShouldPopulateModel() {
        Question q = new Question();
        q.setTitle("T");
        when(questionRepository.findById(5)).thenReturn(Optional.of(q));

        ModelMap model = new ModelMap();
        String view = controller.question(model, 5, null);

        assertEquals("question", view);
        assertSame(q, model.get("question"));
    }

    @Test
    void questionNotFoundShouldThrow404() {
        when(questionRepository.findById(99)).thenReturn(Optional.empty());
        ModelMap model = new ModelMap();
        assertThrows(ResponseStatusException.class, () -> controller.question(model, 99, null));
    }


    @Test
    void homeShouldAddCategoriesToModel() {
        List<Category> categories = Arrays.asList(new Category("spring"), new Category("java"));
        when(categoryRepository.findAll()).thenReturn(categories);

        ModelMap model = new ModelMap();
        String view = controller.home(model);

        assertEquals("home", view);
        assertSame(categories, model.get("categories"));
        verify(categoryRepository).findAll();
    }


    @Test
    void listQuestionsShouldPopulateModelWithAllQuestions() {
        List<Question> questions = Arrays.asList(new Question(), new Question());
        when(questionRepository.findAll()).thenReturn(questions);

        ModelMap model = new ModelMap();
        String view = controller.listQuestions(model);

        assertEquals("questions", view);
        assertSame(questions, model.get("questions"));
        verify(questionRepository).findAll();
    }

    @Test
    void listQuestionsByCategoryShouldFilterTheQuestions() {
        Category category = new Category("spring");
        List<Question> questions = Arrays.asList(new Question());
        when(categoryRepository.findById("spring")).thenReturn(Optional.of(category));
        when(questionRepository.findByCategory(category)).thenReturn(questions);

        ModelMap model = new ModelMap();
        String view = controller.listQuestionsByCategory("spring", model);

        assertEquals("questions-category", view);
        assertSame(category, model.get("category"));
        assertSame(questions, model.get("questions"));
        verify(categoryRepository).findById("spring");
        verify(questionRepository).findByCategory(category);
    }

    @Test
    void listQuestionsByAuthorShouldFilterTheQuestions() {
        List<Question> questions = Arrays.asList(new Question());
        when(userRepository.findByUsername("john_doe")).thenReturn(Optional.of(mock(fr.utcapitole.demo.entities.User.class)));
        when(questionRepository.findByAuthor("john_doe")).thenReturn(questions);

        ModelMap model = new ModelMap();
        String view = controller.listQuestionsByAuthor("john_doe", model);

        assertEquals("questions-author", view);
        assertEquals("john_doe", model.get("author"));
        assertSame(questions, model.get("questions"));
        verify(userRepository).findByUsername("john_doe");
        verify(questionRepository).findByAuthor("john_doe");
    }

    @Test
    void listQuestionsByCategoryNotFoundShouldThrow404() {
        when(categoryRepository.findById("unknown")).thenReturn(Optional.empty());

        ModelMap model = new ModelMap();
        assertThrows(ResponseStatusException.class, () -> controller.listQuestionsByCategory("unknown", model));
    }

    // Test for "Answer question" feature
    @Test
    void userAnswersExistingQuestion() {
        // Given
        Question question = new Question();
        question.setId(1);
        question.setTitle("What is Spring?");
        when(questionRepository.findById(1)).thenReturn(Optional.of(question));
        when(principal.getName()).thenReturn("pierre");

        AnswerForm form = new AnswerForm();
        form.setContent("I don't know");

        // When
        String result = controller.postAnswer(1, form, principal);

        // Then
        assertThat(result).isEqualTo("redirect:/questions/1");
        verify(answerRepository).save(any(Answer.class));
        verify(questionRepository).findById(1);
    }

    @Test
    void AuthorResolveAnswer() throws Exception {
        Question q = new Question();
        setId(q, 1);
        q.setAuthor("john_doe");

        Answer a1 = new Answer();
        setId(a1, 10);
        a1.setQuestion(q);
        a1.setResolving(false);

        Answer a2 = new Answer();
        setId(a2, 11);
        a2.setQuestion(q);
        a2.setResolving(false);

        when(questionRepository.findById(1)).thenReturn(java.util.Optional.of(q));
        when(answerRepository.findById(10)).thenReturn(java.util.Optional.of(a1));
        when(answerRepository.findByQuestionOrderByCreatedAtAsc(q)).thenReturn(java.util.List.of(a1, a2));

        java.security.Principal principal = mock(java.security.Principal.class);
        when(principal.getName()).thenReturn("john_doe");

        // When
        String result = controller.resolveAnswer(1, 10, principal);

        // Then
        assertThat(result).isEqualTo("redirect:/questions/1");
        ArgumentCaptor<java.util.List<Answer>> captor = ArgumentCaptor.forClass(java.util.List.class);
        verify(answerRepository).saveAll(captor.capture());
        java.util.List<Answer> saved = captor.getValue();
        org.assertj.core.api.Assertions.assertThat(saved.stream().filter(Answer::isResolving).count()).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(saved.stream().filter(Answer::isResolving).findFirst().get().getId()).isEqualTo(10);
    }

    @Test
    void resolveAnswer_should400_whenAnswerHasNoQuestion() throws Exception {
        // Given
        var q = new Question();
        setId(q, 1);
        q.setAuthor("john_doe");

        var a = new Answer();
        setId(a, 10);
        a.setQuestion(null); // triggers a.getQuestion() == null

        when(questionRepository.findById(1)).thenReturn(Optional.of(q));
        when(answerRepository.findById(10)).thenReturn(Optional.of(a));

        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn("john_doe");

        // When / Then
        assertThrows(ResponseStatusException.class, () -> controller.resolveAnswer(1, 10, principal));
        verify(answerRepository, never()).saveAll(any());
    }

    @Test
    void resolveAnswer_should400_whenAnswerQuestionIdDoesNotMatch() throws Exception {
        // Given
        var q = new Question();
        setId(q, 1);
        q.setAuthor("john_doe");

        var otherQ = new Question();
        setId(otherQ, 999); // different id than qid

        var a = new Answer();
        setId(a, 11);
        a.setQuestion(otherQ); // triggers a.getQuestion().getId() != qid

        when(questionRepository.findById(1)).thenReturn(Optional.of(q));
        when(answerRepository.findById(11)).thenReturn(Optional.of(a));

        Principal principal = mock(Principal.class);
        when(principal.getName()).thenReturn("john_doe");

        // When / Then
        assertThrows(ResponseStatusException.class, () -> controller.resolveAnswer(1, 11, principal));
        verify(answerRepository, never()).saveAll(any());
    }
    @Test
    void resolveAnswer_should403_whenPrincipalIsNull() throws Exception {
        // Given
        var q = new Question();
        setId(q, 1);
        q.setAuthor("john_doe");

        when(questionRepository.findById(1)).thenReturn(Optional.of(q));

        // When / Then
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> controller.resolveAnswer(1, 10, /* principal */ null)
        );



        verify(answerRepository, never()).saveAll(any());
        verify(answerRepository, never()).findById(anyInt()); // not reached
    }


    private void setId(Object entity, int id) throws Exception {
        Field idField = entity.getClass().getSuperclass().getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(entity, id);
    }


}

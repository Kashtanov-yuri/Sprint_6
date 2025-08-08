import org.example.Constants;
import org.example.DriverManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

public class PageTest {
    private WebDriver driver;

    @BeforeEach
    public void setUp() {
        driver = DriverManager.getDriverFirefox();
        driver.get(Constants.BASE_URL);
        DriverManager.closeCookieBanner(driver);
    }

    @AfterEach
    public void tearDown() {
        DriverManager.quitDriver();
    }

    private static Stream<Arguments> questionAnswerProvider() {
        return Stream.of(
                Arguments.of(1, Constants.EXPECTED_ANSWERS.get(0)),
                Arguments.of(2, Constants.EXPECTED_ANSWERS.get(1)),
                Arguments.of(3, Constants.EXPECTED_ANSWERS.get(2)),
                Arguments.of(4, Constants.EXPECTED_ANSWERS.get(3)),
                Arguments.of(5, Constants.EXPECTED_ANSWERS.get(4)),
                Arguments.of(6, Constants.EXPECTED_ANSWERS.get(5)),
                Arguments.of(7, Constants.EXPECTED_ANSWERS.get(6)),
                Arguments.of(8, Constants.EXPECTED_ANSWERS.get(7))
        );
    }

    @ParameterizedTest(name = "Question {0} should display correct answer")
    @MethodSource("questionAnswerProvider")
    public void displayCorrectAnswers_whenClickingQuestions(int questionNumber, String expectedAnswer) {
        WebElement question = getQuestionElement(questionNumber);
        WebElement answer = getAnswerElement(questionNumber);

        assertFalse(answer.isDisplayed(), "Ответ должен быть скрыт до клика на вопрос " + questionNumber);

        question.click();
        waitForVisibility(answer);

        assertEquals(expectedAnswer, answer.getText(),
                "Неверный текст ответа для вопроса " + questionNumber);
    }

    private static Stream<Arguments> questionClosingProvider() {
        return Stream.of(
                Arguments.of(1, 2),
                Arguments.of(2, 3),
                Arguments.of(3, 4),
                Arguments.of(4, 5),
                Arguments.of(5, 6),
                Arguments.of(6, 7),
                Arguments.of(7, 8),
                Arguments.of(8, 1)
        );
    }

    @ParameterizedTest(name = "Answer for question {0} should close when opening question {1}")
    @MethodSource("questionClosingProvider")
    public void closePreviousAnswer_whenOpeningNewQuestion(int questionNumber, int nextQuestionNumber) {
        WebElement question = getQuestionElement(questionNumber);
        WebElement nextQuestion = getQuestionElement(nextQuestionNumber);
        WebElement answer = getAnswerElement(questionNumber);

        question.click();
        waitForVisibility(answer);

        nextQuestion.click();
        waitForInvisibility(answer);
    }

    private WebElement getQuestionElement(int number) {
        return driver.findElement(By.xpath(
                String.format(Constants.QUESTION_XPATH, number)
        ));
    }

    private WebElement getAnswerElement(int number) {
        return driver.findElement(By.xpath(
                String.format(Constants.ANSWER_XPATH, number)
        ));
    }

    private void waitForVisibility(WebElement element) {
        new WebDriverWait(driver, Constants.WAIT_TIMEOUT)
                .until(ExpectedConditions.visibilityOf(element));
    }

    private void waitForInvisibility(WebElement element) {
        new WebDriverWait(driver, Constants.WAIT_TIMEOUT)
                .until(ExpectedConditions.invisibilityOf(element));
    }
}

package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Тесты игры Wordle")
public class WordleTest {
    private PrintWriter log;
    private WordleDictionary dictionary;
    private WordleGame game;

    @BeforeEach
    void setUp() {
        log = new PrintWriter(System.out, true);

        ArrayList<String> words = new ArrayList<>(Arrays.asList(
                "герой", "гонец", "слово", "волна", "лесок"
        ));
        dictionary = new WordleDictionary(words, log);

        game = new WordleGame(dictionary, "герой", log);
    }

    @Test
    @DisplayName("Нормализация строк: приведение к нижнему регистру, замена ё на е")
    void testNormalize() {
        assertEquals("ежик", WordleDictionary.normalize("ёжик"));
        assertEquals("елка", WordleDictionary.normalize("Ёлка"));
        assertEquals("привет", WordleDictionary.normalize("Привет"));
        assertEquals("", WordleDictionary.normalize(null));
    }

    @Test
    @DisplayName("Проверка наличия слова в словаре")
    void testDictionaryContains() {
        assertTrue(dictionary.contains("герой"));
        assertTrue(dictionary.contains("Герой"));  // нормализация
        assertFalse(dictionary.contains("абвгд"));
    }

    @Test
    @DisplayName("Получение случайного слова из словаря")
    void testGetRandomWord() {
        String word = dictionary.getRandomWord();
        assertNotNull(word);
        assertTrue(dictionary.getWords().contains(word));
    }

    @Test
    @DisplayName("Ошибка при попытке получить случайное слово из пустого словаря")
    void testGetRandomWordEmptyDictionary() {
        WordleDictionary emptyDict = new WordleDictionary(new ArrayList<>(), log);
        assertThrows(IllegalStateException.class, emptyDict::getRandomWord);
    }

    @Test
    @DisplayName("Фильтр без условий возвращает все слова")
    void testFilterNoConditions() {
        boolean[] present = new boolean[32];
        boolean[] absent = new boolean[32];
        char[] exact = new char[5];
        ArrayList<String> result = dictionary.filter(present, absent, exact, null);
        assertEquals(5, result.size());
        assertTrue(result.containsAll(Arrays.asList("герой", "гонец", "слово", "волна", "лесок")));
    }

    @Test
    @DisplayName("Фильтр по точным позициям букв")
    void testFilterExactPositions() {
        boolean[] present = new boolean[32];
        boolean[] absent = new boolean[32];
        char[] exact = new char[5];
        exact[0] = 'г';
        ArrayList<String> result = dictionary.filter(present, absent, exact, null);
        assertEquals(2, result.size());
        assertTrue(result.contains("герой"));
        assertTrue(result.contains("гонец"));
    }

    @Test
    @DisplayName("Фильтр по присутствующим буквам")
    void testFilterPresentLetters() {
        boolean[] present = new boolean[32];
        present['г' - 'а'] = true;
        boolean[] absent = new boolean[32];
        char[] exact = new char[5];
        ArrayList<String> result = dictionary.filter(present, absent, exact, null);
        assertEquals(2, result.size());
        assertTrue(result.contains("герой"));
        assertTrue(result.contains("гонец"));
    }

    @Test
    @DisplayName("Фильтр по отсутствующим буквам")
    void testFilterAbsentLetters() {
        boolean[] present = new boolean[32];
        boolean[] absent = new boolean[32];
        absent['в' - 'а'] = true;
        absent['л' - 'а'] = true;
        absent['с' - 'а'] = true;
        char[] exact = new char[5];
        ArrayList<String> result = dictionary.filter(present, absent, exact, null);
        assertEquals(2, result.size());
        assertTrue(result.contains("герой"));
        assertTrue(result.contains("гонец"));
    }

    @Test
    @DisplayName("Фильтр с исключением уже использованных слов")
    void testFilterExcludeWords() {
        boolean[] present = new boolean[32];
        boolean[] absent = new boolean[32];
        char[] exact = new char[5];
        ArrayList<String> exclude = new ArrayList<>(Arrays.asList("герой", "гонец"));
        ArrayList<String> result = dictionary.filter(present, absent, exact, exclude);
        assertEquals(3, result.size());
        assertFalse(result.contains("герой"));
        assertFalse(result.contains("гонец"));
        assertTrue(result.contains("слово"));
    }

    @Test
    @DisplayName("Комбинированный фильтр: присутствие, отсутствие и точная позиция")
    void testFilterCombined() {
        boolean[] present = new boolean[32];
        present['о' - 'а'] = true;
        present['г' - 'а'] = true;
        boolean[] absent = new boolean[32];
        absent['в' - 'а'] = true;
        absent['л' - 'а'] = true;
        absent['с' - 'а'] = true;
        char[] exact = new char[5];
        exact[0] = 'г';
        ArrayList<String> result = dictionary.filter(present, absent, exact, null);
        assertEquals(2, result.size());
        assertTrue(result.contains("герой"));
        assertTrue(result.contains("гонец"));
    }

    @Test
    @DisplayName("Ход с правильным словом – победа")
    void testMakeGuessCorrectWord() throws Exception {
        String pattern = game.makeGuess("герой");
        assertTrue(game.isWin());
        assertTrue(game.isGameOver());
        assertEquals("+++++", pattern);
        assertEquals(5, game.getAttemptsLeft());
    }

    @Test
    @DisplayName("Ход с неправильным словом – продолжение игры")
    void testMakeGuessWrongWord() throws Exception {
        String pattern = game.makeGuess("гонец");
        assertFalse(game.isWin());
        assertFalse(game.isGameOver());
        assertEquals("+^-^-", pattern);
        assertEquals(5, game.getAttemptsLeft());
    }

    @Test
    @DisplayName("Ход со словом, отсутствующим в словаре – исключение WordNotFoundInDictionary")
    void testMakeGuessWordNotFound() {
        assertThrows(WordNotFoundInDictionary.class, () -> game.makeGuess("абвгд"));
        assertFalse(game.isGameOver());
        assertEquals(6, game.getAttemptsLeft());
    }

    @Test
    @DisplayName("Ход после завершения игры – исключение IllegalStateException")
    void testMakeGuessAfterGameOver() throws Exception {
        game.makeGuess("герой");
        assertTrue(game.isGameOver());
        assertThrows(IllegalStateException.class, () -> game.makeGuess("гонец"));
    }

    @Test
    @DisplayName("Шесть неудачных попыток – проигрыш")
    void testGameOverAfterSixAttempts() throws Exception {
        String[] guesses = {"гонец", "слово", "волна", "лесок", "гонец", "слово"};
        for (int i = 0; i < guesses.length; i++) {
            if (i == guesses.length - 1) {
                game.makeGuess(guesses[i]);
                assertTrue(game.isGameOver());
                assertFalse(game.isWin());
                assertEquals(0, game.getAttemptsLeft());
            } else {
                game.makeGuess(guesses[i]);
                assertFalse(game.isGameOver());
                assertFalse(game.isWin());
            }
        }
    }

    @Test
    @DisplayName("Подсказка до любого хода – возвращается случайное слово из словаря")
    void testGetHintBeforeAnyMove() {
        String hint = game.getHint();
        assertNotNull(hint);
        assertTrue(dictionary.contains(hint));
    }

    @Test
    @DisplayName("Подсказка после частичного совпадения – возвращается возможное слово")
    void testGetHintAfterPartialMatch() throws Exception {
        game.makeGuess("гонец");
        String hint = game.getHint();
        assertEquals("герой", hint);
    }

    @Test
    @DisplayName("Подсказка, когда нет кандидатов – возвращается null")
    void testGetHintNoCandidates() throws Exception {
        ArrayList<String> single = new ArrayList<>();
        single.add("герой");
        WordleDictionary smallDict = new WordleDictionary(single, log);
        WordleGame smallGame = new WordleGame(smallDict, "герой", log);
        smallGame.makeGuess("герой");
        String hint = smallGame.getHint();
        assertNull(hint);
    }

    @Test
    @DisplayName("Подсказки не повторяются (исключаются ранее выданные)")
    void testHintExcludesUsedWords() throws Exception {
        String firstHint = game.getHint();
        assertNotNull(firstHint);
        String secondHint = game.getHint();
        assertNotEquals(firstHint, secondHint);
    }
}
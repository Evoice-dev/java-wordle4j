package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;

public class WordleGame {
    private final WordleDictionary dict;
    private final String answer;
    private int attemptsLeft;
    private final ArrayList<String> history;
    private final ArrayList<String> hintHistory;
    private final boolean[] present;
    private final boolean[] absent;
    private final char[] exact;
    private boolean gameOver;
    private boolean win;
    private final PrintWriter log;

    public WordleGame(WordleDictionary dict, PrintWriter log) {
        this(dict, dict.getRandomWord(), log);
    }

    public WordleGame(WordleDictionary dict, String answer, PrintWriter log) {
        this.dict = dict;
        this.answer = answer;
        this.log = log;
        attemptsLeft = 6;
        history = new ArrayList<>();
        hintHistory = new ArrayList<>();
        present = new boolean[32];
        absent = new boolean[32];
        exact = new char[5];
        gameOver = false;
        win = false;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isWin() {
        return win;
    }

    public int getAttemptsLeft() {
        return attemptsLeft;
    }

    public String getAnswer() {
        return answer;
    }

    public String makeGuess(String word) throws WordNotFoundInDictionary, IllegalStateException {
        if (gameOver) {
            log.println("Попытка хода в завершённой игре");
            throw new IllegalStateException("Игра уже завершена");
        }
        String norm = WordleDictionary.normalize(word);
        if (!dict.contains(norm)) {
            log.println("Пользователь ввёл не словарное слово: " + word);
            throw new WordNotFoundInDictionary("Слово не найдено в словаре");
        }
        if (norm.length() != 5) {
            log.println("Попытка ввода слова не длины 5: " + word);
            throw new IllegalArgumentException("Слово должно быть из 5 букв");
        }

        history.add(norm);
        attemptsLeft--;

        String pattern = evaluate(norm);
        updateState(norm, pattern);

        if (norm.equals(answer)) {
            win = true;
            gameOver = true;
        } else if (attemptsLeft == 0) {
            gameOver = true;
        }
        return pattern;
    }

    private String evaluate(String guess) {
        char[] res = new char[5];
        boolean[] used = new boolean[5];
        for (int i = 0; i < 5; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                res[i] = '+';
                used[i] = true;
            }
        }
        for (int i = 0; i < 5; i++) {
            if (res[i] == '+') continue;
            char ch = guess.charAt(i);
            boolean found = false;
            for (int j = 0; j < 5; j++) {
                if (!used[j] && answer.charAt(j) == ch) {
                    res[i] = '^';
                    used[j] = true;
                    found = true;
                    break;
                }
            }
            if (!found) res[i] = '-';
        }
        return new String(res);
    }

    private void updateState(String guess, String pattern) {
        for (int i = 0; i < 5; i++) {
            char ch = guess.charAt(i);
            int idx = ch - 'а';
            if (idx < 0 || idx >= 32) {
                continue;
            }
            char p = pattern.charAt(i);
            if (p == '+') {
                present[idx] = true;
                exact[i] = ch;
            } else if (p == '^') {
                present[idx] = true;
            } else if (p == '-') {
                if (!present[idx]) {
                    absent[idx] = true;
                }
            }
        }
    }

    public String getHint() {
        ArrayList<String> exclude = new ArrayList<>();
        exclude.addAll(history);
        exclude.addAll(hintHistory);
        ArrayList<String> candidates = dict.filter(present, absent, exact, exclude);
        if (candidates.isEmpty()) {
            log.println("Подсказка не найдена (пустой список кандидатов)");
            return null;
        }
        int idx = (int) (Math.random() * candidates.size());
        String hint = candidates.get(idx);
        hintHistory.add(hint);
        log.println("Выдана подсказка: " + hint);
        return hint;
    }
}
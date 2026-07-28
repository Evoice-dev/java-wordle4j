package ru.yandex.practicum;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Wordle {
    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter(
                new FileWriter("wordle.log", StandardCharsets.UTF_8, true))) {

            WordleDictionary dict;
            try {
                dict = WordleDictionaryLoader.load("words_ru.txt", log);
                log.println("Словарь загружен, слов: " + dict.getWords().size());
            } catch (IOException e) {
                log.println("Ошибка загрузки: " + e.getMessage());
                e.printStackTrace(log);
                return;
            }

            WordleGame game = new WordleGame(dict, log);
            log.println("Новая игра, загадано: " + game.getAnswer());

            Scanner sc = new Scanner(System.in);
            System.out.println("-----------------------------");
            System.out.println("Wordle");
            System.out.println("-----------------------------");
            System.out.println("+ = буква на месте, ^ = есть, но не там, - = нет.");
            System.out.println("-----------------------------");
            System.out.println("Пустой ввод = подсказка.");
            System.out.println("-----------------------------");

            while (!game.isGameOver()) {
                System.out.println("Попыток " + game.getAttemptsLeft() + ". Введите слово: ");
                String input = sc.nextLine().trim();

                if (input.isEmpty()) {
                    String hint = game.getHint();
                    if (hint == null) {
                        System.out.println("Подсказок нет.");
                    } else {
                        System.out.println("Подсказка: " + hint);
                    }
                    continue;
                }

                if (input.length() != 5) {
                    System.out.println("Нужно ровно 5 букв.");
                    continue;
                }

                boolean rus = true;
                for (int i = 0; i < input.length(); i++) {
                    char c = input.charAt(i);
                    if (c < 'а' || c > 'я') {
                        rus = false;
                        break;
                    }
                }
                if (!rus) {
                    System.out.println("Только русские буквы.");
                    continue;
                }

                try {
                    String pattern = game.makeGuess(input);
                    System.out.println("  " + pattern);
                    if (game.isWin()) {
                        System.out.println("Поздравляем! Слово: " + game.getAnswer());
                    } else if (game.isGameOver()) {
                        System.out.println("Попытки кончились. Слово: " + game.getAnswer());
                    }
                } catch (WordNotFoundInDictionary e) {
                    System.out.println("Слово не найдено в словаре. Попробуйте другое.");
                    log.println("Неверное слово: " + input);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
            System.out.println("-----------------------------");
            System.out.println("Игра окончена.");
            System.out.println("-----------------------------");
            log.println("Игра завершена. Ответ: " + game.getAnswer() + ", победа: " + game.isWin());

        } catch (IOException e) {
            System.err.println("Не удалось создать лог: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
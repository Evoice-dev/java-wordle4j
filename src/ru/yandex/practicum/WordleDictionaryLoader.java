package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class WordleDictionaryLoader {

    public static WordleDictionary load(String filePath, PrintWriter log) throws IOException {
        ArrayList<String> words = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new FileReader(filePath, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String normalized = WordleDictionary.normalize(line.trim());
                if (normalized.length() == 5 && isRussian(normalized)) {
                    words.add(normalized);
                }
            }
        } catch (IOException e) {
            log.println("Ошибка загрузки словаря: " + e.getMessage());
            throw e;
        }
        if (words.isEmpty()) {
            log.println("Словарь пуст или не содержит подходящих слов.");
            throw new IOException("Словарь пуст");
        }
        return new WordleDictionary(words, log);
    }

    private static boolean isRussian(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < 'а' || c > 'я') {
                return false;
            }
        }
        return true;
    }
}
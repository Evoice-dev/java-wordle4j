package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;

public class WordleDictionary {
    private final ArrayList<String> words;
    private final PrintWriter log;

    public WordleDictionary(ArrayList<String> words, PrintWriter log) {
        this.words = words;
        this.log = log;
    }

    public ArrayList<String> getWords() {
        return words;
    }

    public boolean contains(String word) {
        return words.contains(normalize(word));
    }

    public String getRandomWord() {
        if (words.isEmpty()) {
            log.println("Cловарь пуст при попытке взять случайное слово");
            throw new IllegalStateException("Словарь пуст");
        }
        int idx = (int) (Math.random() * words.size());
        return words.get(idx);
    }

    public ArrayList<String> filter(boolean[] present, boolean[] absent,
                                    char[] exact, ArrayList<String> exclude) {
        ArrayList<String> result = new ArrayList<>();
        for (String w : words) {
            boolean exactOk = true;
            for (int i = 0; i < 5; i++) {
                if (exact[i] != '\0' && exact[i] != w.charAt(i)) {
                    exactOk = false;
                    break;
                }
            }
            if (!exactOk) {
                continue;
            }

            boolean absentFound = false;
            for (int i = 0; i < 32; i++) {
                if (absent[i]) {
                    char c = (char) ('а' + i);
                    if (w.indexOf(c) >= 0) {
                        absentFound = true;
                        break;
                    }
                }
            }
            if (absentFound) {
                continue;
            }

            boolean presentOk = true;
            for (int i = 0; i < 32; i++) {
                if (present[i]) {
                    char c = (char) ('а' + i);
                    if (w.indexOf(c) < 0) {
                        presentOk = false;
                        break;
                    }
                }
            }
            if (!presentOk) {
                continue;
            }

            if (exclude != null && exclude.contains(w)) {
                continue;
            }

            result.add(w);
        }
        if (result.isEmpty()) {
            log.println("Фильтр не дал ни одного кандидата.");
        }
        return result;
    }

    public static String normalize(String s) {
        if (s == null) {
            return "";
        }
        return s.toLowerCase(java.util.Locale.ROOT).replace('ё', 'е');
    }
}
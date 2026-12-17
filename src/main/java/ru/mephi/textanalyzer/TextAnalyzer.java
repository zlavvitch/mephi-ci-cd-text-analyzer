package ru.mephi.textanalyzer;

public class TextAnalyzer {

    public record Statistics(int characters, int words, int lines) {}

    public static Statistics analyze(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Text cannot be null");
        }

        int characters = text.length();
        int words = text.isBlank() ? 0 : text.trim().split("\\s+").length;
        int lines = text.isEmpty() ? 0 : text.split("\\R", -1).length;

        return new Statistics(characters, words, lines);
    }

    public static void main(String[] args) {
        String text = String.join(" ", args);
        Statistics result = analyze(text);

        System.out.println("Characters: " + result.characters());
        System.out.println("Words: " + result.words());
        System.out.println("Lines: " + result.lines());
    }
}

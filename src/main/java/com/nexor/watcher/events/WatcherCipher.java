package com.nexor.watcher.events;

import java.util.Locale;
import java.util.Map;
import net.minecraft.util.RandomSource;

final class WatcherCipher {
    enum Type { CAESAR, ATBASH, VIGENERE, BILL, MORSE }
    private static final String LATIN = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String CYRILLIC = "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ";
    private static final String BILL_LATIN = "⍜⌖⟟⏃⏚⏃⍙⍜⏃⟒⍜⍙⍜⏃⟟⍜⏃⍙⟒⏃⍜⟟⏃⍙⍜⏃⟟";
    private static final String BILL_CYRILLIC = "⍜⌖⟟⏃⏚⏃⍙⍜⏃⟒⍜⍙⍜⏃⟟⍜⏃⍙⟒⏃⍜⟟⏃⍙⍜⏃⟟⍜⏃⟒⍙⟟⏚⍜⏃⟒⍙";
    private static final String[] LATIN_MORSE = {
        ".-", "-...", "-.-.", "-..", ".", "..-.", "--.", "....", "..", ".---",
        "-.-", ".-..", "--", "-.", "---", ".--.", "--.-", ".-.", "...", "-",
        "..-", "...-", ".--", "-..-", "-.--", "--.."
    };
    private static final String[] CYRILLIC_MORSE = {
        ".-", "-...", ".--", "--.", "-..", ".", "...", "....", "..", ".---",
        "-.-", ".-..", "--", "-.", "---", ".--.", ".-.", "...", "-", "..-",
        "..-.", "....-", "--.-", "-..-", "-.--", "-.-.", "---.", "----",
        "--.--", "-.--.", "-....-", "..-..", "..--"
    };
    private static final Map<Character, String> MORSE = buildMorse();

    private WatcherCipher() {}

    static Type randomType(RandomSource random, Type previous) {
        Type next;
        do { next = Type.values()[random.nextInt(Type.values().length)]; }
        while (next == previous);
        return next;
    }

    static String encode(String input, Type type) {
        return switch (type) {
            case CAESAR -> shift(input, 3);
            case ATBASH -> atbash(input);
            case VIGENERE -> vigenere(input);
            case BILL -> bill(input);
            case MORSE -> morse(input);
        };
    }

    private static String shift(String input, int amount) {
        StringBuilder out = new StringBuilder(input.length());
        for (char ch : input.toCharArray()) {
            String alphabet = alphabetFor(ch);
            int index = alphabet.indexOf(Character.toUpperCase(ch));
            if (index < 0) out.append(ch);
            else {
                char encoded = alphabet.charAt((index + amount) % alphabet.length());
                out.append(Character.isLowerCase(ch) ? Character.toLowerCase(encoded) : encoded);
            }
        }
        return out.toString();
    }

    private static String atbash(String input) {
        StringBuilder out = new StringBuilder(input.length());
        for (char ch : input.toCharArray()) {
            String alphabet = alphabetFor(ch);
            int index = alphabet.indexOf(Character.toUpperCase(ch));
            if (index < 0) out.append(ch);
            else {
                char encoded = alphabet.charAt(alphabet.length() - 1 - index);
                out.append(Character.isLowerCase(ch) ? Character.toLowerCase(encoded) : encoded);
            }
        }
        return out.toString();
    }

    private static String vigenere(String input) {
        StringBuilder out = new StringBuilder(input.length());
        int latinKey = 0, russianKey = 0;
        for (char ch : input.toCharArray()) {
            String alphabet = alphabetFor(ch);
            int index = alphabet.indexOf(Character.toUpperCase(ch));
            if (index < 0) { out.append(ch); continue; }
            String key = alphabet.equals(CYRILLIC) ? "СМОТРИТЕЛЬ" : "NEXOR";
            int cursor = alphabet.equals(CYRILLIC) ? russianKey++ : latinKey++;
            int keyIndex = alphabet.indexOf(key.charAt(cursor % key.length()));
            char encoded = alphabet.charAt((index + keyIndex) % alphabet.length());
            out.append(Character.isLowerCase(ch) ? Character.toLowerCase(encoded) : encoded);
        }
        return out.toString();
    }

    private static String bill(String input) {
        StringBuilder out = new StringBuilder();
        for (char ch : input.toCharArray()) {
            String alphabet = alphabetFor(ch);
            int index = alphabet.indexOf(Character.toUpperCase(ch));
            if (index < 0) out.append(ch);
            else out.append(alphabet.equals(CYRILLIC)
                ? BILL_CYRILLIC.charAt(index) : BILL_LATIN.charAt(index));
        }
        return out.toString();
    }

    private static String morse(String input) {
        StringBuilder out = new StringBuilder();
        for (char ch : input.toUpperCase(Locale.ROOT).toCharArray()) {
            if (ch == ' ') out.append(" / ");
            else if (MORSE.containsKey(ch)) out.append(MORSE.get(ch)).append(' ');
            else out.append(ch).append(' ');
        }
        return out.toString().trim();
    }

    private static String alphabetFor(char ch) {
        char upper = Character.toUpperCase(ch);
        if (LATIN.indexOf(upper) >= 0) return LATIN;
        if (CYRILLIC.indexOf(upper) >= 0) return CYRILLIC;
        return LATIN;
    }

    private static Map<Character, String> buildMorse() {
        java.util.HashMap<Character, String> map = new java.util.HashMap<>();
        for (int i = 0; i < LATIN.length(); i++) map.put(LATIN.charAt(i), LATIN_MORSE[i]);
        for (int i = 0; i < CYRILLIC.length(); i++) map.put(CYRILLIC.charAt(i), CYRILLIC_MORSE[i]);
        map.put('0', "-----"); map.put('1', ".----"); map.put('2', "..---");
        map.put('3', "...--"); map.put('4', "....-"); map.put('5', ".....");
        map.put('6', "-...."); map.put('7', "--..."); map.put('8', "---..");
        map.put('9', "----."); map.put('.', ".-.-.-"); map.put(',', "--..--");
        map.put('?', "..--.."); map.put('!', "-.-.--");
        return map;
    }
}

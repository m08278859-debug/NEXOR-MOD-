package com.nexor.watcher.client;

import java.util.Locale;

/** Local conversational fallback. This is intentionally not presented as a cloud LLM. */
public final class NexorGeneralBrain {
    private NexorGeneralBrain() {}

    public static String answer(String prompt) {
        String q = prompt == null ? "" : prompt.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) return "НАПИШИТЕ СООБЩЕНИЕ, И Я ПОПРОБУЮ ОТВЕТИТЬ.";
        if (contains(q, "привет", "здравств", "добрый день")) return "Приветствую. Текстовый модуль NEXOR на связи. О чём поговорим?";
        if (contains(q, "кто ты", "как тебя зовут")) return "Я текстовый модуль комплекса NEXOR. Моя задача — вести общий диалог отдельно от научной базы.";
        if (contains(q, "спасибо", "благодар")) return "Всегда пожалуйста. Если понадобится помощь с архивом комплекса, переключитесь на научный модуль.";
        if (contains(q, "шут", "смешн")) return "Почему компьютер лаборатории никогда не спит? Потому что у него слишком много открытых процессов.";
        if (contains(q, "погода")) return "У меня нет доступа к интернету и погодным датчикам. Могу отвечать только по локальным данным.";
        if (contains(q, "помощ", "умеешь", "что можешь")) return "Я отвечаю на общие сообщения и поддерживаю простой диалог. Для вопросов о существах, экспериментах, энергии и устройстве комплекса выберите научный модуль.";
        return "Я понял сообщение, но в моей локальной разговорной базе нет подходящего ответа. Попробуйте переформулировать или задайте вопрос научному модулю.";
    }

    private static boolean contains(String text, String... words) {
        for (String word : words) if (text.contains(word)) return true;
        return false;
    }
}
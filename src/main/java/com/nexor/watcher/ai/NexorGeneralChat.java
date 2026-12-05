package com.nexor.watcher.ai;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public final class NexorGeneralChat {
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(4)).build();

    private NexorGeneralChat() {}

    public static void ask(String question, Consumer<String> callback) {
        if (!NexorAiConfig.ENABLE_GENERAL_CHAT.get()) {
            callback.accept("ОБЩИЙ ИИ ОТКЛЮЧЁН В КОНФИГУРАЦИИ. ВКЛЮЧИТЕ enableGeneralChat.");
            return;
        }
        String endpoint = NexorAiConfig.OLLAMA_URL.get().trim();
        String model = NexorAiConfig.MODEL.get().trim();
        if (endpoint.isEmpty() || model.isEmpty()) {
            callback.accept("НЕ НАСТРОЕН ЛОКАЛЬНЫЙ ИИ. ПРОВЕРЬТЕ config/nexorwatcher-client.toml.");
            return;
        }

        JsonObject payload = new JsonObject();
        payload.addProperty("model", model);
        payload.addProperty("stream", false);
        payload.addProperty("prompt",
            "Ты — NEXOR, текстовый помощник внутри лабораторного компьютера Minecraft-мода NEXOR: THE WATCHER. " +
            "Отвечай по-русски, кратко и понятно. Ты можешь отвечать на общие вопросы и объяснять игровые механики. " +
            "Не утверждай, что видишь мир, координаты, камеры или состояние блоков: этим занимается отдельный модуль NEXOR LAB CORE. " +
            "Если не знаешь ответ, честно скажи об этом. Не выдумывай игровые данные.\n\nВОПРОС: " + question);

        HttpRequest request;
        try {
            request = HttpRequest.newBuilder(URI.create(endpoint))
                .timeout(Duration.ofSeconds(35))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();
        } catch (Exception ex) {
            callback.accept("НЕВЕРНЫЙ АДРЕС ЛОКАЛЬНОГО ИИ. ПРОВЕРЬТЕ ollamaUrl В КОНФИГУРАЦИИ.");
            return;
        }

        CompletableFuture.supplyAsync(() -> {
            try {
                HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() < 200 || response.statusCode() >= 300)
                    return "ЛОКАЛЬНЫЙ ИИ ВЕРНУЛ ОШИБКУ HTTP " + response.statusCode() + ".";
                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                String text = json.has("response") ? json.get("response").getAsString().trim() : "";
                return text.isEmpty() ? "ИИ НЕ ВЕРНУЛ ТЕКСТОВЫЙ ОТВЕТ." : text;
            } catch (Exception ex) {
                return "ОБЩИЙ ИИ НЕ ДОСТУПЕН. ЗАПУСТИТЕ OLLAMA И УСТАНОВИТЕ МОДЕЛЬ " + model
                    + ". ЛАБОРАТОРНЫЙ МОДУЛЬ NEXOR LAB CORE ПРОДОЛЖАЕТ РАБОТАТЬ ЛОКАЛЬНО.";
            }
        }).thenAccept(result -> Minecraft.getInstance().execute(() -> callback.accept(result)));
    }
}

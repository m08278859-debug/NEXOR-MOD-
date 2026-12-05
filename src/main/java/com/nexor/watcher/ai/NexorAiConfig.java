package com.nexor.watcher.ai;

import net.minecraftforge.common.ForgeConfigSpec;

public final class NexorAiConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.ConfigValue<String> OLLAMA_URL;
    public static final ForgeConfigSpec.ConfigValue<String> MODEL;
    public static final ForgeConfigSpec.BooleanValue ENABLE_GENERAL_CHAT;
    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("nexor_ai");
        OLLAMA_URL = BUILDER.comment("Local Ollama API address. No account or API key is required.")
            .define("ollamaUrl", "http://127.0.0.1:11434/api/generate");
        MODEL = BUILDER.comment("Small free local text model. Install it in Ollama first.")
            .define("model", "smollm2:135m");
        ENABLE_GENERAL_CHAT = BUILDER.comment("Allow the general question-answering module to connect to local Ollama.")
            .define("enableGeneralChat", true);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private NexorAiConfig() {}
}

package net.wbmjunior.serverutilitycommands.compat;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;

/** 26.1 to 26.3: any Brigadier suggestion provider is accepted. */
public final class Suggestions {
    private Suggestions() {}

    public static SuggestionProvider<CommandSourceStack> of(Source source) {
        return (context, builder) -> source.suggest(context.getSource(), builder);
    }

    @FunctionalInterface
    public interface Source {
        java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggest(
                CommandSourceStack source, com.mojang.brigadier.suggestion.SuggestionsBuilder builder);
    }
}

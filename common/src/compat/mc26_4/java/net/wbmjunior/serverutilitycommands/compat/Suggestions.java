package net.wbmjunior.serverutilitycommands.compat;

import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.ServerOnlyCustomSuggestion;

/**
 * 26.4 and later: the game only accepts its own suggestion types, so ours is a server-only
 * suggestion (the client asks the server, as with vanilla's own dynamic suggestions).
 */
public final class Suggestions {
    private Suggestions() {}

    public static SuggestionProvider<CommandSourceStack> of(Source source) {
        ServerOnlyCustomSuggestion custom = (server, context, builder) ->
                context.getSource() instanceof CommandSourceStack stack
                        ? source.suggest(stack, builder)
                        : builder.buildFuture();
        return custom.<CommandSourceStack>toBrigadier();
    }

    @FunctionalInterface
    public interface Source {
        java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggest(
                CommandSourceStack source, com.mojang.brigadier.suggestion.SuggestionsBuilder builder);
    }
}

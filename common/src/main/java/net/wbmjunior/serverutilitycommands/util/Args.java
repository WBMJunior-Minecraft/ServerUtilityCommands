package net.wbmjunior.serverutilitycommands.util;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

/**
 * Command argument types that work on every 26.x release. From 26.4 the game rejects Brigadier's
 * own types and wants its wrappers in net.minecraft.commands.arguments.StringArgument instead.
 */
public final class Args {
    private static ArgumentType<String> word;

    private Args() {}

    /** One word, letters, digits and _-.+ only. */
    @SuppressWarnings("unchecked")
    public static synchronized ArgumentType<String> word() {
        if (word == null) {
            try {
                Class<?> wrapper = Class.forName("net.minecraft.commands.arguments.StringArgument");
                word = (ArgumentType<String>) wrapper.getMethod("word").invoke(null);
            } catch (ClassNotFoundException e) {
                word = StringArgumentType.word();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Couldn't create a word argument", e);
            }
        }
        return word;
    }

    public static String getWord(CommandContext<?> ctx, String name) {
        return ctx.getArgument(name, String.class);
    }
}

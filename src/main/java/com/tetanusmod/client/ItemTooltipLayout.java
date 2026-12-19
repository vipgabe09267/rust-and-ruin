package com.tetanusmod.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;

import java.util.List;
import java.util.Optional;

/** Fit the mod's description lines without rewriting item names, lore or other mods' text. */
final class ItemTooltipLayout {
    private ItemTooltipLayout() {}

    static void wrapDescriptions(List<Text> lines) {
        var client = MinecraftClient.getInstance();
        if (client == null || !client.isOnThread() || client.textRenderer == null || client.getWindow() == null) return;
        int limit = Math.min(240, client.getWindow().getScaledWidth() - 24);
        if (limit <= 0) return;
        var font = client.textRenderer;
        var iterator = lines.listIterator();
        while (iterator.hasNext()) {
            var line = iterator.next();
            if (!(line.getContent() instanceof TranslatableTextContent translation)
                    || !translation.getKey().startsWith("tooltip.tetanusmod.") || font.getWidth(line) <= limit) continue;
            iterator.remove();
            for (var part : font.getTextHandler().wrapLines(line, limit, Style.EMPTY)) {
                var wrapped = Text.empty();
                part.visit((style, text) -> {
                    wrapped.append(Text.literal(text).setStyle(style));
                    return Optional.empty();
                }, Style.EMPTY);
                iterator.add(wrapped);
            }
        }
    }
}

package com.tetanusmod.client;

import com.tetanusmod.medical.ClinicNoticeBoardScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public final class ClinicNoticeBoardScreen extends HandledScreen<ClinicNoticeBoardScreenHandler> {
    private static final String KEY = "gui.tetanusmod.notice_board.";
    private static final int INK = 0xFF35281D;
    private final List<ButtonWidget> choices = new ArrayList<>();
    private boolean keyboardPreview;

    public ClinicNoticeBoardScreen(ClinicNoticeBoardScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        backgroundWidth = 280;
        backgroundHeight = 192;
    }

    @Override
    protected void init() {
        super.init();
        choices.clear();
        int villageRow = 0;
        int fieldRow = 0;
        for (int index = 0; index < ClinicNoticeBoardScreenHandler.CASES.size(); index++) {
            var file = ClinicNoticeBoardScreenHandler.CASES.get(index);
            int id = index;
            int row = file.isField() ? fieldRow++ : villageRow++;
            int left = file.isField() ? 146 : 12;
            var button = ButtonWidget.builder(file.title(), clicked -> {
                if (client != null && client.interactionManager != null) client.interactionManager.clickButton(handler.syncId, id);
            }).dimensions(x + left, y + 41 + row * 23, 122, 20)
                    .narrationSupplier(label -> label.get().append(". ").append(file.preview()).append(" ").append(file.payout()))
                    .build();
            choices.add(addDrawableChild(button));
        }
        updateChoices();
    }

    @Override
    protected void handledScreenTick() {
        super.handledScreenTick();
        updateChoices();
    }

    private void updateChoices() {
        boolean available = handler.selection() == ClinicNoticeBoardScreenHandler.AVAILABLE;
        choices.forEach(button -> button.active = available);
    }

    @Override
    protected void drawBackground(DrawContext draw, float delta, int mouseX, int mouseY) {
        draw.fill(x, y, x + backgroundWidth, y + backgroundHeight, 0xFFDFCCAA);
        draw.drawBorder(x, y, backgroundWidth, backgroundHeight, 0xFF5C3C2D);
        draw.fill(x + 1, y + 1, x + backgroundWidth - 1, y + 24, 0xFF334B43);
        draw.fill(x + 138, y + 28, x + 142, y + 108, 0xFFB99771);
        draw.fill(x + 1, y + 113, x + backgroundWidth - 1, y + backgroundHeight - 1, 0xFFEFE4D0);
    }

    @Override
    protected void drawForeground(DrawContext draw, int mouseX, int mouseY) {
        draw.drawText(textRenderer, title, 12, 8, 0xFFFAF3E3, false);
        draw.drawText(textRenderer, Text.translatable(KEY + "village"), 12, 29, INK, false);
        draw.drawText(textRenderer, Text.translatable(KEY + "field"), 146, 29, INK, false);
        int selection = handler.selection();
        if (selection == ClinicNoticeBoardScreenHandler.COMPLETED_TODAY) {
            draw.drawText(textRenderer, Text.translatable(KEY + "completed"), 12, 122, INK, false);
            return;
        }
        int choice = selection >= 0 ? selection : previewAt(mouseX, mouseY);
        if (choice < 0) {
            draw.drawText(textRenderer, Text.translatable(KEY + "select"), 12, 122, INK, false);
            draw.drawTextWrapped(textRenderer, Text.translatable(KEY + "help"), 12, 139, 256, INK);
            return;
        }
        var file = ClinicNoticeBoardScreenHandler.CASES.get(choice);
        var progress = handler.progress();
        Text label = file.title();
        Text details = file.preview();
        Text status = Text.translatable(KEY + "preview");
        if (selection >= 0) {
            var button = choices.get(selection);
            draw.drawBorder(button.getX() - x - 1, button.getY() - y - 1,
                    button.getWidth() + 2, button.getHeight() + 2, 0xFF1A654F);
            label = Text.translatable(KEY + "active", file.title());
            status = Text.literal("/mediccase");
            if (progress != null) {
                Text report = Text.translatable(KEY + (file.isField() ? "visit_field" : "visit_village"));
                if (progress.remaining() == 0) {
                    status = Text.translatable(KEY + "report");
                    details = report;
                } else {
                    status = Text.translatable(KEY + "step", progress.step() + 1, file.steps().size());
                    details = file.describe(progress.step(), progress.remaining());
                    if (file.steps().get(progress.step()).delivery() != null)
                        details = details.copy().append("\n").append(report);
                }
            }
        }
        draw.drawText(textRenderer, label, 12, 120, 0xFF235545, false);
        draw.drawText(textRenderer, status, 268 - textRenderer.getWidth(status), 120, 0xFF674329, false);
        int lineY = 135;
        for (var line : textRenderer.wrapLines(details, 256)) {
            draw.drawText(textRenderer, line, 12, lineY, INK, false);
            lineY += 11;
        }
        draw.fill(12, 171, 268, 172, 0xFFCFB894);
        draw.drawText(textRenderer, file.payout(), 12, 177, 0xFF235545, false);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        var before = getFocused();
        boolean handled = super.keyPressed(keyCode, scanCode, modifiers);
        if (before != getFocused()) keyboardPreview = getFocused() instanceof ButtonWidget;
        return handled;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        keyboardPreview = false;
        super.mouseMoved(mouseX, mouseY);
    }

    private int previewAt(int mouseX, int mouseY) {
        // Tab and arrow keys change which case Enter accepts even if the pointer is still over another button.
        if (keyboardPreview && getFocused() instanceof ButtonWidget button) return choices.indexOf(button);
        int focused = -1;
        for (int i = 0; i < choices.size(); i++) {
            var button = choices.get(i);
            if (button.isMouseOver(mouseX, mouseY)) return i;
            if (button.isFocused()) focused = i;
        }
        return focused;
    }

    @Override
    public void render(DrawContext draw, int mouseX, int mouseY, float delta) {
        renderBackground(draw);
        super.render(draw, keyboardPreview ? -1 : mouseX, mouseY, delta);
        drawMouseoverTooltip(draw, mouseX, mouseY);
    }
}

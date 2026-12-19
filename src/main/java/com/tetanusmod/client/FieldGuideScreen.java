package com.tetanusmod.client;

import com.tetanusmod.TetanusMod;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.*;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** Local, read-only reference: no NBT scripts, links, commands or gameplay packets. */
public final class FieldGuideScreen extends Screen {
    private static final String[] CHAPTERS={"overview","diseases","prevention","weapons","crafting","brewing","creatures","salvage","bosses","commands"};
    private static final int CHAPTER_TOP = 32;
    private static final int CHAPTER_SPACING = 19;
    private int chapter,scroll,left,top,panelWidth,panelHeight;
    private ButtonWidget previousPage;
    private ButtonWidget nextPage;
    public FieldGuideScreen(){super(Text.translatable("guide.tetanusmod.title"));}
    @Override protected void init() {
        panelWidth=Math.min(440,width-12);panelHeight=Math.min(250,height-12);left=(width-panelWidth)/2;top=(height-panelHeight)/2;
        for(int i=0;i<CHAPTERS.length;i++) {
            final int selected=i;
            addDrawableChild(ButtonWidget.builder(chapterTitle(i), button -> selectChapter(selected))
                    .dimensions(left + 8, top + CHAPTER_TOP + i * CHAPTER_SPACING, 96, 18).build());
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("X"), button -> close())
                .dimensions(left + panelWidth - 26, top + 6, 20, 18)
                .tooltip(Tooltip.of(Text.translatable("gui.done"))).build());
        previousPage = addDrawableChild(ButtonWidget.builder(Text.literal("↑"), button -> scrollPage(-1))
                .dimensions(left + panelWidth - 52, top + panelHeight - 24, 20, 18)
                .tooltip(Tooltip.of(Text.translatable("guide.tetanusmod.previous_page"))).build());
        nextPage = addDrawableChild(ButtonWidget.builder(Text.literal("↓"), button -> scrollPage(1))
                .dimensions(left + panelWidth - 28, top + panelHeight - 24, 20, 18)
                .tooltip(Tooltip.of(Text.translatable("guide.tetanusmod.next_page"))).build());
    }
    public void selectChapter(int index){chapter=MathHelper.clamp(index,0,CHAPTERS.length-1);scroll=0;}
    public int chapterCount(){return CHAPTERS.length;}
    private Text chapterTitle(int index) {
        return Text.translatable("guide.tetanusmod." + CHAPTERS[index] + ".title");
    }

    public Text body() {
        var cfg=TetanusMod.CONFIG;
        return switch(chapter) {
            case 1->Text.translatable("guide.tetanusmod.diseases.body",cfg.minDurationSeconds,cfg.maxDurationSeconds);
            case 2->Text.translatable("guide.tetanusmod.prevention.body",percent(cfg.vaccineProtectionChance),(cfg.vaccineDurationSeconds%60==0?cfg.vaccineDurationSeconds/60+" minutes":cfg.vaccineDurationSeconds+" seconds"),percent(cfg.gloveProtectionChance),percent(1-(1-cfg.vaccineProtectionChance)*(1-cfg.gloveProtectionChance)));
            case 4->Text.translatable("guide.tetanusmod.crafting.body").append("\n\n")
                    .append(Text.translatable("guide.tetanusmod.utilities"));
            case 6->Text.translatable("guide.tetanusmod.creatures.body",
                    percent(cfg.animalConversionChance),percent(cfg.mobConversionChance),
                    percent(cfg.naturalAnimalEasy),percent(cfg.naturalAnimalNormal),percent(cfg.naturalAnimalHard),
                    percent(cfg.naturalMobEasy),percent(cfg.naturalMobNormal),percent(cfg.naturalMobHard),
                    percent(cfg.spawnerEasy),percent(cfg.spawnerNormal),percent(cfg.spawnerHard),percent(cfg.mobConversionChance>0?cfg.golemConversionChance:0),percent(cfg.naturalRabiesEasy),percent(cfg.naturalRabiesNormal),percent(cfg.naturalRabiesHard));
            case 8->Text.translatable("guide.tetanusmod.bosses.body").append("\n\n")
                    .append(Text.translatable("guide.tetanusmod.boss_abilities"));
            default->Text.translatable("guide.tetanusmod."+CHAPTERS[chapter]+".body");
        };
    }
    private static String percent(float chance){return new java.math.BigDecimal(Float.toString(chance)).movePointRight(2).stripTrailingZeros().toPlainString();}
    private List<OrderedText> lines(){return textRenderer.wrapLines(body(),panelWidth-132);}
    private int visibleLines(){return Math.max(1,(panelHeight-78)/11);}
    private int lastPageStart(int total) { return Math.max(0, total - visibleLines()); }
    private void scrollBy(int amount) {
        scroll = MathHelper.clamp(scroll + amount, 0, lastPageStart(lines().size()));
    }
    private void scrollPage(int direction) { scrollBy(direction * Math.max(1, visibleLines() - 1)); }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        if (x < left + 112 || x >= left + panelWidth || y < top + 29 || y >= top + panelHeight) {
            return super.mouseScrolled(x, y, amount);
        }
        scrollBy(-(int) Math.signum(amount) * 3);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        switch (keyCode) {
            case GLFW.GLFW_KEY_PAGE_UP -> scrollPage(-1);
            case GLFW.GLFW_KEY_PAGE_DOWN -> scrollPage(1);
            case GLFW.GLFW_KEY_HOME -> scroll = 0;
            case GLFW.GLFW_KEY_END -> scroll = lastPageStart(lines().size());
            default -> { return super.keyPressed(keyCode, scanCode, modifiers); }
        }
        return true;
    }
    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta) {
        renderBackground(context);
        context.fill(left-2,top-2,left+panelWidth+2,top+panelHeight+2,0xFF34251E);
        context.fill(left,top,left+panelWidth,top+panelHeight,0xFFE3CF9E);
        context.fill(left+110,top+28,left+112,top+panelHeight-8,0xFF9A5A35);
        context.drawText(textRenderer,title,left+10,top+10,0xFF4E2A1D,false);
        int chapterY = top + CHAPTER_TOP + chapter * CHAPTER_SPACING;
        context.fill(left + 4, chapterY + 1, left + 7, chapterY + 17, 0xFF963F25);
        context.drawText(textRenderer,chapterTitle(chapter),left+120,top+34,0xFF79411F,false);
        var content = lines();
        int finalPage = lastPageStart(content.size());
        scroll = MathHelper.clamp(scroll, 0, finalPage);
        int end = Math.min(scroll + visibleLines(), content.size());
        for (int line = scroll; line < end; line++) {
            context.drawText(textRenderer, content.get(line), left + 120, top + 52 + (line - scroll) * 11, 0xFF352B24, false);
        }
        previousPage.active = scroll > 0;
        nextPage.active = scroll < finalPage;
        Text range = Text.translatable("guide.tetanusmod.scroll", content.isEmpty() ? 0 : scroll + 1, end, content.size());
        context.drawText(textRenderer, range, left + 120, top + panelHeight - 19, 0xFF6A5742, false);
        super.render(context,mouseX,mouseY,delta);
    }
    @Override public boolean shouldPause(){return false;}
}

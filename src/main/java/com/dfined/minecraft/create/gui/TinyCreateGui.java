package com.dfined.minecraft.create.gui;

import com.dannyandson.tinyredstone.gui.TinyButton;
import com.dannyandson.tinyredstone.gui.TinyGuiStyle;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/** Shared look (Tiny Redstone Legacy's dark IC-chip panel) + button-to-action wiring for the TinyCreate cell GUIs. */
public abstract class TinyCreateGui extends GuiScreen {
    protected final int guiWidth, guiHeight;
    private final String titleKey;
    private final Map<Integer, Runnable> actions = new HashMap<>();
    protected int relX, relY, top;

    protected TinyCreateGui(int width, int height, String titleKey) {
        this.guiWidth = width;
        this.guiHeight = height;
        this.titleKey = titleKey;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        actions.clear();
        relX = (width - guiWidth) / 2;
        relY = (height - guiHeight) / 2;
        top = relY + TinyGuiStyle.TITLE_BAR_H + 4;
        addWidgets();
        button(relX + 8, relY + guiHeight - 20, guiWidth - 16, 16, I18n.format("tinyredstone.close"), () -> mc.displayGuiScreen(null)).setGreen(true);
    }

    protected abstract void addWidgets();

    /** draw texts / icons between the panel and the buttons */
    protected void drawContents(int mouseX, int mouseY) {}

    protected TinyButton button(int x, int y, int w, int h, String label, Runnable action) {
        int id = buttonList.size();
        TinyButton b = new TinyButton(id, x, y, w, h, label).setCenterLabel(true);
        buttonList.add(b);
        actions.put(id, action);
        return b;
    }

    /** ---/--/-/+/++/+++ row (deltas 200/20/1) calling change(delta) */
    protected void tickRow(int y, java.util.function.IntConsumer change) {
        int[] deltas = {-200, -20, -1, 1, 20, 200};
        String[] labels = {"---", "--", "-", "+", "++", "+++"};
        for (int i = 0; i < 6; i++) {
            final int d = deltas[i];
            button(relX + 8 + i * 30, y, 24, 18, labels[i], () -> change.accept(d));
        }
    }

    protected static String ticksLabel(int ticks) {
        return ticks + " ticks (" + (ticks / 20f) + " seconds)";
    }

    protected void centered(String s, int y, int color) {
        fontRenderer.drawString(s, relX + (guiWidth - fontRenderer.getStringWidth(s)) / 2, y, color);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        Runnable r = actions.get(button.id);
        if (r != null) r.run();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (TinyGuiStyle.isOverClose(relX, relY, guiWidth, mouseX, mouseY)) {
            mc.displayGuiScreen(null);
            return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        GlStateManager.color(1f, 1f, 1f, 1f);
        TinyGuiStyle.drawPanel(relX, relY, guiWidth, guiHeight, I18n.format(titleKey));
        drawContents(mouseX, mouseY);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}

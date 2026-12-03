package com.dfined.minecraft.create.gui;

import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dfined.minecraft.create.components.TinyPulseTimer;
import com.dfined.minecraft.create.network.PulseTimerSync;
import com.dfined.minecraft.create.network.TinyCreateNetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class PulseTimerGUI extends TinyCreateGui {
    private final PanelTile panelTile;
    private final int cellIndex;
    private final TinyPulseTimer timer;

    private PulseTimerGUI(PanelTile panelTile, int cellIndex, TinyPulseTimer timer) {
        super(196, 168, "tinycreate.gui.pulse_timer");
        this.panelTile = panelTile;
        this.cellIndex = cellIndex;
        this.timer = timer;
    }

    @Override
    protected void addWidgets() {
        tickRow(top + 14, d -> {
            timer.setDurationTicks(timer.getDurationTicks() + d);
            if (timer.getDurationTicks() > timer.getIntervalTicks()) timer.setIntervalTicks(timer.getDurationTicks());
            send();
        });
        tickRow(top + 66, d -> {
            timer.setIntervalTicks(timer.getIntervalTicks() + d);
            if (timer.getIntervalTicks() < timer.getDurationTicks()) timer.setDurationTicks(timer.getIntervalTicks());
            send();
        });
        button(relX + 8, top + 106, guiWidth - 16, 16,
                I18n.format(timer.isInvert() ? "tinycreate.gui.inverted" : "tinycreate.gui.normal"), () -> {
                    timer.setInvert(!timer.isInvert());
                    send();
                    initGui();
                });
    }

    private void send() {
        TinyCreateNetworkHandler.sendToServer(new PulseTimerSync(panelTile.getPos(), cellIndex,
                timer.getDurationTicks(), timer.getIntervalTicks(), timer.isInvert()));
    }

    @Override
    protected void drawContents(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("tinycreate.gui.duration"), relX + 8, top + 2, 0xFFE6E6EA);
        centered(ticksLabel(timer.getDurationTicks()), top + 38, 0xFFFFFFFF);
        fontRenderer.drawString(I18n.format("tinycreate.gui.interval"), relX + 8, top + 54, 0xFFE6E6EA);
        centered(ticksLabel(timer.getIntervalTicks()), top + 90, 0xFFFFFFFF);
    }

    public static void open(PanelTile panelTile, int cellIndex, TinyPulseTimer timer) {
        Minecraft.getMinecraft().displayGuiScreen(new PulseTimerGUI(panelTile, cellIndex, timer));
    }
}

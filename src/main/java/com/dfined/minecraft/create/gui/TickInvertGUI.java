package com.dfined.minecraft.create.gui;

import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dfined.minecraft.create.components.ITickInvertCell;
import com.dfined.minecraft.create.network.TickInvertSync;
import com.dfined.minecraft.create.network.TinyCreateNetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Delay + invert GUI shared by the accumulator, inductor and pulse extender (upstream had three copies). */
@SideOnly(Side.CLIENT)
public class TickInvertGUI extends TinyCreateGui {
    private final PanelTile panelTile;
    private final int cellIndex;
    private final ITickInvertCell cell;

    private TickInvertGUI(PanelTile panelTile, int cellIndex, ITickInvertCell cell) {
        super(196, 110, cell.getGuiTitle());
        this.panelTile = panelTile;
        this.cellIndex = cellIndex;
        this.cell = cell;
    }

    @Override
    protected void addWidgets() {
        tickRow(top + 14, d -> {
            cell.setMaxTicks(cell.getMaxTicks() + d);
            send();
        });
        button(relX + 8, top + 52, guiWidth - 16, 16, invertLabel(), () -> {
            cell.setInvert(!cell.isInvert());
            send();
            initGui();
        });
    }

    private String invertLabel() {
        return I18n.format(cell.isInvert() ? "tinycreate.gui.inverted" : "tinycreate.gui.normal");
    }

    private void send() {
        TinyCreateNetworkHandler.sendToServer(new TickInvertSync(panelTile.getPos(), cellIndex, cell.getMaxTicks(), cell.isInvert()));
    }

    @Override
    protected void drawContents(int mouseX, int mouseY) {
        fontRenderer.drawString(I18n.format("tinycreate.gui.delay"), relX + 8, top + 2, 0xFFE6E6EA);
        centered(ticksLabel(cell.getMaxTicks()), top + 38, 0xFFFFFFFF);
    }

    public static void open(PanelTile panelTile, int cellIndex, ITickInvertCell cell) {
        Minecraft.getMinecraft().displayGuiScreen(new TickInvertGUI(panelTile, cellIndex, cell));
    }
}

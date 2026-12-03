package com.dfined.minecraft.create.gui;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dfined.minecraft.create.TinyRedstoneLink;
import com.dfined.minecraft.create.network.LinkActionPacket;
import com.dfined.minecraft.create.network.TinyCreateNetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * Frequency + mode screen for a tiny redstone link. Upstream used a container with two ghost slots; here the two
 * frequency items are taken from the item in your main hand (the server reads it), like tuning a Create link.
 */
@SideOnly(Side.CLIENT)
public class RedstoneLinkGUI extends TinyCreateGui {
    private final PanelTile panelTile;
    private final int cellIndex;

    private RedstoneLinkGUI(PanelTile panelTile, int cellIndex) {
        super(196, 150, "tinycreate.gui.link.title");
        this.panelTile = panelTile;
        this.cellIndex = cellIndex;
    }

    /** re-read every frame: the panel sync replaces the client cell object after each edit */
    private TinyRedstoneLink link() {
        IPanelCell c = PanelCellPos.fromIndex(panelTile, cellIndex).getIPanelCell();
        return c instanceof TinyRedstoneLink ? (TinyRedstoneLink) c : null;
    }

    @Override
    protected void addWidgets() {
        button(relX + 34, top + 4, guiWidth - 42, 16, I18n.format("tinycreate.gui.link.set1"), () -> send(LinkActionPacket.SET_1));
        button(relX + 34, top + 26, guiWidth - 42, 16, I18n.format("tinycreate.gui.link.set2"), () -> send(LinkActionPacket.SET_2));
        button(relX + 8, top + 50, guiWidth - 16, 16, I18n.format("tinycreate.gui.link.clear"), () -> send(LinkActionPacket.CLEAR));
        button(relX + 8, top + 72, guiWidth - 16, 16, "", () -> send(LinkActionPacket.TOGGLE_MODE));
    }

    private void send(int action) {
        TinyCreateNetworkHandler.sendToServer(new LinkActionPacket(panelTile.getPos(), cellIndex, action));
    }

    @Override
    protected void drawContents(int mouseX, int mouseY) {
        TinyRedstoneLink link = link();
        if (link == null) {
            mc.displayGuiScreen(null);
            return;
        }
        buttonList.get(3).displayString = I18n.format(link.isTransmitter() ? "tinycreate.gui.link.transmitter" : "tinycreate.gui.link.receiver");
        drawSlot(link.getFreq1(), relX + 10, top + 4);
        drawSlot(link.getFreq2(), relX + 10, top + 26);
        String signal = (link.isTransmitter() ? "Sending: " : "Receiving: ") + link.getLastOutput();
        centered(signal, top + 94, link.getLastOutput() > 0 ? 0xFFFF5050 : 0xFFB0B0B0);
    }

    private void drawSlot(ItemStack stack, int x, int y) {
        drawRect(x - 1, y - 1, x + 17, y + 17, 0xFF1C1E24);
        if (stack.isEmpty()) return;
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(stack, x, y);
        RenderHelper.disableStandardItemLighting();
    }

    public static void open(PanelTile panelTile, int cellIndex) {
        Minecraft.getMinecraft().displayGuiScreen(new RedstoneLinkGUI(panelTile, cellIndex));
    }
}

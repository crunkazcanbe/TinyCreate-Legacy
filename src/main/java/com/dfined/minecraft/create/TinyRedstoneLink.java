package com.dfined.minecraft.create;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.api.IOverlayBlockInfo;
import com.dannyandson.tinyredstone.api.IPanelCellInfoProvider;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.gui.RedstoneLinkGUI;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import nl.melonstudios.create.savedata.WorldRedstoneSignals;
import nl.melonstudios.create.savedata.WorldRedstoneSignals.LinkFrequency;

/**
 * Tiny Redstone Link: a transmitter or receiver on Create Legacy+'s wireless network (two-item frequency).
 * <p>
 * Transmitters use WorldRedstoneSignals' "held" signals (keyed by the panel's block pos): the saved signal list is
 * pruned of anything that is not a real Redstone Link block, and held signals are not saved, so the cell re-asserts
 * its signal after every load (readNBT marks it dirty). Receivers poll the network every tick.
 */
public class TinyRedstoneLink implements IPanelCell, IPanelCellInfoProvider {
    public static ResourceLocation TEXTURE_BASE = new ResourceLocation("minecraft", "blocks/planks_spruce");
    public static ResourceLocation TEXTURE_AERIAL = new ResourceLocation("minecraft", "blocks/iron_block");
    public static ResourceLocation TEXTURE_LIGHT_ON = new ResourceLocation("minecraft", "blocks/redstone_block");
    public static ResourceLocation TEXTURE_LIGHT_OFF = new ResourceLocation("minecraft", "blocks/nether_brick");
    public static ResourceLocation TEXTURE_LINK_RX = new ResourceLocation(TinyCreate.MODID, "block/tiny_link_rx");
    public static ResourceLocation TEXTURE_LINK_TX = new ResourceLocation(TinyCreate.MODID, "block/tiny_link_tx");

    private ItemStack freq1 = ItemStack.EMPTY, freq2 = ItemStack.EMPTY;
    private boolean transmitter = false;
    private int lastOutput = 0;
    private boolean dirty = true;
    /** frequency this transmitter last asserted, so it can be cleared when changed */
    private LinkFrequency sentFrequency = null;

    @Override
    public void render(float partialTicks, int combinedLight, float alpha) {
        TextureAtlasSprite overlay = RenderHelper.getSprite(transmitter ? TEXTURE_LINK_TX : TEXTURE_LINK_RX);
        float h = 0.25f;
        int color = 0xFFFFFFFF;
        GlStateManager.pushMatrix();
        GlStateManager.scale(1f, 1f, h);
        GlStateManager.rotate(180, 0, 0, 1);
        GlStateManager.translate(-1f, -1f, 1f);
        RenderHelper.drawCube(RenderHelper.getSprite(TEXTURE_BASE), combinedLight, color, alpha);
        GlStateManager.popMatrix();
        // aerial in the corner
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.875f, 0.875f, h);
        GlStateManager.scale(0.125f, 0.125f, 0.375f);
        GlStateManager.rotate(180, 0, 0, 1);
        GlStateManager.translate(-1f, -1f, 1f);
        RenderHelper.drawCube(RenderHelper.getSprite(TEXTURE_AERIAL), combinedLight, color, alpha);
        GlStateManager.popMatrix();
        // light on top of the aerial
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.875f, 0.875f, h + 0.375f);
        GlStateManager.scale(0.125f, 0.125f, 0.125f);
        GlStateManager.rotate(180, 0, 0, 1);
        GlStateManager.translate(-1f, -1f, 1f);
        RenderHelper.drawCube(RenderHelper.getSprite(lastOutput > 0 ? TEXTURE_LIGHT_ON : TEXTURE_LIGHT_OFF), combinedLight, color, alpha);
        GlStateManager.popMatrix();
        // TX / RX label
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.25f, 0.25f, h + 0.01f);
        GlStateManager.scale(0.5f, 0.5f, 1f);
        RenderHelper.drawRectangle(0, 1, 0, 1, overlay.getMinU(), overlay.getMaxU(), overlay.getMaxV(), overlay.getMinV(), combinedLight, color, alpha);
        GlStateManager.popMatrix();
    }

    public LinkFrequency getFrequency() {
        return LinkFrequency.get(freq1, freq2);
    }

    private static int input(PanelCellPos cellPos, Side side) {
        PanelCellNeighbor n = cellPos.getNeighbor(side);
        return n == null ? 0 : Math.max(n.getWeakRsOutput(), n.getStrongRsOutput());
    }

    private int readInputs(PanelCellPos cellPos) {
        return Math.max(Math.max(input(cellPos, Side.FRONT), input(cellPos, Side.BACK)),
                Math.max(input(cellPos, Side.LEFT), input(cellPos, Side.RIGHT)));
    }

    /**
     * Strongest signal any transmitter on this panel sends on the given frequency (they share the panel-pos key).
     */
    private static int panelMax(PanelTile panel, LinkFrequency frequency, TinyRedstoneLink exclude) {
        int max = 0;
        for (PanelCellPos p : panel.getCellPositions()) {
            IPanelCell c = panel.getIPanelCell(p);
            if (c instanceof TinyRedstoneLink && c != exclude) {
                TinyRedstoneLink l = (TinyRedstoneLink) c;
                if (l.transmitter && frequency.equals(l.sentFrequency)) max = Math.max(max, l.lastOutput);
            }
        }
        return max;
    }

    private static void publish(PanelTile panel, LinkFrequency frequency, TinyRedstoneLink exclude) {
        World world = panel.getLevel();
        WorldRedstoneSignals signals = WorldRedstoneSignals.get(world);
        signals.setHeldSignal(frequency, panel.getPos(), panelMax(panel, frequency, exclude));
        WorldRedstoneSignals.updateAllLinksOfFreq(world, signals, frequency);
    }

    /** stop sending on the frequency we last asserted (mode change, frequency change, removal) */
    private void retract(PanelTile panel, TinyRedstoneLink exclude) {
        if (sentFrequency != null) {
            LinkFrequency old = sentFrequency;
            sentFrequency = null;
            publish(panel, old, exclude);
        }
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        if (transmitter) dirty = true; // re-sent in tick (server)
        return false;
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        PanelTile panel = cellPos.getPanelTile();
        World world = panel.getLevel();
        if (world == null || world.isRemote) return false;
        LinkFrequency frequency = getFrequency();
        if (transmitter) {
            int in = readInputs(cellPos);
            if (!dirty && in == lastOutput && frequency.equals(sentFrequency)) return false;
            if (sentFrequency != null && !frequency.equals(sentFrequency)) retract(panel, null);
            boolean changed = in != lastOutput;
            lastOutput = in;
            sentFrequency = frequency;
            dirty = false;
            publish(panel, frequency, null);
            return changed; // light on the aerial
        }
        if (sentFrequency != null) retract(panel, null);
        int s = WorldRedstoneSignals.get(world).getSignal(frequency, panel.getPos());
        if (s != lastOutput || dirty) {
            boolean changed = s != lastOutput;
            lastOutput = s;
            dirty = false;
            return changed;
        }
        return false;
    }

    @Override
    public void onRemove(PanelCellPos cellPos) {
        PanelTile panel = cellPos.getPanelTile();
        if (panel.getLevel() != null && !panel.getLevel().isRemote) retract(panel, this);
    }

    @Override
    public int getWeakRsOutput(Side side) { return transmitter ? 0 : lastOutput; }

    @Override
    public int getStrongRsOutput(Side side) { return getWeakRsOutput(side); }

    @Override
    public boolean needsSolidBase() { return true; }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, EntityPlayer player) {
        if (player.world.isRemote) RedstoneLinkGUI.open(cellPos.getPanelTile(), cellPos.getIndex());
        return false;
    }

    @Override
    public boolean hasActivation() { return true; }

    // --- server-side edits from the GUI packet ---
    public void setFrequency(int slot, ItemStack stack) {
        ItemStack s = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
        if (!s.isEmpty()) s.setCount(1);
        if (slot == 0) freq1 = s;
        else freq2 = s;
        dirty = true;
    }

    public void setTransmitter(boolean transmitter) {
        this.transmitter = transmitter;
        lastOutput = 0;
        dirty = true;
    }

    public boolean isTransmitter() { return transmitter; }
    public ItemStack getFreq1() { return freq1; }
    public ItemStack getFreq2() { return freq2; }
    public int getLastOutput() { return lastOutput; }

    @Override
    public NBTTagCompound writeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setBoolean("isTransmitter", transmitter);
        if (!freq1.isEmpty()) nbt.setTag("freq1", freq1.writeToNBT(new NBTTagCompound()));
        if (!freq2.isEmpty()) nbt.setTag("freq2", freq2.writeToNBT(new NBTTagCompound()));
        nbt.setInteger("lastPower", lastOutput);
        return nbt;
    }

    @Override
    public void readNBT(NBTTagCompound nbt) {
        transmitter = nbt.getBoolean("isTransmitter");
        freq1 = nbt.hasKey("freq1", 10) ? new ItemStack(nbt.getCompoundTag("freq1")) : ItemStack.EMPTY;
        freq2 = nbt.hasKey("freq2", 10) ? new ItemStack(nbt.getCompoundTag("freq2")) : ItemStack.EMPTY;
        lastOutput = nbt.getInteger("lastPower");
        dirty = true;
    }

    @Override
    public void addInfo(IOverlayBlockInfo info, PanelTile panelTile, PosInPanelCell pos) {
        info.addText("Mode", transmitter ? "Transmitter" : "Receiver");
        info.addText(freq1, "Freq 1", freq1.isEmpty() ? "-" : freq1.getDisplayName());
        info.addText(freq2, "Freq 2", freq2.isEmpty() ? "-" : freq2.getDisplayName());
        info.setPowerOutput(getWeakRsOutput(Side.FRONT));
    }

    @Override
    public PanelCellVoxelShape getShape() { return PanelCellVoxelShape.QUARTERCELLSLAB; }
}

package com.dfined.minecraft.create.components;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.api.IOverlayBlockInfo;
import com.dannyandson.tinyredstone.api.IPanelCellInfoProvider;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.gui.PulseTimerGUI;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/** Tiny Pulse Timer (Create): on for durationTicks every intervalTicks; a back input stops/resets it. */
public class TinyPulseTimer implements IPanelCell, IPanelCellInfoProvider {
    public static final ResourceLocation CLOCK_TEXTURE = new ResourceLocation("minecraft", "items/clock_00");

    private int currentPower = 0;
    private int tickCounter = 0;
    private int intervalTicks = 20;
    private int durationTicks = 10;
    private boolean active = true;
    private boolean invert = false;
    private boolean dirty = true;
    private boolean isPowered = false;

    @Override
    public void render(float partialTicks, int combinedLight, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, 0.125f);
        GlStateManager.scale(1f, 1f, 0.25f);
        RenderHelper.drawCube(RenderHelper.getSprite(TinyInductor.TEXTURE), combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
        TextureAtlasSprite clock = RenderHelper.getSprite(CLOCK_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.25, 0.25, 0.125f + 0.001f);
        GlStateManager.scale(0.5f, 0.5f, 1);
        RenderHelper.drawRectangle(0, 1, 0, 1, clock.getMinU(), clock.getMaxU(), clock.getMaxV(), clock.getMinV(), combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, EntityPlayer player) {
        if (player.world.isRemote) PulseTimerGUI.open(cellPos.getPanelTile(), cellPos.getIndex(), this);
        return true;
    }

    @Override
    public boolean hasActivation() { return true; }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        updatePowered(cellPos);
        return false;
    }

    private void updatePowered(PanelCellPos cellPos) {
        PanelCellNeighbor back = cellPos.getNeighbor(Side.BACK);
        boolean powered = back != null && Math.max(back.getWeakRsOutput(), back.getStrongRsOutput()) > 0;
        if (powered != isPowered) {
            isPowered = powered;
            active = !powered;
            currentPower = powered ? 0 : 15;
            tickCounter = 0;
            dirty = true;
        }
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        if (dirty) {
            dirty = false;
            updatePowered(cellPos);
            return true;
        }
        if (isPowered) return false;
        tickCounter++;
        int want;
        if (tickCounter < durationTicks) want = 15;
        else if (tickCounter < intervalTicks) want = 0;
        else {
            tickCounter = 0;
            want = 15;
        }
        if (currentPower != want) {
            currentPower = want;
            return true;
        }
        return false;
    }

    @Override
    public int getWeakRsOutput(Side side) {
        return side == Side.FRONT ? (invert ? 15 - currentPower : currentPower) : 0;
    }

    @Override
    public int getStrongRsOutput(Side side) { return getWeakRsOutput(side); }

    @Override
    public boolean needsSolidBase() { return true; }

    @Override
    public NBTTagCompound writeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("currentPower", currentPower);
        tag.setInteger("tickCounter", tickCounter);
        tag.setInteger("intervalTicks", intervalTicks);
        tag.setInteger("durationTicks", durationTicks);
        tag.setBoolean("active", active);
        tag.setBoolean("invert", invert);
        tag.setBoolean("isPowered", isPowered);
        return tag;
    }

    @Override
    public void readNBT(NBTTagCompound nbt) {
        currentPower = nbt.getInteger("currentPower");
        tickCounter = nbt.getInteger("tickCounter");
        active = nbt.getBoolean("active");
        if (nbt.hasKey("intervalTicks")) intervalTicks = nbt.getInteger("intervalTicks");
        if (nbt.hasKey("durationTicks")) durationTicks = nbt.getInteger("durationTicks");
        invert = nbt.getBoolean("invert");
        isPowered = nbt.getBoolean("isPowered");
    }

    public int getIntervalTicks() { return intervalTicks; }
    public void setIntervalTicks(int t) { intervalTicks = Math.max(1, t); }
    public int getDurationTicks() { return durationTicks; }
    public void setDurationTicks(int t) { durationTicks = Math.max(1, t); }
    public boolean isInvert() { return invert; }
    public void setInvert(boolean b) { invert = b; dirty = true; }

    @Override
    public PanelCellVoxelShape getShape() { return PanelCellVoxelShape.QUARTERCELLSLAB; }

    @Override
    public void addInfo(IOverlayBlockInfo info, PanelTile panelTile, PosInPanelCell pos) {
        info.addText("Output", String.valueOf(getWeakRsOutput(Side.FRONT)));
        info.addText("Pulse", durationTicks + " / " + intervalTicks + " ticks");
    }
}

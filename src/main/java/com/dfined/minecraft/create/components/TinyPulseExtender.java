package com.dfined.minecraft.create.components;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.api.IOverlayBlockInfo;
import com.dannyandson.tinyredstone.api.IPanelCellInfoProvider;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.gui.TickInvertGUI;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/** Tiny Pulse Extender (Create): on instantly with the back input, stays on maxTicks after it drops. */
public class TinyPulseExtender implements IPanelCell, IPanelCellInfoProvider, ITickInvertCell {
    public static final ResourceLocation CUBE_TEXTURE = new ResourceLocation("minecraft", "blocks/hardened_clay_stained_purple");

    private int currentPower = 0;
    private int tickCounter = 0;
    private int maxTicks = 20;
    private boolean active = false;
    private boolean invert = false;
    private boolean dirty = false;
    private int targetPower = 0;

    @Override
    public void render(float partialTicks, int combinedLight, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, 0.125);
        GlStateManager.scale(1f, 1f, 0.125f);
        RenderHelper.drawCube(RenderHelper.getSprite(TinyInductor.TEXTURE), combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
        TextureAtlasSprite cube = RenderHelper.getSprite(CUBE_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.25, 0.25, 0.125f + 0.001f);
        GlStateManager.scale(0.5f, 0.5f, 1);
        RenderHelper.drawRectangle(0, 1, 0, 1, cube.getMinU(), cube.getMaxU(), cube.getMaxV(), cube.getMinV(), combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, EntityPlayer player) {
        if (player.world.isRemote) TickInvertGUI.open(cellPos.getPanelTile(), cellPos.getIndex(), this);
        return true;
    }

    @Override
    public boolean hasActivation() { return true; }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        PanelCellNeighbor back = cellPos.getNeighbor(Side.BACK);
        targetPower = back == null ? 0 : Math.max(back.getWeakRsOutput(), back.getStrongRsOutput());
        return false;
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        if (dirty) {
            dirty = false;
            return true;
        }
        if (targetPower > 0) {
            tickCounter = maxTicks; // hold the timer while powered
            if (!active || currentPower != targetPower) {
                currentPower = targetPower;
                active = true;
                return true;
            }
            return false;
        }
        if (active) {
            if (tickCounter > 0) {
                tickCounter--;
                return false;
            }
            currentPower = 0;
            active = false;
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
        tag.setInteger("maxTicks", maxTicks);
        tag.setInteger("targetPower", targetPower);
        tag.setBoolean("active", active);
        tag.setBoolean("invert", invert);
        return tag;
    }

    @Override
    public void readNBT(NBTTagCompound nbt) {
        currentPower = nbt.getInteger("currentPower");
        tickCounter = nbt.getInteger("tickCounter");
        active = nbt.getBoolean("active");
        if (nbt.hasKey("maxTicks")) maxTicks = nbt.getInteger("maxTicks");
        invert = nbt.getBoolean("invert");
        targetPower = nbt.getInteger("targetPower");
    }

    @Override public int getMaxTicks() { return maxTicks; }
    @Override public void setMaxTicks(int t) { maxTicks = Math.max(1, t); }
    @Override public boolean isInvert() { return invert; }
    @Override public void setInvert(boolean b) { invert = b; dirty = true; }
    @Override public String getGuiTitle() { return "tinycreate.gui.pulse_extender"; }

    @Override
    public PanelCellVoxelShape getShape() { return PanelCellVoxelShape.QUARTERCELLSLAB; }

    @Override
    public void addInfo(IOverlayBlockInfo info, PanelTile panelTile, PosInPanelCell pos) {
        info.addText("Output", String.valueOf(getWeakRsOutput(Side.FRONT)));
        info.addText("Extend", maxTicks + " ticks");
    }
}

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

/** Tiny Redstone Inductor (Aeronautics): output walks one step toward the back input every maxTicks. */
public class TinyInductor implements IPanelCell, IPanelCellInfoProvider, ITickInvertCell {
    public static final ResourceLocation TEXTURE = new ResourceLocation("minecraft", "blocks/repeater_off");
    // 1.12 has no copper block: Create Legacy+'s copper block texture
    public static final ResourceLocation COPPER_TEXTURE = new ResourceLocation("create", "block/block_copper");

    private int currentPower = 0;
    private int targetPower = 0;
    private int tickCounter = 0;
    private int maxTicks = 20;
    private boolean invert = false;
    private boolean dirty = true;

    @Override
    public void render(float partialTicks, int combinedLight, float alpha) {
        TextureAtlasSprite sprite = RenderHelper.getSprite(TEXTURE);
        TextureAtlasSprite copper = RenderHelper.getSprite(COPPER_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, 0.125);
        GlStateManager.scale(1f, 1f, 0.125f);
        RenderHelper.drawCube(sprite, combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
        for (float y : new float[]{0.15f, 0.55f}) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.375f, y, 0.3f);
            GlStateManager.scale(0.25f, 0.25f, 0.25f);
            RenderHelper.drawCube(copper, combinedLight, 0xFFFFFFFF, alpha);
            GlStateManager.popMatrix();
        }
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
        updateTarget(cellPos);
        return false;
    }

    private void updateTarget(PanelCellPos cellPos) {
        PanelCellNeighbor back = cellPos.getNeighbor(Side.BACK);
        targetPower = back == null ? 0 : Math.max(back.getWeakRsOutput(), back.getStrongRsOutput());
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        if (dirty) {
            dirty = false;
            updateTarget(cellPos);
            return true;
        }
        if (currentPower != targetPower) {
            if (++tickCounter >= maxTicks) {
                tickCounter = 0;
                currentPower += currentPower < targetPower ? 1 : -1;
                return true;
            }
        } else tickCounter = 0;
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
        tag.setInteger("targetPower", targetPower);
        tag.setInteger("tickCounter", tickCounter);
        tag.setInteger("maxTicks", maxTicks);
        tag.setBoolean("invert", invert);
        return tag;
    }

    @Override
    public void readNBT(NBTTagCompound nbt) {
        currentPower = nbt.getInteger("currentPower");
        targetPower = nbt.getInteger("targetPower");
        tickCounter = nbt.getInteger("tickCounter");
        if (nbt.hasKey("maxTicks")) maxTicks = nbt.getInteger("maxTicks");
        invert = nbt.getBoolean("invert");
    }

    @Override public int getMaxTicks() { return maxTicks; }
    @Override public void setMaxTicks(int t) { maxTicks = Math.max(1, t); }
    @Override public boolean isInvert() { return invert; }
    @Override public void setInvert(boolean b) { invert = b; dirty = true; }
    @Override public String getGuiTitle() { return "tinycreate.gui.inductor"; }

    @Override
    public PanelCellVoxelShape getShape() { return PanelCellVoxelShape.QUARTERCELLSLAB; }

    @Override
    public void addInfo(IOverlayBlockInfo info, PanelTile panelTile, PosInPanelCell pos) {
        info.addText("Output", String.valueOf(getWeakRsOutput(Side.FRONT)));
        info.addText("Delay", maxTicks + " ticks");
    }
}

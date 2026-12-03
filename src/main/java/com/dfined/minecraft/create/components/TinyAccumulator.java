package com.dfined.minecraft.create.components;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.api.IOverlayBlockInfo;
import com.dannyandson.tinyredstone.api.IPanelCellInfoProvider;
import com.dannyandson.tinyredstone.blocks.*;
import com.dfined.minecraft.create.gui.TickInvertGUI;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

/** Tiny Redstone Accumulator (Aeronautics): back input counts up, either side counts down, one step per maxTicks. */
public class TinyAccumulator implements IPanelCell, IPanelCellInfoProvider, ITickInvertCell {
    public static final ResourceLocation REDSTONE_TEXTURE = new ResourceLocation("minecraft", "blocks/redstone_block");

    private int currentPower = 0;
    private int tickCounter = 0;
    private int maxTicks = 20;
    private boolean invert = false;
    private boolean dirty = false;
    private boolean increment = false;
    private boolean decrement = false;

    @Override
    public void render(float partialTicks, int combinedLight, float alpha) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, 0.125);
        GlStateManager.scale(1f, 1f, 0.25f);
        RenderHelper.drawCube(RenderHelper.getSprite(TinyInductor.TEXTURE), combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0.375f, 0.375f, 0.3f);
        GlStateManager.scale(0.25f, 0.25f, 0.25f);
        RenderHelper.drawCube(RenderHelper.getSprite(REDSTONE_TEXTURE), combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, EntityPlayer player) {
        if (player.world.isRemote) TickInvertGUI.open(cellPos.getPanelTile(), cellPos.getIndex(), this);
        return true;
    }

    @Override
    public boolean hasActivation() { return true; }

    private static boolean powered(PanelCellPos cellPos, Side side) {
        PanelCellNeighbor n = cellPos.getNeighbor(side);
        return n != null && Math.max(n.getWeakRsOutput(), n.getStrongRsOutput()) > 0;
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        increment = powered(cellPos, Side.BACK);
        decrement = powered(cellPos, Side.LEFT) || powered(cellPos, Side.RIGHT);
        return false; // output only changes in tick()
    }

    @Override
    public boolean tick(PanelCellPos cellPos) {
        if (dirty) {
            dirty = false;
            return true;
        }
        if (tickCounter > 0) {
            tickCounter--;
            return false;
        }
        if (increment && !decrement && currentPower < 15) {
            currentPower++;
            tickCounter = maxTicks;
            return true;
        } else if (decrement && !increment && currentPower > 0) {
            currentPower--;
            tickCounter = maxTicks;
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
        tag.setBoolean("invert", invert);
        tag.setBoolean("increment", increment);
        tag.setBoolean("decrement", decrement);
        return tag;
    }

    @Override
    public void readNBT(NBTTagCompound nbt) {
        currentPower = nbt.getInteger("currentPower");
        tickCounter = nbt.getInteger("tickCounter");
        if (nbt.hasKey("maxTicks")) maxTicks = nbt.getInteger("maxTicks");
        invert = nbt.getBoolean("invert");
        increment = nbt.getBoolean("increment");
        decrement = nbt.getBoolean("decrement");
    }

    @Override public int getMaxTicks() { return maxTicks; }
    @Override public void setMaxTicks(int t) { maxTicks = Math.max(1, t); }
    @Override public boolean isInvert() { return invert; }
    @Override public void setInvert(boolean b) { invert = b; dirty = true; }
    @Override public String getGuiTitle() { return "tinycreate.gui.accumulator"; }

    @Override
    public PanelCellVoxelShape getShape() { return PanelCellVoxelShape.QUARTERCELLSLAB; }

    @Override
    public void addInfo(IOverlayBlockInfo info, PanelTile panelTile, PosInPanelCell pos) {
        info.addText("Output", String.valueOf(getWeakRsOutput(Side.FRONT)));
        info.addText("Delay", maxTicks + " ticks");
    }
}

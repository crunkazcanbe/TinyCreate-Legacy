package com.dfined.minecraft.create;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.api.IOverlayBlockInfo;
import com.dannyandson.tinyredstone.api.IPanelCellInfoProvider;
import com.dannyandson.tinyredstone.blocks.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;

/** Tiny Analog Lever (Create): each click steps the output 0..15 (wraps), the handle swings with the level. */
public class TinyAnalogLever implements IPanelCell, IPanelCellInfoProvider {
    public static ResourceLocation TEXTURE_LEVER = new ResourceLocation("minecraft", "blocks/stone");
    // upstream used stripped spruce log, which 1.12 does not have
    public static ResourceLocation TEXTURE_BASE = new ResourceLocation("minecraft", "blocks/planks_spruce");

    private int powerLevel = 0;
    private Side baseSide = Side.BOTTOM;

    @Override
    public void render(float partialTicks, int combinedLight, float alpha) {
        TextureAtlasSprite base = RenderHelper.getSprite(TEXTURE_BASE);
        TextureAtlasSprite lever = RenderHelper.getSprite(TEXTURE_LEVER);
        float lu0 = lever.getMinU(), lu1 = lever.getMaxU(), lv0 = lever.getMinV(), lv1 = lever.getMaxV();
        float lhu0 = lu0 + ((lu1 - lu0) * 7f / 16f);
        float lhu1 = lhu0 + ((lu1 - lu0) * 2f / 16f);
        float lhv0 = lv0 + ((lv1 - lv0) * 6f / 16f);

        GlStateManager.pushMatrix();
        float x1 = 0.3125f, x2 = .6875f, y1 = 0.25f, y2 = 0.75f;
        float w = .375f, d = 0.5f, h = 0.1875f;
        if (baseSide == Side.FRONT) {
            GlStateManager.rotate(90, 1, 0, 0);
            GlStateManager.translate(0, 0, h - 1);
        } else if (baseSide == Side.TOP) {
            GlStateManager.rotate(180, 1, 0, 0);
            GlStateManager.translate(0, -1, h - 1);
        } else
            GlStateManager.translate(0, 0, h);
        RenderHelper.drawRectangle(x1, x2, y1, y2, base, combinedLight, alpha);
        GlStateManager.rotate(90, 1, 0, 0);
        GlStateManager.translate(0, -h, -y1);
        RenderHelper.drawRectangle(x1, x2, 0, h, base, combinedLight, alpha);
        GlStateManager.rotate(90, 0, 1, 0);
        GlStateManager.translate(0, 0, 1f - x1);
        RenderHelper.drawRectangle(0, d, 0, h, base, combinedLight, alpha);
        GlStateManager.rotate(90, 0, 1, 0);
        GlStateManager.translate(0, 0, d);
        RenderHelper.drawRectangle(0, w, 0, h, base, combinedLight, alpha);
        GlStateManager.rotate(90, 0, 1, 0);
        GlStateManager.translate(0, 0, w);
        RenderHelper.drawRectangle(0, d, 0, h, base, combinedLight, alpha);
        GlStateManager.popMatrix();

        x1 = 0.4375f;
        x2 = 0.5625f;
        y1 = 0;
        y2 = .625f;
        if (baseSide == Side.FRONT) {
            GlStateManager.rotate(90, 1, 0, 0);
            GlStateManager.translate(0, 0.40625, (h / 2f) - 1);
        } else if (baseSide == Side.TOP) {
            GlStateManager.rotate(180, 1, 0, 0);
            GlStateManager.translate(0, 0.40625 - 1, (h / 2f) - 1);
        } else
            GlStateManager.translate(0, 0.40625, h / 2f);
        GlStateManager.rotate(135f - (90f * (powerLevel / 15f)), 1, 0, 0);
        for (int i = 0; i < 4; i++) {
            if (i > 0) {
                GlStateManager.rotate(90, 0, 1, 0);
                GlStateManager.translate(-x1, 0, x2);
            }
            RenderHelper.drawRectangle(x1, x2, y1, y2, lhu1, lhu0, lv1, lhv0, combinedLight, 0xFFFFFFFF, alpha);
        }
        GlStateManager.rotate(-90, 1, 0, 0);
        GlStateManager.translate(0, -x1, y2);
        RenderHelper.drawRectangle(x1, x2, x1, x2, lhu1, lhu0, lhv0 + ((lv1 - lv0) * 2f / 16f), lhv0, combinedLight, 0xFFFFFFFF, alpha);
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) { return false; }

    @Override
    public int getWeakRsOutput(Side side) { return side != baseSide.getOpposite() ? powerLevel : 0; }

    @Override
    public int getStrongRsOutput(Side side) { return side == baseSide ? powerLevel : 0; }

    @Override
    public boolean isIndependentState() { return true; }

    @Override
    public boolean needsSolidBase() { return true; }

    @Override
    public Side getBaseSide() { return baseSide; }

    @Override
    public void setBaseSide(Side side) { baseSide = side; }

    @Override
    public boolean onBlockActivated(PanelCellPos cellPos, PanelCellSegment segmentClicked, EntityPlayer player) {
        PanelTile panelTile = cellPos.getPanelTile();
        powerLevel = (powerLevel + 1) % 16;
        panelTile.getLevel().playSound(panelTile.getPos().getX(), panelTile.getPos().getY(), panelTile.getPos().getZ(),
                SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 0.25f, 0.5f + (powerLevel / 15f), false);
        return true;
    }

    @Override
    public boolean hasActivation(EntityPlayer player) { return true; }

    @Override
    public boolean hasActivation() { return true; }

    @Override
    public NBTTagCompound writeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("powerLevel", powerLevel);
        nbt.setString("baseSide", baseSide.name());
        return nbt;
    }

    @Override
    public void readNBT(NBTTagCompound nbt) {
        powerLevel = nbt.getInteger("powerLevel");
        baseSide = nbt.getString("baseSide").isEmpty() ? Side.BOTTOM : Side.valueOf(nbt.getString("baseSide"));
    }

    @Override
    public void addInfo(IOverlayBlockInfo info, PanelTile panelTile, PosInPanelCell pos) {
        info.addText("Power Level", String.valueOf(powerLevel));
        info.setPowerOutput(powerLevel);
    }

    @Override
    public PanelCellVoxelShape getShape() {
        if (baseSide == Side.BOTTOM) return PanelCellVoxelShape.BUTTONSHAPE;
        if (baseSide == Side.TOP) return PanelCellVoxelShape.BUTTONSHAPE_TOP;
        return PanelCellVoxelShape.BUTTONSHAPE_FRONT;
    }
}

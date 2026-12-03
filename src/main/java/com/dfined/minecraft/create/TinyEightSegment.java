package com.dfined.minecraft.create;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.api.IOverlayBlockInfo;
import com.dannyandson.tinyredstone.api.IPanelCellInfoProvider;
import com.dannyandson.tinyredstone.blocks.*;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;

/** Tiny Eight Segment (nixie stand-in): shows the strongest input 0..15 as a hex digit 0-F. */
public class TinyEightSegment implements IPanelCell, IPanelCellInfoProvider {
    public static ResourceLocation TEXTURE_BG = new ResourceLocation("minecraft", "blocks/stone_slab_top");
    public static final ResourceLocation[] TEXTURES = new ResourceLocation[16];
    private static final PanelCellVoxelShape SHAPE = new PanelCellVoxelShape(new Vec3d(0, 0, 0), new Vec3d(1, 0.125, 1));

    static {
        for (int i = 0; i < 16; i++) TEXTURES[i] = new ResourceLocation(TinyCreate.MODID, "block/eight_segment_" + i);
    }

    private int powerLevel = 0;

    @Override
    public void render(float partialTicks, int combinedLight, float alpha) {
        TextureAtlasSprite overlay = RenderHelper.getSprite(TEXTURES[powerLevel]);
        float h = 0.125f;
        GlStateManager.pushMatrix();
        GlStateManager.scale(1f, 1f, h);
        GlStateManager.rotate(180, 0, 0, 1);
        GlStateManager.translate(-1f, -1f, 1f);
        RenderHelper.drawCube(RenderHelper.getSprite(TEXTURE_BG), combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
        GlStateManager.pushMatrix();
        GlStateManager.translate(0, 0, h + 0.001f);
        RenderHelper.drawRectangle(0, 1, 0, 1, overlay.getMinU(), overlay.getMaxU(), overlay.getMaxV(), overlay.getMinV(), combinedLight, 0xFFFFFFFF, alpha);
        GlStateManager.popMatrix();
    }

    @Override
    public boolean neighborChanged(PanelCellPos cellPos) {
        int max = 0;
        for (Side s : new Side[]{Side.FRONT, Side.RIGHT, Side.BACK, Side.LEFT}) {
            PanelCellNeighbor n = cellPos.getNeighbor(s);
            if (n != null) max = Math.max(max, n.getWeakRsOutput());
        }
        if (powerLevel != max) {
            powerLevel = max;
            return true;
        }
        return false;
    }

    @Override
    public int getWeakRsOutput(Side side) { return 0; }

    @Override
    public int getStrongRsOutput(Side side) { return 0; }

    @Override
    public boolean needsSolidBase() { return true; }

    @Override
    public NBTTagCompound writeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("powerLevel", powerLevel);
        return nbt;
    }

    @Override
    public void readNBT(NBTTagCompound nbt) {
        powerLevel = Math.max(0, Math.min(15, nbt.getInteger("powerLevel")));
    }

    @Override
    public void addInfo(IOverlayBlockInfo info, PanelTile panelTile, PosInPanelCell pos) {
        info.addText("Power Level", String.valueOf(powerLevel));
    }

    @Override
    public PanelCellVoxelShape getShape() { return SHAPE; }
}

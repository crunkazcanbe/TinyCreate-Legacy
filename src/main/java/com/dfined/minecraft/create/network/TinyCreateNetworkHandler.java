package com.dfined.minecraft.create.network;

import com.dannyandson.tinyredstone.api.IPanelCell;
import com.dannyandson.tinyredstone.blocks.PanelCellPos;
import com.dannyandson.tinyredstone.blocks.PanelTile;
import com.dfined.minecraft.create.TinyCreate;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.function.Consumer;

public class TinyCreateNetworkHandler {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(TinyCreate.MODID);

    public static void registerMessages() {
        int id = 0;
        CHANNEL.registerMessage(TickInvertSync.Handler.class, TickInvertSync.class, id++, Side.SERVER);
        CHANNEL.registerMessage(PulseTimerSync.Handler.class, PulseTimerSync.class, id++, Side.SERVER);
        CHANNEL.registerMessage(LinkActionPacket.Handler.class, LinkActionPacket.class, id++, Side.SERVER);
    }

    public static void sendToServer(IMessage msg) {
        CHANNEL.sendToServer(msg);
    }

    /**
     * Run an edit on a panel cell on the server thread, if the player is near the panel and the cell is a T.
     * Syncs the panel afterwards.
     */
    static <T> void editCell(EntityPlayerMP player, BlockPos pos, int cellIndex, Class<T> type, Consumer<T> edit) {
        player.getServerWorld().addScheduledTask(() -> {
            if (player.getDistanceSq(pos) > 64 || !player.world.isBlockLoaded(pos)) return;
            TileEntity te = player.world.getTileEntity(pos);
            if (!(te instanceof PanelTile)) return;
            PanelTile panel = (PanelTile) te;
            PanelCellPos cellPos = PanelCellPos.fromIndex(panel, cellIndex);
            if (cellPos == null) return;
            IPanelCell cell = cellPos.getIPanelCell();
            if (type.isInstance(cell)) {
                edit.accept(type.cast(cell));
                panel.flagSync();
            }
        });
    }

    static int clampTicks(int t) {
        return Math.max(1, Math.min(t, 72000));
    }
}

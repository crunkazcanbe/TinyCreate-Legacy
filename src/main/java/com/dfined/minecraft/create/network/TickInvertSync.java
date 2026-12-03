package com.dfined.minecraft.create.network;

import com.dfined.minecraft.create.components.ITickInvertCell;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** client -> server: delay ticks + invert of an accumulator / inductor / pulse extender cell */
public class TickInvertSync implements IMessage {
    private BlockPos pos;
    private int cellIndex, ticks;
    private boolean invert;

    public TickInvertSync() {}

    public TickInvertSync(BlockPos pos, int cellIndex, int ticks, boolean invert) {
        this.pos = pos;
        this.cellIndex = cellIndex;
        this.ticks = ticks;
        this.invert = invert;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer b = new PacketBuffer(buf);
        pos = b.readBlockPos();
        cellIndex = b.readInt();
        ticks = b.readInt();
        invert = b.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer b = new PacketBuffer(buf);
        b.writeBlockPos(pos);
        b.writeInt(cellIndex);
        b.writeInt(ticks);
        b.writeBoolean(invert);
    }

    public static class Handler implements IMessageHandler<TickInvertSync, IMessage> {
        @Override
        public IMessage onMessage(TickInvertSync m, MessageContext ctx) {
            TinyCreateNetworkHandler.editCell(ctx.getServerHandler().player, m.pos, m.cellIndex, ITickInvertCell.class, c -> {
                c.setMaxTicks(TinyCreateNetworkHandler.clampTicks(m.ticks));
                if (c.isInvert() != m.invert) c.setInvert(m.invert);
            });
            return null;
        }
    }
}

package com.dfined.minecraft.create.network;

import com.dfined.minecraft.create.components.TinyPulseTimer;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** client -> server: pulse timer duration / interval / invert */
public class PulseTimerSync implements IMessage {
    private BlockPos pos;
    private int cellIndex, durationTicks, intervalTicks;
    private boolean invert;

    public PulseTimerSync() {}

    public PulseTimerSync(BlockPos pos, int cellIndex, int durationTicks, int intervalTicks, boolean invert) {
        this.pos = pos;
        this.cellIndex = cellIndex;
        this.durationTicks = durationTicks;
        this.intervalTicks = intervalTicks;
        this.invert = invert;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer b = new PacketBuffer(buf);
        pos = b.readBlockPos();
        cellIndex = b.readInt();
        durationTicks = b.readInt();
        intervalTicks = b.readInt();
        invert = b.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer b = new PacketBuffer(buf);
        b.writeBlockPos(pos);
        b.writeInt(cellIndex);
        b.writeInt(durationTicks);
        b.writeInt(intervalTicks);
        b.writeBoolean(invert);
    }

    public static class Handler implements IMessageHandler<PulseTimerSync, IMessage> {
        @Override
        public IMessage onMessage(PulseTimerSync m, MessageContext ctx) {
            TinyCreateNetworkHandler.editCell(ctx.getServerHandler().player, m.pos, m.cellIndex, TinyPulseTimer.class, t -> {
                int interval = TinyCreateNetworkHandler.clampTicks(m.intervalTicks);
                t.setIntervalTicks(interval);
                t.setDurationTicks(Math.min(TinyCreateNetworkHandler.clampTicks(m.durationTicks), interval));
                if (t.isInvert() != m.invert) t.setInvert(m.invert);
            });
            return null;
        }
    }
}

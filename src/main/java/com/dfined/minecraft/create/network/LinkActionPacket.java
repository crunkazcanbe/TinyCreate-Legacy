package com.dfined.minecraft.create.network;

import com.dfined.minecraft.create.TinyRedstoneLink;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** client -> server: edit a tiny redstone link. The held item is read on the server, never trusted from the client. */
public class LinkActionPacket implements IMessage {
    public static final int SET_1 = 0, SET_2 = 1, CLEAR = 2, TOGGLE_MODE = 3;

    private BlockPos pos;
    private int cellIndex, action;

    public LinkActionPacket() {}

    public LinkActionPacket(BlockPos pos, int cellIndex, int action) {
        this.pos = pos;
        this.cellIndex = cellIndex;
        this.action = action;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        PacketBuffer b = new PacketBuffer(buf);
        pos = b.readBlockPos();
        cellIndex = b.readInt();
        action = b.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        PacketBuffer b = new PacketBuffer(buf);
        b.writeBlockPos(pos);
        b.writeInt(cellIndex);
        b.writeByte(action);
    }

    public static class Handler implements IMessageHandler<LinkActionPacket, IMessage> {
        @Override
        public IMessage onMessage(LinkActionPacket m, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            TinyCreateNetworkHandler.editCell(player, m.pos, m.cellIndex, TinyRedstoneLink.class, link -> {
                ItemStack held = player.getHeldItemMainhand();
                switch (m.action) {
                    case SET_1: link.setFrequency(0, held); break;
                    case SET_2: link.setFrequency(1, held); break;
                    case CLEAR: link.setFrequency(0, ItemStack.EMPTY); link.setFrequency(1, ItemStack.EMPTY); break;
                    case TOGGLE_MODE: link.setTransmitter(!link.isTransmitter()); break;
                    default: break;
                }
            });
            return null;
        }
    }
}

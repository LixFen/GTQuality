package com.plainston.gtquality.integration.modularui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import com.plainston.gtquality.GTQuality;
import com.plainston.gtquality.GTQualityConfig;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import gregapi.gui.ContainerCommon;
import gregapi.gui.ContainerCommonBasicMachine;
import gregapi.item.multiitem.MultiItemTool;
import gregapi.tileentity.base.TileEntityBase06Covers;
import gregapi.tileentity.machines.MultiTileEntityBasicMachine;
import io.netty.buffer.ByteBuf;

/** Client/server packets for using GT6 tools from the ModularUI basic machine toolbar. */
public final class ModularToolPackets {

    private static final Queue<Runnable> SERVER_TASKS = new ConcurrentLinkedQueue<>();

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Runnable task;
        while ((task = SERVER_TASKS.poll()) != null) task.run();
    }

    public static final class Invoke implements IMessage {

        private int window;
        private String tool;
        private byte side;
        private boolean sneaking;

        public Invoke() {}

        public Invoke(int window, String tool, byte side, boolean sneaking) {
            this.window = window;
            this.tool = tool;
            this.side = side;
            this.sneaking = sneaking;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            window = buf.readInt();
            tool = ByteBufUtils.readUTF8String(buf);
            side = buf.readByte();
            sneaking = buf.readBoolean();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(window);
            ByteBufUtils.writeUTF8String(buf, tool == null ? "" : tool);
            buf.writeByte(side);
            buf.writeBoolean(sneaking);
        }
    }

    public static final class InvokeHandler implements IMessageHandler<Invoke, IMessage> {

        @Override
        public IMessage onMessage(final Invoke message, MessageContext context) {
            if (!GTQualityConfig.modularMachineUi) return null;
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            SERVER_TASKS.add(() -> invoke(player, message));
            return null;
        }
    }

    private static void invoke(EntityPlayerMP player, Invoke message) {
        if (player == null || player.isDead) return;
        if (!(player.openContainer instanceof ContainerCommon container)) return;
        if (container.windowId != message.window || !container.canInteractWith(player)) return;
        if (!(container.mTileEntity instanceof TileEntityBase06Covers tile)) return;
        if (!tile.allowInteraction(player)) return;
        if (!GtGuiToolActions.allows(tile, message.tool, message.side, null)) return;

        ItemStack stack = GtToolSupport.findUsable(player, message.tool);
        if (stack == null) {
            sendResult(player, container.windowId, false, Collections.emptyList());
            return;
        }

        List<String> messages = new ArrayList<>();
        long quality = stack.getItem() instanceof MultiItemTool tool ? tool.getHarvestLevel(stack, message.tool) : 1L;
        boolean previousSneaking = player.isSneaking();
        long damage;
        player.setSneaking(message.sneaking);
        try {
            damage = tile.onToolClick2(
                message.tool,
                Long.MAX_VALUE,
                quality,
                player,
                messages,
                player.inventory,
                message.sneaking,
                stack,
                message.side,
                0.5F,
                0.5F,
                0.5F);
        } finally {
            player.setSneaking(previousSneaking);
        }
        if (damage > 0) {
            if (stack.getItem() instanceof MultiItemTool tool) {
                tool.doDamage(stack, Math.max(1L, damage / 100L), player, false);
            }
            player.inventory.markDirty();
            if (player.openContainer == container) {
                container.mTileEntity.markDirtyGUI();
                container.detectAndSendChanges();
            }
        }
        sendResult(player, container.windowId, damage > 0, messages);
    }

    private static void sendResult(EntityPlayerMP player, int window, boolean success, List<String> lines) {
        List<String> result = new ArrayList<>();
        if (lines != null) {
            for (String line : lines) {
                if (line != null && !line.isEmpty()) result.add(line);
            }
        }
        GTQuality.NETWORK.sendTo(new Result(window, success, result), player);
    }

    public static final class RequestSideInfo implements IMessage {

        private int window;

        public RequestSideInfo() {}

        public RequestSideInfo(int window) {
            this.window = window;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            window = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(window);
        }
    }

    public static final class RequestSideInfoHandler implements IMessageHandler<RequestSideInfo, IMessage> {

        @Override
        public IMessage onMessage(final RequestSideInfo message, MessageContext context) {
            if (!GTQualityConfig.modularMachineUi) return null;
            final EntityPlayerMP player = context.getServerHandler().playerEntity;
            SERVER_TASKS.add(() -> sendSideInfo(player, message.window));
            return null;
        }
    }

    private static void sendSideInfo(EntityPlayerMP player, int window) {
        if (player == null || player.isDead) return;
        if (!(player.openContainer instanceof ContainerCommonBasicMachine container)) return;
        if (container.windowId != window || !container.canInteractWith(player)) return;
        if (!(container.mTileEntity instanceof MultiTileEntityBasicMachine machine)) return;
        GTQuality.NETWORK
            .sendTo(new SideInfo(window, GtSideRoles.compute(machine), GtSideRoles.validSidesMask(machine)), player);
    }

    public static final class SideInfo implements IMessage {

        private int window;
        private int[] roles;
        private int validSidesMask;

        public SideInfo() {}

        SideInfo(int window, int[] roles, int validSidesMask) {
            this.window = window;
            this.roles = roles;
            this.validSidesMask = validSidesMask;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            window = buf.readInt();
            validSidesMask = buf.readInt();
            roles = new int[6];
            for (int i = 0; i < roles.length; i++) roles[i] = buf.readInt();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(window);
            buf.writeInt(validSidesMask);
            for (int i = 0; i < 6; i++) buf.writeInt(roles != null && i < roles.length ? roles[i] : 0);
        }
    }

    public static final class SideInfoHandler implements IMessageHandler<SideInfo, IMessage> {

        @Override
        public IMessage onMessage(final SideInfo message, MessageContext context) {
            Minecraft.getMinecraft()
                .func_152344_a(() -> {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.currentScreen instanceof ModularGtScreen screen) {
                        screen.updateSideInfo(message.window, message.roles, message.validSidesMask);
                    }
                });
            return null;
        }
    }

    public static final class Result implements IMessage {

        private int window;
        private boolean success;
        private List<String> lines;

        public Result() {}

        Result(int window, boolean success, List<String> lines) {
            this.window = window;
            this.success = success;
            this.lines = lines;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            window = buf.readInt();
            success = buf.readBoolean();
            int count = buf.readUnsignedShort();
            lines = new ArrayList<>(count);
            for (int i = 0; i < count; i++) lines.add(ByteBufUtils.readUTF8String(buf));
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(window);
            buf.writeBoolean(success);
            int count = lines == null ? 0 : Math.min(lines.size(), 65535);
            buf.writeShort(count);
            for (int i = 0; i < count; i++) ByteBufUtils.writeUTF8String(buf, lines.get(i));
        }
    }

    public static final class ResultHandler implements IMessageHandler<Result, IMessage> {

        @Override
        public IMessage onMessage(final Result message, MessageContext context) {
            Minecraft.getMinecraft()
                .func_152344_a(() -> {
                    Minecraft mc = Minecraft.getMinecraft();
                    if (mc.currentScreen instanceof ModularGtScreen screen) {
                        List<String> lines = new ArrayList<>(message.lines);
                        if (!message.success && lines.isEmpty()) {
                            lines.add(StatCollector.translateToLocal("gtquality.tool.no_effect"));
                        }
                        screen.showToolResult(message.window, lines);
                    }
                });
            return null;
        }
    }
}

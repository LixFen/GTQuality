package com.plainston.gtquality.tools;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import gregapi.data.TD;
import gregapi.item.multiitem.MultiItemTool;

public final class DrillMining {

    private static final ThreadLocal<Boolean> HARVESTING = new ThreadLocal<>();

    private DrillMining() {}

    public static Context capture(EntityPlayerMP player, int x, int y, int z) {
        if (Boolean.TRUE.equals(HARVESTING.get()) || player.isSneaking()) return null;
        ItemStack stack = player.getHeldItem();
        int tier = DrillInteraction.tier(stack);
        if (tier == 0 || (stack.getItemDamage() & 1) != 0) return null;
        int depth = DrillModes.depth(tier, DrillInteraction.mode(stack));
        if (depth == 0) return null;
        World world = player.worldObj;
        Block block = world.getBlock(x, y, z);
        MultiItemTool tool = (MultiItemTool) stack.getItem();
        if (!tool.getToolStats(stack)
            .isMinableBlock(block, (byte) world.getBlockMetadata(x, y, z))
            || tool.getDigSpeed(stack, block, world.getBlockMetadata(x, y, z)) <= 0) return null;
        Vec3 eyes = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLook(1);
        double reach = player.theItemInWorldManager.getBlockReachDistance();
        MovingObjectPosition hit = world
            .rayTraceBlocks(eyes, eyes.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach));
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK
            || hit.blockX != x
            || hit.blockY != y
            || hit.blockZ != z) return null;
        float hardness = block.getBlockHardness(world, x, y, z);
        return hardness < 0 ? null : new Context(stack, hit.sideHit, depth, hardness);
    }

    public static void harvest(EntityPlayerMP player, int x, int y, int z, Context context) {
        if (context == null) return;
        HARVESTING.set(true);
        try {
            World world = player.worldObj;
            ItemStack stack = context.stack;
            MultiItemTool tool = (MultiItemTool) stack.getItem();
            for (int[] offset : DrillModes.offsets(context.side, context.depth)) {
                if (player.getHeldItem() != stack || stack.stackSize <= 0
                    || (stack.getItemDamage() & 1) != 0
                    || !tool.isItemStackUsable(stack)
                    || MultiItemTool.getToolDamage(stack) >= MultiItemTool.getToolMaxDamage(stack)) break;
                int bx = x + offset[0], by = y + offset[1], bz = z + offset[2];
                if (!world.blockExists(bx, by, bz) || world.isAirBlock(bx, by, bz)) continue;
                Block block = world.getBlock(bx, by, bz);
                int meta = world.getBlockMetadata(bx, by, bz);
                float hardness = block.getBlockHardness(world, bx, by, bz);
                if (block.getMaterial()
                    .isLiquid() || hardness < 0
                    || hardness > context.hardness + 8
                    || !tool.getToolStats(stack)
                        .isMinableBlock(block, (byte) meta)
                    || tool.getDigSpeed(stack, block, meta) <= 0
                    || !player.canPlayerEdit(bx, by, bz, context.side, stack)) continue;
                long cost = (long) Math.ceil(
                    tool.getToolStats(stack)
                        .getToolDamagePerBlockBreak() * hardness);
                if (!player.capabilities.isCreativeMode
                    && !tool.useEnergy(TD.Energy.EU, stack, cost, player, null, world, bx, by, bz, false)) break;
                player.theItemInWorldManager.tryHarvestBlock(bx, by, bz);
            }
        } finally {
            HARVESTING.remove();
        }
    }

    public static final class Context {

        private final ItemStack stack;
        private final int side, depth;
        private final float hardness;

        private Context(ItemStack stack, int side, int depth, float hardness) {
            this.stack = stack;
            this.side = side;
            this.depth = depth;
            this.hardness = hardness;
        }
    }
}

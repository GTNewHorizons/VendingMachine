package com.cubefury.vendingmachine.network.handlers;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.Action;

import com.cubefury.vendingmachine.api.network.UnserializedPacket;
import com.cubefury.vendingmachine.blocks.MTEVendingMachine;
import com.cubefury.vendingmachine.blocks.gui.WalletMode;
import com.cubefury.vendingmachine.network.PacketSender;
import com.cubefury.vendingmachine.network.PacketTypeRegistry;

import cpw.mods.fml.common.eventhandler.Event;
import gregtech.api.interfaces.tileentity.IGregTechTileEntity;

public class NetCoinDeposit {

    private static final ResourceLocation ID_NAME = new ResourceLocation("vendingmachine:coin_deposit");

    public static void registerHandler() {
        PacketTypeRegistry.INSTANCE.registerServerHandler(ID_NAME, NetCoinDeposit::onServer);
    }

    public static void sendDeposit(World world, int x, int y, int z, WalletMode walletMode) {
        NBTTagCompound payload = new NBTTagCompound();
        payload.setInteger("dim", world.provider.dimensionId);
        payload.setInteger("x", x);
        payload.setInteger("y", y);
        payload.setInteger("z", z);
        payload.setByte("wallet", (byte) walletMode.ordinal());
        PacketSender.INSTANCE.sendToServer(new UnserializedPacket(ID_NAME, payload));
    }

    public static void onServer(NBTTagCompound payload, EntityPlayerMP player) {
        World world = player.worldObj;
        int x = payload.getInteger("x"), y = payload.getInteger("y"), z = payload.getInteger("z");
        double reach = player.theItemInWorldManager.getBlockReachDistance() + 1;
        if (
            payload.getInteger("dim") != player.dimension
                || player.getDistanceSq(x + 0.5, y + 0.5, z + 0.5) >= reach * reach
        ) {
            return;
        }
        TileEntity te = world.getTileEntity(x, y, z);
        // The server never sees this click, so treat it like any other one here
        if (
            te instanceof IGregTechTileEntity gte && gte.getMetaTileEntity() instanceof MTEVendingMachine machine
                && world.canMineBlock(player, x, y, z)
        ) {
            PlayerInteractEvent event = ForgeEventFactory
                .onPlayerInteract(player, Action.RIGHT_CLICK_BLOCK, x, y, z, 1, world);
            if (!event.isCanceled() && event.useBlock != Event.Result.DENY) {
                machine.depositHeldCoins(player, WalletMode.values()[payload.getByte("wallet")]);
            }
        }
    }
}

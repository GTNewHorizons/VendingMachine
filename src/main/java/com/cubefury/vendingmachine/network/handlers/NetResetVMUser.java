package com.cubefury.vendingmachine.network.handlers;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import com.cubefury.vendingmachine.api.network.UnserializedPacket;
import com.cubefury.vendingmachine.blocks.MTEVendingMachine;
import com.cubefury.vendingmachine.network.PacketSender;
import com.cubefury.vendingmachine.network.PacketTypeRegistry;

public class NetResetVMUser {

    private static final ResourceLocation ID_NAME = new ResourceLocation("vendingmachine:reset_vmuser");

    public static void registerHandler() {
        PacketTypeRegistry.INSTANCE.registerServerHandler(ID_NAME, NetResetVMUser::onServer);
    }

    public static void sendReset() {
        PacketSender.INSTANCE.sendToServer(new UnserializedPacket(ID_NAME, new NBTTagCompound()));
    }

    public static void onServer(NBTTagCompound tag, EntityPlayerMP player) {
        MTEVendingMachine.endSession(player);
    }
}

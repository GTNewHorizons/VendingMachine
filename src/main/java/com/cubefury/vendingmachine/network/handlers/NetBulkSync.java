package com.cubefury.vendingmachine.network.handlers;

import java.util.UUID;

import javax.annotation.Nonnull;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;

import com.cubefury.vendingmachine.VendingMachine;
import com.cubefury.vendingmachine.api.network.UnserializedPacket;
import com.cubefury.vendingmachine.events.MarkDirtyNamesEvent;
import com.cubefury.vendingmachine.handlers.SaveLoadHandler;
import com.cubefury.vendingmachine.network.PacketSender;
import com.cubefury.vendingmachine.network.PacketTypeRegistry;
import com.cubefury.vendingmachine.storage.NameCache;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class NetBulkSync {

    private static final ResourceLocation ID_NAME = new ResourceLocation("vendingmachine:bulk_sync");

    public static void registerHandler() {
        if (VendingMachine.proxy.isClient()) {
            PacketTypeRegistry.INSTANCE.registerClientHandler(ID_NAME, NetBulkSync::onClient);
        }
    }

    public static void sendSync(@Nonnull EntityPlayerMP player) {
        // The client drops what it still has from another server first
        PacketSender.INSTANCE.sendToPlayers(new UnserializedPacket(ID_NAME, new NBTTagCompound()), player);

        NameCache.INSTANCE.updateName(player);
        MinecraftForge.EVENT_BUS.post(new MarkDirtyNamesEvent());

        UUID playerId = NameCache.INSTANCE.getUUIDFromPlayer(player);

        NetNameSync.sendNames(new EntityPlayerMP[] { player }, new UUID[] { playerId }, null);
        NetTradeDbSync.sendDatabase(player, false);
    }

    @SideOnly(Side.CLIENT)
    private static void onClient(NBTTagCompound message) {
        if (
            !Minecraft.getMinecraft()
                .isIntegratedServerRunning()
        ) {
            // Only run this if it is a MP client connecting to a server
            SaveLoadHandler.INSTANCE.unloadAll();
        }
    }
}

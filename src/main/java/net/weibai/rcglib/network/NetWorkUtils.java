package net.weibai.rcglib.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.network.PacketDistributor;

public class NetWorkUtils {
    public static <MSG extends CustomPacketPayload> void sendToServer(MSG message) {
        PacketDistributor.sendToServer(message);
    }
    public static <MSG extends CustomPacketPayload> void sendToPlayer(ServerPlayer pServerPlayer, MSG message) {
        PacketDistributor.sendToPlayer(pServerPlayer, message);
    }
    public static <MSG extends CustomPacketPayload> void sendToCommon(ServerPlayer pServerPlayer, MSG message) {
        PacketDistributor.sendToServer(message);
        PacketDistributor.sendToPlayer(pServerPlayer, message);
    }
    public static <MSG extends CustomPacketPayload> void sendToAllClient(MSG message) {
        PacketDistributor.sendToAllPlayers(message);
    }
    public static <MSG extends CustomPacketPayload> void sendToPlayersTrackingChunk(ServerLevel pServerLevel, ChunkPos pChunkPos, MSG message){
        PacketDistributor.sendToPlayersTrackingChunk(pServerLevel, pChunkPos, message);
    }
    public static void sendToPlayersInDimension(ServerLevel pServerLevel, CustomPacketPayload payload){
        PacketDistributor.sendToPlayersInDimension(pServerLevel, payload);
    }
    public static void sendToPlayersInDimension(ServerLevel pServerLevel, CustomPacketPayload payload, CustomPacketPayload... payloads){
        PacketDistributor.sendToPlayersInDimension(pServerLevel, payload, payloads);
    }
}

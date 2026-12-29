package com.sweegy.invasioncodered.network;

//? if >=1.21.1 {

/*import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;

*///?}
import com.sweegy.invasioncodered.client.gui.BossBarClientSetup;
//? if <1.21.1 {
import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
//?} else {

/*import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

*///?}

//? if <1.21.1 {
import net.minecraft.world.entity.Mob;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;
//?}
import java.util.UUID;

//? if <1.21.1 {
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class SyncBossBarRenderPacket {
	private final UUID bossEventId;
	private final int renderType;
//?} else {

/*@EventBusSubscriber(modid = InvasioncoderedsweegyportMod.MODID)
public record SyncBossBarRenderPacket(UUID bossEventId, int renderType) implements CustomPacketPayload {
    public static final Type<SyncBossBarRenderPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(InvasioncoderedsweegyportMod.MODID, "boss_bar_render"));
    private static final StreamCodec<ByteBuf, SyncBossBarRenderPacket> CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, SyncBossBarRenderPacket::bossEventId,
            ByteBufCodecs.INT, SyncBossBarRenderPacket::renderType,
            SyncBossBarRenderPacket::new);

*///?}

	//? if <1.21.1 {
	public SyncBossBarRenderPacket(UUID bossEventId, int renderType) {
		this.bossEventId = bossEventId;
		this.renderType = renderType;
	}
	//?} else {
	
    /*@Override
    public Type<SyncBossBarRenderPacket> type() {
        return TYPE;
    }
	
	*///?}

	//? if <1.21.1 {
	public SyncBossBarRenderPacket(FriendlyByteBuf buf) {
		this.bossEventId = buf.readUUID();
		this.renderType = buf.readInt();
	}
	//?} else {
	
    /*@SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, CODEC, (message, context) -> {
            if (message.renderType == -1) {
                BossBarClientSetup.removeBossBarRender(message.bossEventId);
            } else {
                BossBarClientSetup.setBossBarRender(message.bossEventId, message.renderType);
            }
        });
    }
	
	*///?}

	//? if <1.21.1 {
	public void toBytes(FriendlyByteBuf buf) {
		buf.writeUUID(this.bossEventId);
		buf.writeInt(this.renderType);
	}
	//?} else {
	
    /*public static void setBossbarType(ServerPlayer player, ServerBossEvent bossInfo, int renderType) {
        PacketDistributor.sendToPlayer(player, new SyncBossBarRenderPacket(bossInfo.getId(), renderType));
    }
	
	*///?}

	//? if <1.21.1 {
	public void handle(Supplier<NetworkEvent.Context> supplier) {
		NetworkEvent.Context context = supplier.get();
		context.enqueueWork(() -> {
			if (this.renderType == -1) {
				BossBarClientSetup.removeBossBarRender(this.bossEventId);
			} else {
				BossBarClientSetup.setBossBarRender(this.bossEventId, this.renderType);
			}
		});
		context.setPacketHandled(true);
	}
	//?} else {
	
    /*public static void setBossbarType(Mob mob, ServerBossEvent bossInfo, int renderType) {
        PacketDistributor.sendToPlayersTrackingEntity(mob, new SyncBossBarRenderPacket(bossInfo.getId(), renderType));
    }
	
	*///?}

	//? if <1.21.1 {
	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		InvasioncoderedsweegyportMod.addNetworkMessage(
				SyncBossBarRenderPacket.class,
				SyncBossBarRenderPacket::toBytes,
				SyncBossBarRenderPacket::new,
				SyncBossBarRenderPacket::handle
		);
	}
	//?} else {
	
    /*public static void removeBossbarType(ServerPlayer player, ServerBossEvent bossInfo) {
        setBossbarType(player, bossInfo, -1);
    }
	
	*///?}

	//? if <1.21.1 {
	public static void setBossbarType(ServerPlayer player, ServerBossEvent bossInfo, int currentRenderType) {
		InvasioncoderedsweegyportMod.PACKET_HANDLER.
				send(PacketDistributor.PLAYER.with(() -> player),
						new SyncBossBarRenderPacket(bossInfo.getId(), currentRenderType));
	}

	public static void setBossbarType(Mob mob, ServerBossEvent bossInfo, int currentRenderType) {
		InvasioncoderedsweegyportMod.PACKET_HANDLER.
				send(PacketDistributor.TRACKING_ENTITY.with(() -> mob),
						new SyncBossBarRenderPacket(bossInfo.getId(), currentRenderType));
	}

	public static void removeBossbarType(ServerPlayer player, ServerBossEvent bossInfo) {
		InvasioncoderedsweegyportMod.PACKET_HANDLER.
				send(PacketDistributor.PLAYER.with(() -> player),
						new SyncBossBarRenderPacket(bossInfo.getId(), -1));
	}

	public static void removeBossbarType(Mob mob, ServerBossEvent bossInfo) {
		InvasioncoderedsweegyportMod.PACKET_HANDLER.
				send(PacketDistributor.TRACKING_ENTITY.with(() -> mob),
						new SyncBossBarRenderPacket(bossInfo.getId(), -1));
	}
	//?} else {
	
    /*public static void removeBossbarType(Mob mob, ServerBossEvent bossInfo) {
        setBossbarType(mob, bossInfo, -1);
    }
	
	*///?}
}

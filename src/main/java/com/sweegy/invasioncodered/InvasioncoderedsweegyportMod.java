package com.sweegy.invasioncodered;

//? if <1.21.1 {
import net.minecraft.core.registries.BuiltInRegistries;
//?} else {

/*import net.neoforged.fml.ModContainer;


*///?}
import com.sweegy.invasioncodered.config.InvasionCodeRedConfig;
//? if <1.21.1 {
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.entity.raid.Raider;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.common.MinecraftForge;
//?} else {

/*import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.common.Mod;
import net.neoforged.bus.api.IEventBus;

*///?}

//? if <1.21.1 {
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
//?}

//? if <1.21.1 {
import java.util.List;
import java.util.function.Supplier;
import java.util.function.Function;
import java.util.function.BiConsumer;
//?}

import com.sweegy.invasioncodered.init.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("invasioncodered")
public class InvasioncoderedsweegyportMod {
	public static final Logger LOGGER = LogManager.getLogger(InvasioncoderedsweegyportMod.class);
	public static final String MODID = "invasioncodered";

	//? if <1.21.1 {
	public InvasioncoderedsweegyportMod(FMLJavaModLoadingContext context) {
	//?} else {
	
	/*public InvasioncoderedsweegyportMod(IEventBus bus, ModContainer context) {
	
	*///?}
        String configName = "InvasionCodeRedConfig.toml";
        //? if <1.21.1 {
        java.nio.file.Path configRoot = net.minecraftforge.fml.loading.FMLPaths.CONFIGDIR.get();
        //?} else {
        /*java.nio.file.Path configRoot = net.neoforged.fml.loading.FMLPaths.CONFIGDIR.get();
        *///?}
        java.nio.file.Path oldConfig = configRoot.resolve(configName);
        java.nio.file.Path newConfig = configRoot.resolve("invasioncodered").resolve(configName);
        String configPath = "invasioncodered/" + configName;
        try {
            java.nio.file.Files.createDirectories(newConfig.getParent());
            if (java.nio.file.Files.exists(oldConfig)) {
                if (!java.nio.file.Files.exists(newConfig)) {
                    java.nio.file.Files.move(oldConfig, newConfig);
                    LOGGER.info("Migrated config to {}", newConfig);
                } else {
                    LOGGER.warn("Both config files exist; keeping {} and leaving {} untouched", newConfig, oldConfig);
                }
            }
        } catch (java.io.IOException e) {
            LOGGER.error("Failed to migrate config to {}", newConfig, e);
            if (!java.nio.file.Files.exists(newConfig)) configPath = configName;
        }
        context.registerConfig(ModConfig.Type.COMMON, InvasionCodeRedConfig.SPEC, configPath);
        com.sweegy.invasioncodered.raid.SpecialRaiderManager.initializeFiles();
		//? if <1.21.1 {
		MinecraftForge.EVENT_BUS.register(this);
		IEventBus bus = context.getModEventBus();
		//?}
		InvasioncoderedsweegyportModSounds.REGISTRY.register(bus);
		//? if >=1.21.1 {
		
		/*CursedArmorMaterial.REGISTRY.register(bus);
		
		*///?}
		InvasioncoderedsweegyportModItems.REGISTRY.register(bus);
		InvasioncoderedsweegyportModEntities.REGISTRY.register(bus);
		InvasioncoderedsweegyportModTabs.REGISTRY.register(bus);
		InvasioncoderedsweegyportModParticleTypes.REGISTRY.register(bus);
		InvasioncoderedsweegyportModAttributes.REGISTRY.register(bus);
        InvasioncoderedsweegyportModMobEffects.REGISTRY.register(bus);
        //? if <1.21.1 {
        bus.addListener(this::setupCommon);
        //?}
    }

    //? if <1.21.1 {
    private void setupCommon(final FMLCommonSetupEvent event) {
        event.enqueueWork(this::registerRaiders);
    }

    private void registerRaiders() {
        List<? extends String> raiders = InvasionCodeRedConfig.CUSTOM_RAIDER_LIST.get();

        for (String entry : raiders) {
            try {
                String[] parts = entry.split("\\|");
                if (parts.length != 2) {
                    LOGGER.warn("[InvasionCodeRed] Wrong uniform detacted: {}", entry);
                    continue;
                }

                String entityId = parts[0].trim();
                String[] waveCounts = parts[1].split(",");

                int[] waves = new int[waveCounts.length];
                for (int i = 0; i < waveCounts.length; i++) {
                    waves[i] = Integer.parseInt(waveCounts[i].trim());
                }

                ResourceLocation resLoc = ResourceLocation.parse(entityId);

                EntityType<?> rawEntityType = BuiltInRegistries.ENTITY_TYPE.getOptional(resLoc).orElse(null);

                if (rawEntityType != null) {
                    String enumName = "INVASIONCODERED_" + resLoc.getPath().toUpperCase();

                    @SuppressWarnings("unchecked")
                    EntityType<? extends Raider> raiderEntityType = (EntityType<? extends Raider>) rawEntityType;

                    Raid.RaiderType.create(enumName, raiderEntityType, waves);
                } else {
                    LOGGER.error("[InvasionCodeRed] skipped this entity because couldn't find it: " + entityId);
                }
            } catch (Exception e) {
                LOGGER.error("[InvasionCodeRed] error occurred while parsing raider regisry name: " + entry);
                e.printStackTrace();
            }
        }
    }

	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel PACKET_HANDLER = NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath(MODID, MODID), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	private static int messageID = 0;

	public static <T> void addNetworkMessage(Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer) {
		PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
		messageID++;
	}
    //?}
}

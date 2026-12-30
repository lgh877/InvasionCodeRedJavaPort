package com.sweegy.invasioncodered.raid;

//? if >=1.21.1 {

/*import net.neoforged.fml.common.EventBusSubscriber;

*///?}
import net.minecraft.core.registries.BuiltInRegistries;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import com.sweegy.invasioncodered.InvasioncoderedsweegyportMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import net.minecraft.world.entity.EntityType;
//? if <1.21.1 {
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
//?} else {

/*import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;

*///?}
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

//? if <1.21.1 {
@Mod.EventBusSubscriber(modid = InvasioncoderedsweegyportMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
//?} else {

/*@EventBusSubscriber(modid = InvasioncoderedsweegyportMod.MODID)

*///?}
public class SpecialRaiderManager implements ResourceManagerReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().create();
    public static final SpecialRaiderManager INSTANCE = new SpecialRaiderManager();
    private volatile List<SpecialRaiderData> raiderData = List.of();

    private SpecialRaiderManager() {}

    private static Path root() {
        return FMLPaths.CONFIGDIR.get().resolve("invasioncodered");
    }

    public static synchronized void initializeFiles() {
        Path root = root();
        Path active = root.resolve("specialraiders");
        Path examples = root.resolve("special_raiders_example");
        try {
            Files.createDirectories(active);
            Files.createDirectories(examples);
            Path marker = root.resolve(".specialraiders_initialized");
            copyDefault("/data/invasioncodered/special_raiders_example/README.txt", examples.resolve("README.txt"));
            if (Files.exists(marker)) return;
            copyDefault("/data/invasioncodered/special_raiders_example/gashslit.json", examples.resolve("gashslit.json"));
            Files.createFile(marker);
        } catch (IOException e) {
            LOGGER.error("Failed to initialize special raider files", e);
        }
    }

    private static void copyDefault(String resource, Path destination) throws IOException {
        if (Files.exists(destination)) return;
        try (InputStream input = SpecialRaiderManager.class.getResourceAsStream(resource)) {
            if (input == null) throw new IOException("Missing resource " + resource);
            Files.copy(input, destination);
        }
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        initializeFiles();
        Path active = root().resolve("specialraiders");
        List<SpecialRaiderData> loaded = new ArrayList<>();
        List<Path> files;
        try (var paths = Files.walk(active)) {
            files = paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted().toList();
        } catch (IOException | java.io.UncheckedIOException e) {
            LOGGER.error("Failed to scan special raider definitions", e);
            return;
        }
        for (Path path : files) {
            String relative = active.relativize(path).toString().replace('\\', '/');
            ResourceLocation id = ResourceLocation.tryParse(InvasioncoderedsweegyportMod.MODID + ":" + relative.substring(0, relative.length() - 5));
            try (Reader reader = Files.newBufferedReader(path)) {
                if (id == null) throw new JsonParseException("Invalid file path: " + relative);
                JsonElement json = GSON.fromJson(reader, JsonElement.class);
                if (json == null || !json.isJsonObject()) throw new JsonParseException("Expected JSON object");
                var object = json.getAsJsonObject();
                if (object.has("required_mods")) {
                    JsonElement required = object.get("required_mods");
                    if (!required.isJsonArray()) throw new JsonParseException("required_mods must be an array");
                    boolean missing = false;
                    for (JsonElement mod : required.getAsJsonArray()) {
                        if (!mod.isJsonPrimitive() || !mod.getAsJsonPrimitive().isString()
                                || !mod.getAsString().matches("[a-z][a-z0-9_]{1,63}")) {
                            throw new JsonParseException("Invalid required mod id: " + mod);
                        }
                        if (!ModList.get().isLoaded(mod.getAsString())) {
                            LOGGER.info("Skipping special raider {}: missing mod {}", id, mod.getAsString());
                            missing = true;
                        }
                    }
                    if (missing) continue;
                }
                SpecialRaiderData data = GSON.fromJson(json, SpecialRaiderData.class);

                if (data == null) {
                    throw new JsonParseException("JSON produced null data");
                }

                data.id = id;
                validate(data);
                loaded.add(data);
            } catch (Exception e) {
                LOGGER.error("Failed to load special raider definition {}", id, e);
            }
        }

        this.raiderData = List.copyOf(loaded);
        InvasioncoderedsweegyportMod.LOGGER.info("Generated new raidrs");
        LOGGER.info("Loaded {} special raider definitions", this.raiderData.size());
    }

    public List<SpecialRaiderData> getAllRaiders() {
        return this.raiderData;
    }

    private static void validate(SpecialRaiderData data) {
        if (data.id == null) {
            throw new JsonParseException("Special raider definition has no id");
        }

        validateMultiplier(data.id, "difficulty_multiplier", data.difficultyMultiplier);
        validateMultiplier(data.id, "wave_multiplier", data.waveMultiplier);
        validateMultiplier(data.id, "level_multiplier", data.levelMultiplier);

        if (data.pools == null || data.pools.isEmpty()) {
            throw new JsonParseException(data.id + ": pools must not be empty");
        }

        for (int poolIndex = 0; poolIndex < data.pools.size(); poolIndex++) {
            SpecialRaiderData.RaiderPool pool = data.pools.get(poolIndex);
            if (pool == null) {
                throw new JsonParseException(data.id + ": pools[" + poolIndex + "] is null");
            }
            if (pool.rolls < 0) {
                throw new JsonParseException(data.id + ": pools[" + poolIndex + "].rolls must be >= 0");
            }
            if (pool.rolls == 0) {
                continue;
            }
            if (pool.entries == null || pool.entries.isEmpty()) {
                throw new JsonParseException(data.id + ": pools[" + poolIndex + "].entries must not be empty");
            }

            long totalWeight = 0L;

            for (int entryIndex = 0; entryIndex < pool.entries.size(); entryIndex++) {
                SpecialRaiderData.RaiderEntry entry = pool.entries.get(entryIndex);
                validateEntry(data.id, poolIndex, entryIndex, entry);
                totalWeight += entry.weight;

                if (totalWeight > Integer.MAX_VALUE) {
                    throw new JsonParseException(data.id + ": pools[" + poolIndex + "] total weight exceeds Integer.MAX_VALUE");
                }
            }
        }
    }

    private static void validateMultiplier(ResourceLocation id, String name, List<Float> values) {
        if (values == null || values.isEmpty()) {
            throw new JsonParseException(id + ": " + name + " must not be empty");
        }

        for (int i = 0; i < values.size(); i++) {
            Float value = values.get(i);
            if (value == null || !Float.isFinite(value) || value < 0.0F) {
                throw new JsonParseException(id + ": invalid " + name + "[" + i + "] = " + value);
            }
        }
    }

    private static void validateEntry(ResourceLocation dataId, int poolIndex, int entryIndex, SpecialRaiderData.RaiderEntry entry) {
        String prefix = dataId + ": pools[" + poolIndex + "].entries[" + entryIndex + "]";
        if (entry == null) {
            throw new JsonParseException(prefix + " is null");
        }
        ResourceLocation entityId = entry.type == null ? null : ResourceLocation.tryParse(entry.type);
        if (entityId == null) {
            throw new JsonParseException(prefix + ": invalid entity type '" + entry.type + "'");
        }
        EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
        if (entityType == null) {
            throw new JsonParseException(prefix + ": unknown entity type " + entityId);
        }
        entry.parsedType = entityId;
        if (entry.weight <= 0) {
            throw new JsonParseException(prefix + ": weight must be > 0");
        }
        if (entry.count == null) {
            throw new JsonParseException(prefix + ": count is missing");
        }
        if (entry.count.min < 0) {
            throw new JsonParseException(prefix + ": count.min must be >= 0");
        }
        if (entry.count.max < entry.count.min) {
            throw new JsonParseException(prefix + ": count.max must be >= count.min");
        }
        long range = (long) entry.count.max - entry.count.min + 1L;
        if (range > Integer.MAX_VALUE) {
            throw new JsonParseException(prefix + ": count range is too large");
        }
        if (entry.executedCommands != null) {
            for (int i = 0; i < entry.executedCommands.size(); i++) {
                if (entry.executedCommands.get(i) == null) {
                    throw new JsonParseException(prefix + ": executed_commands[" + i + "] is null");
                }
            }
        }
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }
}

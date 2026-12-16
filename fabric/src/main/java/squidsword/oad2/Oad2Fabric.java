package squidsword.oad2;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeModConfigEvents;
import net.neoforged.fml.config.ModConfig;
import squidsword.oad2.config.ConfigEvents;
import squidsword.oad2.config.Oad2Config;
import squidsword.oad2.network.GearSync;
import squidsword.oad2.network.VersionCheck;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import squidsword.oad2.research.Skyborne;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.registry.Oad2BlockEntities;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.research.ResearchCommands;
import squidsword.oad2.research.ResearchMining;
import squidsword.oad2.veins.OreVeins;
import squidsword.oad2.registry.Oad2Components;
import squidsword.oad2.registry.Oad2CreativeTabs;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.registry.Oad2GameRules;
import squidsword.oad2.registry.Oad2Menus;

public class Oad2Fabric implements ModInitializer {

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.configurationS2C().register(VersionCheck.TYPE, VersionCheck.CODEC);
        PayloadTypeRegistry.configurationS2C().register(GearSync.TYPE, GearSync.CODEC);
        ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) -> {
            if (!ServerConfigurationNetworking.canSend(handler, VersionCheck.TYPE)) {
                handler.disconnect(VersionCheck.outdated());
                return;
            }
            ServerConfigurationNetworking.send(handler, GearSync.current());
        });
        NeoForgeConfigRegistry.INSTANCE.register(Constants.MOD_ID, ModConfig.Type.SERVER, Oad2Config.SPEC);
        NeoForgeModConfigEvents.loading(Constants.MOD_ID).register(config -> ConfigEvents.onChange());
        NeoForgeModConfigEvents.reloading(Constants.MOD_ID).register(config -> ConfigEvents.onChange());
        NeoForgeModConfigEvents.unloading(Constants.MOD_ID).register(config -> ConfigEvents.onChange());
        // The default phase runs after Forge Config API Port loads the world's config.
        ServerLifecycleEvents.SERVER_STARTING.register(server -> ConfigEvents.onServerStarting());
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ConfigEvents.onServerStopped());
        Oad2Components.register((id, type) -> Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, type));
        Oad2Blocks.register((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
        Oad2BlockEntities.register((id, type) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, type));
        Oad2Items.register((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        Oad2Menus.register((id, menu) -> Registry.register(BuiltInRegistries.MENU, id, menu));
        Oad2GameRules.register();
        Oad2CreativeTabs.register((id, tab) -> Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab));
        Oad1Import.registerAliases(BuiltInRegistries.ITEM::addAlias, BuiltInRegistries.BLOCK::addAlias);
        ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, previous, current) -> Oad2Bonuses.onEquipmentChange(entity, slot, current));
        CommandRegistrationCallback.EVENT.register((dispatcher, context, selection) -> ResearchCommands.register(dispatcher));
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> ResearchMining.onBlockBroken(level, player, pos, state));
        ServerTickEvents.END_SERVER_TICK.register(ConfigEvents::tick);
        ServerTickEvents.END_SERVER_TICK.register(OreVeins::tick);
        ServerChunkEvents.CHUNK_LOAD.register(OreVeins::onChunkLoad);
        ServerLifecycleEvents.SERVER_STOPPING.register(OreVeins::revertAll);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Oad1Import.onJoin(handler.getPlayer()));
        EntityElytraEvents.CUSTOM.register((entity, tickElytra) -> {
            ItemStack chestplate = entity.getItemBySlot(EquipmentSlot.CHEST);
            if (!Skyborne.canGlide(chestplate)) {
                return false;
            }
            if (tickElytra) {
                Skyborne.flightTick(chestplate, entity, entity.getFallFlyingTicks());
            }
            return true;
        });
        Oad2Common.init();
    }
}

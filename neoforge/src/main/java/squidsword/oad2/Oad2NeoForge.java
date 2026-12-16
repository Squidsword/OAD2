package squidsword.oad2;

import squidsword.oad2.network.VersionCheck;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import squidsword.oad2.bonus.Oad2Bonuses;
import squidsword.oad2.registry.Oad2BlockEntities;
import squidsword.oad2.registry.Oad2Blocks;
import squidsword.oad2.research.ResearchCommands;
import squidsword.oad2.research.ResearchDamage;
import squidsword.oad2.research.SignatureCollection;
import squidsword.oad2.research.ResearchMining;
import squidsword.oad2.veins.OreVeins;
import squidsword.oad2.registry.Oad2Components;
import squidsword.oad2.registry.Oad2CreativeTabs;
import squidsword.oad2.platform.NeoForgePlatformHelper;
import squidsword.oad2.registry.Oad2Items;
import squidsword.oad2.registry.Oad2GameRules;
import squidsword.oad2.registry.Oad2Menus;
import squidsword.oad2.tooltip.Oad2Tooltips;

@Mod(Constants.MOD_ID)
public class Oad2NeoForge {

    public Oad2NeoForge(IEventBus eventBus) {
        eventBus.addListener(RegisterEvent.class, event -> {
            event.register(Registries.DATA_COMPONENT_TYPE, helper -> Oad2Components.register(helper::register));
            event.register(Registries.BLOCK, helper -> Oad2Blocks.register(helper::register));
            event.register(Registries.BLOCK_ENTITY_TYPE, helper -> Oad2BlockEntities.register(helper::register));
            event.register(Registries.ITEM, helper -> Oad2Items.register(helper::register));
            event.register(Registries.MENU, helper -> Oad2Menus.register(helper::register));
            event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, helper -> {
                helper.register(Constants.id("research"), NeoForgePlatformHelper.RESEARCH);
                helper.register(Constants.id("placed_ores"), NeoForgePlatformHelper.PLACED_ORES);
                helper.register(Constants.id("everlit_torches"), NeoForgePlatformHelper.EVERLIT_TORCHES);
                helper.register(Constants.id("hydrated_soil"), NeoForgePlatformHelper.HYDRATED_SOIL);
                helper.register(Constants.id("soil"), NeoForgePlatformHelper.SOIL);
                helper.register(Constants.id("air_discarded"), NeoForgePlatformHelper.AIR_DISCARDED);
            });
            event.register(Registries.CREATIVE_MODE_TAB, helper -> Oad2CreativeTabs.register(helper::register));
        });
        Oad2GameRules.register();
        Oad1Import.registerAliases(BuiltInRegistries.ITEM::addAlias, BuiltInRegistries.BLOCK::addAlias);
        NeoForge.EVENT_BUS.addListener(LivingEquipmentChangeEvent.class, event -> Oad2Bonuses.onEquipmentChange(event.getEntity(), event.getSlot(), event.getTo()));
        // NeoForge discards getDamageAfterMagicAbsorb's result. Pre sees the same post-armor, pre-absorption damage.
        NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Pre.class, event -> event.setNewDamage(ResearchDamage.reduce(event.getEntity(), SignatureCollection.damage(event.getSource(), event.getNewDamage()))));
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, event -> Oad2Tooltips.modify(event.getItemStack(), event.getToolTip(), event.getEntity()));
        NeoForge.EVENT_BUS.addListener(RegisterCommandsEvent.class, event -> ResearchCommands.register(event.getDispatcher()));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, BlockEvent.BreakEvent.class, event -> {
            if (!event.isCanceled()) {
                ResearchMining.onBlockBroken((Level) event.getLevel(), event.getPlayer(), event.getPos(), event.getState());
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, event -> OreVeins.tick(event.getServer()));
        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, event -> {
            if (event.getLevel() instanceof ServerLevel level && event.getChunk() instanceof LevelChunk chunk) {
                OreVeins.onChunkLoad(level, chunk);
            }
        });
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> Oad1Import.onJoin(event.getEntity()));
        // Optional, so NeoForge lets mismatched clients through to the check below instead of refusing them with its own message.
        eventBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").optional().configurationToClient(VersionCheck.TYPE, VersionCheck.CODEC, (payload, context) -> {
        }));
        eventBus.addListener(RegisterConfigurationTasksEvent.class, event -> {
            if (!event.getListener().hasChannel(VersionCheck.TYPE)) {
                event.getListener().disconnect(VersionCheck.outdated());
            }
        });
        NeoForge.EVENT_BUS.addListener(ServerStoppingEvent.class, event -> OreVeins.revertAll(event.getServer()));
        Oad2Common.init();
    }
}

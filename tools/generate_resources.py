import json, os, re, sys
root = sys.argv[1] + "/common/src/main/resources"
manifest = os.path.join(sys.argv[1], "tools/generated_resources.txt")
written = set()
tiers = ["pink_sapphire", "black_opal", "mythril", "aetherite", "empyrium", "eternium"]
tools = ["sword", "shovel", "pickaxe", "axe", "hoe", "spear"]
armor = ["helmet", "chestplate", "leggings", "boots"]
armor_tag = {"helmet": "head_armor", "chestplate": "chest_armor", "leggings": "leg_armor", "boots": "foot_armor"}
def write(path, text):
    p = os.path.join(root, path); os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w").write(text); written.add(path)
def w(path, data): write(path, json.dumps(data, indent=2) + "\n")
def title(s): return " ".join(x.capitalize() for x in s.split("_"))
def item_model(name, model): w(f"assets/oad2/items/{name}.json", {"model": {"type": "minecraft:model", "model": model}})
lang = {
    "itemGroup.oad2": "OAD2",
    "tooltip.oad2.requires": "Requires ",
        "tooltip.oad2.applies_to": "Applies to",
    "tooltip.oad2.applies_to.future": "...and all future tiers",
    "tooltip.oad2.tier.gem": "Tier %s",
    "tooltip.oad2.tier.ore": "Tier %s",
    "tooltip.oad2.tier.block": "Tier %s",
    "tooltip.oad2.tier.armor": "Tier %s",
    "tooltip.oad2.tier.tool": "Tier %s",
    "tooltip.oad2.tier.upgrade": "Tier %s",
    "tooltip.oad2.netherite_infused": "Netherite Infused",
    "tooltip.oad2.winged": "Winged",
    "tooltip.oad2.salvage": "Salvaging %s experience",
    "tooltip.oad2.upgrades": "Upgrades %s gear at a Smithing Table",
    "block.oad2.research_table": "Research Table",
    "container.oad2.research_table": "Research Table",
    "commands.oad2.research.locked": "You'll need a netherite pickaxe first.",
    "key.category.oad2.main": "OAD2",
    "key.oad2.research": "Open Research Table",
    "research.oad2.mastered": "Mastered",
    "research.oad2.discover": "Discover",
    "research.oad2.overview": "Discover",
    "research.oad2.undiscovered": "Undiscovered",
    "research.oad2.discovery.spawn_chance": "Spawn Chance",
    "research.oad2.discovery.vein_size": "Vein Size",
    "research.oad2.discovery.rarer": "%s× rarer than %s",
    "research.oad2.discovery.blocks": "%s–%s blocks",
    "research.oad2.discovery.mined": "Mined: %s %s",
    "research.oad2.discovery.next_at": " · Next at %s",
    "research.oad2.discovery.maxed": " MAX",
    "research.oad2.max": "MAX",
    "research.oad2.requires_gear": "Requires %s %s",
    "research.oad2.requires_untiered_gear": "Requires a %s",
    "research.oad2.gear.weapons": "Sword, Axe or Spear",
    "research.oad2.gear.arsenal": "Sword, Axe, Spear or Bow",
    "research.oad2.gear.spear": "Spear",
    "research.oad2.gear.bow": "Bow",
    "research.oad2.gear.ranged": "Bow or Crossbow",
    "research.oad2.gear.pickaxe": "Pickaxe",
    "research.oad2.gear.pickaxe_carried": "Pickaxe",
    "research.oad2.gear.digging": "Pickaxe, Axe or Shovel",
    "research.oad2.gear.gathering": "Pickaxe or Axe",
    "research.oad2.gear.pickaxe_or_shovel": "Pickaxe or Shovel",
    "research.oad2.gear.hoe": "Hoe",
    "research.oad2.gear.armor": "Armor",
    "research.oad2.gear.helmet": "Helmet",
    "research.oad2.gear.chestplate": "Chestplate",
    "research.oad2.gear.leggings": "Leggings",
    "research.oad2.gear.boots": "Boots",
    "research.oad2.progress": "%s / %s",
    "research.oad2.master_first": "Master %s to discover this ore",
    "research.oad2.unlock_ore": "Discover this ore in the §eDiscover§r tab",
    "commands.oad2.research.reset": "Reset research for %s player(s)",
    "commands.oad2.config.reloaded": "Reloaded the OAD2 config. Gear stats change when the server restarts.",
    "commands.oad2.config.invalid": "The OAD2 config file isn't valid TOML, so nothing changed.",
    "research.oad2.mastered_info": "You've mastered everything %s has to offer.",
    "research.oad2.review": "Review Research",
    "research.oad2.back_to_lore": "Back to Lore",
    "research.oad2.singularity": "The Singularity",
    "research.oad2.singularity.description": "All that falls in may never come back.",
    "research.oad2.singularity.global": "Research bonuses: +%s%%",
    "research.oad2.singularity.row": "Consumed: %s · +%s%%",
    "research.oad2.singularity.hold": "Hold to consume",
    "research.oad2.stats": "Stats",
    "research.oad2.stats.none": "None",
    "research.oad2.stats.defense": "Total Defense",
    "research.oad2.stats.collection": "Signature Collection %s / %s",
    "research.oad2.collection.count": "%s / %s",
    "research.oad2.collection.collected": "You've collected %s Signature Perks!",
    "research.oad2.collection.collected.one": "You've collected %s Signature Perk!",
    "research.oad2.collection.granting": "Granting",
    "research.oad2.collection.final": "Final multipliers apply to the total, after every other multiplier",
    "research.oad2.collection.gain": "+%s Damage · XP · Growth · Loot · Ore",
    "research.oad2.collection.damage": "Final Damage Boost",
    "research.oad2.collection.experience": "Final Experience",
    "research.oad2.collection.growth": "Final Growth Speed",
    "research.oad2.collection.mob_loot": "Final Mob Loot",
    "research.oad2.collection.ore_drops": "Final Ore Drops",
    "research.oad2.stats.blocks_up_to": "blocks up to %s",
    "research.oad2.stats.blocks": "blocks %s",
    "research.oad2.stats.per_armor": "%s damage per armor lost",
    "research.oad2.stats.base": "Base",
    "research.oad2.stats.toughness_quarter": "Toughness ÷ 4",
    "research.oad2.stats.hit": "Hit",
    "research.oad2.stats.example": "%s damage →",
    "research.oad2.stats.taken": "%s taken",
    "research.oad2.stats.resisted": "%s resisted",
    "research.oad2.undiscovered_ore": "Discover %s at a Research Table to mine it",
    "research.oad2.keep_mining": "Keep mining %s to boost %s spawn rate.",
    "research.oad2.quickstart": "Quickstart Guide",
    "research.oad2.quickstart.getting_started": "Getting Started",
    "research.oad2.quickstart.getting_started.1": "By forging a %1$s Pickaxe, you've unlocked %2$s! You've been given a Research Table. Right click it to open the %2$s screen.",
    "research.oad2.quickstart.getting_started.2": "In case you lose it, here's how to craft one:",
    "research.oad2.quickstart.getting_started.3": "You can also type /research or press %s if you'd rather not craft one.",
    "research.oad2.quickstart.current_ore": "current ore",
    "research.oad2.quickstart.previous_ore": "previous ore",
    "research.oad2.quickstart.next_ore": "next one",
    "research.oad2.quickstart.previous_tier": "previous tier",
    "research.oad2.quickstart.ore_itself": "the ore itself",
    "research.oad2.quickstart.discovering_ores": "Discovering Ores",
    "research.oad2.quickstart.discovering_ores.1": "You'll need to discover new ores before you can find them. Once you master your %1$s, unlock the %3$s in the §eDiscover§r tab. It costs about §b%2$s§r of your %1$s.",
    "research.oad2.quickstart.finding_ores": "Finding Ores",
    "research.oad2.quickstart.finding_ores.1": "Mining your %s makes the %s more common. Its veins grow bigger too. You might even find ores in old mines that you couldn't see before.",
    "research.oad2.quickstart.finding_ores.2": "You'll need a pickaxe from the %s to mine them.",
    "research.oad2.quickstart.upgrading_gear": "Upgrading Gear",
    "research.oad2.quickstart.upgrading_gear.1": "You'll need an upgrade template to upgrade your gear. You can craft two like this:",
    "research.oad2.quickstart.upgrading_gear.note": "Each tier's upgrade is crafted from the one before it. You might want to save one for the next tier.",
    "research.oad2.quickstart.upgrading_gear.3": "Combine it with your gear and a gem at a §eSmithing Table§r.",
    "research.oad2.quickstart.upgrading_gear.4": "%s gear inherits %s's properties. Don't worry about dropping these in lava!",
    "research.oad2.quickstart.research": "Research",
    "research.oad2.quickstart.research.1": "Each ore has its own research. Upgrades cost your %s, plus a few of %s.",
    "research.oad2.quickstart.research.2": "Most ores have %s. Keeping the right gear in your inventory is often all you need to apply them.",
    "research.oad2.quickstart.research.3": "Master an ore to reveal its lore and move on to the %s.",
    "research.oad2.quickstart.singularity": "The Singularity",
    "research.oad2.quickstart.singularity.1": "Feed your gems to the §dSingularity§r. Each one adds a §apermanent bonus§r to your Workmanship, Resilience and Gathering research.",
    "research.oad2.quickstart.singularity.2": "Each ore has diminishing returns. Spread your offerings across your ores for the best effect.",
    "research.oad2.quickstart.singularity.note": "Signature Perks and Final Damage Reduction aren't boosted.",
    "research.oad2.quickstart.stats": "The Stats Tab",
    "research.oad2.quickstart.stats.1": "The §eStats§r tab sums up what your gear does. Hover over a line to see where it comes from.",
    "research.oad2.tutorial.next": "Next",
    "research.oad2.tutorial.done": "Done",
    "research.oad2.tutorial.back": "Back",
    "research.oad2.tutorial.welcome": "You've unlocked %1$s! %1$s is a mining progression mod that extends Minecraft beyond §bdiamonds§r. Many tiers of ore await you, each one stronger than the last.",
    "research.oad2.tutorial.imported": "Your progress has been imported from OAD1! You're close to unlocking the next ore.",
    "research.oad2.tutorial.discover": "With a few spare §bdiamonds§r, you can discover the next ore in the §eDiscover§r tab.",
    "research.oad2.tutorial.hotkey": "You've unlocked the §e%1$s§r hotkey. Tap §e%1$s§r to open the Research Table from anywhere on the map.",
    "research.oad2.tutorial.quickstart": "Need a hand? The §eQuickstart Guide§r covers the basics. Open it anytime from the §e?§r up here.",
    "research.oad2.tutorial.mastered": "Your mastery of %s has revealed stronger possibilities. You're ready to unlock the next ore. Navigate back to the §eDiscover§r tab.",
    "research.oad2.tutorial.singularity": "You've unlocked the §dSingularity§r! You can feed it the rest of your %s to build a §apermanent multiplier§r to your Workmanship, Resilience and Gathering research. The Singularity has diminishing returns per ore. To get the best effect, balance your offerings across all your unlocked ores.",
    "research.oad2.tutorial.singularity.note": "Signature Perks and Final Damage Reduction do not benefit from the Singularity.",
    "research.oad2.tutorial.discovered": "You've unlocked %1$s! Let's take a look at the %1$s tab.",
    "research.oad2.tutorial.discovered.pickaxe": "To mine %s, you'll need a %s or better.",
    "research.oad2.tutorial.upgrade": "To upgrade your %4$s gear, craft a %1$s from a %5$s and 7 %2$s. Combine it with your gear and a %3$s at a §eSmithing Table§r.",
    "research.oad2.tutorial.upgrade.note": "Each craft makes two. Upgrades are used up at the Smithing Table, and the next tier's are crafted from these, so save one!",
    "research.oad2.tutorial.discovered.veins": "Right now, they're much rarer than %s. As you mine more and more natural %s, your expertise in mining will allow you to find §alarger and more plentiful veins§r.",
    "research.oad2.tutorial.discovered.head_start": "You've mined §a%1$s %2$s§r. %3$s now starts §a%4$s× rarer§r than %5$s, instead of %6$s×. Keep mining natural %5$s to bring this down even further, and to find §alarger and more plentiful veins§r!",
    "research.oad2.lore.pink_sapphire": "You scour your notes. None of your textbooks mention it. What is this pink crystal? By now, you've found dozens of them. Deeper down, your torchlight illuminates a stone. Some of the light doesn't come back.",
    "research.oad2.lore.black_opal": "Black Opal swallows your torchlight. Tilt it, and strange colors flicker inside. You've stopped trusting your eyes. Then your pickaxe rings off something, and a pale steel green glints back at you.",
    "research.oad2.lore.mythril": "Mythril is lighter than iron and harder than anything you've smelted. It rings like a bell when you strike it. The air in your tunnels feels thin. A sky-blue shard drifts up from the rubble.",
    "research.oad2.lore.aetherite": "With Aetherite, you've conquered the sky. What could be next? Your notes are full of crossed-out guesses. Near the lava, the stone grows warm under your palm. A seam of molten gold keeps glowing.",
    "research.oad2.lore.empyrium": "Empyrium never cools. Each gem holds a patient fire. Far beneath the flames, something pale and pink shimmers. It seems as old as the universe.",
    "research.oad2.lore.eternium": "Eternium does not age. Your oldest tools crumble beside it. Every color you've chased lives inside this one stone. Your notes end here. You've reached eternity.",
    "research.oad2.lore.diamond": "Do you recall your delight when you found your first diamond? Today, you have more than you can count. You've finally completed your mining journey. Still, you yearn for the mines. You notice a pink shimmer.",
    "research.oad2.upgrade.combat": "Combat",
    "research.oad2.upgrade.excavation": "Excavation",
    "research.oad2.upgrade.damage_reduction": "Final Damage Reduction",
    "research.oad2.upgrade.toughness": "Toughness",
    "research.oad2.upgrade.unshaken": "Unshaken",
    "research.oad2.upgrade.kinship": "Kinship",
    "research.oad2.description.kinship": "Befriend animals on your first try\nYou can no longer hurt your pets",
    "research.oad2.upgrade.symbiosis": "Symbiosis",
    "tooltip.oad2.symbiosis_active": "Symbiotically Linked",
    "tooltip.oad2.symbiosis_seeking": "Seeking a Symbiont",
    "research.oad2.description.symbiosis": "Your best Mythril or better pickaxe and shovel inherit each other's properties",
    "research.oad2.details.symbiosis": "Hold either one to link them\nPickaxe blocks mine exactly like the linked pickaxe\nShovel blocks mine exactly like the linked shovel\nThe linked tool takes the durability",
    "research.oad2.upgrade.deepdelve": "Deepdelve",
    "research.oad2.description.deepdelve": "Deepslate mines as fast as stone\nObsidian mines twice as fast",
    "research.oad2.description.deepdelve.tuned": "Deepslate and obsidian mine %sx as fast",
    "research.oad2.teaser.deepdelve": "Mine deepslate as fast as stone",
    "research.oad2.teaser.quickfire": "Smelt 40% faster",
    "research.oad2.teaser.quickfire.tuned": "Smelt %s faster",
    "research.oad2.teaser.symbiosis": "Link your pickaxe and shovel",
    "research.oad2.teaser.kinship": "Tame animals on your first try",
    "research.oad2.teaser.skyborne": "Fuse an Elytra into your chestplate",
    "research.oad2.teaser.worldbreaker": "Slowly break bedrock",
    "research.oad2.teaser.limitless": "Anvil work no longer becomes Too Expensive",
    "research.oad2.upgrade.worldbreaker": "Worldbreaker",
    "research.oad2.description.worldbreaker": "You can slowly break bedrock",
    "gamerule.oad2.bedrock_breaking": "Worldbreaker mines bedrock",
    "gamerule.oad2.bedrock_drops": "Mined bedrock drops itself",
    "research.oad2.upgrade.molten_edge": "Molten Edge",
    "research.oad2.description.molten_edge": "Fire Aspect and Flame tick 40% faster",
    "research.oad2.description.molten_edge.tuned": "Fire Aspect and Flame tick %s faster",
    "research.oad2.upgrade.second_wind": "Second Wind",
    "research.oad2.description.second_wind": "Lunging no longer consumes hunger",
    "research.oad2.upgrade.everlit": "Everlit",
    "research.oad2.description.everlit": "Torches gain Infinity",
    "research.oad2.details.everlit": "Torchbearer can now work without torches",
    "research.oad2.upgrade.molten_stride": "Molten Stride",
    "research.oad2.description.molten_stride": "Depth Strider also works in lava",
    "research.oad2.upgrade.voidstep": "Voidstep",
    "research.oad2.description.voidstep": "Ender pearls no longer hurt you when you land",
    "research.oad2.upgrade.foresight": "Foresight",
    "research.oad2.description.foresight": "Enchanting tables reveal one more enchantment",
    "research.oad2.upgrade.limitless": "Limitless",
    "research.oad2.description.limitless": "Anvil work is no longer limited to 40 levels",
    "research.oad2.upgrade.undying": "Undying",
    "research.oad2.description.undying": "Totems of Undying have a 40% chance not to be consumed",
    "research.oad2.description.undying.tuned": "Totems of Undying have a %s chance not to be consumed",
    "research.oad2.upgrade.prismatic_mending": "Prismatic Mending",
    "research.oad2.description.prismatic_mending": "Mending repairs twice as much per experience orb",
    "research.oad2.description.prismatic_mending.tuned": "Mending repairs %sx as much per experience orb",
    "research.oad2.upgrade.torchbearer": "Torchbearer",
    "research.oad2.description.torchbearer": "Middle-click with a pickaxe to place a torch from your inventory",
    "research.oad2.upgrade.quickfire": "Quickfire",
    "research.oad2.description.quickfire": "Items you put in furnaces smelt 40% faster",
    "research.oad2.description.quickfire.tuned": "Items you put in furnaces smelt %s faster",
    "research.oad2.upgrade.bowyer": "Bowyer",
    "research.oad2.description.bowyer": "Repair bows and crossbows with string at an anvil",
    "research.oad2.upgrade.blacksmith": "Blacksmith",
    "research.oad2.description.blacksmith": "Repairing items in an anvil no longer raises their future cost",
    "research.oad2.details.blacksmith": "Works when combining two of the same item too",
    "research.oad2.upgrade.everburn": "Everburn",
    "research.oad2.description.everburn": "Fuel you put in furnaces lasts 40% longer",
    "research.oad2.description.everburn.tuned": "Fuel you put in furnaces lasts %s longer",
    "research.oad2.upgrade.molten_crown": "Molten Crown",
    "research.oad2.description.molten_crown": "See clearly in lava\nFalling blocks break on your head",
    "research.oad2.upgrade.soft_landing": "Soft Landing",
    "research.oad2.description.soft_landing": "You and your mounts no longer trample farmland",
    "research.oad2.upgrade.skyborne": "Skyborne",
    "research.oad2.description.skyborne": "Combine an Elytra into your chestplate at an anvil",
    "research.oad2.upgrade.burrower": "Burrower",
    "research.oad2.description.burrower": "Crawl twice as fast",
    "research.oad2.description.burrower.tuned": "Crawl %sx as fast",
    "research.oad2.upgrade.herder": "Herder",
    "research.oad2.description.herder": "Lure animals from thrice as far",
    "research.oad2.description.herder.tuned": "Lure animals from %sx as far",
    "research.oad2.upgrade.molten_core": "Molten Core",
    "research.oad2.description.molten_core": "You can keep sprinting until you're down to one drumstick",
    "research.oad2.description.molten_core.tuned": "You can keep sprinting until you're down to %s drumsticks",
    "research.oad2.upgrade.gourmand": "Gourmand",
    "research.oad2.description.gourmand": "You eat and drink 40% faster",
    "research.oad2.description.gourmand.tuned": "You eat and drink %s faster",
    "research.oad2.upgrade.ravenous": "Ravenous",
    "research.oad2.description.ravenous": "Eat and drink on the move",
    "research.oad2.upgrade.salvage": "Salvage",
    "research.oad2.description.salvage": "Grindstones recover 60% of spent experience",
    "research.oad2.description.salvage.tuned": "Grindstones recover %s of spent experience",
    "research.oad2.upgrade.weightless": "Weightless",
    "research.oad2.description.weightless": "Remove airborne mining penalty",
    "research.oad2.upgrade.sleepless": "Sleepless",
    "research.oad2.description.sleepless": "Phantoms no longer target you",
    "research.oad2.upgrade.barbed": "Barbed",
    "research.oad2.description.barbed": "Thorns no longer consumes durability\nThorns deals double damage",
    "research.oad2.description.barbed.tuned": "Thorns no longer consumes durability\nThorns deals %sx damage",
    "research.oad2.upgrade.wellspring": "Wellspring",
    "research.oad2.description.wellspring": "Farmland you till stays hydrated",
    "research.oad2.upgrade.everstride": "Everstride",
    "research.oad2.description.everstride": "You step up full blocks without jumping",
    "research.oad2.description.everstride.tuned": "You step up %s blocks without jumping",
    "research.oad2.upgrade.siphon": "Siphon",
    "research.oad2.description.siphon": "Double experience pickup range\nGain 20% more experience",
    "research.oad2.description.siphon.tuned": "%sx experience pickup range\nGain %s more experience",
    "research.oad2.upgrade.skyward": "Skyward",
    "research.oad2.description.skyward": "Fireworks have a 40% chance not to be consumed",
    "research.oad2.description.skyward.tuned": "Fireworks have a %s chance not to be consumed",
    "research.oad2.upgrade.fletcher": "Fletcher",
    "research.oad2.description.fletcher": "Crossbows can have Infinity\nInfinity works on any arrow type",
    "research.oad2.details.fletcher": "Combine a Crossbow with an Infinity Book at an Anvil",
    "research.oad2.upgrade.marksman": "Marksman",
    "research.oad2.description.marksman": "Bows and crossbows draw 40% faster",
    "research.oad2.description.marksman.tuned": "Bows and crossbows draw %s faster",
    "research.oad2.upgrade.everdraw": "Everdraw",
    "research.oad2.description.everdraw": "Infinity and Mending can now combine",
    "research.oad2.details.everdraw": "Combine at an Anvil, like an Infinity Bow with a Mending Book",
    "research.oad2.description.unshaken": "All damage over time effects no longer impair movement",
    "research.oad2.upgrade.crop_harvest": "Harvest",
    "research.oad2.upgrade.bonus_ore": "Yield",
    "research.oad2.details.bonus_ore": "A percent of the drops, after Fortune",
    "research.oad2.effect.combat_damage": "Weapon Damage",
    "research.oad2.effect.combat_reach": "Attack Reach",
    "research.oad2.effect.excavation_efficiency": "Efficiency",
    "research.oad2.effect.excavation_reach": "Block Reach",
    "research.oad2.effect.damage_reduction": "Per Piece",
    "tooltip.oad2.effect.damage_reduction": "Final Damage Reduction",
    "research.oad2.effect.toughness": "Per Piece",
    "research.oad2.effect.crop_growth": "Growth Speed",
    "research.oad2.effect.experience": "Experience",
    "research.oad2.effect.bonus_ore": "Bonus Drops",
    "research.oad2.upgrade.pacify": "Pacify",
    "research.oad2.description.pacify": "Nearby creepers don't break blocks",
    "research.oad2.upgrade.plunder": "Plunder",
    "research.oad2.description.plunder": "Unlock Looting IV",
    "research.oad2.description.plunder.tuned": "Unlock Looting %s",
    "research.oad2.details.plunder": "Combine two Looting III Swords or Books at an Anvil",
    "research.oad2.upgrade.prune": "Prune",
    "research.oad2.description.prune": "Your axe works as shears",
    "research.oad2.details.prune": "Sneak to collect leaves, grass and cobwebs as blocks",
    "research.oad2.upgrade.prospector": "Prospector",
    "research.oad2.description.prospector": "Unlock Fortune IV",
    "research.oad2.description.prospector.tuned": "Unlock Fortune %s",
    "research.oad2.details.salvage": "Counts experience spent at Enchanting Tables and Anvils\nFound gear not affected",
    "research.oad2.details.prospector": "Combine two Fortune III Pickaxes or Books at an Anvil",
    "research.oad2.details.unshaken": "Covers burning, poison, wither, drowning, starvation, and more",
    "research.oad2.details.excavation": "Block Reach works as long as the tool's somewhere in your inventory",
    "research.oad2.details.damage_reduction": "Stacks additively\nNot affected by the Singularity",
    "research.oad2.guide.open": "Click for info",
    "research.oad2.guide.close": "Close",
    "research.oad2.guide.spawn_chance.title": "How does ore generation work?",
    "research.oad2.guide.spawn_chance.body": "There are invisible ores around the map. Each one rolls a value between §b0§r and §b1§r. If your §achance§r is higher than the roll, the ores spawn!\n\nAs your §achance§r grows, you might even find ores in old mines that you couldn't see before.\n\nIn multiplayer, ores use the best §achance§r of any player nearby. Anyone can mine them, though you'll still need a pickaxe from the previous tier.",
    "research.oad2.details.crop_harvest": "Farmland you till remembers this value\nCrops on it grow faster permanently\nBoosts all experience while in your inventory",
    "research.oad2.details.siphon": "Stacks multiplicatively with Harvest's experience bonus",
    "research.oad2.section.discovery": "Discovery",
    "research.oad2.section.signature": "Signature Perks",
    "research.oad2.section.workmanship": "Workmanship",
    "research.oad2.section.resilience": "Resilience",
    "research.oad2.section.gathering": "Gathering",
    "advancements.oad2.research_table.title": "Could There Be More?",
    "advancements.oad2.research_table.description": "Forge a netherite pickaxe, or use a Research Table",
    "advancements.oad2.pink_sapphire.title": "Shimmer",
    "advancements.oad2.pink_sapphire.description": "Find Pink Sapphire",
    "advancements.oad2.black_opal.title": "Voidborne",
    "advancements.oad2.black_opal.description": "Find Black Opal",
    "advancements.oad2.mythril.title": "Mythical",
    "advancements.oad2.mythril.description": "Find Mythril",
    "advancements.oad2.aetherite.title": "Skyward",
    "advancements.oad2.aetherite.description": "Find Aetherite",
    "advancements.oad2.empyrium.title": "Empyrean",
    "advancements.oad2.empyrium.description": "Find Empyrium",
    "advancements.oad2.eternium.title": "Eternity",
    "advancements.oad2.eternium.description": "Find Eternium",
    "advancements.oad2.retired.title": "Retired",
    "advancements.oad2.retired.description": "You no longer yearn for the mines",
    "smithing_template.oad2.upgrade.applies_to": "%s Equipment",
    "smithing_template.oad2.upgrade.base_slot_description": "Add %s armor or tool",
    "smithing_template.oad2.upgrade.additions_slot_description": "Add %s",
    "smithing_template.oad2.upgrade.netherite": "Netherite",
}
ores_all = []
blocks_all = [f"{t}_block" for t in tiers]
for i, t in enumerate(tiers):
    ores = [f"{t}_ore", f"deepslate_{t}_ore"]
    ores_all += ores
    for o in ores:
        w(f"assets/oad2/blockstates/{o}.json", {"variants": {"": {"model": f"oad2:block/{o}"}}})
        w(f"assets/oad2/models/block/{o}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"oad2:block/{o}"}})
        item_model(o, f"oad2:block/{o}")
        lang[f"block.oad2.{o}"] = title(o)
        w(f"data/oad2/loot_table/blocks/{o}.json", {"type": "minecraft:block", "pools": [{"entries": [{"type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "condition": "minecraft:tool/can_silk_touch", "name": f"oad2:{o}"},
            {"type": "minecraft:item", "modifier": [{"type": "minecraft:apply_bonus", "enchantment": "minecraft:fortune", "formula": "minecraft:ore_drops"}, {"type": "minecraft:explosion_decay"}], "name": f"oad2:{t}"}]}], "rolls": 1}],
            "random_sequence": f"oad2:blocks/{o}"})
    b = f"{t}_block"
    w(f"assets/oad2/blockstates/{b}.json", {"variants": {"": {"model": f"oad2:block/{b}"}}})
    w(f"assets/oad2/models/block/{b}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"oad2:block/{b}"}})
    item_model(b, f"oad2:block/{b}")
    lang[f"block.oad2.{b}"] = title(b)
    w(f"data/oad2/loot_table/blocks/{b}.json", {"type": "minecraft:block", "pools": [{"bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
        "entries": [{"type": "minecraft:item", "name": f"oad2:{b}"}], "rolls": 1.0}], "random_sequence": f"oad2:blocks/{b}"})
    w(f"data/oad2/recipe/{b}.json", {"type": "minecraft:crafting_shaped", "category": "building", "key": {"#": f"oad2:{t}"},
        "pattern": ["###", "###", "###"], "result": {"count": 1, "id": f"oad2:{b}"}})
    w(f"data/oad2/recipe/{t}_from_{b}.json", {"type": "minecraft:crafting_shapeless", "category": "misc", "group": t,
        "ingredients": [f"oad2:{b}"], "result": {"count": 9, "id": f"oad2:{t}"}})
    for n in [t] + [f"{t}_{a}" for a in armor]:
        w(f"assets/oad2/models/item/{n}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"oad2:item/{n}"}})
        item_model(n, f"oad2:item/{n}")
        lang[f"item.oad2.{n}"] = title(n)
    prev = tiers[i - 1] if i else None
    template = f"oad2:{t}_upgrade_smithing_template"
    for n, parent in [(f"{t}_upgrade_smithing_template", "minecraft:item/generated")] + [(f"{t}_{tool}", "minecraft:item/handheld") for tool in tools if tool != "spear"]:
        w(f"assets/oad2/models/item/{n}.json", {"parent": parent, "textures": {"layer0": f"oad2:item/{n}"}})
        item_model(n, f"oad2:item/{n}")
        lang[f"item.oad2.{n}"] = title(n)
    spear = f"{t}_spear"
    w(f"assets/oad2/models/item/{spear}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"oad2:item/{spear}"}})
    w(f"assets/oad2/models/item/{spear}_in_hand.json", {"parent": "minecraft:item/spear_in_hand", "textures": {"layer0": f"oad2:item/{spear}_in_hand"}})
    w(f"assets/oad2/items/{spear}.json", {"model": {"type": "minecraft:select", "property": "minecraft:display_context",
        "cases": [{"when": ["gui", "ground", "fixed", "on_shelf"], "model": {"type": "minecraft:model", "model": f"oad2:item/{spear}"}}],
        "fallback": {"type": "minecraft:model", "model": f"oad2:item/{spear}_in_hand"}}, "swap_animation_scale": 1.95})
    lang[f"item.oad2.{spear}"] = title(spear)
    lang[f"item.oad2.{t}_upgrade_smithing_template"] = f"{title(t)} Upgrade"
    w(f"data/oad2/tags/item/{t}_tool_materials.json", {"values": [f"oad2:{t}"]})
    w(f"data/oad2/tags/block/incorrect_for_{t}_tool.json", {"values": [f"#oad2:needs_{x}_tool" for x in tiers[i + 1:-1]]})
    base = f"oad2:{prev}_upgrade_smithing_template" if prev else "minecraft:netherite_upgrade_smithing_template"
    w(f"data/oad2/recipe/{t}_upgrade_smithing_template.json", {"type": "minecraft:crafting_shaped", "category": "misc",
        "key": {"#": f"#oad2:{t}_tool_materials", "C": "minecraft:cobbled_deepslate", "S": base},
        "pattern": ["#S#", "#C#", "###"], "result": {"count": 2, "id": template}})
    for piece in tools + armor:
        w(f"data/oad2/recipe/{t}_{piece}_smithing.json", {"type": "minecraft:smithing_transform", "template": template,
            "base": f"oad2:{prev}_{piece}" if prev else f"minecraft:netherite_{piece}", "addition": f"#oad2:{t}_tool_materials", "result": {"id": f"oad2:{t}_{piece}"}})
    w(f"assets/oad2/equipment/{t}.json", {"layers": {"humanoid": [{"texture": f"oad2:{t}"}], "humanoid_leggings": [{"texture": f"oad2:{t}"}]}})
    if i >= tiers.index("aetherite"):
        w(f"assets/oad2/equipment/{t}_winged.json", {"layers": {"humanoid": [{"texture": f"oad2:{t}"}],
            "wings": [{"texture": "minecraft:elytra", "use_player_texture": True}]}})
    w(f"data/oad2/tags/item/repairs_{t}_armor.json", {"values": [f"oad2:{t}"]})
    if i + 1 < len(tiers):
        n = tiers[i + 1]
        w(f"data/oad2/tags/block/needs_{t}_tool.json", {"values": [f"oad2:{n}_ore", f"oad2:deepslate_{n}_ore"]})
w("data/minecraft/tags/block/mineable/pickaxe.json", {"values": [f"oad2:{o}" for o in ores_all + blocks_all]})
w("data/minecraft/tags/block/needs_iron_tool.json", {"values": [f"oad2:{b}" for b in blocks_all]})
w("data/minecraft/tags/block/beacon_base_blocks.json", {"values": [f"oad2:{b}" for b in blocks_all]})
w("data/minecraft/tags/item/beacon_payment_items.json", {"values": [f"oad2:{t}" for t in tiers]})
w("data/c/tags/block/storage_blocks.json", {"values": [f"oad2:{b}" for b in blocks_all]})
w("data/c/tags/item/storage_blocks.json", {"values": [f"oad2:{b}" for b in blocks_all]})
w("data/c/tags/block/ores.json", {"values": [f"oad2:{o}" for o in ores_all]})
w("data/c/tags/item/ores.json", {"values": [f"oad2:{o}" for o in ores_all]})
w("data/oad2/tags/block/needs_netherite_tool.json", {"values": [f"oad2:{tiers[0]}_ore", f"oad2:deepslate_{tiers[0]}_ore"]})
needs = [f"#oad2:needs_{t}_tool" for t in tiers[:-1]]
for v in ["wooden", "stone", "copper", "gold", "iron", "diamond", "netherite"]:
    w(f"data/minecraft/tags/block/incorrect_for_{v}_tool.json", {"values": needs if v == "netherite" else ["#oad2:needs_netherite_tool"] + needs})
for a, tag in armor_tag.items():
    w(f"data/minecraft/tags/item/{tag}.json", {"values": [f"oad2:{t}_{a}" for t in tiers]})
for tool in tools:
    w(f"data/minecraft/tags/item/{tool}s.json", {"values": [f"oad2:{t}_{tool}" for t in tiers]})
# Research table
w("assets/oad2/blockstates/research_table.json", {"variants": {"": {"model": "oad2:block/research_table"}}})
w("assets/oad2/models/block/research_table.json", {"parent": "minecraft:block/block", "textures": {
    "particle": "oad2:block/research_table_bottom", "bottom": "oad2:block/research_table_bottom",
    "top": "oad2:block/research_table_top", "side": "oad2:block/research_table_side"},
    "elements": [{"from": [0, 0, 0], "to": [16, 12, 16], "faces": {
        "down": {"uv": [0, 0, 16, 16], "texture": "#bottom", "cullface": "down"},
        "up": {"uv": [0, 0, 16, 16], "texture": "#top"},
        **{d: {"uv": [0, 4, 16, 16], "texture": "#side", "cullface": d} for d in ["north", "south", "west", "east"]}}}]})
w("assets/minecraft/atlases/blocks.json", {"sources": [{"type": "minecraft:single", "resource": "oad2:entity/research_table_book"}]})
item_model("research_table", "oad2:block/research_table")
w("data/oad2/loot_table/blocks/research_table.json", {"type": "minecraft:block", "pools": [{"condition": {"type": "minecraft:survives_explosion"},
    "entries": [{"type": "minecraft:item", "name": "oad2:research_table"}], "rolls": 1}], "random_sequence": "oad2:blocks/research_table"})
w("data/minecraft/tags/block/mineable/axe.json", {"values": ["oad2:research_table"]})
w("data/oad2/recipe/research_table.json", {"type": "minecraft:crafting_shaped", "category": "misc",
    "key": {"B": "minecraft:book", "D": "minecraft:diamond", "T": "minecraft:crafting_table", "S": "minecraft:cobbled_deepslate"},
    "pattern": ["BBB", "DTD", "SSS"], "result": {"id": "oad2:research_table"}})
w("data/oad2/advancement/research_table.json", {
    "parent": "minecraft:story/shiny_gear",
    "criteria": {"mastered_gear": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": "minecraft:netherite_pickaxe"}]}},
        "used_table": {"trigger": "minecraft:impossible"}},
    "requirements": [["mastered_gear", "used_table"]],
    "display": {"icon": {"id": "oad2:research_table"}, "frame": "goal",
        "title": {"translate": "advancements.oad2.research_table.title"},
        "description": {"translate": "advancements.oad2.research_table.description"}},
    "rewards": {"loot": ["oad2:advancement_reward/research_table"], "recipes": ["oad2:research_table"], "function": "oad2:research_table_unlocked"}})
for i, tier in enumerate(tiers):
    w(f"data/oad2/advancement/{tier}.json", {
        "parent": "oad2:research_table" if i == 0 else f"oad2:{tiers[i - 1]}",
        "criteria": {"found": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": f"oad2:{tier}"}]}}},
        "requirements": [["found"]],
        "display": {"icon": {"id": f"oad2:{tier}"}, "frame": "goal" if tier in ("empyrium", "eternium") else "task", "hidden": True,
            "title": {"translate": f"advancements.oad2.{tier}.title"},
            "description": {"translate": f"advancements.oad2.{tier}.description"}}})
w("data/oad2/advancement/retired.json", {
    "parent": "oad2:eternium",
    "criteria": {"maxed": {"trigger": "minecraft:impossible"}},
    "requirements": [["maxed"]],
    "display": {"icon": {"id": "oad2:research_table"}, "frame": "challenge", "hidden": True,
        "title": {"translate": "advancements.oad2.retired.title"},
        "description": {"translate": "advancements.oad2.retired.description"}}})
w("data/oad2/loot_table/advancement_reward/research_table.json", {"type": "minecraft:advancement_reward",
    "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "oad2:research_table"}]}]})
write("data/oad2/function/research_table_unlocked.mcfunction", 'tellraw @s ["",{"text":"[OAD2] ","color":"#FEAEF9"},{"translate":"chat.oad2.research_table_unlocked","color":"#C9B6E0","italic":true}]\n')
lang["chat.oad2.research_table_unlocked"] = "Your mining journey seems complete. Or is it? You've built a Research Table."
# Lore must fit 4 lines in the research pane (292px wide, Minecraft font widths).
NARROW = {"i": 2, "!": 2, ".": 2, ",": 2, "'": 2, ":": 2, ";": 2, "|": 2, "l": 3, "`": 3, "I": 4, "t": 4, " ": 4, "[": 4, "]": 4, "(": 5, ")": 5, "k": 5, "f": 5, "<": 5, ">": 5, '"': 5, "*": 5}
def wrapped_lines(text, limit=292):
    count, current = 1, 0
    for word in text.split(" "):
        word_width = sum(NARROW.get(c, 6) for c in word)
        if current and current + 4 + word_width > limit:
            count, current = count + 1, word_width
        else:
            current = word_width if not current else current + 4 + word_width
    return count
for key, text in lang.items():
    if key.startswith("research.oad2.lore.") and wrapped_lines(text) > 4:
        sys.exit(f"{key} wraps to {wrapped_lines(text)} lines; lore must fit in 4")
# Config screen labels. Keys are read from the spec, so a new setting gets a label for free; tooltips come from its comment.
config_src = open(os.path.join(sys.argv[1], "common/src/main/java/squidsword/oad2/config/Oad2Config.java")).read()
config_words = {"ticks": "(ticks)"}
for key in sorted(set(re.findall(r'(?:define|defineList)\(builder[^;]*?"([a-z][a-z_]*)"', config_src)) | set(re.findall(r'push\("([a-z_]+)"\)', config_src))):
    lang[f"oad2.configuration.{key}"] = " ".join(config_words.get(x, x.capitalize()) for x in key.split("_"))
upgrades_src = open(os.path.join(sys.argv[1], "common/src/main/java/squidsword/oad2/research/ResearchUpgrade.java")).read()
for effect in re.findall(r'new Effect\("([a-z_]+)"', upgrades_src):
    lang[f"oad2.configuration.{effect}_per_level"] = f"{title(effect)} per Level"
for t in tiers:
    lang[f"oad2.configuration.{t}"] = title(t)
for key in [k for k in lang if k.startswith("research.oad2.upgrade.")]:
    lang["oad2.configuration." + key.removeprefix("research.oad2.upgrade.")] = lang[key]
lang["oad2.configuration.title"] = "OAD2 Config"
w("assets/oad2/lang/en_us.json", lang)
# Delete files an earlier run wrote that this one didn't, so retired features leave no orphans.
if os.path.exists(manifest):
    for path in set(open(manifest).read().split()) - written:
        if os.path.exists(os.path.join(root, path)):
            os.remove(os.path.join(root, path))
open(manifest, "w").write("".join(p + "\n" for p in sorted(written)))

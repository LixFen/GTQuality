package com.plainston.gtquality.i18n;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import gregapi.util.ST;

public final class GT6HardcodedLocalizer {

    private static final String PREFIX = "gtquality.gt6fix.";
    private static final Pattern FORMAT_CODE = Pattern.compile("\u00a7.");
    private static final Map<String, String> EXACT = new HashMap<>();
    private static final List<Rule> RULES = new ArrayList<>();
    // Cache only rule selection. Translations may change on a resource reload.
    private static final Map<String, Integer> RULE_INDEX = Collections
        .synchronizedMap(new LinkedHashMap<String, Integer>(256, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(Map.Entry<String, Integer> eldest) {
                return size() > 512;
            }
        });
    private static final List<LiteralFragment> LITERAL_FRAGMENTS = new ArrayList<>();
    private static final List<PatternFragment> PATTERN_FRAGMENTS = new ArrayList<>();

    private static final class Rule {

        final Pattern pattern;
        final String key;

        Rule(Pattern pattern, String key) {
            this.pattern = pattern;
            this.key = key;
        }
    }

    private static final class LiteralFragment {

        final String text;
        final String key;
        final boolean suffixOnly;

        LiteralFragment(String text, String key, boolean suffixOnly) {
            this.text = text;
            this.key = key;
            this.suffixOnly = suffixOnly;
        }
    }

    private static final class PatternFragment {

        final Pattern pattern;
        final String key;

        PatternFragment(Pattern pattern, String key) {
            this.pattern = pattern;
            this.key = key;
        }
    }

    static {
        // Nuclear reactor rods
        exact("Used in Nuclear Reactor Core", "reactor.used");
        exact("Absorbs Neutrons and emits twice the Heat per Neutron to Coolant", "reactor.absorber.desc");
        exact("Empty Reactor Rod, transparent to Neutrons.", "reactor.empty");
        exact("Absorbs Neutrons to breed into an Enriched Rod", "reactor.breeder.absorb");
        exact("Emits half the Heat per Neutron on this Rod", "reactor.breeder.heat");
        exact("Can't breed with Neutrons from Moderated Fuel Rods", "reactor.breeder.moderated");
        exact("The Loss value gets subtracted from Neutrons entering this Rod", "reactor.breeder.loss_description");
        exact(
            "This applies to each side where Neutrons enter, not to the total of all sides",
            "reactor.breeder.side_rule");
        exact("Remaining Neutrons on this Rod get added to the breeding process", "reactor.breeder.remaining");
        regex("Turns into: (.+)", "reactor.breeder.turns_into");
        regex("Needed: (.+) Neutrons", "reactor.breeder.needed");
        regex("Loss: (.+) Neutrons", "reactor.breeder.loss");
        exact("This Rod is Depleted and will not output or accept any Neutrons", "reactor.depleted.desc");
        exact("Can be centrifuged to get valuable materials", "reactor.centrifuge");
        exact("Reflects neutrons back times the number of fuel rods touching when active", "reactor.moderator.reflect");
        exact("Touching Fuel Rods become moderated and moderate touching Fuel Rods", "reactor.moderator.touch");
        exact(
            "Moderated Fuel Rods can't be used for Breeding and only last a quarter as long",
            "reactor.moderator.moderated");
        exact("The Emission describes how many Neutrons are emitted to adjacent Rods", "reactor.nuclear.emission_desc");
        exact("The Self describes how many Neutrons naturally onto this Rod", "reactor.nuclear.self_desc");
        exact(
            "The Maximum describes how many Neutrons can be on this Rod while lasting the advertised duration",
            "reactor.nuclear.max_desc");
        exact(
            "A greater Factor means the Rod emits more extra Neutrons for the amount of Neutrons on it",
            "reactor.nuclear.factor_desc");
        exact("This Fuel is Moderated", "reactor.nuclear.moderated");
        regex("Remaining: (.+) Minutes", "reactor.nuclear.remaining");
        exact("When used with Distilled or Semiheavy Water:", "reactor.coolant.distilled");
        exact("When used with Heavy Water:", "reactor.coolant.heavy");
        exact("When used with Tritiated Water:", "reactor.coolant.tritiated");
        exact("When used with molten Tin:", "reactor.coolant.tin");
        exact("When used with molten Sodium:", "reactor.coolant.sodium");
        exact("When used with Industrial Coolant:", "reactor.coolant.industrial");
        exact("When used with Molten Lithium Chloride:", "reactor.coolant.lithium_chloride");
        exact("When used with Molten Thorium Salt:", "reactor.coolant.thorium_salt");
        exact("When used with Carbon Dioxide:", "reactor.coolant.carbon_dioxide");
        exact("When used with Helium:", "reactor.coolant.helium");
        regex("Emission: (.+) Neutrons/t", "reactor.nuclear.emission");
        regex("Self: (.+) Neutrons/t", "reactor.nuclear.self");
        regex("Maximum: (.+) Neutrons/t", "reactor.nuclear.max");
        regex("Factor: 1/(.+)", "reactor.nuclear.factor");
        exact("Fuel rods will be Moderated", "reactor.nuclear.fuel_moderated");
        exact("This Fuel is Critical", "reactor.nuclear.critical");
        exact("1/3 the Heat per Neutron", "reactor.nuclear.heat_third");
        exact("1/6 the Heat per Neutron", "reactor.nuclear.heat_sixth");
        regex("Breed from (.+)", "reactor.product.breed");
        exact("Reflects Neutrons back to their Source, boosting the Reaction", "reactor.reflector.desc");

        // NEI recipe GUI and recipe catalyst tooltips
        exact("Recipes", "nei.recipes");
        exact("Does not get consumed in the process", "catalyst.not_consumed");

        // Ore material source
        regex("Source of: (.+)", "source.of");

        // Crucible / Smeltery minimum energy requirement
        regex("(.*)\\(at least ([0-9.,]+) Units per Tick required!\\)", "energy.min_input");

        // Tool harvesting hint
        regex("Hand-Harvestable, but (.+) is faster", "harvest.faster");
        exact("Hand-Harvestable", "harvest.hand");

        // Tanks and energy storage capacity
        regex("Capacity: ([0-9.,]+) L", "tank.capacity");
        regex("(.+) L of (.+) \\(Gaseous\\); Max: (.+) L\\)", "tank.content.gas");
        regex("(.+) L of (.+) \\(Liquid\\); Max: (.+) L\\)", "tank.content.liquid");
        regex("Capacity: (.+)", "capacity.value");
        exact("An Ancient Artifact of huge Power", "zpm.desc");

        // Machine tooltips
        regex("Durability: x(.+)", "tool.durability_multiplier");
        regex("Durability: (.+) / (.+)", "tool.durability");
        regex("Level: \\+(.+)", "tool.level_plus");
        regex("(.+) Level: (.+)", "tool.level_material");
        regex("Melee Damage: \\+(.+) \\(= (.+) Hearts\\)", "tool.melee_hearts");
        regex("Melee Damage: \\+(.+) \\(= (.+)\\)", "tool.melee");
        regex("Mining Speed: x(.+)", "tool.mining_multiplier");
        regex("Mining Speed: (.+)", "tool.mining");
        regex("Crafting Uses: (.+)", "tool.crafting_uses");

        // Covers
        exact("Not NBT sensitive!", "cover.not_nbt");
        regex("Transfers (.+) L/sec", "cover.pump.transfer");
        exact("Doesn't do Fluid Blocks! Use Drain for that instead!", "cover.pump.no_blocks");
        exact("Transfers a Stack every Tick from/to a specific Slot", "cover.robot.tick");
        regex("Transfers a Stack every (.+) Ticks from/to a specific Slot", "cover.robot.ticks");
        exact("Transfers a Stack every Tick", "cover.conveyor.tick");
        regex("Transfers a Stack every (.+) Ticks", "cover.conveyor.ticks");

        // Books and printed pages
        exact("These Pages are Empty", "book.pages_empty");
        exact("This Book is Empty", "book.empty");
        regex("by (.+)", "book.by");
        regex("Book: (.+)", "book.title");
        exact("Punch Card Manual V0.0", "book.title.punch_cards");
        exact("Microwave Oven Manual", "book.title.microwave");
        exact("Scanner & Printer Manual", "book.title.printer");
        exact("Steam Manual", "book.title.steam");
        exact("Tips & Tricks with GregTech Six", "book.title.random");
        exact("The Twilight Forest Guide", "book.title.portal_tf");
        exact("The vexing World of Enchantments", "book.title.enchantments");
        exact("Hunting Guide for Creepers", "book.title.hunting_creeper");
        exact("Hunting Guide for Skeletons", "book.title.hunting_skeleton");
        exact("Hunting Guide for Zombies", "book.title.hunting_zombie");
        exact("Hunting Guide for Spiders", "book.title.hunting_spider");
        exact("Hunting Guide for the End", "book.title.hunting_end");
        exact("Hunting Guide for Blazes and Ghasts", "book.title.hunting_blaze");
        exact("Hunting Guide for Witches", "book.title.hunting_witch");
        exact("Tool Index", "book.title.tools");
        exact("Smelting Crucible Manual", "book.title.smeltery");
        exact("Extenders & Filters", "book.title.extenders");
        exact("Fission Reactor Manual", "book.title.reactors");
        regex("Book of Alloys, Smeltery Edition \\((.+)\\)", "book.title.alloys");
        regex("Book of Periods \\((.+)\\)", "book.title.periods");

        // Worldgen debugger
        exact("Currently deletes a single Chunk, except for bottom most Bedrock and GT6 Ores", "debugger.desc");

        // Food
        regex("Food: (.+) - Saturation: (.+)", "food.stats");

        // Projectile damage
        regex("Bullet Damage: (.+) Hearts", "bullet.damage_hearts");
        regex("Bullet Damage: (.+)", "bullet.damage");

        // Fluid display tooltips
        exact("CLIENTSIDE FLUID IS NULL!!!", "fluid.error.null");
        exact("THIS IS AN ERROR AND SHOULD NEVER BE OBTAINABLE!!!", "fluid.error.invalid");
        regex("Registry: (.+)", "fluid.registry");
        exact("NON-STANDARD FLUID!", "fluid.nonstandard");
        regex("Amount: (.+) L", "fluid.amount");
        regex("Worth: (.+) Units of (.+)", "fluid.worth");
        regex("Temperature: (.+) K \\((.+)\u00b0C\\)", "fluid.temperature");
        exact("State: Plasma (Warning: Considered a Liquid by Mods other than GT!)", "fluid.state.plasma_liquid");
        exact("State: Plasma (Note: Considered a Gas by Mods other than GT!)", "fluid.state.plasma_gas");
        exact("State: Plasma", "fluid.state.plasma");
        exact("State: Gas (Warning: Considered a Liquid by Mods other than GT!)", "fluid.state.gas_liquid");
        exact("State: Gas", "fluid.state.gas");
        exact("State: Liquid (Might able to cast into Molds)", "fluid.state.liquid_cast");
        exact("State: Liquid", "fluid.state.liquid");
        exact(" (Warning: Considered a Gas by Mods other than GT!)", "fluid.warning.gas");
        regex("Density: (-?[0-9]+) ; Heavier than Air \\(typically moves down\\)", "fluid.density.heavier");
        regex("Density: (-?[0-9]+) ; Lighter than Air \\(typically moves up\\)", "fluid.density.lighter");
        exact("Density: 0 ; As dense as Air (typically still moves down)", "fluid.density.air");
        regex("Luminosity: (.+)", "fluid.luminosity");
        regex("Viscosity: (.+)", "fluid.viscosity");
        exact("Usable as Cooking Oil in a GT Oven to duplicate Meat and Fish", "fluid.cooking_oil");
        exact("This is a simple Fluid that is easy to handle", "fluid.simple");
        exact("This is a Power Conducting Fluid", "fluid.power_conducting");
        exact("Cannot be stored in any normal GT6 Storage Tanks!", "fluid.not_storable");
        exact("Acidic! Handle with Care!", "fluid.acidic");
        exact("Magical! Handle with Care!", "fluid.magical");
        exact("Industrial Use ONLY!", "fluid.industrial_only");
        exact("Not Flammable!", "fluid.not_flammable");
        regex("(.+): (.+) GU/L; (.+) GU total", "fluid.fuel.total");
        regex("(.+): (.+) GU/L\\s*", "fluid.fuel.per_liter");
        exact("Fluid owned by GT6", "fluid.owner.gt6");
        exact("Fluid owned by vanilla Minecraft", "fluid.owner.vanilla");
        exact("Fluid NOT owned by GT6", "fluid.owner.other");
        exact("Rightclick Blocks to fill their Tanks with this Fluid!", "fluid.rightclick_fill");

        // Fragment replacements that preserve surrounding formatting and dynamic text
        patternFragment("\\(up to ([0-9]+)x processed per run\\)", "machine.parallel");
        literalFragment("(auto, otherwise any)", "machine.auto_any");
        literalFragment("(no auto)", "machine.no_auto");
        literalFragment("(auto)", "machine.auto");
        literalFragment("(Autosmelt)", "enchant.autosmelt");
        literalFragment("(Unique)", "coin.unique");
        literalFragment("(Doesn't work right now)", "mold.coinage.incomplete");
        literalSuffix("Units", "mold.units");
    }

    private GT6HardcodedLocalizer() {}

    public static boolean isGt6Stack(ItemStack stack) {
        return stack != null && ST.isGT(stack);
    }

    public static String localize(String line) {
        if (line == null || line.isEmpty()) return null;
        String plain = line.indexOf('\u00a7') < 0 ? line
            : FORMAT_CODE.matcher(line)
                .replaceAll("");
        String key = EXACT.get(plain);
        if (key != null) return translate(key);
        Integer cached = RULE_INDEX.get(plain);
        if (cached != null && cached < 0) return applyFragments(line);
        for (int i = cached == null ? 0 : cached; i < RULES.size(); i++) {
            Rule rule = RULES.get(i);
            Matcher matcher = rule.pattern.matcher(plain);
            if (!matcher.matches()) continue;
            if (cached == null) RULE_INDEX.put(plain, i);
            return translateRule(rule.key, matcher);
        }
        RULE_INDEX.put(plain, -1);
        return applyFragments(line);
    }

    public static void localizeAll(List<String> lines) {
        if (lines == null) return;
        for (int i = 0; i < lines.size(); i++) {
            String localized = localize(lines.get(i));
            if (localized != null) lines.set(i, localized);
        }
    }

    private static String applyFragments(String line) {
        boolean changed = false;
        for (PatternFragment fragment : PATTERN_FRAGMENTS) {
            Matcher matcher = fragment.pattern.matcher(line);
            if (!matcher.find()) continue;
            String localized = translateRule(fragment.key, matcher);
            if (localized == null) continue;
            line = matcher.replaceAll(Matcher.quoteReplacement(localized));
            changed = true;
        }
        for (LiteralFragment fragment : LITERAL_FRAGMENTS) {
            if (fragment.suffixOnly) {
                if (!line.endsWith(fragment.text)) continue;
                String localized = translate(fragment.key);
                if (localized == null) continue;
                line = line.substring(0, line.length() - fragment.text.length()) + localized;
                changed = true;
            } else {
                if (!line.contains(fragment.text)) continue;
                String localized = translate(fragment.key);
                if (localized == null) continue;
                line = line.replace(fragment.text, localized);
                changed = true;
            }
        }
        return changed ? line : null;
    }

    private static String translateRule(String key, Matcher matcher) {
        int groups = matcher.groupCount();
        if (groups == 0) return translate(key);
        String[] arguments = new String[groups];
        for (int i = 1; i <= groups; i++) arguments[i - 1] = matcher.group(i);
        String value = StatCollector.translateToLocalFormatted(key, (Object[]) arguments);
        if (value == null || value.isEmpty() || value.equals(key)) return null;
        return value;
    }

    private static String translate(String key) {
        String value = StatCollector.translateToLocal(key);
        if (value == null || value.isEmpty() || value.equals(key)) return null;
        return value;
    }

    private static void exact(String text, String key) {
        // An earlier regex takes precedence over a later literal.
        for (Rule rule : RULES) {
            if (rule.pattern.matcher(text)
                .matches()) return;
        }
        EXACT.putIfAbsent(text, PREFIX + key);
    }

    private static void regex(String regex, String key) {
        RULES.add(new Rule(Pattern.compile(regex), PREFIX + key));
    }

    private static void literalFragment(String text, String key) {
        LITERAL_FRAGMENTS.add(new LiteralFragment(text, PREFIX + key, false));
    }

    private static void literalSuffix(String text, String key) {
        LITERAL_FRAGMENTS.add(new LiteralFragment(text, PREFIX + key, true));
    }

    private static void patternFragment(String regex, String key) {
        PATTERN_FRAGMENTS.add(new PatternFragment(Pattern.compile(regex), PREFIX + key));
    }
}

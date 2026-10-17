package me.altephcomputer.hypogean.dialogue;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import de.oliver.fancynpcs.api.FancyNpcsPlugin;
import de.oliver.fancynpcs.api.Npc;
import de.oliver.fancynpcs.api.NpcData;
import de.oliver.fancynpcs.api.data.property.NpcVisibility;
import de.oliver.fancynpcs.api.events.NpcCreateEvent;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import me.altephcomputer.hypogean.Prison;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.group.Group;
import net.luckperms.api.node.Node;
import net.luckperms.api.node.matcher.NodeMatcher;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DialogueWriter {
    private static final List<String> NODE_TYPES = List.of("npc", "regionenter", "regionexit", "globalloop");
    private static final Pattern REPLY_PATTERN = Pattern.compile("^(\\S+)\\s+(\\S+)\\s+\"([^\"\\s]+)\"\\s+(.+)$");
    private static final Pattern NPC_NAME_PATTERN = Pattern.compile("^[A-Za-z0-9_-]+$");
    private static final String PERMISSION_GROUP = "quest";
    private static final List<String> LIST_KEYS = List.of("actions", "conditions", "triggers", "requirementNodes");
    private static final List<String> KNOWN_KEYS = List.of("actions", "conditions", "triggers", "requirementNodes", "npcId", "regionContainer", "accessibleRegion", "globalCooldown");

    public record Parsed(String input, Set<String> flags) {
        public boolean has(String flag) {
            return flags.contains(flag);
        }
    }

    private interface Handler {
        void handle(CommandSender sender, String raw) throws Exception;
    }

    private interface Completer {
        List<String> complete(String[] previous);
    }

    private static ConfigurationSection nodes(FileConfiguration config) {
        ConfigurationSection nodes = config.getConfigurationSection("nodes");
        return nodes != null ? nodes : config.createSection("nodes");
    }

    private static ConfigurationSection requireNode(ConfigurationSection nodes, String name, String label) {
        ConfigurationSection section = nodes.getConfigurationSection(name);
        if (section == null) {
            throw new IllegalArgumentException(label + " doesnt exist: " + name);
        }
        return section;
    }

    private static void checkNodeName(String name) {
        if (name.contains(".")) {
            throw new IllegalArgumentException("node names cant contain dots: " + name);
        }
    }

    private static int parseIndex(String raw) {
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("index must be a number: " + raw);
        }
    }

    private static void append(File file, String node, String key, String value) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = requireNode(nodes(config), node, "node");
        List<String> list = new ArrayList<>(section.getStringList(key));
        list.add(value);
        section.set(key, list);
        save(file, config);
    }

    public static void write(File file, String node, String type, String input) {
        String prefix;
        if (type.equalsIgnoreCase("message")) {
            prefix = "MESSAGE";
        } else if (type.equalsIgnoreCase("wait")) {
            prefix = "WAIT";
        } else {
            throw new IllegalArgumentException("invalid type: " + type);
        }
        append(file, node, "actions", prefix + "::" + input);
    }

    public static void writeRaw(File file, String node, String input) {
        append(file, node, "actions", input);
    }

    public static void writeReply(File file, String parentNode, String childNode, String input, boolean requirement) {
        checkNodeName(childNode);
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection nodes = nodes(config);
        ConfigurationSection parent = requireNode(nodes, parentNode, "parent node");
        if (nodes.isConfigurationSection(childNode)) {
            throw new IllegalArgumentException("child node already exists: " + childNode);
        }
        ConfigurationSection child = nodes.createSection(childNode);
        child.set("actions", new ArrayList<String>());
        if (requirement) {
            child.set("requirementNodes", new ArrayList<>(List.of(parentNode)));
        }
        List<String> actions = new ArrayList<>(parent.getStringList("actions"));
        actions.add("REPLY::" + childNode + "::" + input);
        parent.set("actions", actions);
        save(file, config);
    }

    public static void cwrite(File file, String node, String conditionInputRaw) {
        append(file, node, "conditions", conditionInputRaw);
    }

    public static boolean rawAdd(File file, String node, String pointer, String value) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = requireNode(nodes(config), node, "node");
        Object existing = section.get(pointer);
        if (existing instanceof ConfigurationSection) {
            throw new IllegalArgumentException("pointer is a section, not a value: " + pointer);
        }
        boolean list = existing instanceof List<?> || (existing == null && LIST_KEYS.contains(pointer));
        if (list) {
            List<Object> items = new ArrayList<>();
            if (existing instanceof List<?> current) {
                items.addAll(current);
            }
            items.add(value);
            section.set(pointer, items);
        } else {
            section.set(pointer, convert(existing, value));
        }
        save(file, config);
        return list;
    }

    private static Object convert(Object existing, String value) {
        if (existing == null) {
            if (value.matches("-?\\d{1,9}")) {
                return Integer.parseInt(value);
            }
            if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("false")) {
                return Boolean.parseBoolean(value);
            }
            return value;
        }
        try {
            if (existing instanceof Integer) {
                return Integer.parseInt(value);
            }
            if (existing instanceof Long) {
                return Long.parseLong(value);
            }
            if (existing instanceof Double) {
                return Double.parseDouble(value);
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("value must be a number: " + value);
        }
        if (existing instanceof Boolean) {
            if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
                throw new IllegalArgumentException("value must be true or false: " + value);
            }
            return Boolean.parseBoolean(value);
        }
        return value;
    }

    public static String edit(File file, String node, int index, String input) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = requireNode(nodes(config), node, "node");
        List<String> actions = new ArrayList<>(section.getStringList("actions"));
        if (index < 1 || index > actions.size()) {
            throw new IllegalArgumentException("index out of range: " + index + " (node has " + actions.size() + " actions)");
        }
        String old = actions.set(index - 1, input);
        section.set("actions", actions);
        save(file, config);
        return old;
    }

    public static String deleteWrite(File file, String node, int index) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = requireNode(nodes(config), node, "node");
        List<String> actions = new ArrayList<>(section.getStringList("actions"));
        if (index < 1 || index > actions.size()) {
            throw new IllegalArgumentException("index out of range: " + index + " (node has " + actions.size() + " actions)");
        }
        String removed = actions.remove(index - 1);
        section.set("actions", actions);
        save(file, config);
        return removed;
    }

    public static int deleteNode(File file, String node) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection nodes = nodes(config);
        requireNode(nodes, node, "node");
        nodes.set(node, null);
        int references = 0;
        for (String key : nodes.getKeys(false)) {
            ConfigurationSection other = nodes.getConfigurationSection(key);
            if (other == null) {
                continue;
            }
            for (String action : other.getStringList("actions")) {
                if (action.startsWith("REPLY::" + node + "::")) {
                    references++;
                }
            }
        }
        save(file, config);
        return references;
    }

    public static void setName(File file, String name) {
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        config.set("npcName", name);
        save(file, config);
    }

    public static void template(File file, String nodeName, String type) {
        if (!file.exists()) {
            throw new IllegalArgumentException("file doesnt exist");
        }
        FileConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection nodes = nodes(config);
        if (nodes.isConfigurationSection(nodeName)) {
            throw new IllegalArgumentException("node already exists: " + nodeName);
        }
        createNode(nodes, nodeName, type);
        save(file, config);
    }

    public static void templateNew(File file, String dialogueID, String nodeName, String type) {
        FileConfiguration config = new YamlConfiguration();
        config.set("npcName", dialogueID);
        ConfigurationSection nodes = config.createSection("nodes");
        createNode(nodes, nodeName, type);
        save(file, config);
    }

    public static void createNode(ConfigurationSection nodes, String nodeName, String type) {
        checkNodeName(nodeName);
        ConfigurationSection section = nodes.createSection(nodeName);
        section.set("actions", new ArrayList<String>());
        switch (type.toLowerCase()) {
            case "npc" -> {
                section.set("triggers", List.of("NPC"));
                section.set("npcId", nodeName);
            }
            case "regionenter" -> {
                section.set("triggers", List.of("ENTERREGION"));
                section.set("accessibleRegion", nodeName);
            }
            case "regionexit" -> {
                section.set("triggers", List.of("EXITREGION"));
                section.set("accessibleRegion", nodeName);
            }
            case "globalloop" -> {
                section.set("triggers", List.of("GLOBALLOOP"));
                section.set("globalCooldown", 20);
            }
            default -> throw new IllegalArgumentException("invalid node type: " + type);
        }
    }

    public static void setupFile(File file, String npcId, String npcName, String region) {
        FileConfiguration config = new YamlConfiguration();
        config.set("npcName", npcName);
        ConfigurationSection nodes = config.createSection("nodes");
        createNode(nodes, "start", "npc");
        ConfigurationSection start = nodes.getConfigurationSection("start");
        start.set("npcId", npcId);
        if (region != null) {
            start.set("regionContainer", region);
        }
        save(file, config);
    }

    private static List<String> tokenize(String raw) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean started = false;
        for (char c : raw.trim().toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
                started = true;
            } else if (Character.isWhitespace(c) && !inQuotes) {
                if (started) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    started = false;
                }
            } else {
                current.append(c);
                started = true;
            }
        }
        if (inQuotes) {
            throw new IllegalArgumentException("unclosed quote");
        }
        if (started) {
            tokens.add(current.toString());
        }
        return tokens;
    }

    public static void setup(CommandSender sender, String raw) {
        if (!(sender instanceof Player player)) {
            throw new IllegalArgumentException("Only players can use this.");
        }

        String usage = "Usage: /d setup <npcName> <npcType> [-region:<name>] [-perm:true|false] [-visibilityDistance:<number>] [-name:\"<display name>\"] [-turn:true|false]";
        List<String> tokens = tokenize(raw);
        if (tokens.size() < 2) {
            throw new IllegalArgumentException(usage);
        }

        String npcName = tokens.get(0);
        if (!NPC_NAME_PATTERN.matcher(npcName).matches()) {
            throw new IllegalArgumentException("npc name can only contain letters, numbers, _ and -");
        }

        EntityType type;
        try {
            type = EntityType.valueOf(tokens.get(1).toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("invalid npc type: " + tokens.get(1));
        }
        if (type == EntityType.UNKNOWN) {
            throw new IllegalArgumentException("invalid npc type: " + tokens.get(1));
        }

        String region = null;
        Boolean perm = null;
        Integer distance = null;
        String displayName = null;
        boolean turn = false;
        for (int i = 2; i < tokens.size(); i++) {
            String token = tokens.get(i);
            int colon = token.indexOf(':');
            String key = (colon < 0 ? token : token.substring(0, colon)).toLowerCase();
            String value = colon < 0 ? "" : token.substring(colon + 1);
            switch (key) {
                case "-region" -> {
                    if (value.isEmpty()) {
                        throw new IllegalArgumentException("-region needs a value. " + usage);
                    }
                    region = value;
                }
                case "-perm" -> {
                    if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
                        throw new IllegalArgumentException("-perm must be true or false");
                    }
                    perm = Boolean.parseBoolean(value);
                }
                case "-visibilitydistance" -> {
                    try {
                        distance = Integer.parseInt(value);
                    } catch (NumberFormatException e) {
                        throw new IllegalArgumentException("-visibilityDistance must be a number");
                    }
                }
                case "-name" -> {
                    if (value.isEmpty()) {
                        throw new IllegalArgumentException("-name needs a value, e.g. -name:\"Some name\"");
                    }
                    displayName = value;
                }
                case "-turn" -> {
                    if (!value.equalsIgnoreCase("true") && !value.equalsIgnoreCase("false")) {
                        throw new IllegalArgumentException("-turn must be true or false");
                    }
                    turn = Boolean.parseBoolean(value);
                }
                default -> throw new IllegalArgumentException("unknown flag: " + token);
            }
        }
        File file = getFile(npcName);
        if (file.exists()) {
            throw new IllegalArgumentException("Dialogue file already exists: " + file.getName());
        }
        if (FancyNpcsPlugin.get().getNpcManager().getNpc(npcName) != null) {
            throw new IllegalArgumentException("npc already exists: " + npcName);
        }
        LuckPerms luckPerms = null;
        Group group = null;
        if (perm != null) {
            luckPerms = LuckPermsProvider.get();
            group = luckPerms.getGroupManager().getGroup(PERMISSION_GROUP);
            if (group == null) {
                throw new IllegalArgumentException("LuckPerms group doesnt exist: " + PERMISSION_GROUP);
            }
        }

        setupFile(file, npcName, displayName != null ? displayName : npcName, region);
        Npc npc = FancyNpcsPlugin.get().getNpcAdapter().apply(new NpcData(npcName, player.getUniqueId(), player.getLocation()));
        npc.getData().setType(type);
        npc.getData().setTurnToPlayer(turn);
        if (displayName != null) {
            npc.getData().setDisplayName(displayName);
        }
        if (distance != null) {
            npc.getData().setVisibilityDistance(distance);
        }

        if (perm != null) {
            npc.getData().setVisibility(NpcVisibility.PERMISSION_REQUIRED);
        }

        if (!new NpcCreateEvent(npc, sender).callEvent()) {
            file.delete();
            throw new IllegalArgumentException("npc creation was cancelled");
        }

        npc.create();
        FancyNpcsPlugin.get().getNpcManager().registerNpc(npc);
        if (perm != null) {
            String permission = "fancynpcs.npc." + npcName + ".see";
            group.data().clear(NodeMatcher.key(permission));
            group.data().add(Node.builder(permission).value(perm).build());
            luckPerms.getGroupManager().saveGroup(group).thenRun(() -> Bukkit.getScheduler().runTask(Prison.getInstance(), () -> npc.checkAndUpdateVisibilityForAll()));
        } else {
            npc.spawnForAll();
        }

        sender.sendMessage("§aSetup npc §f" + npcName + " §a(§f" + type.name().toLowerCase() + "§a) with dialogue file §f" + file.getName() + "§a.");
        if (perm != null) {
            sender.sendMessage("§aSet §ffancynpcs.npc." + npcName + ".see §ato §f" + perm + " §afor group §f" + PERMISSION_GROUP + "§a.");
        }
        reloadIf(sender, true);
        npc.setSaveToFile(true);
        FancyNpcsPlugin.get().getNpcManager().saveNpcs(true);
    }

    public static File getFile(String dialogue) {
        if (dialogue.contains("/") || dialogue.contains("\\") || dialogue.contains("..")) {
            throw new IllegalArgumentException("invalid dialogue name");
        }
        if (!dialogue.endsWith(".yml")) {
            dialogue += ".yml";
        }
        return new File(Prison.getInstance().getDataFolder(), "dialogues/" + dialogue);
    }

    public static File existing(String dialogue) {
        File file = getFile(dialogue);
        if (!file.exists()) {
            throw new IllegalArgumentException("Dialogue file doesnt exist: " + file.getName());
        }
        return file;
    }

    public static boolean reload() {
        try {
            Prison.getInstance().getDialogueManager().loadDialogues();
            return true;
        } catch (Exception e) {
            Prison.getInstance().getLogger().severe("failed to reload dialogues");
            e.printStackTrace();
            return false;
        }
    }

    private static void reloadIf(CommandSender sender, boolean doReload) {
        if (doReload) {
            sender.sendMessage(reload() ? "§aReloaded dialogues." : "§cFailed to reload dialogues, check console.");
        }
    }

    public static void save(File file, FileConfiguration config) {
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists() && !parent.mkdirs()) {
                throw new IOException("failed to create " + parent.getAbsolutePath());
            }
            config.save(file);
        } catch (IOException e) {
            throw new IllegalArgumentException("failed to save dialogue: " + e.getMessage());
        }
    }

    public static String[] split(String input, int required) {
        String[] parts = input.trim().split("\\s+", required);
        if (parts.length < required) {
            throw new IllegalArgumentException("not enough arguments");
        }
        return parts;
    }

    public static Parsed parseFlags(String input, String... allowed) {
        List<String> allowedList = List.of(allowed);
        Set<String> flags = new HashSet<>();
        String rest = input.trim();
        while (true) {
            int space = rest.lastIndexOf(' ');
            String last = rest.substring(space + 1);
            if (!allowedList.contains(last)) {
                break;
            }
            flags.add(last);
            rest = space < 0 ? "" : rest.substring(0, space).trim();
        }
        return new Parsed(rest, flags);
    }

    private static Component copyable(String raw) {
        return Component.text(raw, NamedTextColor.WHITE)
                .clickEvent(ClickEvent.copyToClipboard(raw))
                .hoverEvent(HoverEvent.showText(Component.text("Click to copy", NamedTextColor.GRAY)));
    }

    private static List<String> fileNames() {
        File[] files = new File(Prison.getInstance().getDataFolder(), "dialogues").listFiles((dir, name) -> name.endsWith(".yml"));
        List<String> names = new ArrayList<>();
        if (files != null) {
            for (File file : files) {
                String name = file.getName();
                names.add(name.substring(0, name.length() - 4));
            }
        }
        return names;
    }

    private static List<String> nodeNames(String dialogue) {
        try {
            File file = getFile(dialogue);
            if (!file.exists()) {
                return List.of();
            }
            ConfigurationSection nodes = YamlConfiguration.loadConfiguration(file).getConfigurationSection("nodes");
            return nodes == null ? List.of() : new ArrayList<>(nodes.getKeys(false));
        } catch (Exception e) {
            return List.of();
        }
    }

    private static List<String> pointerNames(String dialogue, String node) {
        Set<String> keys = new LinkedHashSet<>(KNOWN_KEYS);
        try {
            File file = getFile(dialogue);
            if (file.exists()) {
                ConfigurationSection nodes = YamlConfiguration.loadConfiguration(file).getConfigurationSection("nodes");
                ConfigurationSection section = nodes == null ? null : nodes.getConfigurationSection(node);
                if (section != null) {
                    keys.addAll(section.getKeys(false));
                }
            }
        } catch (Exception ignored) {
        }
        return new ArrayList<>(keys);
    }

    private static List<String> actionsOf(String dialogue, String node) {
        try {
            File file = getFile(dialogue);
            if (!file.exists()) {
                return List.of();
            }
            ConfigurationSection nodes = YamlConfiguration.loadConfiguration(file).getConfigurationSection("nodes");
            ConfigurationSection section = nodes == null ? null : nodes.getConfigurationSection(node);
            return section == null ? List.of() : section.getStringList("actions");
        } catch (Exception e) {
            return List.of();
        }
    }

    private static List<String> actionIndices(String dialogue, String node) {
        List<String> indices = new ArrayList<>();
        for (int i = 1; i <= actionsOf(dialogue, node).size(); i++) {
            indices.add(String.valueOf(i));
        }
        return indices;
    }

    private static List<String> actionText(String dialogue, String node, String index) {
        try {
            List<String> actions = actionsOf(dialogue, node);
            int i = Integer.parseInt(index);
            return i >= 1 && i <= actions.size() ? List.of(actions.get(i - 1)) : List.of();
        } catch (NumberFormatException e) {
            return List.of();
        }
    }

    private static List<String> entityTypes() {
        List<String> names = new ArrayList<>();
        for (EntityType type : EntityType.values()) {
            if (type != EntityType.UNKNOWN) {
                names.add(type.name().toLowerCase());
            }
        }
        return names;
    }

    private static List<String> complete(String[] previous, List<String> third, List<String> flags) {
        return switch (previous.length) {
            case 0 -> fileNames();
            case 1 -> nodeNames(previous[0]);
            case 2 -> third;
            default -> flags;
        };
    }

    private static String hint(String... parts) {
        return String.join("> <", parts);
    }

    private static SuggestionProvider<CommandSourceStack> suggestions(Completer completer) {
        return (ctx, builder) -> {
            String remaining = builder.getRemaining();
            int tokenStart = remaining.lastIndexOf(' ') + 1;
            String before = remaining.substring(0, tokenStart).trim();
            String[] previous = before.isEmpty() ? new String[0] : before.split("\\s+");
            SuggestionsBuilder offset = builder.createOffset(builder.getStart() + tokenStart);
            String typed = offset.getRemainingLowerCase();
            for (String option : completer.complete(previous)) {
                if (option.toLowerCase().startsWith(typed)) {
                    offset.suggest(option);
                }
            }
            return offset.buildFuture();
        };
    }

    private static LiteralArgumentBuilder<CommandSourceStack> sub(String name, String hint, Completer completer, Handler handler) {
        return Commands.literal(name)
                .then(Commands.argument(hint, StringArgumentType.greedyString())
                        .suggests(suggestions(completer))
                        .executes(ctx -> {
                            CommandSender sender = ctx.getSource().getSender();
                            try {
                                handler.handle(sender, StringArgumentType.getString(ctx, hint));
                                return Command.SINGLE_SUCCESS;
                            } catch (Exception e) {
                                sender.sendMessage("§c" + (e.getMessage() != null ? e.getMessage() : e.toString()));
                                return 0;
                            }
                        }));
    }

    public static void register(Commands commands) {
        commands.register(
                Commands.literal("d")
                        .requires(source -> source.getSender().isOp())
                        .then(sub("write", hint("file", "node", "message|wait", "input", "[-r]"),
                                previous -> complete(previous, List.of("message", "wait"), List.of("-r")),
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r");
                                    String[] args = split(parsed.input(), 4);
                                    write(existing(args[0]), args[1], args[2], args[3]);
                                    sender.sendMessage("§aWrote §f" + args[2].toUpperCase() + " §ato §f" + args[1] + "§a.");
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("writeraw", hint("file", "node", "input", "[-r]"),
                                previous -> complete(previous, List.of("-r"), List.of("-r")),
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r");
                                    String[] args = split(parsed.input(), 3);
                                    writeRaw(existing(args[0]), args[1], args[2]);
                                    sender.sendMessage("§aWrote raw action to §f" + args[1] + "§a.");
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("writereply", hint("file", "parentNode", "\"childNode\"", "input", "[-r]", "[-n]"),
                                previous -> complete(previous, List.of(), List.of("-r", "-n")),
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r", "-n");
                                    Matcher matcher = REPLY_PATTERN.matcher(parsed.input());
                                    if (!matcher.matches()) {
                                        throw new IllegalArgumentException("Usage: /d writereply <file> <parentNode> \"<childNode>\" <input> [-r] [-n]");
                                    }
                                    writeReply(existing(matcher.group(1)), matcher.group(2), matcher.group(3), matcher.group(4), parsed.has("-n"));
                                    sender.sendMessage("§aWrote reply from §f" + matcher.group(2) + " §ato new node §f" + matcher.group(3) + "§a.");
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("cwrite", hint("file", "node", "condition", "[-r]"),
                                previous -> complete(previous, List.of("-r"), List.of("-r")),
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r");
                                    String[] args = split(parsed.input(), 3);
                                    cwrite(existing(args[0]), args[1], args[2]);
                                    sender.sendMessage("§aWrote condition to §f" + args[1] + "§a.");
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("rawadd", hint("file", "node", "rawpointer", "rawvalue", "[-r]"),
                                previous -> switch (previous.length) {
                                    case 0 -> fileNames();
                                    case 1 -> nodeNames(previous[0]);
                                    case 2 -> pointerNames(previous[0], previous[1]);
                                    default -> List.of("-r");
                                },
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r");
                                    String[] args = split(parsed.input(), 4);
                                    boolean list = rawAdd(existing(args[0]), args[1], args[2], args[3]);
                                    if (list) {
                                        sender.sendMessage("§aAdded §f" + args[3] + " §ato list §f" + args[2] + " §ain §f" + args[1] + "§a.");
                                    } else {
                                        sender.sendMessage("§aSet §f" + args[2] + " §ato §f" + args[3] + " §ain §f" + args[1] + "§a.");
                                    }
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("edit", hint("file", "node", "index", "rawInput", "[-r]"),
                                previous -> switch (previous.length) {
                                    case 0 -> fileNames();
                                    case 1 -> nodeNames(previous[0]);
                                    case 2 -> actionIndices(previous[0], previous[1]);
                                    case 3 -> actionText(previous[0], previous[1], previous[2]);
                                    default -> List.of("-r");
                                },
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r");
                                    String[] args = split(parsed.input(), 4);
                                    int index = parseIndex(args[2]);
                                    String old = edit(existing(args[0]), args[1], index, args[3]);
                                    sender.sendMessage("§aEdited §f#" + index + " §ain §f" + args[1] + "§a.");
                                    sender.sendMessage(Component.text("Old: ", NamedTextColor.GRAY).append(copyable(old)));
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("deletewrite", hint("file", "node", "index", "[-r]"),
                                previous -> switch (previous.length) {
                                    case 0 -> fileNames();
                                    case 1 -> nodeNames(previous[0]);
                                    case 2 -> actionIndices(previous[0], previous[1]);
                                    default -> List.of("-r");
                                },
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r");
                                    String[] args = split(parsed.input(), 3);
                                    int index = parseIndex(args[2]);
                                    String removed = deleteWrite(existing(args[0]), args[1], index);
                                    sender.sendMessage("§aRemoved §f#" + index + " §afrom §f" + args[1] + "§a.");
                                    sender.sendMessage(Component.text("Removed: ", NamedTextColor.GRAY).append(copyable(removed)));
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("deletenode", hint("file", "node", "confirm", "[-r]"),
                                previous -> switch (previous.length) {
                                    case 0 -> fileNames();
                                    case 1 -> nodeNames(previous[0]);
                                    case 2 -> List.of("confirm");
                                    default -> List.of("-r");
                                },
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r");
                                    String[] args = split(parsed.input(), 3);
                                    File file = existing(args[0]);
                                    if (!args[2].equalsIgnoreCase("confirm")) {
                                        throw new IllegalArgumentException("Add confirm to delete: /d deletenode " + args[0] + " " + args[1] + " confirm");
                                    }
                                    int references = deleteNode(file, args[1]);
                                    sender.sendMessage("§aDeleted node §f" + args[1] + " §afrom §f" + file.getName() + "§a.");
                                    if (references > 0) {
                                        sender.sendMessage("§eWarning: §f" + references + " §ereply action(s) still point to it.");
                                    }
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("view", hint("file", "node"),
                                previous -> switch (previous.length) {
                                    case 0 -> fileNames();
                                    case 1 -> nodeNames(previous[0]);
                                    default -> List.of();
                                },
                                (sender, raw) -> {
                                    String[] args = split(raw, 2);
                                    File file = existing(args[0]);
                                    String node = args[1].trim();
                                    ConfigurationSection section = requireNode(nodes(YamlConfiguration.loadConfiguration(file)), node, "node");
                                    List<String> actions = section.getStringList("actions");
                                    List<String> conditions = section.getStringList("conditions");
                                    sender.sendMessage("§aNode §f" + node + " §ain §f" + file.getName() + "§a: §7(click a line to copy)");
                                    if (actions.isEmpty()) {
                                        sender.sendMessage("§7(no actions)");
                                    }
                                    for (int i = 0; i < actions.size(); i++) {
                                        sender.sendMessage(Component.text(String.valueOf(i + 1), NamedTextColor.YELLOW)
                                                .append(Component.text(". ", NamedTextColor.GRAY))
                                                .append(copyable(actions.get(i))));
                                    }
                                    if (!conditions.isEmpty()) {
                                        sender.sendMessage("§aConditions:");
                                        for (String condition : conditions) {
                                            sender.sendMessage(Component.text("- ", NamedTextColor.GRAY).append(copyable(condition)));
                                        }
                                    }
                                }))
                        .then(sub("name", hint("file", "new npc name", "[-r]"),
                                previous -> previous.length == 0 ? fileNames() : List.of("-r"),
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r");
                                    String[] args = split(parsed.input(), 2);
                                    setName(existing(args[0]), args[1]);
                                    sender.sendMessage("§aSet npc name of §f" + args[0] + " §ato §f" + args[1] + "§a.");
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("template", hint("file", "node", "npc|regionenter|regionexit|globalloop", "[-r]", "[-f]"),
                                previous -> switch (previous.length) {
                                    case 0 -> fileNames();
                                    case 1 -> List.of();
                                    case 2 -> NODE_TYPES;
                                    default -> List.of("-r", "-f");
                                },
                                (sender, raw) -> {
                                    Parsed parsed = parseFlags(raw, "-r", "-f");
                                    String[] args = split(parsed.input(), 3);
                                    String type = args[2].toLowerCase();
                                    if (!NODE_TYPES.contains(type)) {
                                        throw new IllegalArgumentException("Type must be npc, regionenter, regionexit or globalloop.");
                                    }
                                    File file = getFile(args[0]);
                                    if (file.exists()) {
                                        template(file, args[1], type);
                                        sender.sendMessage("§aCreated node §f" + args[1] + " §ain §f" + file.getName() + "§a.");
                                    } else if (parsed.has("-f")) {
                                        String name = file.getName();
                                        templateNew(file, name.substring(0, name.length() - 4), args[1], type);
                                        sender.sendMessage("§aCreated dialogue file §f" + name + " §awith node §f" + args[1] + "§a.");
                                    } else {
                                        throw new IllegalArgumentException("Dialogue file " + file.getName() + " doesnt exist. Use -f to create it.");
                                    }
                                    reloadIf(sender, parsed.has("-r"));
                                }))
                        .then(sub("setup", hint("npcName", "npcType", "[-region:name]", "[-perm:true|false]", "[-visibilityDistance:number]", "[-name:\"Some name\"]", "[-turn:true|false]"),
                                previous -> switch (previous.length) {
                                    case 0 -> List.of();
                                    case 1 -> entityTypes();
                                    default -> List.of("-region:", "-perm:true", "-perm:false", "-visibilityDistance:", "-name:\"", "-turn:true", "-turn:false");
                                },
                                DialogueWriter::setup))
                        .then(Commands.literal("test")
                                .then(Commands.argument("actionableString", StringArgumentType.word())
                                        .executes(ctx -> {
                                            if (!(ctx.getSource().getExecutor() instanceof Player executor)) {
                                                ctx.getSource().getSender().sendMessage("§cOnly players can use this.");
                                                return 0;
                                            }
                                            String rawActionable = StringArgumentType.getString(ctx, "actionableString");
                                            TriggerContext triggerContext = new TriggerContext(TriggerType.ACTIONABLE, executor, null, null, null);
                                            TalkingContext talkingContext = new TalkingContext(triggerContext, null, null);
                                            Prison.getInstance().getDialogueManager().actionableUnparsedExecute(talkingContext, rawActionable.replace('.', ':'));
                                            return Command.SINGLE_SUCCESS;
                                        })))
                        .then(Commands.literal("reload")
                                .executes(ctx -> {
                                    CommandSender sender = ctx.getSource().getSender();
                                    sender.sendMessage(reload() ? "§fDialogues reloaded." : "§cFailed to reload dialogues, check console.");
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .then(Commands.literal("trigger")
                                .then(Commands.argument("player", ArgumentTypes.player())
                                        .then(Commands.argument("dialogue", StringArgumentType.word())
                                                .suggests((ctx, builder) -> {
                                                    for (Map.Entry<String, Dialogue> entry : DialogueManager.dialogues.entrySet()) {
                                                        builder.suggest(entry.getKey());
                                                    }
                                                    return builder.buildFuture();
                                                })
                                                .executes(ctx -> {
                                                    CommandSender sender = ctx.getSource().getSender();
                                                    DialogueManager manager = Prison.getInstance().getDialogueManager();
                                                    String name = StringArgumentType.getString(ctx, "dialogue");
                                                    Dialogue dialogue = manager.getDialogue(name);
                                                    if (dialogue == null || dialogue.getNode("start") == null) {
                                                        sender.sendMessage("§cDialogue or its start node doesnt exist: §f" + name);
                                                        return 0;
                                                    }
                                                    List<Player> players = ctx.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource());
                                                    if (players.isEmpty()) {
                                                        sender.sendMessage("§cNo matching players.");
                                                        return 0;
                                                    }
                                                    for (Player player : players) {
                                                        manager.executeNode(dialogue, dialogue.getNode("start"), new TriggerContext(TriggerType.REPLY, player, null, null, null));
                                                        manager.lastAccessibleNode.put(player.getUniqueId(), name + "_start");
                                                    }
                                                    return Command.SINGLE_SUCCESS;
                                                }))))
                        .build()
        );
    }
}
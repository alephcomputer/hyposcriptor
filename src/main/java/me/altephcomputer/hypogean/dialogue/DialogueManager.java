package me.altephcomputer.hypogean.dialogue;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.action.*;
import me.altephcomputer.hypogean.dialogue.action.Random;
import me.altephcomputer.hypogean.dialogue.condition.*;
import me.altephcomputer.hypogean.dialogue.trigger.GlobalLoopTriggers;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.*;

public class DialogueManager implements Listener {
    private static final Map<String, Actionable> actionRegistery = new HashMap<>();
    private static final Map<String, Conditionable> conditionRegistery = new HashMap<>();

    public void registerActionables() {
        register(new Message());
        register(new Command());
        register(new MessageRaw());
        register(new Reply());
        register(new If());
        register(new Loop());
        register(new Loop.LoopEnd());
        register(new Wait());
        register(new For());
        register(new For.EndFor());
        register(new Connect());
        register(new ConnectWait());
        register(new NodeExecute());
        register(new Random());
        register(new Random.RandomEnd());
        register(new Switch());
        register(new Chance());
        register(new QStageComplete());
        register(new Paste());
        register(new GlobalLoopCancel());
        register(new GlobalLoopStart());
        register(new ResetMine());
        register(new ReloadMine());
        register(new VariableSet());
        register(new Shop());
        register(new EnchantGUI());
        register(new IdentifyGUI());
        register(new NPCEnable());
        register(new NPCDisable());
        register(new Particle());
        register(new PlayAnimation());
    }

    public void registerConditionables() {
        register(new HaveItem());
        register(new And());
        register(new Or());
        register(new Comparison());
        register(new Execute());
    }

    public static void register(Actionable actionable) {
        actionRegistery.put(actionable.baseCommand(), actionable);
    }
    public static void register(Conditionable conditionable) { conditionRegistery.put(conditionable.baseCondition(), conditionable); }

    public List<ParsedActionable> parseNodeActions(List<String> dialogueCommands) {
        List<ParsedActionable> actionAndArguments = new ArrayList<>();
        for (String action : dialogueCommands) {
            String[] parts = action.split("::", 2);
            String command = parts[0];
            String arguments = parts.length > 1 ? parts[1] : "";
            Actionable actionable = actionRegistery.get(command);
            actionAndArguments.add(new ParsedActionable(actionable, arguments));
        }

        return actionAndArguments;
    }

    public List<ParsedConditionable> parseNodeConditions(List<String> dialogueConditions) {
        List<ParsedConditionable> conditionAndArguments = new ArrayList<>();
        for (String condition : dialogueConditions) {
            String[] parts = condition.split("::", 2);
            if (parts.length != 2) continue;
            Conditionable conditionable = conditionRegistery.get(parts[0]);
            conditionAndArguments.add(new ParsedConditionable(conditionable, parts[1]));
        }
        return conditionAndArguments;
    }

    public ParsedActionable parseLoneAction(String dialogueCommand) {
        String[] args = dialogueCommand.split("::", 2);
        String command = args[0];
        String arguments = args.length > 1 ? args[1] : "";
        return new ParsedActionable(actionRegistery.get(command), arguments);
    }

    public ParsedConditionable parseLoneCondition(String dialogueCondition) {
        String[] args = dialogueCondition.split("::", 2);
        return new ParsedConditionable(conditionRegistery.get(args[0]), args[1]);
    }

    // this function takes in the actionable itself, and the String that doesn't contain
    // the actionable basecommand.

    // IF::NUMBER::part1::>=/==/<=/!=/>/<::part2::ACTION...
    // ->
    // <(Actionable) IF, "NUMBER::part1::>=/==/<=/!=/>/<::part2::ACTION...">
    public void actionableExecute(ParsedActionable parsedActionable, TalkingContext talkingContext) {
        if (parsedActionable.actionable() != null && talkingContext.getTriggerContext().getTrigger().support(parsedActionable.actionable().type())) {
            parsedActionable.actionable().trigger(talkingContext, parsedActionable.arguments());
        }
    }

    public boolean conditionableCheck(ParsedConditionable parsedConditionable, TriggerContext triggerContext) {
        if (parsedConditionable.conditionable() != null) {
            return parsedConditionable.conditionable().check(triggerContext, parsedConditionable.arguments());
        }
        return false;
    }

    // raw ACTION::ARGS... -> ParsedAction
    public void actionableUnparsedExecute(TalkingContext talkingContext, String args) {
        // similarly, but checked above
        actionableExecute(parseLoneAction(args), talkingContext);
    }

    public boolean conditionableUnparsedCheck(TriggerContext triggerContext, String args) {
        ParsedConditionable parsedConditionable = parseLoneCondition(args);
        // Conditionable need to be checked here to make sure it is supported by the TriggerType
        if (triggerContext.getTrigger().support(parsedConditionable.conditionable().triggerable())) {
            return conditionableCheck(parseLoneCondition(args), triggerContext);
        }
        return false;
    }

    public void executeActions(TalkingContext context, List<ParsedActionable> actions) {
        for (int i = 0; i < actions.size(); i++) {
            ParsedActionable action = actions.get(i);
            if (action.actionable() instanceof SequencedActionable sequenced) {
                if (!context.getTriggerContext().getTrigger().support(sequenced.type())) {
                    continue;
                }
                List<ParsedActionable> remaining = List.copyOf(actions.subList(i + 1, actions.size()));
                sequenced.trigger(context, action.arguments(), remaining);
                return;
            }
            actionableExecute(action, context);
        }
    }


    public void executeNode(@Nullable Dialogue dialogue, @Nullable DialogueNode node, TriggerContext context) {
        TalkingContext talkingContext = new TalkingContext(context, dialogue, node);
        executeActions(talkingContext, node.getDialogueActions());
    }

    public boolean checkConditionForNode(TriggerContext triggerContext, DialogueNode dialogueNode) {
        List<ParsedConditionable> conditions = dialogueNode.getDialogueConditions();
        if (conditions == null || conditions.isEmpty()) {
            return true;
        }

        for (ParsedConditionable condition : conditions) {
            if (triggerContext.getTrigger().support(condition.conditionable().triggerable())) {
                if (conditionableCheck(condition, triggerContext)) {
                    continue;
                }
                return false;
            }
        }
        return true;
    }

    public @Nullable Dialogue getDialogue(String dialogueID) {
        return dialogues.get(dialogueID);
    }

    public final Map<UUID, @Nullable String> lastAccessibleNode = new HashMap<>();

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        lastAccessibleNode.remove(event.getPlayer().getUniqueId());
    }

    public static final Map<String, Dialogue> dialogues = new HashMap<>();

    //dialogueID:
    //NPCname:
    //nodes:
    // - start: (always the default. to initiate a conversation, the plugin will find the node start in the config and execute it.)
    //  - regionContainer: "worldguard region id here" (if empty, return false in the region check)
    //  - actions:
    //   - MESSAGE::test123
    //   - WAIT::40::minecraft:say hi
    //   - LOOP::100::2::REPLY::sayhiback::&d[Hello!]
    //
    // - sayhiback:
    //  - regionContainer:
    //  - actions:
    //   - MESSAGE::Hello, %player%!

    private final File dialogueFolder =
            new File(Hyposcriptor.getInstance().getDataFolder(), "dialogues");

    public void initialize() {
        if (!dialogueFolder.exists()) {
            dialogueFolder.mkdirs();
        }
        loadDialogues();
    }

    // mapping a region to a node whether they be exit or entrance.
    // RegionTriggers will access said Region this way. i can't think of
    // any instance where multiple regions for a node is much necessary
    // other than making new nodes, so this will remain mapped to a singular
    // region everytime.
    public final Map<String, SequencedMap<DialogueNode, String>> enterRegionToNode = new HashMap<>();
    public final Map<String, SequencedMap<DialogueNode, String>> exitRegionToNode = new HashMap<>();
    // global loop, to directly manage said loop.
    // for Hypogean, this server probably onlt need one global loop to one dialogue so
    // i wont be making a Map<Map<Dialogue, DialogueNode>, Integer> here. spam me if
    // this ever go open src though
    public final Map<DialogueNode, Integer> nodeToGlobalTimer = new HashMap<>();
    private final GlobalLoopTriggers globalLoopTriggers = Hyposcriptor.getInstance().getGlobalLoopTriggers();
    // via npc.
    public final Map<String, SequencedMap<DialogueNode, String>> npcToNode = new HashMap<>();

    public void loadDialogues() {
        dialogues.clear();
        enterRegionToNode.clear();
        exitRegionToNode.clear();
        nodeToGlobalTimer.clear();
        npcToNode.clear();
        File[] files = dialogueFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        for (File file : files) {
            FileConfiguration config = YamlConfiguration.loadConfiguration(file);
            String id = file.getName().substring(0, file.getName().lastIndexOf('.'));
            String npc = config.getString("npcName");
            ConfigurationSection nodesSection = config.getConfigurationSection("nodes");
            if (nodesSection == null) {
                continue;
            }
            Map<String, DialogueNode> nodeMap = new HashMap<>();
            for (String nodeID : nodesSection.getKeys(false)) {
                ConfigurationSection nodeSection = nodesSection.getConfigurationSection(nodeID);
                if (nodeSection == null) continue;
                List<ParsedActionable> nodeActionable =
                        parseNodeActions(nodeSection.getStringList("actions"));
                List<ParsedConditionable> nodeConditionable =
                        parseNodeConditions(nodeSection.getStringList("conditions"));
                if (nodeConditionable.isEmpty()) {
                    nodeConditionable = null;
                }
                List<TriggerType> triggerTypes = TriggerType.fromStrings(nodeSection.getStringList("triggers"));
                if (triggerTypes.isEmpty()) {
                    triggerTypes.add(TriggerType.REPLY);
                }
                Set<String> requirements = new HashSet<>();
                for (String require : nodeSection.getStringList("requirementNodes")) {
                    requirements.add(id + "_" + require);
                }
                if (requirements.isEmpty()) {
                    requirements = null;
                }
                DialogueNode node = new DialogueNode(
                        triggerTypes,
                        nodeConditionable,
                        nodeActionable,
                        nodeID,
                        nodeSection.getString("regionContainer"),
                        requirements
                );
                nodeMap.put(nodeID, node);

                // node:
                //  actions: ...
                //  conditions: ...
                //  triggers:
                //   - EXIT_REGION
                //  accessibleRegion: "abc"
                if (triggerTypes.contains(TriggerType.ENTER_REGION)) {
                    String region = nodeSection.getString("accessibleRegion");
                    if (region != null) {
                        SequencedMap<DialogueNode, String> nodeToDialogue = new LinkedHashMap<>();
                        nodeToDialogue.putFirst(node, id);
                        enterRegionToNode.put(region, nodeToDialogue);
                    } else {
                        Bukkit.getLogger().info("no region found in" + nodeID);
                    }
                }
                if (triggerTypes.contains(TriggerType.EXIT_REGION)) {
                    String region = nodeSection.getString("accessibleRegion");
                    if (region != null) {
                        SequencedMap<DialogueNode, String> nodeToDialogue = new LinkedHashMap<>();
                        nodeToDialogue.putFirst(node, id);
                        exitRegionToNode.put(region, nodeToDialogue);
                    } else {
                        Bukkit.getLogger().info("no region found in" + nodeID);
                    }
                }
                // node:
                //  triggers:
                //   - "GLOBAL_LOOP"
                //  globalCooldown: 10 (always in ticks!)
                if (triggerTypes.contains(TriggerType.GLOBAL_LOOP)) {
                    if (nodeSection.contains("globalCooldown")) {
                        int cooldown = nodeSection.getInt("globalCooldown");
                        if (cooldown >= 0) {
                            nodeToGlobalTimer.put(node, cooldown);
                        }
                    }
                }
                if (triggerTypes.contains(TriggerType.NPC)) {
                    if (nodeSection.contains("npcId")) {
                        SequencedMap<DialogueNode, String> nodeToDialogue = new LinkedHashMap<>();
                        nodeToDialogue.putFirst(node, id);
                        npcToNode.put(nodeSection.getString("npcId"), nodeToDialogue);
                    }
                }
            }
            dialogues.put(id, new Dialogue(id, npc, nodeMap));
        }
        globalLoopTriggers.register();
    }
}

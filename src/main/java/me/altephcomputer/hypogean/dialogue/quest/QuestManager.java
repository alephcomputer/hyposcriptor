package me.altephcomputer.hypogean.dialogue.quest;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.*;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;
import me.altephcomputer.hypogean.utils.DisplayUtils;
import me.altephcomputer.hypogean.variable.Variable;
import me.altephcomputer.hypogean.variable.VariableManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.*;

public class QuestManager {
    private final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    private final VariableManager variableManager = Hyposcriptor.getInstance().getVariableManager();
    private final File questFolder = new File(Hyposcriptor.getInstance().getDataFolder(), "quests");
    private final Map<String, Quest> quests = new HashMap<>();
    public void initialize() {
        if (!questFolder.exists()) questFolder.mkdirs();
        loadQuests();
    }

    public void loadQuests() {
        quests.clear();
        File[] files = questFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;
        for (File file : files) {
            FileConfiguration config = YamlConfiguration.loadConfiguration(file);
            String questID = file.getName().substring(0, file.getName().lastIndexOf('.'));
            String displayName = config.getString("displayName", questID);
            String description = config.getString("description");
            ConfigurationSection stagesSection = config.getConfigurationSection("stages");
            if (stagesSection == null) continue;
            Map<Integer, QuestStage> stages = new HashMap<>();
            for (String stageID : stagesSection.getKeys(false)) {
                int stage;
                try {
                    stage = Integer.parseInt(stageID);
                } catch (NumberFormatException exception) {
                    throw new IllegalArgumentException("check stage '" + stageID + "' in quest '" + questID + "'", exception);
                }
                ConfigurationSection stageSection = stagesSection.getConfigurationSection(stageID);
                if (stageSection == null) continue;
                String instruction = stageSection.getString("instruction");
                Location location = parseLocation(stageSection.getString("location"));
                String trigger = stageSection.getString("trigger");
                TriggerType triggerType = trigger != null ? TriggerType.fromString(trigger) : null;
                List<ParsedConditionable> conditions = parseConditions(stageSection.getStringList("conditions"));
                if (conditions.isEmpty()) conditions = null;
                List<ParsedActionable> actions = parseActions(stageSection.getStringList("actions"));
                if (actions.isEmpty()) actions = null;
                stages.put(stage, new QuestStage(stage, instruction, location, triggerType, conditions, actions));
            }
            quests.put(questID, new Quest(questID, displayName, stages, description));
        }
    }

    @Nullable
    private Location parseLocation(@Nullable String value) {
        if (value == null) return null;
        String[] args = value.split(",");
        if (args.length != 4) throw new IllegalArgumentException("check quest location '" + value + "'. Expected: world, x, y, z");
        String worldName = args[0].trim();
        double x;
        double y;
        double z;
        try {
            x = Double.parseDouble(args[1].trim());
            y = Double.parseDouble(args[2].trim());
            z = Double.parseDouble(args[3].trim());
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("check quest location '" + value + "'. Expected: world, x, y, z", exception);
        }
        if (Bukkit.getWorld(worldName) == null) throw new IllegalArgumentException("world '" + worldName + "' does not exist for quest location '" + value + "'");
        return new Location(Bukkit.getWorld(worldName), x, y, z);
    }

    private List<ParsedActionable> parseActions(List<String> actions) {
        List<ParsedActionable> parsed = new ArrayList<>();
        for (String action : actions) {
            ParsedActionable actionable = dialogueManager.parseLoneAction(action);
            if (actionable != null) parsed.add(actionable);
        }
        return parsed;
    }

    private List<ParsedConditionable> parseConditions(List<String> conditions) {
        List<ParsedConditionable> parsed = new ArrayList<>();
        for (String condition : conditions) {
            ParsedConditionable conditionable = dialogueManager.parseLoneCondition(condition);
            if (conditionable != null) parsed.add(conditionable);
        }
        return parsed;
    }

    @Nullable
    public Quest getQuest(String questID) {
        return quests.get(questID);
    }

    public Map<String, Quest> getQuests() {
        return Collections.unmodifiableMap(quests);
    }

    private NamespacedKey questKey(String questID) {
        return new NamespacedKey(Hyposcriptor.getInstance(), "quest_" + questID);
    }

    private PersistentDataContainer container(Player player) {
        return player.getPersistentDataContainer();
    }

    public int getStage(Player player, String questID) {
        Integer stage = container(player).get(questKey(questID), PersistentDataType.INTEGER);
        return stage == null ? 0 : stage;
    }

    public void setStage(Player player, String questID, int stage) {
        container(player).set(questKey(questID), PersistentDataType.INTEGER, stage);
    }

    public boolean hasQuest(Player player, String questID) {
        return container(player).has(questKey(questID), PersistentDataType.INTEGER);
    }

    public boolean isCompleted(Player player, String questID) {
        Quest quest = quests.get(questID);
        if (quest == null || quest.getStages().isEmpty()) return false;
        return getStage(player, questID) >= Collections.max(quest.getStages().keySet());
    }

    public void removeQuest(Player player, String questID) {
        container(player).remove(questKey(questID));
    }

    public void completeStage(Player player, Quest quest, QuestStage questStage, TriggerContext triggerContext) {
        int currentStage = getStage(player, quest.getQuestID());
        int expectedStage = currentStage + 1;
        if (questStage.getStage() != expectedStage) return;
        if (questStage.getTriggerType() != triggerContext.getTrigger()) return;
        TalkingContext talkingContext = new TalkingContext(triggerContext, null, null);
        List<ParsedConditionable> conditions = questStage.getConditions();
        if (conditions != null && !conditions.isEmpty()) {
            for (ParsedConditionable condition : conditions) {
                if (triggerContext.getTrigger().support(condition.conditionable().triggerable()) && !dialogueManager.conditionableCheck(condition, triggerContext)) {
                    if (quest.getStages().get(1) == questStage) {
                        DisplayUtils.sendColorMessage(player, "&cYou don't have the necessary requirements to start this quest!");
                    }
                    return;
                }
            }
        }
        List<ParsedActionable> actions = questStage.getActions();
        if (actions != null) {
            for (ParsedActionable action : actions) {
                if (action == null || action.actionable() == null) continue;
                if (!triggerContext.getTrigger().support(action.actionable().type())) continue;
                dialogueManager.actionableExecute(action, talkingContext);
            }
        }
        setStage(player, quest.getQuestID(), questStage.getStage());
    }

    @Nullable
    public QuestStage getCurrentStage(Player player, String questID) {
        Quest quest = quests.get(questID);
        if (quest == null) return null;
        int currentStage = getStage(player, questID);
        if (currentStage <= 0) return null;
        return quest.getStages().get(currentStage);
    }

    @Nullable
    public QuestStage getNextStage(Player player, String questID) {
        Quest quest = quests.get(questID);
        if (quest == null) return null;
        int nextStage = getStage(player, questID) + 1;
        return quest.getStages().get(nextStage);
    }

    //ai gen debug code
    public void debugQuest(Player player, String questID) {
        Quest quest = getQuest(questID);
        player.sendMessage("§8§m--------------------------------");
        player.sendMessage("§e§lQUEST DEBUG");
        player.sendMessage("§7Player: §f" + player.getName());
        player.sendMessage("§7Quest ID: §f" + questID);
        if (quest == null) {
            player.sendMessage("§cQuest does not exist.");
            player.sendMessage("§8§m--------------------------------");
            return;
        }
        int currentStage = getStage(player, questID);
        player.sendMessage("§7Display Name: §f" + quest.getDisplayName());
        player.sendMessage("§7Description: §f" + (quest.getDescription() != null ? quest.getDescription() : "§8<none>"));
        player.sendMessage("§7Stored Stage: §f" + currentStage);
        player.sendMessage("§7Completed: §f" + (isCompleted(player, questID) ? "§atrue" : "§cfalse"));
        debugStage(player, "CURRENT STAGE", getCurrentStage(player, questID));
        debugStage(player, "NEXT STAGE", getNextStage(player, questID));
        player.sendMessage("§8§m--------------------------------");
    }

    private void debugStage(Player player, String title, @Nullable QuestStage stage) {
        player.sendMessage("");
        player.sendMessage("§e§l" + title);
        if (stage == null) {
            player.sendMessage("§8<none>");
            return;
        }
        player.sendMessage("§7Stage: §f" + stage.getStage());
        String instruction = stage.getInstruction();
        player.sendMessage("§7Instruction: §f" + (instruction != null ? instruction : "§8<none>"));
        Location location = stage.getLocation();
        if (location != null) {
            player.sendMessage("§7Location: §f" + location.getWorld().getName() + " §7(" + format(location.getX()) + "§7, " + format(location.getY()) + "§7, " + format(location.getZ()) + "§7)");
        } else {
            player.sendMessage("§7Location: §8<none>");
        }
        TriggerType triggerType = stage.getTriggerType();
        player.sendMessage("§7Trigger: §f" + (triggerType != null ? triggerType : "§8<none>"));
        List<ParsedConditionable> conditions = stage.getConditions();
        if (conditions == null || conditions.isEmpty()) {
            player.sendMessage("§7Conditions: §8<none>");
        } else {
            player.sendMessage("§7Conditions §8(" + conditions.size() + "):");
            for (int i = 0; i < conditions.size(); i++) player.sendMessage("  §8[" + i + "] §f" + conditions.get(i));
        }
        List<ParsedActionable> actions = stage.getActions();
        if (actions == null || actions.isEmpty()) {
            player.sendMessage("§7Actions: §8<none>");
        } else {
            player.sendMessage("§7Actions §8(" + actions.size() + "):");
            for (int i = 0; i < actions.size(); i++) player.sendMessage("  §8[" + i + "] §f" + actions.get(i));
        }
    }

    private String format(double value) {
        if (value == Math.floor(value)) return String.format("%.0f", value);
        return String.format("%.2f", value);
    }

    public String getSelectedQuest(Player player) {
        return variableManager.get(player, Variable.SELECTED_QUEST).toString();
    }

    public void setSelectedQuest(Player player, String questID) {
        Quest quest = quests.get(questID);
        if (quest != null) {
            variableManager.set(player, Variable.SELECTED_QUEST, questID); // type safe
        } else {
            Bukkit.getLogger().info("bs quest set at " + questID);
        }
    }
}

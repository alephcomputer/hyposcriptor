package me.altephcomputer.hypogean.dialogue.trigger;

import io.papermc.paper.event.player.PlayerCustomClickEvent;
import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.Dialogue;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.DialogueNode;
import me.altephcomputer.hypogean.dialogue.TriggerContext;
import me.altephcomputer.hypogean.utils.DisplayUtils;
import me.altephcomputer.hypogean.utils.WorldGuardUtils;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.nbt.CompoundBinaryTag;
import net.kyori.adventure.nbt.TagStringIO;
import net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.UUID;

public class ReplyCommand implements Listener {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    /*
    @EventHandler(priority = EventPriority.LOWEST)
    public void onDialogueAccess(PlayerCommandPreprocessEvent event) {
        String[] args = event.getMessage().split(" ", 2);
        if (args.length < 2) return;
        if (!args[0].equalsIgnoreCase("/trigger")) {
            return;
        }
        String dialogueAndNode = args[1];
        // example : /trigger [dialogueID]<>[nodeID]
        String[] split = dialogueAndNode.split("<>");
        if (split.length != 2) return;
        Dialogue dialogue = dialogueManager.getDialogue(split[0]);
        if (dialogue == null) {
            return;
        }

        DialogueNode node = dialogue.getNode(split[1]);
        if (node == null) {
            return;
        }

        if (!node.getTriggerTypes().contains(TriggerType.REPLY)) {
            return;
        }

        Player player = event.getPlayer();
        //TESTTT
        TriggerContext triggerContext = new TriggerContext(TriggerType.REPLY, player, null, null, null);
        if (!dialogueManager.checkConditionForNode(triggerContext, node) && node.getDialogueConditions() != null) {
            DisplayUtils.sendColorMessage(player, "&cYou do not meet the requirement for this interaction.");
            event.setCancelled(true);
            return;
        }
        //TESTTT

        // if nodeID is "start", jump to execution. if it is not "start", check if node
        // is requireable, and then if the player key has a value, and then if not then
        // bullshit idk
        TalkingContext talkingContext = new TalkingContext(triggerContext, dialogue, node);
        if (!node.getNodeID().equals("start") && node.getRequirementNodeID() != null) {
            String lastNode = dialogueManager.lastAccessibleNode.get(player.getUniqueId());

            if (node.getRequirementNodeID() != null
                    && (lastNode == null
                    || !node.getRequirementNodeID().contains(lastNode))) {
                event.setCancelled(true);
                DisplayUtils.sendColorMessage(player, "&cYou don't meet the requirements for this action.");
                return;
            }
        }
        if (node.getRegionContainer() != null &&
                !WorldGuardUtils.isPlayerInRegion(event.getPlayer(), node.getRegionContainer())) {
            DisplayUtils.sendColorMessage(player, "&cYou are too far from them.");
            return;
        }
        event.setCancelled(true);
        dialogueManager.lastAccessibleNode.put(event.getPlayer().getUniqueId(),
                dialogue.getDialogueID() + "_" + node.getNodeID());

        dialogueManager.executeNode(dialogue, node, triggerContext);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDialogueAccess(AsyncPlayerChatEvent event) {
        String message = event.getMessage();
        if (!message.regionMatches(true, 0, "trigger:", 0, 8)) {
            return;
        }
        String dialogueAndNode = message.substring(8);
        // example : trigger:[dialogueID]<>[nodeID]
        String[] split = dialogueAndNode.split("<>");
        if (split.length != 2) return;
        Dialogue dialogue = dialogueManager.getDialogue(split[0]);
        if (dialogue == null) {
            return;
        }

        DialogueNode node = dialogue.getNode(split[1]);
        if (node == null) {
            return;
        }

        if (!node.getTriggerTypes().contains(TriggerType.REPLY)) {
            return;
        }

        Player player = event.getPlayer();
        //TESTTT
        TriggerContext triggerContext = new TriggerContext(TriggerType.REPLY, player, null, null, null);
        if (!dialogueManager.checkConditionForNode(triggerContext, node) && node.getDialogueConditions() != null) {
            DisplayUtils.sendColorMessage(player, "&cYou do not meet the requirement for this interaction.");
            event.setCancelled(true);
            return;
        }
        //TESTTT

        // if nodeID is "start", jump to execution. if it is not "start", check if node
        // is requireable, and then if the player key has a value, and then if not then
        // bullshit idk
        TalkingContext talkingContext = new TalkingContext(triggerContext, dialogue, node);
        if (!node.getNodeID().equals("start") && node.getRequirementNodeID() != null) {
            String lastNode = dialogueManager.lastAccessibleNode.get(player.getUniqueId());

            if (node.getRequirementNodeID() != null
                    && (lastNode == null
                    || !node.getRequirementNodeID().contains(lastNode))) {
                event.setCancelled(true);
                DisplayUtils.sendColorMessage(player, "&cYou don't meet the requirements for this action.");
                return;
            }
        }
        if (node.getRegionContainer() != null &&
                !WorldGuardUtils.isPlayerInRegion(player, node.getRegionContainer())) {
            DisplayUtils.sendColorMessage(player, "&cYou are too far from them.");
            return;
        }
        event.setCancelled(true);
        Bukkit.getScheduler().runTask(Hyposcriptor.getInstance(), () -> {
            dialogueManager.lastAccessibleNode.put(player.getUniqueId(),
                    dialogue.getDialogueID() + "_" + node.getNodeID());

            dialogueManager.executeNode(dialogue, node, triggerContext);
        });
    */

    @EventHandler(priority = EventPriority.LOWEST)
    public void onDialogueAccess(PlayerCustomClickEvent event) {
        if (!event.getIdentifier().equals(Key.key("hypogean", "reply"))) return;
        BinaryTagHolder tag = event.getTag();
        if (tag == null) return;
        CompoundBinaryTag data;
        try {
            data = TagStringIO.tagStringIO().asCompound(tag.string());
        } catch (Exception e) {
            return;
        }
        String uuidString = data.getString("uuid");
        String dialogueID = data.getString("dialogue");
        String nodeID = data.getString("node");
        if (uuidString == null || dialogueID == null || nodeID == null) return;
        Player player;
        try {
            player = Bukkit.getPlayer(UUID.fromString(uuidString));
        } catch (IllegalArgumentException e) {
            return;
        }
        if (player == null || !player.isOnline()) return;
        Dialogue dialogue = dialogueManager.getDialogue(dialogueID);
        if (dialogue == null) return;
        DialogueNode node = dialogue.getNode(nodeID);
        if (node == null) return;
        if (!node.getTriggerTypes().contains(TriggerType.REPLY)) return;
        TriggerContext triggerContext = new TriggerContext(TriggerType.REPLY, player, null, null, null);
        if (!dialogueManager.checkConditionForNode(triggerContext, node) && node.getDialogueConditions() != null) {
            DisplayUtils.sendColorMessage(player, "&cYou do not meet the requirement for this interaction.");
            return;
        }
        if (!node.getNodeID().equals("start") && node.getRequirementNodeID() != null && !node.getRequirementNodeID().isEmpty()) {
            String lastNode = dialogueManager.lastAccessibleNode.get(player.getUniqueId());
            if (lastNode == null || !node.getRequirementNodeID().contains(lastNode)) {
                DisplayUtils.sendColorMessage(player, "&cYou don't meet the requirements for this action.");
                return;
            }
        }
        if (node.getRegionContainer() != null && !WorldGuardUtils.isPlayerInRegion(player, node.getRegionContainer())) {
            DisplayUtils.sendColorMessage(player, "&cYou are too far from them.");
            return;
        }
        Bukkit.getScheduler().runTask(Hyposcriptor.getInstance(), () -> {
            dialogueManager.lastAccessibleNode.put(player.getUniqueId(),
                    dialogue.getDialogueID() + "_" + node.getNodeID());
            dialogueManager.executeNode(dialogue, node, triggerContext);
        });
    }
}

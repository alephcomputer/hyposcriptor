package me.altephcomputer.hypogean.dialogue.trigger;

import de.oliver.fancynpcs.api.events.NpcInteractEvent;
import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.Dialogue;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.DialogueNode;
import me.altephcomputer.hypogean.dialogue.TriggerContext;
import me.altephcomputer.hypogean.utils.DisplayUtils;
import me.altephcomputer.hypogean.utils.WorldGuardUtils;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.SequencedMap;

public class NPCTrigger implements Listener {
    // specifically for fancynpcs
    private final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();

    @EventHandler
    public void onInteract(NpcInteractEvent event) {
        if (event.getNpc().getData().getLocation().distance(event.getPlayer().getLocation()) > 6) {
            event.getPlayer().sendMessage("yo shit logged");
            event.setCancelled(true);
            return;
        }

        SequencedMap<DialogueNode, String> nodeAndDialogue = dialogueManager.npcToNode.get(event.getNpc().getData().getName());
        DialogueNode node = nodeAndDialogue.sequencedKeySet().getFirst();
        if (node == null) {
            Bukkit.getLogger().info("npc wrong");
            return;
        }

        Dialogue dialogue = dialogueManager.getDialogue(nodeAndDialogue.get(node));
        TriggerContext triggerContext = new TriggerContext(
                TriggerType.NPC,
                event.getPlayer(),
                null,
                null,
                null);

        if (!dialogueManager.checkConditionForNode(triggerContext, node) && node.getDialogueConditions() != null) {
            return;
        }

        dialogueManager.lastAccessibleNode.put(event.getPlayer().getUniqueId(),
                dialogue.getDialogueID() + "_" + node.getNodeID());

        /*
        for (ParsedActionable action : node.getDialogueActions()) {
            dialogueManager.actionableExecute(action, talkingContext);
        }
         */

        if (node.getRegionContainer() != null && !WorldGuardUtils.isPlayerInRegion(event.getPlayer(), node.getRegionContainer())) {
            DisplayUtils.sendColorMessage(event.getPlayer(), "&cYou are too far from them.");
            return;
        }

        dialogueManager.executeNode(dialogue, node, triggerContext);
    }
}

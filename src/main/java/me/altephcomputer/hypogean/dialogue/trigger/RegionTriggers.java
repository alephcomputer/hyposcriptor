package me.altephcomputer.hypogean.dialogue.trigger;

import com.sk89q.worldedit.util.Location;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.session.MoveType;
import com.sk89q.worldguard.session.Session;
import com.sk89q.worldguard.session.handler.Handler;
import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.*;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.SequencedMap;
import java.util.Set;

public class RegionTriggers extends Handler {
    private final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    public static final Factory FACTORY = new Factory();

    public RegionTriggers(Session session) {
        super(session);
    }

    public static class Factory extends Handler.Factory<RegionTriggers> {
        @Override
        public RegionTriggers create(Session session) {
            return new RegionTriggers(session);
        }
    }

    @Override
    public boolean onCrossBoundary(LocalPlayer localPlayer,
                                   Location from,
                                   Location to,
                                   ApplicableRegionSet toSet,
                                   Set<ProtectedRegion> entered,
                                   Set<ProtectedRegion> exited,
                                   MoveType moveType) {

        Player player = Bukkit.getPlayer(localPlayer.getUniqueId());
        if (player == null) return true;

        for (ProtectedRegion region : entered) {
            String regionID = region.getId();
            if (dialogueManager.enterRegionToNode.containsKey(regionID)) {
                SequencedMap<DialogueNode, String> nodeAndDialogue = dialogueManager.enterRegionToNode.get(regionID);
                DialogueNode node = nodeAndDialogue.sequencedKeySet().getFirst();
                Dialogue dialogue = dialogueManager.getDialogue(nodeAndDialogue.get(node));
                if (node != null) {
                    TriggerContext triggerContext = new TriggerContext(
                            TriggerType.ENTER_REGION,
                            player,
                            null,
                            null,
                            null);

                    if (!dialogueManager.checkConditionForNode(triggerContext, node) && node.getDialogueConditions() != null) {
                        continue;
                    }

                    TalkingContext talkingContext = new TalkingContext(
                            triggerContext,
                            dialogue,
                            node);

                    dialogueManager.lastAccessibleNode.put(player.getUniqueId(),
                            dialogue.getDialogueID() + "_" + node.getNodeID());

                    for (ParsedActionable action : node.getDialogueActions()) {
                        dialogueManager.actionableExecute(action, talkingContext);
                    }
                }
            }
        }

        for (ProtectedRegion region : exited) {
            String regionID = region.getId();
            if (dialogueManager.exitRegionToNode.containsKey(regionID)) {
                SequencedMap<DialogueNode, String> nodeAndDialogue = dialogueManager.exitRegionToNode.get(regionID);
                DialogueNode node = nodeAndDialogue.sequencedKeySet().getFirst();
                Dialogue dialogue = dialogueManager.getDialogue(nodeAndDialogue.get(node));
                if (node != null) {
                    TriggerContext triggerContext = new TriggerContext(
                            TriggerType.EXIT_REGION,
                            player,
                            null,
                            null,
                            null);

                    if (!dialogueManager.checkConditionForNode(triggerContext, node) && node.getDialogueConditions() != null) {
                        continue;
                    }

                    dialogueManager.lastAccessibleNode.put(player.getUniqueId(),
                            dialogue.getDialogueID() + "_" + node.getNodeID());

                    /*
                    for (ParsedActionable action : node.getDialogueActions()) {
                        dialogueManager.actionableExecute(action, talkingContext);
                    }
                     */

                    dialogueManager.executeNode(dialogue, node, triggerContext);
                }
            }
        }
        return true;
    }



    /*
    @Override
    public void uninitialize(LocalPlayer player,
                             Location current,
                             ApplicableRegionSet set) {


    }
     */
}

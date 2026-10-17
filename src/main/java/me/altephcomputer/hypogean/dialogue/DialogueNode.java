package me.altephcomputer.hypogean.dialogue;

import lombok.Getter;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

public class DialogueNode {

    @Nullable
    @Getter
    private final List<TriggerType> triggerTypes;
    @Nullable
    @Getter
    private final List<ParsedConditionable> dialogueConditions;
    // works the same way as Actionables
    @Getter
    private final List<ParsedActionable> dialogueActions;
    // dialogue actions are either of type MESSAGE, REPLY or ACTION.
    // all actions will be collected under the format:
    // - MESSAGE::...
    // - MESSAGERAW::...
    // - REPLY:NODE::...
    // - ACTION::...

    // - IF::NUMBER::part1::>=/==/<=/!=/>/<::part2::ACTION...
    // - IF::BOOLEAN::part::ACTION...
    // - IF::STRING::part1::==/!=::part2::ACTION...

    // actions are of course, ran through PAPI under the event.getPlayer() scope,
    // and then run through Bukkit.dispatchCommand. Commands that might be heavy
    // will recieve another pointer in the enum list.
    // i should also add WAIT:... not sure how yet.
    @Getter
    private final String nodeID;
    // upon activating a node, the player will be assigned the nodeID to a map.
    @Getter
    @Nullable
    private final String regionContainer;
    // whether or not this node MUST be in a worldguard region. what might that region be?

    // if this is null then node is not containable
    @Nullable
    @Getter
    private final Set<String> requirementNodeID;
    // for nodeID "start", the requirementNode will always return null. if a DialogueNode has
    // requirement of type null, the requirement will simply be unchecked.

    // also, a cheeky way to implement requirement, and still not letting a node know what its
    // parent nodes are internally. this surprisingly allows for recursions, which i dont mind

    public DialogueNode(@Nullable List<TriggerType> triggerTypes,
                        @Nullable List<ParsedConditionable> dialogueConditions,
                        List<ParsedActionable> dialogueActions,
                        String nodeID,
                        @Nullable String regionContainer,
                        @Nullable Set<String> requirementNodeID) {
        this.triggerTypes = triggerTypes;
        this.dialogueConditions = dialogueConditions;
        this.dialogueActions = dialogueActions;
        this.nodeID = nodeID;
        this.regionContainer = regionContainer;
        this.requirementNodeID = requirementNodeID;
    }
}
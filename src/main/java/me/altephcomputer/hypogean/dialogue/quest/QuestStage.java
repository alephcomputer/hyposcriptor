package me.altephcomputer.hypogean.dialogue.quest;

import lombok.Getter;
import me.altephcomputer.hypogean.dialogue.ParsedActionable;
import me.altephcomputer.hypogean.dialogue.ParsedConditionable;
import me.altephcomputer.hypogean.dialogue.trigger.TriggerType;
import org.bukkit.Location;

import javax.annotation.Nullable;
import java.util.List;

public class QuestStage {
    @Getter
    private final int stage;
    @Nullable
    @Getter
    private final String instruction;
    // the printable instruction when the player request for this stage.
    @Nullable
    @Getter
    private final Location location;
    @Nullable
    @Getter
    private final TriggerType triggerType;
    // the way to complete this questpointer.
    @Nullable
    @Getter
    private final List<ParsedConditionable> conditions;
    @Nullable
    @Getter
    private final List<ParsedActionable> actions;

    public QuestStage(int stage,
                      @Nullable String instruction,
                      @Nullable Location location,
                      @Nullable TriggerType triggerType,
                      @Nullable List<ParsedConditionable> conditions,
                      @Nullable List<ParsedActionable> actions) {
        this.stage = stage;
        this.instruction = instruction;
        this.location = location;
        this.triggerType = triggerType;
        this.conditions = conditions;
        this.actions = actions;
    }
}

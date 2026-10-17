package me.altephcomputer.hypogean.dialogue.quest;

import lombok.Getter;

import javax.annotation.Nullable;
import java.util.Map;

public class Quest {
    @Getter
    private final String displayName;
    @Getter
    private final String questID;
    @Getter
    private final Map<Integer, QuestStage> stages;
    @Nullable
    @Getter
    private final String description;
    // displayed desc

    public Quest(String questID,
                 String displayName,
                 Map<Integer, QuestStage> stages,
                 @Nullable String description) {
        this.questID = questID;
        this.displayName = displayName;
        this.stages = stages;
        this.description = description;
    }

    public QuestStage getQuestStage(int stage) {
        return stages.get(stage);
    }
}

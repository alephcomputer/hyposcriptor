package me.altephcomputer.hypogean.dialogue.trigger;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

public enum TriggerType {

    // special type only for quests and nodes executed through nodeexecute :
    ACTIONABLE("ACTIONABLE", "ENTITY", "ITEM", "BLOCK", "PLAYER"),
    // special type only passable through a few specific Actionables. please pay
    // careful attention to using this: stuff like COMMAND:: for example are good
    // to be used. this is marked Player, but it is actually not Playered.
    GLOBAL_LOOP("GLOBAL_LOOP", "PLAYER"),
    REPLY("REPLY", "PLAYER"),
    NPC("NPC", "PLAYER"),
    ENTER_REGION("ENTER_REGION","PLAYER"),
    EXIT_REGION("EXIT_REGION","PLAYER"),
    KILL("KILL","PLAYER", "ENTITY");

    @Getter
    private final Triggerable[] triggerables;
    @Getter
    private final String type;

    TriggerType(String type, String... triggerables) {
        this.type = type;
        this.triggerables = new Triggerable[triggerables.length];

        for (int i = 0; i < triggerables.length; i++) {
            this.triggerables[i] = Triggerable.fromString(triggerables[i]);
        }
    }

    public static TriggerType fromString(String type) {
        for (TriggerType triggerType : values()) {
            if (triggerType.type.equalsIgnoreCase(type)) {
                return triggerType;
            }
        }
        return null;
    }

    public static List<TriggerType> fromStrings(List<String> types) {
        List<TriggerType> triggerTypes = new ArrayList<>(List.of());
        for (String type : types) {
            triggerTypes.add(fromString(type));
        }
        return triggerTypes;
    }

    public boolean support(Triggerable triggerable) {
        for (Triggerable type : triggerables) {
            if (type == triggerable) {
                return true;
            }
        }

        return false;
    }

    public enum Triggerable {
        PLAYER,
        ENTITY,
        BLOCK,
        ITEM;

        public static Triggerable fromString(String value) {
            for (Triggerable triggerable : values()) {
                if (triggerable.name().equalsIgnoreCase(value)) {
                    return triggerable;
                }
            }

            return null;
        }
    }
}
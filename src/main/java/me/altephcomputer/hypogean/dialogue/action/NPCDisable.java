package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.utils.NPCUtils;

import java.util.List;

public class NPCDisable implements Actionable {
    @Override
    public String baseCommand() {
        return "NPCDISABLE";
    }

    // NPCDISABLE::NPC1,NPC2,NPC3 ...
    // -> NPC1,NPC2,NPC3...
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        if (arguments.contains(",")) {
            String[] npcs = arguments.split(",");
            NPCUtils.disableAndUpdateNPCInBatch(talkingContext.getTriggerContext().getPlayer(), List.of(npcs));
        } else {
            NPCUtils.disableAndUpdateNPC(talkingContext.getTriggerContext().getPlayer(), arguments);
        }
    }
}

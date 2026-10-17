package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.utils.NPCUtils;

import java.util.List;

public class NPCEnable implements Actionable {
    @Override
    public String baseCommand() {
        return "NPCENABLE";
    }

    // NPCENABLE::NPC1,NPC2,NPC3 ...
    // -> NPC1,NPC2,NPC3...
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        if (arguments.contains(",")) {
            String[] npcs = arguments.split(",");
            NPCUtils.enableAndUpdateNPCInBatch(talkingContext.getTriggerContext().getPlayer(), List.of(npcs));
        } else {
            NPCUtils.enableAndUpdateNPC(talkingContext.getTriggerContext().getPlayer(), arguments);
        }
    }
}

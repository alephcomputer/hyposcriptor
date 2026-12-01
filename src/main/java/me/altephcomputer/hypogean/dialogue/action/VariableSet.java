package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.variable.Variable;
import me.altephcomputer.hypogean.variable.VariableManager;
import org.bukkit.persistence.PersistentDataType;

public class VariableSet implements Actionable {
    final VariableManager variableManager = Hyposcriptor.getInstance().getVariableManager();
    @Override
    public String baseCommand() {
        return "VARIABLESET";
    }

    // VARIABLESET::ID::VALUE
    // -> ID::VALUE
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        String[] args = arguments.split("::");
        Variable variable = Variable.fromKey(args[0]);
        if (variable == null) {
            throw new RuntimeException("dont enter bullshit at " + talkingContext.getDialogue().getDialogueID() + "_" + talkingContext.getNode().getNodeID());
        }

        if (variable.type() == PersistentDataType.BOOLEAN || variable.type() == PersistentDataType.BYTE) {
            if (args[1].equalsIgnoreCase("true")) {
                variableManager.set(talkingContext.getTriggerContext().getPlayer(), variable, true);
                return;
            } else if (args[1].equalsIgnoreCase("false")) {
                variableManager.set(talkingContext.getTriggerContext().getPlayer(), variable, false);
                return;
            }
            throw new RuntimeException("boolean at " + talkingContext.getDialogue().getDialogueID() + "_" + talkingContext.getNode().getNodeID());
        } else if (variable.type() == PersistentDataType.INTEGER) {
            int value = Integer.parseInt(args[1]);
            variableManager.set(talkingContext.getTriggerContext().getPlayer(), variable, value);
        } else if (variable.type() == PersistentDataType.STRING) {
            variableManager.set(talkingContext.getTriggerContext().getPlayer(), variable, args[1]);
        } else if (variable.type() == PersistentDataType.DOUBLE) {
            double value = Double.parseDouble(args[1]);
            variableManager.set(talkingContext.getTriggerContext().getPlayer(), variable, value);
        }
    }
}

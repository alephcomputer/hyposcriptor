package me.altephcomputer.hypogean.dialogue.action;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.TalkingContext;
import me.altephcomputer.hypogean.variable.Variable;
import me.altephcomputer.hypogean.variable.VariableManager;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

public class If implements Actionable {
    final DialogueManager dialogueManager = Hyposcriptor.getInstance().getDialogueManager();
    final VariableManager variableManager = Hyposcriptor.getInstance().getVariableManager();
    @Override
    public String baseCommand() {
        return "IF";
    }

    // %string% will be PAPI parsed, while $string$ will be parsed as PDC variables from the player scope.
    @Override
    public void trigger(TalkingContext talkingContext, String arguments) {
        // - INTEGER::part1::>=/==/<=/!=/>/<::part2::ACTION... (ommited IF)
        String[] args = arguments.split("::");
        switch (args[0]) {
            case "NUMBER":
                double part1 = parseNumber(talkingContext, args[1]);
                double part2 = parseNumber(talkingContext, args[3]);

                if (comparison(part1, part2, args[2])) {
                    // shoot the String[] parts = line.split("::", 5); to dialgouemanager and check to execute it
                    String[] finalargs = arguments.split("::", 5);
                    dialogueManager.actionableUnparsedExecute(talkingContext, finalargs[4]);
                }
                break;
            case "STRING":
                // STRING::part1::==/!=::part2::ACTION...
                String partone = parseString(talkingContext, args[1]);
                String parttwo = parseString(talkingContext, args[3]);

                if (args[2].equals("==")) {
                    if (partone.equals(parttwo)) {
                        // shoot to dia manager at line.split("::", 5)
                        String[] finalargs = arguments.split("::", 5);
                        dialogueManager.actionableUnparsedExecute(talkingContext, finalargs[4]);
                    }
                } else if (args[2].equals("!=")) {
                    if (!partone.equals(parttwo)) {
                        // shoot to dia manager at line.split("::", 5)
                        String[] finalargs = arguments.split("::", 5);
                        dialogueManager.actionableUnparsedExecute(talkingContext, finalargs[4]);
                    }
                }
                break;
            case "BOOLEAN":
                // BOOLEAN::part::ACTION...
                if (parseBoolean(talkingContext, args[1])) {
                    // shoot to dia manager at line.split("::", 3)
                    String[] finalargs = arguments.split("::", 3);
                    dialogueManager.actionableUnparsedExecute(talkingContext, finalargs[2]);
                }
                break;
        }
    }

    private boolean comparison(double part1, double part2, String comparator) {
        switch (comparator) {
            case "==":
                return part1 == part2;
            case ">=":
                return part1 >= part2;
            case "<=":
                return part1 <= part2;
            case "!=":
                return part1 != part2;
            case ">":
                return part1 > part2;
            case "<":
                return part1 < part2;
            default:
                return false;
        }
    }

    private double parseNumber(TalkingContext talkingContext, String value) {
        Player player = talkingContext.getTriggerContext().getPlayer();

        if (value.startsWith("%") && value.endsWith("%")) {
            value = PlaceholderAPI.setPlaceholders(player, value);
        } else if (value.startsWith("$") && value.endsWith("$")) {
            String variableKey = value.substring(1, value.length() - 1);

            Variable variable = Variable.fromKey(variableKey);
            if (variable == null) {
                throw new IllegalArgumentException("no variable at " + talkingContext.getDialogue().getDialogueID() + " " + variableKey);
            }

            value = String.valueOf(variableManager.get(player, variable));
        }

        return Double.parseDouble(value);
    }

    private String parseString(TalkingContext talkingContext, String value) {
        Player player = talkingContext.getTriggerContext().getPlayer();

        if (value.startsWith("%") && value.endsWith("%")) {
            return PlaceholderAPI.setPlaceholders(player, value);
        }

        if (value.startsWith("$") && value.endsWith("$")) {
            String variableKey = value.substring(1, value.length() - 1);

            Variable variable = Variable.fromKey(variableKey);
            if (variable == null) {
                throw new IllegalArgumentException("no variable at " + talkingContext.getDialogue().getDialogueID() + " " + variableKey);
            }

            return String.valueOf(variableManager.get(player, variable));
        }

        return value;
    }

    private boolean parseBoolean(TalkingContext talkingContext, String value) {
        Player player = talkingContext.getTriggerContext().getPlayer();

        if (value.startsWith("%") && value.endsWith("%")) {
            value = PlaceholderAPI.setPlaceholders(player, value);
        } else if (value.startsWith("$") && value.endsWith("$")) {
            String variableKey = value.substring(1, value.length() - 1);

            Variable variable = Variable.fromKey(variableKey);
            if (variable == null) {
                throw new IllegalArgumentException("no variable at " + talkingContext.getDialogue().getDialogueID() + " " + variableKey);
            }

            value = String.valueOf(variableManager.get(player, variable));
        }

        value = value.trim();

        if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("yes")) {
            return true;
        }

        if (value.equalsIgnoreCase("false") || value.equalsIgnoreCase("no")) {
            return false;
        }
        return false;
    }
}

package me.altephcomputer.hypogean.dialogue.condition;

import me.altephcomputer.hypogean.Hyposcriptor;
import me.altephcomputer.hypogean.dialogue.TriggerContext;
import me.altephcomputer.hypogean.variable.Variable;
import me.altephcomputer.hypogean.variable.VariableManager;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

public class Comparison implements Conditionable {
    final VariableManager variableManager = Hyposcriptor.getInstance().getVariableManager();

    @Override
    public String baseCondition() {
        return "COMPARE";
    }

    // COMPARE::STRING/NUMBER::part1::>/>=/</<=/==/!=::part2
    @Override
    public boolean check(TriggerContext triggerContext, String argument) {
        String[] args = argument.split("::");

        switch (args[0]) {
            case "NUMBER":
                double part1 = parseNumber(triggerContext, args[1]);
                double part2 = parseNumber(triggerContext, args[3]);

                return comparison(part1, part2, args[2]);

            case "STRING":
                String stringPart1 = parseString(triggerContext, args[1]);
                String stringPart2 = parseString(triggerContext, args[3]);

                if (args[2].equals("==")) {
                    if (stringPart1.equals(stringPart2)) {
                        return true;
                    }
                } else if (args[2].equals("!=")) {
                    if (!stringPart1.equals(stringPart2)) {
                        return true;
                    }
                }
                break;

            case "BOOLEAN":
                if (parseBoolean(triggerContext, args[1])) {
                    return true;
                }
                break;
        }

        return false;
    }

    private boolean comparison(double part1, double part2, String comparator) {
        if (comparator.equals("==")) {
            return part1 == part2;
        } else if (comparator.equals(">=")) {
            return part1 >= part2;
        } else if (comparator.equals("<=")) {
            return part1 <= part2;
        } else if (comparator.equals("!=")) {
            return part1 != part2;
        } else if (comparator.equals(">")) {
            return part1 > part2;
        } else if (comparator.equals("<")) {
            return part1 < part2;
        }

        return false;
    }

    private double parseNumber(TriggerContext triggerContext, String value) {
        Player player = triggerContext.getPlayer();

        if (value.startsWith("%") && value.endsWith("%")) {
            value = PlaceholderAPI.setPlaceholders(player, value);
        } else if (value.startsWith("$") && value.endsWith("$")) {
            String variableKey = value.substring(1, value.length() - 1);

            Variable variable = Variable.fromKey(variableKey);
            if (variable == null) {
                throw new IllegalArgumentException(
                        "no variable at " + variableKey
                );
            }

            value = String.valueOf(variableManager.get(player, variable));
        }

        return Double.parseDouble(value);
    }

    private String parseString(TriggerContext triggerContext, String value) {
        Player player = triggerContext.getPlayer();

        if (value.startsWith("%") && value.endsWith("%")) {
            return PlaceholderAPI.setPlaceholders(player, value);
        }

        if (value.startsWith("$") && value.endsWith("$")) {
            String variableKey = value.substring(1, value.length() - 1);

            Variable variable = Variable.fromKey(variableKey);
            if (variable == null) {
                throw new IllegalArgumentException(
                        "no variable at " + variableKey
                );
            }

            return String.valueOf(variableManager.get(player, variable));
        }

        return value;
    }

    private boolean parseBoolean(TriggerContext triggerContext, String value) {
        Player player = triggerContext.getPlayer();

        if (value.startsWith("%") && value.endsWith("%")) {
            value = PlaceholderAPI.setPlaceholders(player, value);
        } else if (value.startsWith("$") && value.endsWith("$")) {
            String variableKey = value.substring(1, value.length() - 1);

            Variable variable = Variable.fromKey(variableKey);
            if (variable == null) {
                throw new IllegalArgumentException(
                        "no variable at " + variableKey
                );
            }

            value = String.valueOf(variableManager.get(player, variable));
        }

        value = value.trim();

        if (value.equalsIgnoreCase("true") || value.equalsIgnoreCase("yes")) {
            return true;
        } else if (value.equalsIgnoreCase("false") || value.equalsIgnoreCase("no")) {
            return false;
        }

        return false;
    }
}
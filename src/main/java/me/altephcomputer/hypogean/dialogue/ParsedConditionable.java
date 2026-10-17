package me.altephcomputer.hypogean.dialogue;

import me.altephcomputer.hypogean.dialogue.condition.Conditionable;

public record ParsedConditionable(Conditionable conditionable, String arguments) {
}

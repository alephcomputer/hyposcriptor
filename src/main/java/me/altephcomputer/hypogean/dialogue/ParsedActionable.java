package me.altephcomputer.hypogean.dialogue;

import me.altephcomputer.hypogean.dialogue.action.Actionable;

public record ParsedActionable(Actionable actionable, String arguments) {
}

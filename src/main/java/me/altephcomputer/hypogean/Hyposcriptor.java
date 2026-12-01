package me.altephcomputer.hypogean;

import com.github.retrooper.packetevents.PacketEvents;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.session.SessionManager;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import lombok.Getter;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.quest.QuestManager;
import me.altephcomputer.hypogean.dialogue.trigger.GlobalLoopTriggers;
import me.altephcomputer.hypogean.dialogue.trigger.NPCTrigger;
import me.altephcomputer.hypogean.dialogue.trigger.RegionTriggers;
import me.altephcomputer.hypogean.dialogue.trigger.ReplyCommand;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class Hyposcriptor extends JavaPlugin {

    @Getter
    private static Hyposcriptor instance;

    @Getter
    private DialogueManager dialogueManager;
    @Getter
    private QuestManager questManager;

    // trigger
    @Getter
    private GlobalLoopTriggers globalLoopTriggers;
    @Getter
    private NPCNametagPatch npcNametagPatch;

    @Override
    public void onEnable() {
        instance = this;
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();
        initializeManagers();
        registerCommands();
        registerEvents();
        registerPlaceholders();
        SessionManager sessionManager = WorldGuard.getInstance().getPlatform().getSessionManager();
        sessionManager.registerHandler(RegionTriggers.FACTORY, null);

        //init
        dialogueManager.initialize();
        questManager.initialize();
        npcNametagPatch.initialize();

        getLogger().info("Plugin enabled.");
    }

    @Override
    public void onDisable() {
        npcNametagPatch.cleanup();
        Bukkit.getScheduler().cancelTasks(this);
        getLogger().info("Plugin disabled.");
    }

    private void initializeManagers() {
        this.globalLoopTriggers = new GlobalLoopTriggers();
        this.dialogueManager = new DialogueManager();
        this.questManager = new QuestManager();
        dialogueManager.registerActionables();
        dialogueManager.registerConditionables();
        this.npcNametagPatch = new NPCNametagPatch();

        PacketEvents.getAPI().init();
    }

    private void registerCommands() {

    }

    private void registerEvents() {
        // Example:
        //
        // registerListener(new PlayerListener());
        // registerListener(new InventoryListener());
        registerListener(dialogueManager);
        registerListener(new ReplyCommand());
        registerListener(new NPCTrigger());
        registerListener(npcNametagPatch);
    }

    private void registerPlaceholders() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            // new ExamplePlaceholders().register();
            getLogger().info("PlaceholderAPI integration enabled.");
        }
    }

    private void registerListener(Listener listener) {
        Bukkit.getPluginManager().registerEvents(listener, this);
    }
}
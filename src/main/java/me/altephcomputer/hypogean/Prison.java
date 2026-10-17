package me.altephcomputer.hypogean;

import com.github.retrooper.packetevents.PacketEvents;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.session.SessionManager;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import lombok.Getter;
import me.altephcomputer.hypogean.currency.CurrencyManager;
import me.altephcomputer.hypogean.dialogue.DialogueManager;
import me.altephcomputer.hypogean.dialogue.DialogueWriter;
import me.altephcomputer.hypogean.dialogue.NPCNametagPatch;
import me.altephcomputer.hypogean.dialogue.quest.QuestManager;
import me.altephcomputer.hypogean.dialogue.trigger.GlobalLoopTriggers;
import me.altephcomputer.hypogean.dialogue.trigger.NPCTrigger;
import me.altephcomputer.hypogean.dialogue.trigger.RegionTriggers;
import me.altephcomputer.hypogean.dialogue.trigger.ReplyCommand;
import me.altephcomputer.hypogean.instance.InstanceManager;
import me.altephcomputer.hypogean.instance.MineListener;
import me.altephcomputer.hypogean.instance.StatListener;
import me.altephcomputer.hypogean.items.*;
import me.altephcomputer.hypogean.items.attributes.AttributeManager;
import me.altephcomputer.hypogean.items.attributes.EnchantmentManager;
import me.altephcomputer.hypogean.items.food.PotionManager;
import me.altephcomputer.hypogean.items.food.effects.EffectManager;
import me.altephcomputer.hypogean.items.item.QuestCompass;
import me.altephcomputer.hypogean.misc.animate.AnimationManager;
import me.altephcomputer.hypogean.misc.shops.ShopManager;
import me.altephcomputer.hypogean.misc.shulker.ShulkerGUITracker;
import me.altephcomputer.hypogean.misc.shulker.ShulkerInventoryListener;
import me.altephcomputer.hypogean.misc.shulker.ShulkerManager;
import me.altephcomputer.hypogean.misc.tab.TabList;
import me.altephcomputer.hypogean.particles.ParticleManager;
import me.altephcomputer.hypogean.particles.commands.ClientsideParticleManager;
import me.altephcomputer.hypogean.particles.commands.ParticleCommand;
import me.altephcomputer.hypogean.particles.commands.ParticleCommandConstructor;
import me.altephcomputer.hypogean.rank.RankManager;
import me.altephcomputer.hypogean.utils.BuildUtils;
import me.altephcomputer.hypogean.utils.InventoryUtils;
import me.altephcomputer.hypogean.variable.VariableManager;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class Prison extends JavaPlugin{

    @Getter
    private static Prison instance;

    @Getter
    private ConfigManager configManager;
    @Getter
    private EffectManager effectManager;
    @Getter
    private VariableManager variableManager;
    @Getter
    private AttributeManager attributeManager;
    @Getter
    private EnchantmentManager enchantmentManager;
    @Getter
    private ItemManager itemManager;
    @Getter
    private InstanceManager instanceManager;
    @Getter
    private DatabaseManager databaseManager;
    @Getter
    private CurrencyManager currencyManager;
    @Getter
    private DialogueManager dialogueManager;
    @Getter
    private QuestManager questManager;
    @Getter
    private RankManager rankManager;
    @Getter
    private ParticleManager particleManager;
    @Getter
    private ClientsideParticleManager particlePercentageManager;
    @Getter
    private ShopManager shopManager;
    @Getter
    private PotionManager potionManager;
    @Getter
    private AnimationManager animationManager;

    // trigger
    @Getter
    private GlobalLoopTriggers globalLoopTriggers;
    @Getter
    private TabList tabList;
    @Getter
    private EnchantGUI itemGUIs;
    @Getter
    private IdentifierGUI identifierGUI;
    @Getter
    private ShulkerManager shulkerBoxManager;
    @Getter
    private ShulkerGUITracker guiTracker;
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
        sessionManager.registerHandler(InstanceManager.FACTORY, null);
        sessionManager.registerHandler(RegionTriggers.FACTORY, null);

        //init
        dialogueManager.initialize();
        questManager.initialize();
        MineListener.initMineReport();
        itemManager.initialize();
        potionManager.initialize();
        animationManager.initialize();
        npcNametagPatch.initialize();
        Bukkit.getScheduler().runTaskLater(Prison.getInstance(), () -> {
            shopManager.initialize();
        }, 20L);

        getLogger().info("Plugin enabled.");
    }

    @Override
    public void onDisable() {
        currencyManager.saveAll();
        rankManager.saveAll();
        enchantmentManager.saveCooldownForAll();
        effectManager.saveEffectsForAll();
        particlePercentageManager.cleanup();
        npcNametagPatch.cleanup();
        Bukkit.getScheduler().cancelTasks(this);
        PacketEvents.getAPI().getEventManager()
                .unregisterListener(particlePercentageManager);

        getLogger().info("Plugin disabled.");
    }

    private void initializeManagers() {
        this.configManager = new ConfigManager(this);
        this.effectManager = new EffectManager();
        this.potionManager = new PotionManager();
        this.currencyManager = new CurrencyManager();
        this.rankManager = new RankManager();
        this.enchantmentManager = new EnchantmentManager();
        this.attributeManager = new AttributeManager();
        this.variableManager = new VariableManager();
        this.itemManager = new ItemManager();
        // this.instanceManager = new InstanceManager();
        InstanceManager.loadMines();
        this.databaseManager = new DatabaseManager();
        databaseManager.initialize(); // please
        this.globalLoopTriggers = new GlobalLoopTriggers();
        this.dialogueManager = new DialogueManager();
        this.questManager = new QuestManager();
        dialogueManager.registerActionables();
        dialogueManager.registerConditionables();
        this.particleManager = new ParticleManager();
        this.particlePercentageManager = new ClientsideParticleManager();
        this.tabList = new TabList();
        this.shopManager = new ShopManager();
        this.itemGUIs = new EnchantGUI();
        this.identifierGUI = new IdentifierGUI();
        this.animationManager = new AnimationManager();
        this.npcNametagPatch = new NPCNametagPatch();

        guiTracker = ShulkerGUITracker.getInstance();
        InventoryUtils.setGUITracker(guiTracker);
        shulkerBoxManager = new ShulkerManager();

        PacketEvents.getAPI().init();
        PacketEvents.getAPI().getEventManager()
                .registerListener(particlePercentageManager);
    }

    private void registerCommands() {
        getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS,
                event -> {
                    DialogueWriter.register(event.registrar());
                }
        );

        getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS,
                event -> {
                    new ParticleCommand().register(event.registrar());
                }
        );

        getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS,
                event -> {
                    event.registrar().register(
                            "constparticle",
                            "Particle shape and effect command system",
                            new ParticleCommandConstructor()
                    );
                }
        );

        getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS,
                event -> {
                    BuildUtils.register(event.registrar());
                }
        );

        getLifecycleManager().registerEventHandler(
                LifecycleEvents.COMMANDS,
                event -> {
                    ItemWriter.register(event.registrar());
                }
        );
    }

    private void registerEvents() {
        // Example:
        //
        // registerListener(new PlayerListener());
        // registerListener(new InventoryListener());
        registerListener(new MineListener());
        registerListener(new StatListener());
        registerListener(dialogueManager);
        registerListener(new ReplyCommand());
        registerListener(new ActionableItemListener());
        registerListener(new NPCTrigger());
        registerListener(itemManager);
        registerListener(shopManager);
        registerListener(new QuestCompass());
        registerListener(itemGUIs);
        registerListener(potionManager);
        registerListener(identifierGUI);
        registerListener(new ShulkerInventoryListener());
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
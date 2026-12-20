package pl.stonexp;

import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.EnumSet;
import java.util.Set;

public class StoneXP extends JavaPlugin implements Listener {

    private final Set<Material> blocks = EnumSet.noneOf(Material.class);
    private int xp;
    private boolean dropMode;
    private boolean creative;
    private boolean silkTouch;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        load();
        getServer().getPluginManager().registerEvents(this, this);
    }

    private void load() {
        reloadConfig();
        xp = getConfig().getInt("xp-amount", 1);
        dropMode = getConfig().getString("mode", "drop").equalsIgnoreCase("drop");
        creative = getConfig().getBoolean("creative", false);
        silkTouch = getConfig().getBoolean("silk-touch", true);
        blocks.clear();
        for (String name : getConfig().getStringList("blocks")) {
            Material m = Material.matchMaterial(name);
            if (m == null) {
                getLogger().warning("Nieznany blok w config.yml: " + name);
            } else {
                blocks.add(m);
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (!blocks.contains(e.getBlock().getType())) return;
        if (!creative && p.getGameMode() == GameMode.CREATIVE) return;
        if (p.getGameMode() == GameMode.SPECTATOR) return;

        ItemStack tool = p.getInventory().getItemInMainHand();
        if (!silkTouch && tool.containsEnchantment(Enchantment.SILK_TOUCH)) return;

        if (dropMode) {
            var loc = e.getBlock().getLocation().add(0.5, 0.5, 0.5);
            loc.getWorld().spawn(loc, ExperienceOrb.class, orb -> orb.setExperience(xp));
        } else {
            p.giveExp(xp);
        }
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (a.length > 0 && a[0].equalsIgnoreCase("reload")) {
            load();
            s.sendMessage("StoneXP: przeladowano konfiguracje.");
            return true;
        }
        return false;
    }
}

package silverunter.Enchantments.acquisition;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.inventory.ItemStack;
import silverunter.Enchantments.util.EnchantPDCUtil;
import silverunter.Enchantments.util.EnchantRollUtil;

public class EnchantTableListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEnchantItem(EnchantItemEvent event) {
        ItemStack item = event.getItem();
        for (EnchantRollUtil.RollResult roll : EnchantRollUtil.rollForItem(item, EnchantRollUtil.SourceType.ENCHANTING_TABLE)) {
            EnchantPDCUtil.setEnchant(item, roll.enchantId(), roll.level());
        }
    }
}

package silverunter.Enchantments.acquisition;


import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.LootGenerateEvent;
import org.bukkit.inventory.ItemStack;
import silverunter.Enchantments.util.EnchantPDCUtil;
import silverunter.Enchantments.util.EnchantRegistry;
import silverunter.Enchantments.util.EnchantRollUtil;

import java.util.List;

public class LootEnchantListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onLootGenerate(LootGenerateEvent event) {
        String lootTableKey = event.getLootTable().getKey().toString();
        if (!EnchantRegistry.getAcquisitionSettings().matchesLootTable(lootTableKey)) {
            return;
        }

        List<ItemStack> loot = event.getLoot();
        for (int i = 0; i < loot.size(); i++) {
            ItemStack item = loot.get(i);
            if (item == null || item.getType().isAir()) {
                continue;
            }

            boolean applied = false;
            for (EnchantRollUtil.RollResult roll : EnchantRollUtil.rollForItem(item, EnchantRollUtil.SourceType.LOOT)) {
                EnchantPDCUtil.setEnchant(item, roll.enchantId(), roll.level());
                applied = true;
            }
            if (applied) {
                loot.set(i, item);
            }
        }
    }
}

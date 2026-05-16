package silverunter.Enchantments.acquisition;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.MerchantRecipe;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import silverunter.Enchantments.util.EnchantRegistry;
import silverunter.Enchantments.util.EnchantRollUtil;

import java.util.ArrayList;
import java.util.List;

public class VillagerEnchantListener implements Listener {

    private final NamespacedKey syncedKey;

    public VillagerEnchantListener(JavaPlugin plugin) {
        this.syncedKey = new NamespacedKey(plugin, "custom_enchant_trades");
    }

    @EventHandler
    public void onMerchantOpen(InventoryOpenEvent event) {
        if (!(event.getInventory() instanceof MerchantInventory merchantInventory)) {
            return;
        }
        Merchant merchant = merchantInventory.getMerchant();
        if (!(merchant instanceof Villager villager)) {
            return;
        }
        if (villager.getProfession() != Villager.Profession.LIBRARIAN) {
            return;
        }
        if (villager.getPersistentDataContainer().has(syncedKey, PersistentDataType.BYTE)) {
            return;
        }

        int maxTrades = EnchantRegistry.getAcquisitionSettings().villagerMaxTradesPerLibrarian();
        if (maxTrades <= 0) {
            return;
        }

        List<MerchantRecipe> recipes = new ArrayList<>(villager.getRecipes());
        int added = 0;
        for (int i = 0; i < maxTrades; i++) {
            EnchantRollUtil.RollResult roll = EnchantRollUtil.rollWeightedVillagerEnchant();
            if (roll == null) {
                break;
            }

            var enchantOpt = EnchantRegistry.get(roll.enchantId());
            if (enchantOpt.isEmpty()) {
                continue;
            }

            ItemStack book = EnchantRegistry.createEnchantedBook(roll.enchantId(), roll.level());
            if (book == null) {
                continue;
            }

            int emeraldCost = Math.max(1, enchantOpt.get().sources().villagerEmeraldCost());
            MerchantRecipe recipe = new MerchantRecipe(book, 12);
            recipe.addIngredient(new ItemStack(Material.EMERALD, emeraldCost));
            recipe.setExperienceReward(true);
            recipes.add(recipe);
            added++;
        }

        if (added > 0) {
            villager.setRecipes(recipes);
            villager.getPersistentDataContainer().set(syncedKey, PersistentDataType.BYTE, (byte) 1);
        }
    }
}

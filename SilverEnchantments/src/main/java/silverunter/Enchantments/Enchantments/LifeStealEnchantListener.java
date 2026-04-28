package silverunter.Enchantments.Enchantments;

import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import silverunter.Enchantments.util.EnchantPDCUtil;

import java.util.Map;

public class LifeStealEnchantListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        // 1. 基础检查
        if (!(event.getDamager() instanceof Player attacker)) return;
        
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        if (weapon.getType().isAir()) return;

        // 2. 获取附魔数据
        Map<String, Integer> enchants = EnchantPDCUtil.getAllEnchants(weapon);

        // 3. 检查 ID 为 "life_steal" 的附魔
        if (enchants.containsKey("life_steal")) {
            int level = enchants.get("life_steal");

            // 4. 计算逻辑：每级吸取最终伤害的 5%
            // 例如 5 级吸血，造成 10 点伤害，恢复 2.5 点血 (1.25 颗心)
            double multiplier = level * 0.05;
            double healAmount = event.getFinalDamage() * multiplier;

            if (healAmount <= 0) return;

            // 5. 执行治疗
            double maxHealth = attacker.getAttribute(Attribute.MAX_HEALTH).getValue();
            double currentHealth = attacker.getHealth();
            
            // 确保不会超过血量上限
            attacker.setHealth(Math.min(maxHealth, currentHealth + healAmount));

        }
    }
}
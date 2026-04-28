package silverunter.Enchantments.Enchantments;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import silverunter.Enchantments.util.EnchantPDCUtil;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class LightningEnchantListener implements Listener {

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        // 1. 基础检查：确保攻击者是玩家，且被攻击的是生物
        if (!(event.getDamager() instanceof Player attacker)) return;

        // 2. 获取玩家手里的武器
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        if (weapon == null || weapon.getType().isAir()) return;

        // 3. 获取该物品上所有的自定义附魔
        Map<String, Integer> enchants = EnchantPDCUtil.getAllEnchants(weapon);

        // 4. 检查是否包含“雷击” (leiji) 这个 ID
        // 注意：这里的 "leiji" 必须和你 EnchantCommand 里输入的 ID 完全一致（小写）
        if (enchants.containsKey("lighting")) {
            int level = enchants.get("lighting");

            // 5. 触发概率逻辑：每级增加 10%
            // 限制最高等级为 10（即 100% 触发），或者根据需要调整
            double chance = level * 0.1;

            if (ThreadLocalRandom.current().nextDouble() < chance) {
                // 在被攻击实体的位置召唤闪电 (不造成伤害的闪电可以用 strikeLightningEffect)
                event.getEntity().getWorld().strikeLightning(event.getEntity().getLocation());
            }
        }


    }
}
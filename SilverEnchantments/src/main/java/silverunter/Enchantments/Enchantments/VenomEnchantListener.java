package silverunter.Enchantments.Enchantments;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import silverunter.Enchantments.util.EnchantPDCUtil;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class VenomEnchantListener implements Listener {

    @EventHandler
    public void onAttack(EntityDamageByEntityEvent event) {
        // 1. 基础检查：确保攻击者是玩家，被攻击者是生物（LivingEntity 才能有药水效果）
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;

        // 2. 获取玩家手里的武器
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        if (weapon.getType().isAir()) return;

        // 3. 获取附魔数据
        Map<String, Integer> enchants = EnchantPDCUtil.getAllEnchants(weapon);

        // 4. 检查 ID 为 "venom" 的附魔
        if (enchants.containsKey("venom_aspect")) {
            int level = enchants.get("venom_aspect");

            // 5. 触发概率：每级 15% 概率（你可以根据喜好调整）
            double chance = level * 0.15;

            if (ThreadLocalRandom.current().nextDouble() < chance) {

                int duration = level * 3 * 20; 
                int amplifier = Math.max(0, (level / 2)); // 每2级增加一级毒素强度

                target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, duration, amplifier));

            }
        }
    }
}
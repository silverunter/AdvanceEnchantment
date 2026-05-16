package silverunter.Enchantments;

import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import silverunter.Enchantments.util.EnchantApplicability;
import silverunter.Enchantments.util.EnchantPDCUtil;
import silverunter.Enchantments.util.EnchantRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EnchantCommand implements CommandExecutor, TabCompleter {

    private final JavaPlugin plugin;

    public EnchantCommand(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("silverenchant.admin")) {
            sender.sendMessage("§c你没有权限这么做。");
            return true;
        }

        // --- 新增：重载子命令 ---
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            EnchantRegistry.load(plugin);
            sender.sendMessage("§a[Enchantments] 配置已重载！");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("§c只有玩家可以执行此指令！");
            return true;
        }

        if (args.length < 2) {
            player.sendMessage("§7用法: /se <附魔ID> <等级> 或 /se reload");
            return true;
        }

        String enchantId = args[0].toLowerCase();
        var enchantOpt = EnchantRegistry.get(enchantId);

        if (enchantOpt.isEmpty()) {
            player.sendMessage("§c未知的附魔 ID: " + enchantId);
            return true;
        }

        int level;
        try {
            level = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage("§c等级必须是一个数字！");
            return true;
        }

        var data = enchantOpt.get();
        // 获取处理过颜色（渐变/Hex）的显示名
        String coloredName = EnchantRegistry.getDisplayName(enchantId);

        if (level > data.maxLevel()) {
            player.sendMessage("§e[!] " + coloredName + " §e的最高等级为 " + data.maxLevel() + "，已自动调整。");
            level = data.maxLevel();
        }

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.getType() == Material.AIR) {
            player.sendMessage("§c你手里没有拿着任何东西！");
            return true;
        }

        boolean isBook = item.getType() == Material.ENCHANTED_BOOK || item.getType() == Material.BOOK;
        if (isBook) {
            if (!data.sources().book()) {
                player.sendMessage("§c该附魔不支持附魔书！");
                return true;
            }
            if (item.getType() == Material.BOOK && level > 0) {
                item.setType(Material.ENCHANTED_BOOK);
            }
        } else if (!EnchantApplicability.canApply(item, data)) {
            player.sendMessage("§c该附魔不能应用在此物品上！");
            return true;
        }

        EnchantPDCUtil.setEnchant(item, enchantId, level);

        if (level > 0) {
            // 使用处理过的颜色名称进行消息反馈
            player.sendMessage("§a成功注入附魔: " + coloredName + " §f等级: §e" + level);
        } else {
            player.sendMessage("§e已移除附魔: " + coloredName);
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (!sender.hasPermission("customenchant.admin")) return new ArrayList<>();

        if (args.length == 1) {
            String input = args[0].toLowerCase();
            List<String> suggestions = new ArrayList<>(EnchantRegistry.getRegisteredIds());
            suggestions.add("reload"); // 添加 reload 到补全列表
            return suggestions.stream()
                    .filter(id -> id.startsWith(input))
                    .collect(Collectors.toList());
        }

        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("reload")) return new ArrayList<>();

            String enchantId = args[0].toLowerCase();
            return EnchantRegistry.get(enchantId)
                    .map(data -> {
                        List<String> levels = new ArrayList<>();
                        for (int i = 0; i <= data.maxLevel(); i++) { // 从 0 开始，方便玩家输入 0 移除附魔
                            levels.add(String.valueOf(i));
                        }
                        return levels;
                    }).orElse(List.of("0", "1", "2", "3"));
        }

        return new ArrayList<>();
    }
}
package silverunter.Enchantments.util;

import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.*;

public class EnchantRegistry {

    public record EnchantData(String id, String displayName, int maxLevel, boolean enabled) {}

    private static final Map<String, EnchantData> ENCHANTS = new HashMap<>();
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    // ✅ 必须加上 .section()
    private static final LegacyComponentSerializer LEGACY_SERIALIZER = LegacyComponentSerializer.builder()
            .character(LegacyComponentSerializer.SECTION_CHAR) // 明确指定使用 § 符号
            .hexColors() // 开启 Hex 颜色支持
            .useUnusualXRepeatedCharacterHexFormat() // 适配某些特定版本的包处理
            .build();

    public static void load(JavaPlugin plugin) {
        ENCHANTS.clear();
        File file = new File(plugin.getDataFolder(), "enchants.yml");
        if (!file.exists()) plugin.saveResource("enchants.yml", false);

        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("enchants");

        if (section != null) {
            for (String id : section.getKeys(false)) {
                String path = id + ".";
                register(id, section.getString(path + "display_name", id),
                        section.getInt(path + "max_level", 10),
                        section.getBoolean(path + "enabled", true));
            }
        }
    }

    private static void register(String id, String name, int max, boolean enabled) {
        ENCHANTS.put(id.toLowerCase(), new EnchantData(id.toLowerCase(), name, max, enabled));
    }

    public static String getDisplayName(String id) {
        return get(id).map(data -> parseAdvancedColor(data.displayName())).orElse(id);
    }

    /**
     * 极致丝滑转换逻辑
     */
    private static String parseAdvancedColor(String message) {
        if (message == null || message.isEmpty()) return "";

        // ✅ 技巧：如果文字非常短（如2-3个字），
        // MiniMessage 默认分配的颜色点很少。我们可以通过这种方式强制转换。
        var component = MINI_MESSAGE.deserialize(message);

        // 使用开启了 hexColors 的序列化器，它会为每一个可能的字符生成单独的 §x 代码
        return LEGACY_SERIALIZER.serialize(component);
    }

    public static Optional<EnchantData> get(String id) {
        return Optional.ofNullable(ENCHANTS.get(id.toLowerCase()));
    }

    public static Set<String> getRegisteredIds() { return ENCHANTS.keySet(); }
}
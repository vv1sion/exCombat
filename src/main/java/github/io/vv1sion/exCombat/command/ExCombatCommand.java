package github.io.vv1sion.exCombat.command;

import github.io.vv1sion.exCombat.ExCombat;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public final class ExCombatCommand implements CommandExecutor, TabCompleter {

    private static final String ADMIN_PERMISSION = "excombat.admin";
    private static final List<String> SUBCOMMANDS = List.of("reload");

    private final ExCombat plugin;

    public ExCombatCommand(ExCombat plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage(plugin.getLanguage().component("messages.errors.no-permission"));
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            plugin.reload();
            sender.sendMessage(plugin.getLanguage().component("messages.command.reloaded"));
            return true;
        }
        sender.sendMessage(plugin.getLanguage().component("messages.command.usage"));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1 || !sender.hasPermission(ADMIN_PERMISSION)) {
            return List.of();
        }
        return SUBCOMMANDS.stream()
            .filter(sub -> sub.startsWith(args[0].toLowerCase()))
            .toList();
    }
}

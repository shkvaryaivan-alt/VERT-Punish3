package fun.vertffa.punish;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public final class VERTPunish extends JavaPlugin implements Listener, CommandExecutor {
    private final Map<UUID, Rule> awaiting = new HashMap<>();
    private final Map<UUID, String> categories = new HashMap<>();
    private final Map<String, List<Rule>> rules = new LinkedHashMap<>();
    private static final String PREFIX = "§5§lVERT §7§lFFA §8» ";

    record Rule(String id, String title, String reason, String type, String duration, String display) {}

    @Override public void onEnable() {
        saveDefaultConfig(); loadRules(); getCommand("push").setExecutor(this); getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("VERT Punish включён. Команда /push");
    }
    private void add(String cat, String id, String title, String reason, String type, String duration, String display) {
        rules.computeIfAbsent(cat, k -> new ArrayList<>()).add(new Rule(id,title,reason,type,duration,display));
    }
    private void loadRules() {
        add("§dАККАУНТЫ", "2.1", "Запрещённый ник / имитация администрации", "Запрещённый никнейм", "permanent-ban", "", "Бан навсегда");
        add("§dАККАУНТЫ", "2.2", "Передача аккаунта", "Передача аккаунта третьим лицам", "ban", "30d", "Бан на 30 дней");
        add("§dАККАУНТЫ", "2.3", "Ответственность за аккаунт", "Нарушение правил с аккаунта игрока", "ban", "30d", "Бан на 30 дней");
        add("§dАККАУНТЫ", "2.4", "Продажа / передача аккаунта или привилегии", "Продажа или передача аккаунта/привилегии", "ban", "30d", "Бан на 30 дней");
        add("§dАККАУНТЫ", "2.5", "Перенос доната и ценностей", "Незаконный перенос доната или игровых ценностей", "none", "", "Наказание определяется администрацией");
        add("§dАККАУНТЫ", "2.6", "Фарм через дополнительные аккаунты", "Создание более 5 аккаунтов для фарма", "ban", "7d", "Бан на 7 дней");

        add("§dЧАТ И ОБЩЕНИЕ", "3.1", "Флуд / спам / CAPS / оскорбления", "Нарушение правил общения (пункт 3.1)", "mute", "1h", "Мут на 1 час");
        add("§dЧАТ И ОБЩЕНИЕ", "3.2", "Реклама сторонних проектов", "Реклама стороннего проекта", "mute", "24h", "Мут на 24 часа");
        add("§dЧАТ И ОБЩЕНИЕ", "3.3", "Использование чата не по назначению", "Нарушение правил тематических чатов", "mute", "1h", "Мут на 1 час");
        add("§dЧАТ И ОБЩЕНИЕ", "3.4", "Оскорбления игроков / родственников", "Оскорбления игроков или их родственников", "mute", "6h", "Мут на 6 часов");
        add("§dЧАТ И ОБЩЕНИЕ", "3.5", "Расизм / дискриминация", "Расизм, дискриминация или разжигание конфликтов", "mute", "12h", "Мут на 12 часов");
        add("§dЧАТ И ОБЩЕНИЕ", "3.6", "Обход блокировки чата", "Обход блокировки чата", "ban", "1d", "Бан на 1 день");
        add("§dЧАТ И ОБЩЕНИЕ", "3.7", "Публичные обвинения в читах", "Публичные обвинения и провокации проверок", "mute", "6h", "Мут на 6 часов");
        add("§dЧАТ И ОБЩЕНИЕ", "3.8", "Публикация личных данных", "Публикация личных данных без согласия", "mute", "1h", "Мут на 1 час");
        add("§dЧАТ И ОБЩЕНИЕ", "3.9", "Злоупотребление обращениями к администрации", "Злоупотребление обращениями к администрации", "mute", "1h", "Мут на 1 час");

        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.1", "Баги / обман / мошенничество", "Использование багов, обман или мошенничество", "ban", "7d", "Бан на 7 дней");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.2", "Запрещённое ПО / читы", "Использование или хранение запрещённого ПО", "ban", "1d", "Бан от 1 до 7 дней (по умолчанию 1 день)");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.3", "Помощь нарушителям", "Помощь нарушителям или участие в нечестной игре", "ban", "3d", "Бан на 3 дня");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.4", "Обход блокировки", "Повторные нарушения и обход блокировки", "ban", "7d", "Бан на 7 дней");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.5", "Намеренная перегрузка сервера", "Намеренная перегрузка или нарушение работы сервера", "ban", "14d", "Бан на 14 дней");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.6", "Выдача себя за администрацию", "Выдача себя за администрацию проекта", "ban", "1d", "Бан на 1 день (минимум в пределах «до 30 дней»)");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.7", "Неприемлемые изображения / символика", "Неприемлемые изображения, скины или символика", "ban", "1d", "Бан на 1 день (минимум в пределах «до 3 дней»)");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.8", "Подстрекательство к нарушениям", "Подстрекательство к нарушению правил", "ban", "1d", "Бан на 1 день (минимум в пределах «до 7 дней»)");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.9", "Тиминг в FFA", "Объединение игроков для нечестного преимущества (тиминг)", "ban", "1d", "Бан на 1 день (минимум в пределах «до 3 дней»)");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.10", "Фарм убийств / монет / топов", "Фарм убийств, монет или мест в топах", "ban", "1d", "Бан на 1 день (минимум в пределах «до 7 дней»)");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.11", "Затягивание PvP / выход из боя", "Злоупотребление механиками PvP и выхода из боя", "ban", "1d", "Бан на 1 день (минимум в пределах «до 3 дней»)");
        add("§dИГРОВЫЕ ПРАВИЛА FFA", "4.12", "Легендарное оружие / эффекты на спавне", "Использование легендарного оружия или негативных эффектов на спавне", "ban", "1d", "Бан на 1 день");

        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.1", "Отказ от проверки", "Отказ от проверки на запрещённое ПО", "ban", "1d", "Бан на 1 день (минимум в пределах «до 30 дней»)");
        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.2", "Нарушение требований проверки", "Невыполнение дополнительных требований проверки", "none", "", "Наказание отдельно не указано");
        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.3", "Игнорирование чата при проверке", "Нарушение порядка прохождения проверки", "none", "", "Наказание отдельно не указано");
        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.4", "Несообщение о технических проблемах", "Несообщение проверяющему о технических проблемах", "none", "", "Наказание отдельно не указано");
        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.5", "Затягивание / препятствие проверке", "Препятствование проведению проверки", "none", "", "Предупреждение / бан — срок не задан; автоматическая выдача отключена");
        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.6", "Удаление файлов во время проверки", "Удаление файлов для сокрытия запрещённого ПО", "permanent-ban", "", "Бан (срок в правилах не указан)");
        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.7", "Выход во время проверки", "Выход с сервера или прекращение проверки без согласования", "ban", "7d", "Бан на 7 дней");
        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.8", "Требование паролей / установки ПО", "Нарушение границ полномочий проверяющего", "none", "", "Пункт описывает права игрока; наказание не задано");
        add("§dПРОВЕРКА НА ЗАПРЕЩЁННОЕ ПО", "5.9", "Дополнительные сведения проверки", "Нарушение требований проверки", "none", "", "Наказание отдельно не указано");

        add("§dЗАПРЕЩЁННЫЕ МОДИФИКАЦИИ", "7.1", "Мини-карты / карты мира с игроками", "Запрещённая модификация: карта с отображением игроков или сущностей", "ban", "1d", "Бан на 1 день (пункт 4.2: до 7 дней)");
        add("§dЗАПРЕЩЁННЫЕ МОДИФИКАЦИИ", "7.2", "Отслеживание противников", "Запрещённая модификация для отслеживания противников", "ban", "1d", "Бан на 1 день (пункт 4.2: до 7 дней)");
        add("§dЗАПРЕЩЁННЫЕ МОДИФИКАЦИИ", "7.3", "Видимость невидимых сущностей", "Запрещённая модификация невидимости", "ban", "1d", "Бан на 1 день (пункт 4.2: до 7 дней)");
        add("§dЗАПРЕЩЁННЫЕ МОДИФИКАЦИИ", "7.4", "Baritone / AutoFarm / AutoTotem / макросы", "Запрещённая автоматизация игровых действий", "ban", "1d", "Бан на 1 день (пункт 4.2: до 7 дней)");
        add("§dЗАПРЕЩЁННЫЕ МОДИФИКАЦИИ", "7.5", "KillAura / Spider / NoSlow / InvMove", "Использование PvP-читов", "ban", "1d", "Бан на 1 день (пункт 4.2: до 7 дней)");
        add("§dЗАПРЕЩЁННЫЕ МОДИФИКАЦИИ", "7.6", "X-Ray / BlockESP / FreeCam", "Запрещённая модификация для получения скрытой информации", "ban", "1d", "Бан на 1 день (пункт 4.2: до 7 дней)");
        add("§dЗАПРЕЩЁННЫЕ МОДИФИКАЦИИ", "7.7", "Nuker / BadPacket / CriticalsPacket", "Модификация, вмешивающаяся в сетевые взаимодействия", "ban", "1d", "Бан на 1 день (пункт 4.2: до 7 дней)");
        add("§dЗАПРЕЩЁННЫЕ МОДИФИКАЦИИ", "7.8", "Другие чит-клиенты", "Использование запрещённого чит-клиента", "ban", "1d", "Бан на 1 день (пункт 4.2: до 7 дней)");
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) { sender.sendMessage("Команда доступна только игроку."); return true; }
        if (!p.hasPermission("vertpunish.use")) { p.sendMessage(PREFIX + "§cНет прав."); return true; }
        openCategories(p); return true;
    }
    private ItemStack item(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material); ItemMeta meta = stack.getItemMeta(); meta.setDisplayName(name); meta.setLore(lore); stack.setItemMeta(meta); return stack;
    }
    private void openCategories(Player p) {
        Inventory inv = Bukkit.createInventory(null, 27, "§5§lVERT §7§lFFA §8| §dНаказания"); int slot=10;
        for (String cat: rules.keySet()) { inv.setItem(slot, item(Material.PURPLE_STAINED_GLASS_PANE, cat, List.of("§7Нажмите, чтобы открыть правила"))); slot += 1; if(slot==17) slot=19; }
        inv.setItem(22,item(Material.BARRIER,"§cЗакрыть",List.of())); p.openInventory(inv);
    }
    private void openRules(Player p, String cat) {
        List<Rule> list=rules.get(cat); Inventory inv=Bukkit.createInventory(null,54,"§5VERT §7| "+ChatColor.stripColor(cat));
        for(int i=0;i<list.size() && i<45;i++){ Rule r=list.get(i); inv.setItem(i,item(r.type.equals("mute")?Material.PAPER: r.type.equals("none")?Material.BOOK:Material.ANVIL,"§d"+r.id+" §f"+r.title,List.of("§7Причина: §f"+r.reason,"§7Наказание: §d"+r.display,"§eНажмите для выбора"))); }
        inv.setItem(49,item(Material.ARROW,"§eНазад",List.of())); p.openInventory(inv);
    }
    @EventHandler public void click(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player p)) return; String title=e.getView().getTitle(); if(!title.contains("VERT")) return; e.setCancelled(true);
        ItemStack it=e.getCurrentItem(); if(it==null || !it.hasItemMeta()) return; String name=it.getItemMeta().getDisplayName();
        if(title.contains("Наказания")) { if(name.contains("Закрыть")){p.closeInventory();return;} String cat=ChatColor.stripColor(name); String actual=rules.keySet().stream().filter(k->ChatColor.stripColor(k).equals(cat)).findFirst().orElse(null); if(actual!=null){categories.put(p.getUniqueId(),actual);openRules(p,actual);} return; }
        if(name.contains("Назад")){openCategories(p);return;}
        String id=ChatColor.stripColor(name).split(" ")[0]; String cat=categories.get(p.getUniqueId()); if(cat==null)return;
        Rule rule=rules.get(cat).stream().filter(r->r.id.equals(id)).findFirst().orElse(null); if(rule==null)return;
        if(rule.type.equals("none")){p.sendMessage(PREFIX+"§eДля этого пункта автоматическое наказание не задано в правилах.");return;}
        awaiting.put(p.getUniqueId(),rule); p.closeInventory(); p.sendMessage(PREFIX+"§dНарушение: §f"+rule.id+" — "+rule.title); p.sendMessage(PREFIX+"§dНаказание: §f"+rule.display); p.sendMessage(PREFIX+"§eВведите ник игрока в чат. Для отмены напишите отмена.");
    }
    @EventHandler public void chat(AsyncPlayerChatEvent e) {
        Player p=e.getPlayer(); Rule rule=awaiting.remove(p.getUniqueId()); if(rule==null)return; e.setCancelled(true); String target=e.getMessage().trim();
        Bukkit.getScheduler().runTask(this,()->{
            if(target.equalsIgnoreCase("отмена")){p.sendMessage(PREFIX+"§cНаказание отменено.");return;}
            if(!target.matches("[A-Za-z0-9_]{3,16}")){p.sendMessage(PREFIX+"§cНекорректный ник. Откройте /push заново.");return;}
            String template=getConfig().getString("commands."+rule.type,""); if(template.isBlank()){p.sendMessage(PREFIX+"§cКоманда для наказания не настроена.");return;}
            // Важно: причина должна начинаться с текста, а не с номера пункта.
            // Иначе EssentialsX может разобрать «4.2» как дополнительный фрагмент времени
            // и выдать, например, 7 дней 4 секунды вместо ровно 7 дней.
            String safeReason = "Нарушение пункта правил №" + rule.id + ": " + rule.reason;
            String safeDuration = rule.duration == null ? "" : rule.duration.trim();
            if (rule.type.equals("ban") || rule.type.equals("mute")) {
                if (!safeDuration.matches("[0-9]+[smhdw]")) {
                    p.sendMessage(PREFIX + "§cНекорректный срок наказания в правиле " + rule.id + ".");
                    getLogger().severe("Некорректный срок для правила " + rule.id + ": " + safeDuration);
                    return;
                }
            }
            String cmd=template.replace("{player}",target)
                    .replace("{duration}",safeDuration)
                    .replace("{reason}",safeReason);
            boolean ok=Bukkit.dispatchCommand(Bukkit.getConsoleSender(),cmd);
            p.sendMessage(PREFIX+(ok?"§aНаказание отправлено для "+target:"§cКоманда наказания не выполнена. Проверьте EssentialsX и config.yml."));
            getLogger().info(p.getName()+" выбрал "+rule.id+" для "+target+"; команда: "+cmd);
        });
    }
}

package org.betonquest.betonquest.mc_1_21_4.quest.placeholder.held.reader;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.Color;
import org.bukkit.DyeColor;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the custom model data of an item.
 */
public class UpdatedCustomModelDataReader implements ItemPropertyReader {

    /**
     * Default constructor.
     */
    public UpdatedCustomModelDataReader() {
    }

    private static String serializeColor(final Color color) {
        final DyeColor dyeColor = DyeColor.getByColor(color);
        return dyeColor == null ? String.format(Locale.ROOT, "#%06x", color.asRGB()) : dyeColor.toString();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (itemMeta == null) {
            return Optional.empty();
        }
        if (cfg.isEmpty()) {
            return itemMeta.hasCustomModelData() ? Optional.of(String.valueOf(itemMeta.getCustomModelData())) : Optional.empty();
        }
        final CustomModelDataComponent dataComponent = itemMeta.getCustomModelDataComponent();
        final List<String> elements = getElements(cfg, dataComponent);
        final List<String> result = new ArrayList<>();
        for (int i = 0; i < elements.size(); i++) {
            if (selection.test(i)) {
                result.add(elements.get(i));
            }
        }
        if (result.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(String.join(",", result));
    }

    private List<String> getElements(final String cfg, final CustomModelDataComponent dataComponent) throws QuestException {
        return switch (cfg.toLowerCase(Locale.ROOT)) {
            case "strings" -> dataComponent.getStrings();
            case "flags" -> dataComponent.getFlags().stream().map(String::valueOf).toList();
            case "floats" -> dataComponent.getFloats().stream().map(String::valueOf).toList();
            case "colors" ->
                    dataComponent.getColors().stream().map(UpdatedCustomModelDataReader::serializeColor).toList();
            default -> throw new QuestException("Unknown element type: '%s'".formatted(cfg));
        };
    }
}

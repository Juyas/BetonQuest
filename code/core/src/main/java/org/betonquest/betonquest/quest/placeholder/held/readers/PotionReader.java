package org.betonquest.betonquest.quest.placeholder.held.readers;

import org.betonquest.betonquest.api.QuestException;
import org.betonquest.betonquest.api.text.TextParser;
import org.betonquest.betonquest.quest.placeholder.held.ItemPropertyReader;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Reads configured potion data.
 */
public class PotionReader implements ItemPropertyReader {

    /**
     * Creates a potion reader.
     */
    public PotionReader() {
    }

    private static String serializeEffect(final PotionEffect effect) {
        return effect.getType().getName().toLowerCase(Locale.ROOT) + ":" + effect.getAmplifier() + ":" + effect.getDuration();
    }

    @Override
    public Optional<String> read(final ItemStack itemStack, final String cfg, final Predicate<Integer> selection,
                                 final TextParser parser) throws QuestException {
        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!(itemMeta instanceof final PotionMeta potionMeta)) {
            return Optional.empty();
        }
        final String field = cfg.isEmpty() ? "type" : cfg;
        return switch (field.toLowerCase(Locale.ROOT)) {
            case "type" -> Optional.of(potionMeta.getBasePotionData().getType().name());
            case "extended" -> Optional.of(String.valueOf(potionMeta.getBasePotionData().isExtended()));
            case "upgraded" -> Optional.of(String.valueOf(potionMeta.getBasePotionData().isUpgraded()));
            case "effects" -> readEffects(potionMeta.getCustomEffects(), selection);
            default -> throw new QuestException("Unknown potion field: " + field);
        };
    }

    private Optional<String> readEffects(final List<PotionEffect> effects, final Predicate<Integer> selection) {
        final List<PotionEffect> selectedEffects = IntStream.range(0, effects.size())
                .filter(selection::test)
                .mapToObj(effects::get)
                .toList();
        if (selectedEffects.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(selectedEffects.stream()
                .map(PotionReader::serializeEffect)
                .collect(Collectors.joining(",")));
    }
}

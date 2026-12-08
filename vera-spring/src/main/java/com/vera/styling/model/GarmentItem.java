package com.vera.styling.model;

import java.util.List;

/**
 * A garment chosen for the user inside a recommended look, with localized copy.
 *
 * @param reasons localized reasons the item was chosen (body / fit / tone match)
 * @param avoided true when every candidate for this slot was in an avoided category
 */
public record GarmentItem(
        String tag,
        String name,
        String desc,
        int price,
        String priceLabel,
        List<String> reasons,
        boolean avoided
) {
}

package com.vera.styling.model;

import java.util.List;

/**
 * Normalized style preferences echoed back to the page, as lowercase codes.
 */
public record PreferenceView(String fit, String tone, List<String> avoid, int budget) {
}

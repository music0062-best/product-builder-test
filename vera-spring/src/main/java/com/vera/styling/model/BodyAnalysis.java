package com.vera.styling.model;

/**
 * Body analysis codes: heightClass (petite/average/tall), frameClass (slim/balanced/curvy/full), focus.
 */
public record BodyAnalysis(String heightClass, String frameClass, String focus, double bmi) {
}

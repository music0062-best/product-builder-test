package com.vera.styling.domain;

/**
 * Body analysis derived from height and weight.
 *
 * @param height height class: PETITE / AVERAGE / TALL, with cut-offs per {@link Gender}
 *               (women &lt;158 / &ge;170cm, men &lt;168 / &ge;180cm)
 * @param frame  frame class by BMI: SLIM (&lt;18.5), BALANCED (&lt;23), CURVY (&lt;27), FULL
 * @param focus  the most distinctive trait, which drives the fit tag and body tip
 * @param bmi    body mass index
 */
public record BodyProfile(BodyTrait height, BodyTrait frame, BodyTrait focus, double bmi) {

    public static BodyProfile analyze(int heightCm, int weightKg) {
        return analyze(Gender.WOMEN, heightCm, weightKg);
    }

    public static BodyProfile analyze(Gender gender, int heightCm, int weightKg) {
        double meters = heightCm / 100.0;
        double bmi = weightKg / (meters * meters);

        BodyTrait height = heightCm < gender.petiteBelow() ? BodyTrait.PETITE
                : heightCm >= gender.tallFrom() ? BodyTrait.TALL
                : BodyTrait.AVERAGE;
        BodyTrait frame = bmi < 18.5 ? BodyTrait.SLIM
                : bmi < 23 ? BodyTrait.BALANCED
                : bmi < 27 ? BodyTrait.CURVY
                : BodyTrait.FULL;
        BodyTrait focus = frame != BodyTrait.BALANCED ? frame
                : height != BodyTrait.AVERAGE ? height
                : BodyTrait.BALANCED;
        return new BodyProfile(height, frame, focus, bmi);
    }
}

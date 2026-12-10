package jp.kaiz.atsassistmod.controller;

/**
 * port (RTMR TrainControl, user decisions 2026-12-11): ATO speed control on RealTrainMod:Reborn's fine power steps.
 * The original switched between the highest power notch (10 km/h below the target) and coasting (2 km/h below); this
 * holds the target with the power step that balances the running resistance, the way a driver keeps a little power
 * on to hold the speed.
 * <ul>
 * <li>Target: the ATO speed limit - 1 km/h (the caller passes it).</li>
 * <li>Running resistance: measured every tick as the acceleration minus the traction of the applied power (coasting
 * resistance on the level, the gradient on a slope, a weaker traction of the car), smoothed.</li>
 * <li>Power: the step whose traction is closest to the wanted acceleration plus the resistance; a step is kept at
 * least {@link #HOLD_TICKS} unless the traction changes by more than {@link #SMALL_CHANGE}. On the level / uphill the
 * power stays on (at least the lowest step) and the train coasts only above the target by {@link #COAST_ABOVE}, until it
 * is {@link #COAST_RESUME_BELOW} below it: when even the lowest step is more than the resistance, power and coasting
 * alternate slowly instead of every second.</li>
 * <li>Downhill steeper than the coasting resistance: RTM's brake does not count the gradient, so no brake holds the
 * speed exactly. Above the target by {@link #BRAKE_ABOVE} a light brake is applied until the speed is
 * {@link #BRAKE_RELEASE_BELOW} below it, so that the brake is released as seldom as possible (the brake is never
 * eased to coasting on the way down).</li>
 * </ul>
 * Speeds in km/h, accelerations in km/h/s.
 */
public final class AtoGovernor {
    /** wanted acceleration per km/h below the target */
    static final float KP = 0.5F;
    static final float COAST_ABOVE = 0.8F;
    static final float COAST_RESUME_BELOW = 1.0F;
    /** the holding brake downhill: deceleration per km/h above the release speed */
    static final float BRAKE_GAIN = 0.25F;
    static final float BRAKE_ABOVE = 0.5F;
    static final float BRAKE_RELEASE_BELOW = 2.0F;
    static final int HOLD_TICKS = 20;
    static final float SMALL_CHANGE = 0.5F;
    /** smoothing of the measured resistance per tick */
    static final float GAIN = 0.1F;
    /** resistance (km/h/s) above which the line counts as downhill, below minus which as level / uphill */
    static final float DOWNHILL = 0.05F;
    /** below this speed the resistance is not measured (a standing train has none on the level) */
    static final float MEASURE_MIN = 1.0F;

    /** the car as the governor sees it */
    public interface Car {
        /** automatic power steps (the steps of a stepless car: any fine count) */
        int steps();

        /** traction (km/h/s) of a power ratio 0..1 at this speed */
        float traction(float ratio, float speedKmh);

        /** coasting resistance on the level (km/h/s, positive) */
        float coast();
    }

    /** the result: a power ratio, or a brake of this deceleration */
    public record Output(boolean brake, float value) {
    }

    /** measured acceleration minus traction (negative: slows the train), NaN until measured */
    private float resistance = Float.NaN;
    private float lastSpeed = Float.NaN;
    private int step = 0;
    private int held = HOLD_TICKS;
    private boolean braking = false;
    private boolean coasting = false;
    private boolean downhill = false;
    private float brakeDecel = 0.0F;

    public void reset() {
        this.lastSpeed = Float.NaN;
        this.step = 0;
        this.held = HOLD_TICKS;
        this.braking = false;
        this.coasting = false;
    }

    /** the resistance used now (km/h/s, negative = slows) */
    public float resistance(Car car) {
        return Float.isNaN(this.resistance) ? -car.coast() : this.resistance;
    }

    public boolean isBraking() {
        return this.braking;
    }

    /**
     * one tick of the train.
     *
     * @param speed        speed now (km/h)
     * @param appliedPower the effective power ratio of the tick that led to {@code speed}
     * @param appliedBrake whether that tick braked (the resistance is not measured then)
     * @param control      false while something else brakes / takes over: only measure, keep no state
     */
    public Output update(float speed, float target, float appliedPower, boolean appliedBrake, boolean control, Car car) {
        if (!Float.isNaN(this.lastSpeed) && !appliedBrake && this.lastSpeed >= MEASURE_MIN && speed >= MEASURE_MIN) {
            float measured = (speed - this.lastSpeed) * 20.0F;
            float d = measured - car.traction(appliedPower, this.lastSpeed);
            this.resistance = Float.isNaN(this.resistance) ? d : this.resistance + GAIN * (d - this.resistance);
        }
        this.lastSpeed = speed;
        ++this.held;
        if (!control) {
            this.step = 0;
            this.held = HOLD_TICKS;
            this.braking = false;
            this.coasting = false;
            return new Output(false, 0.0F);
        }

        float res = this.resistance(car);
        if (this.braking) {
            if (speed <= target - BRAKE_RELEASE_BELOW) {
                this.braking = false;
                this.held = HOLD_TICKS;
            } else {
                // a light brake, eased as the speed comes down; updated once a second
                if (this.held >= HOLD_TICKS) {
                    this.brakeDecel = Math.max(car.coast(), BRAKE_GAIN * (speed - (target - BRAKE_RELEASE_BELOW)));
                    this.held = 0;
                }
                return new Output(true, this.brakeDecel);
            }
        }

        float wanted = KP * (target - speed);
        float traction = wanted - res;
        // downhill: the gradient at least cancels the coasting resistance, no power holds the speed (with hysteresis)
        if (res > DOWNHILL) {
            this.downhill = true;
        } else if (res < -DOWNHILL) {
            this.downhill = false;
        }
        if (!this.downhill && this.coasting && speed > target + COAST_ABOVE + 0.1F) {
            this.downhill = true; // coasting does not slow the train (a slight downhill)
        }
        int steps = Math.max(1, car.steps());
        int best;
        if (this.downhill) {
            this.coasting = false;
            if (speed > target + BRAKE_ABOVE) {
                this.braking = true;
                this.step = 0;
                this.brakeDecel = Math.max(car.coast(), BRAKE_GAIN * (speed - (target - BRAKE_RELEASE_BELOW)));
                this.held = 0;
                return new Output(true, this.brakeDecel);
            }
            // coast and let the gradient bring the speed up; power only well below the target
            best = speed < target - BRAKE_RELEASE_BELOW - 1.0F && traction > 0.0F ? nearest(traction, steps, speed, car) : 0;
        } else {
            // level / uphill: keep power on; coast only above the target by COAST_ABOVE, until back at the target
            if (this.coasting) {
                if (speed <= target - COAST_RESUME_BELOW) {
                    this.coasting = false;
                }
            } else if (speed > target + COAST_ABOVE) {
                this.coasting = true;
            }
            best = this.coasting ? 0 : nearest(Math.max(0.0F, traction), steps, speed, car);
        }
        if (best != this.step) {
            float change = Math.abs(car.traction((float) best / steps, speed) - car.traction((float) this.step / steps, speed));
            if (this.held >= HOLD_TICKS || change > SMALL_CHANGE || best == 0 || this.step == 0) {
                this.step = best;
                this.held = 0;
            }
        }
        return new Output(false, (float) this.step / steps);
    }

    /**
     * the power step (1 .. steps) whose traction is closest to {@code traction}; of steps with the same traction (notches
     * of the same acceleration below their speed cut-off) the highest when more is wanted (full power on departure),
     * else the lowest
     */
    private static int nearest(float traction, int steps, float speed, Car car) {
        int best = steps;
        float bestDiff = Float.MAX_VALUE;
        for (int s = 1; s <= steps; ++s) {
            float a = car.traction((float) s / steps, speed);
            float diff = Math.abs(a - traction);
            if (diff < bestDiff - 1.0E-4F || (diff <= bestDiff + 1.0E-4F && a < traction)) {
                bestDiff = Math.min(bestDiff, diff);
                best = s;
            }
        }
        return best;
    }
}

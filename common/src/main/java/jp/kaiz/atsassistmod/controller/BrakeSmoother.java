package jp.kaiz.atsassistmod.controller;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import tw.com.c_trec.rtmr.api.train.TrainControl;
import tw.com.c_trec.rtmr.api.train.TrainControl.Command;

/**
 * port (RTMR TrainControl, user decision 2026-12-12): the brake of one channel (TASC, ATO, ATC speed notices) without
 * jumping between two car notches. A brake asked for every tick from the needed deceleration settles on a notch
 * boundary and alternates between the two notches; pack sound scripts see the car notch (su.getNotch()) and play the
 * brake release sound each time the brake gets one notch lighter.
 * <ul>
 * <li>Within the current car notch the brake follows the need on the fine steps (the car notch does not change).</li>
 * <li>A stronger notch is taken once the need is more than {@link #MARGIN} notch above the current one (at once); a
 * lighter one once the need is more than {@link #MARGIN} notch below the current notch's range and the current notch
 * has been held at least {@link #HOLD_TICKS}. Until then the nearest fine step of the current notch is used.</li>
 * <li>Decided once per tick of the train (ATSAssistMod runs at the start and at the end of each server tick).</li>
 * </ul>
 */
final class BrakeSmoother {
    static final float MARGIN = 0.5F;
    static final int HOLD_TICKS = 10;
    private static final float EPS = 1.0E-4F;

    /** the car notch in use (1 .. service), 0 = not braking */
    private int notch = 0;
    private int held = 0;
    private int tick = Integer.MIN_VALUE;
    private Command command = Command.brake(TrainController.MIN_BRAKE);

    void reset() {
        this.notch = 0;
        this.tick = Integer.MIN_VALUE;
    }

    /** the car notch in use, 0 = not braking */
    int notch() {
        return this.notch;
    }

    /** a service brake for the needed deceleration (km/h/s; at least the lowest step) */
    Command brake(EntityTrainBase train, CarBrakes brakes, float kmhps) {
        if (train.tickCount == this.tick) {
            return this.command;
        }
        this.tick = train.tickCount;
        ++this.held;
        int service = brakes.service();
        if (service <= 0) {
            return this.command = Command.brake(TrainController.MIN_BRAKE);
        }
        float pos = Math.max(EPS, brakes.position(kmhps));
        int want = Math.max(1, Math.min(service, (int) Math.ceil(pos - EPS)));
        if (this.notch == 0) {
            this.notch = want;
            this.held = 0;
        } else if (want > this.notch) {
            if (pos > this.notch + MARGIN || want > this.notch + 1) {
                this.notch = want;
                this.held = 0;
            }
        } else if (want < this.notch) {
            if (pos < this.notch - 1 - MARGIN && this.held >= HOLD_TICKS) {
                this.notch = want;
                this.held = 0;
            }
        }
        // the fine step nearest to the need inside the car notch
        float lo = this.notch - 1, hi = this.notch;
        if (TrainControl.isStepless(train)) {
            float p = Math.max(lo + 0.01F, Math.min(hi, pos));
            return this.command = Command.brake(p / service);
        }
        int steps = Math.max(1, TrainControl.autoSteps(train)[1] - 1);
        // steps k whose position k * service / steps lies in (lo, hi]: their car notch is this one
        int kMin = (int) Math.floor(lo * steps / service + EPS) + 1;
        int kMax = (int) Math.floor(hi * steps / service + EPS);
        if (kMin > kMax) {
            // fewer automatic steps than notches: the whole notch
            return this.command = Command.brake((float) this.notch / service);
        }
        int k = Math.max(kMin, Math.min(kMax, Math.round(pos * steps / service)));
        return this.command = Command.brake((float) k / steps);
    }
}

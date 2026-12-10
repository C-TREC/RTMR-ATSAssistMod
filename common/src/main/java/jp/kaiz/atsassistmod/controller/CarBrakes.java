package jp.kaiz.atsassistmod.controller;

import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;

/**
 * port (RTMR TrainControl): the brake table of a car in km/h/s, so that ATSAssistMod's brake commands (fixed notches
 * B4 / B7 of RTM's default 7-step table, or a needed deceleration) fit cars with other tables.
 */
final class CarBrakes {
    /** RTM speed per tick -> km/h per second */
    private static final float KMHPS = 1440.0F;

    private final float[] dec;
    private final int service;

    private CarBrakes(float[] dec) {
        this.dec = dec;
        this.service = Math.max(0, dec.length - 2);
    }

    static CarBrakes of(EntityTrainBase train) {
        TrainConfig cfg = train.getResourceState().getResourceSet().getConfig();
        return new CarBrakes(cfg.deccelerations);
    }

    /** the coasting resistance (km/h/s) */
    float coast() {
        return this.dec.length > 0 ? Math.abs(this.dec[0]) * KMHPS : 0.0F;
    }

    /** the highest service brake (km/h/s) */
    float maxService() {
        return this.service > 0 ? Math.abs(this.dec[this.service]) * KMHPS : 0.0F;
    }

    /** the deceleration at {@code ratio} (0..1) of the highest service brake, linear between the notches */
    float ofRatio(float ratio) {
        if (this.service == 0) {
            return 0.0F;
        }
        float pos = Math.max(0.0F, Math.min(1.0F, ratio)) * this.service;
        int n = Math.min((int) Math.floor(pos), this.service - 1);
        float a = Math.abs(this.dec[n]), b = Math.abs(this.dec[n + 1]);
        return (a + (b - a) * (pos - n)) * KMHPS;
    }
}

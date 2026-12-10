package jp.kaiz.atsassistmod.controller;

public class SpeedOrder {
    private final int targetSpeedH;
    private double targetDistance;
    private boolean autoBrake;
    private boolean enable = false;
    private boolean breaking = false;

    public SpeedOrder(int targetSpeed, double targetDistance) {
        this.targetSpeedH = targetSpeed;
        this.targetDistance = targetDistance;
    }

    public SpeedOrder(int targetSpeed, double targetDistance, boolean autoBrake) {
        this.targetSpeedH = targetSpeed;
        this.targetDistance = targetDistance;
        this.autoBrake = autoBrake;
    }

    public int getTargetSpeed() {
        return this.targetSpeedH;
    }

    public void moveDistance(double movedDistance) {
        if (!enable) {
            if (targetDistance <= 0) {
                targetDistance = 0;
                this.enable = true;
            } else {
                this.targetDistance = this.targetDistance - movedDistance;
            }
        }
    }

    public boolean isEnable() {
        return enable;
    }

    public boolean isAutoBrake() {
        return autoBrake;
    }

    /**
     * port (RTMR TrainControl, user decision 2026-12-10): the deceleration (m/s²) this notice asks for now, NaN while it
     * does not brake. As before the brake starts only once the needed deceleration passes {@code start} (the original
     * table began at B5 above 0.8 m/s²); from then on the notice asks for exactly the needed deceleration (0: coast)
     * instead of picking B4..EB from a table.
     */
    public double getNeedDeceleration(float nowSpeedH, double start) {
        double deceleration = this.getReqDeceleration(nowSpeedH);
        if (!this.breaking) {
            if (!(deceleration > start)) {
                return Double.NaN;
            }
            this.breaking = true;
        }
        return deceleration > 0.0D ? deceleration : 0.0D;
    }

    private double getReqDeceleration(float nowSpeedH) {
        if (this.targetSpeedH - 2 > nowSpeedH) {
            return 0;
        }
        //秒速 m/s
        float downSpeed1 = (nowSpeedH - (this.targetSpeedH - 2)) / 3.6f;
        float downSpeed2 = (nowSpeedH + (this.targetSpeedH - 2)) / 3.6f;
        double decelerationSecond = (this.targetDistance - 10) / (downSpeed2 / 2f);
        return downSpeed1 / decelerationSecond;
    }
}
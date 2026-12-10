package jp.kaiz.atsassistmod.controller;

//結構違うから継承しなくていい
public class TASCController {
    private double stopDistance;
    private boolean enable = false;
    private boolean breaking = false;

    private static final double DISABLE_DISTANCE = -1.0D;

    public TASCController() {
        this.stopDistance = DISABLE_DISTANCE;
    }

    public void changeTargetDistance(double movedDistance) {
        this.stopDistance = Math.max((this.stopDistance - movedDistance), DISABLE_DISTANCE);

    }

    public void setStopDistance(double stopDistance) {
        this.stopDistance = stopDistance;
    }

    public double getStopDistance() {
        return stopDistance;
    }

    public void enable(double targetDistance) {
        this.stopDistance = targetDistance;
        this.enable = true;
    }

    public void disable() {
        this.breaking = false;
        this.stopDistance = DISABLE_DISTANCE;
        this.enable = false;
    }

    public boolean isEnable() {
        return this.enable;
    }

    public boolean isBreaking() {
        return this.breaking;
    }

    public boolean isStopPosition() {
        return this.stopDistance < 1.0D;
    }

    /**
     * port (RTMR TrainControl, user decision 2026-12-10): the deceleration (m/s²) needed to stop at the stop position,
     * NaN while TASC does not brake. As before the brake starts only once the needed deceleration passes {@code start}
     * (the original table began at B6 above 1.0 m/s²); from then on TASC asks for exactly the needed deceleration
     * instead of switching between B4 and EB. The stop position itself (less than 1 m left) is handled by the caller.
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
        //秒速 m/s
//		float speedS = nowSpeedH / 3.6f;
//		double decelerationSecond = this.targetDistance / (speedS / 2f);
//		return speedS / decelerationSecond;
        return Math.pow(nowSpeedH, 2) / (this.stopDistance * 7.2d) / 3.6d;
    }

    public void setBraking(boolean b) {
        this.breaking = b;
    }
}
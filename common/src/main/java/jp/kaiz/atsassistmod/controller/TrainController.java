package jp.kaiz.atsassistmod.controller;

import jp.kaiz.atsassistmod.controller.trainprotection.TrainProtection;
import jp.kaiz.atsassistmod.controller.trainprotection.TrainProtectionType;
import jp.ngt.rtm.entity.train.EntityTrainBase;
import jp.ngt.rtm.modelpack.cfg.TrainConfig;
import tw.com.c_trec.rtmr.api.train.TrainControl;
import tw.com.c_trec.rtmr.api.train.TrainControl.Command;
import tw.com.c_trec.rtmr.api.train.TrainControl.Kind;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * port (RTMR TrainControl, user decisions 2026-12-10): ATSAssistMod no longer moves the driver's lever. Its systems
 * request on RTM:Reborn's train control channels; RTM:Reborn combines them with the lever (EB first, the strongest
 * brake, any brake cuts power, the automatic system drives instead of the driver):
 * <ul>
 * <li>PROTECTION "atsassistmod:atc": over the speed limit (B4 / B7 of the car), auto brake speed notices;
 * "atsassistmod:&lt;train protection&gt;": station premises, ATACS, R-ATS, Rn-ATS; "atsassistmod:eb": the
 * emergency brake button, held until the train stands and the driver put the lever to EB.</li>
 * <li>AUTOMATIC "atsassistmod:ato": ATO power / coast and its speed notices; "atsassistmod:tasc": TASC.</li>
 * </ul>
 * The original fixed notches of RTM's default table (B4, B5, B7, EB = -8, P5) are taken as ratios of each car's own
 * table; speed notices and TASC ask for the deceleration they need once it passes the original start threshold.
 * A hardware master controller (setControllerNotch) is the driver's lever.
 * <p>
 * User decisions 2026-12-11: ATO holds its target (the ATO speed limit - 1 km/h) on the fine power steps
 * ({@link AtoGovernor}) instead of switching between full power and coasting; a brake that is no longer needed is
 * eased to the lowest step instead of being released to coasting (no brake release sound on the way down; it is
 * released when the speed notice is met or the train stands); TASC stops and holds with B5 (the original B7).
 * User decision 2026-12-12: these brakes do not jump between two car notches ({@link BrakeSmoother}).
 */
public class TrainController {
    /** requests last a few ticks and are renewed every tick; they run out if this controller is dropped */
    private static final int TTL = 5;
    /** needed deceleration (m/s²) above which a speed notice starts to brake (the original table: B5 above 0.8) */
    public static double noticeBrakeStart = 0.8D;
    /** needed deceleration (m/s²) above which TASC starts to brake (the original table: B6 above 1.0) */
    public static double tascBrakeStart = 1.0D;
    /** the brake of the TASC stop and of the hold after it: B5 of RTM's default table (the original B7) */
    static final float TASC_STOP_BRAKE = 5.0F / 7.0F;
    /**
     * TASC brakes with need + k (need - the stop brake's deceleration), so that the needed deceleration converges to the
     * stop brake's (d need / dt = -k v / d (need - stop brake)) and the stop brake, taken for the last metre, stops the
     * train on the stop position (user decision 2026-12-12)
     */
    static final float TASC_CONVERGE = 1.0F;
    /** the lowest brake step (any ratio above 0 is at least one step) */
    static final float MIN_BRAKE = 1.0E-3F;

    static final String CH_ATC = "atsassistmod:atc", CH_EB = "atsassistmod:eb", CH_ATO = "atsassistmod:ato", CH_TASC = "atsassistmod:tasc";

    private final List<SpeedOrder> speedOrderList = new ArrayList<>();
    private final List<Integer> speedLimit = new ArrayList<>();
    private int maxSpeed = 0;

    private boolean ATO = false;
    private final AtoGovernor governor = new AtoGovernor();
    /** the train's tick the governor last ran on (onUpdate runs at the start and at the end of each server tick) */
    private int governorTick = Integer.MIN_VALUE;
    private Command atoCommand = Command.coast();
    /** the governor's brake (km/h/s), NaN while it does not brake */
    private float atoBrake = Float.NaN;
    /** the brakes of the channels without jumping between two car notches (user decision 2026-12-12) */
    private final BrakeSmoother atcBrake = new BrakeSmoother(), tascBrakeSmoother = new BrakeSmoother(), atoBrakeSmoother = new BrakeSmoother();
    public final TASCController tascController = new TASCController();

    private TrainProtection tp;

    private EntityTrainBase train;

    private double[] coordinates;

    private final int savedEntityID;

    private boolean emergencyBrake = false;

    private boolean manualDrive = false;

    /** after a TASC stop the brake is held until the driver moves the lever (the original left the lever at B7) */
    private int stopHoldLever = Integer.MIN_VALUE;

    /** the channels requested last tick and their kind */
    private final Map<String, Kind> requested = new HashMap<>();

    //null処理めんどいからこれとインスタンス比較で
    public static final TrainController NULL = new TrainController();

    public TrainController() {
        this.savedEntityID = -1;
        this.setTrainProtection(TrainProtectionType.NONE);
    }

    public TrainController(EntityTrainBase train) {
        this.savedEntityID = train.getId();
        this.train = train;
        this.setTrainProtection(TrainProtectionType.NONE);
    }

    /** the emergency brake button: EB on "atsassistmod:eb" until the train stands and the lever is at EB */
    public void setEB() {
        if (this.train != null) {
            this.emergencyBrake = true;
        }
    }

    public boolean isEmergencyBrake() {
        return this.emergencyBrake;
    }

    public void setManualDrive(boolean manualDrive) {
        this.manualDrive = manualDrive;
    }

    public boolean isManualDrive() {
        return this.manualDrive;
    }

    /**
     * a hardware master controller (P1..P5, B1..B7, -8 = EB of RTM's default layout): the driver's lever, so it sets
     * the lever (EB = the car's EB notch, other notches within the car's range)
     */
    public void setControllerNotch(byte notch) {
        if (this.train == null || !this.train.isControlCar()) {
            return;
        }
        int eb = TrainControl.emergencyNotch(this.train);
        int lever = notch <= -8 ? eb : Math.max(eb, Math.min(TrainControl.powerSteps(this.train), notch));
        this.train.setNotch(lever);
    }

    public int getSavedEntityID() {
        return savedEntityID;
    }

    public void addSpeedOrder(SpeedOrder speedOrder) {
        this.speedOrderList.add(speedOrder);
    }

    public void setMaxSpeed(int maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public void removeSpeedLimit() {
        if (!this.speedLimit.isEmpty()) {
            this.speedLimit.remove(0);
        }
    }

    public void removeAllSpeedLimit() {
        if (!this.speedLimit.isEmpty()) {
            this.speedLimit.clear();
        }
    }

    //速度制限
    public int getSpeedLimit() {
        //未設定の時はInteger.MAX_VALUEを返す
        return this.speedLimit.stream().mapToInt(v -> v).min().orElse(Integer.MAX_VALUE);

    }

    //ATOの目標速度 制限とは別
    public int getATOSpeedLimit() {
        int minLimit = this.speedLimit.stream().mapToInt(v -> v).min().orElse(this.maxSpeed);
        return Math.min(this.getTrainProtectionSpeedLimit(), Math.min(minLimit, this.maxSpeed));
    }

    //ATACS速度
    public int getTrainProtectionSpeedLimit() {
        //未設定の時はInteger.MAX_VALUEを返す
        return this.tp.getDisplaySpeed();
    }

    public void enableATO(int speed) {
        if (!this.ATO) {
            this.governor.reset();
        }
        this.ATO = true;
        this.maxSpeed = speed;
    }

    public void disableATO() {
        this.ATO = false;
    }

    public boolean isATO() {
        return ATO;
    }

    public void setTrainProtection(TrainProtectionType type) {
        try {
            this.tp = type.aClass.newInstance();
            if (this.train != null) {
                this.train.getResourceState().getDataMap().setString("ATSAssist_CurrentTP", type.name, 1);
            }
        } catch (InstantiationException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    public TrainProtectionType getTrainProtectionType() {
        return this.tp.getType();
    }

    //Tick毎の処理
    public void onUpdate() throws Exception {
        if (train == null) {
            return;
        }

        //移動距離
        double movedDistance = this.getMovedDistance();

        //時速 km/h
        float speedH = train.getSpeed() * 72f;

        CarBrakes brakes = CarBrakes.of(this.train);
        boolean automatic = this.ATO && !this.isManualDrive();
        Map<String, Command> out = new HashMap<>();

        // protection "atc": the strongest of the auto brake notices and the over speed brake (km/h/s, EB)
        float atcKmhps = -1.0F;
        boolean atcEb = false;
        // automatic "ato": the strongest of the notices while ATO drives
        float atoKmhps = -1.0F;
        boolean atoEb = false;
        // the lowest target of the notices that started to brake: ATO holds it until the limit section
        int noticeTarget = Integer.MAX_VALUE;

        List<SpeedOrder> removeList = new ArrayList<>();
        //制限速度
        for (SpeedOrder speedOrder : this.speedOrderList) {
            if (speedOrder.isEnable()) {
                //制限速度区間に入った時
                this.speedLimit.add(speedOrder.getTargetSpeed());
                removeList.add(speedOrder);
            } else {
                speedOrder.moveDistance(movedDistance);
                //ATO有効時予告に基づきブレーキ
                if (speedOrder.isAutoBrake() || automatic) {
                    double need = speedOrder.getNeedDeceleration(speedH, noticeBrakeStart);
                    if (!Double.isNaN(need)) {
                        noticeTarget = Math.min(noticeTarget, speedOrder.getTargetSpeed());
                        float kmhps = (float) (need * 3.6D);
                        // the original table: EB above B7 of the default table (1.4 m/s²) -> above the car's B max
                        boolean eb = kmhps > brakes.maxService();
                        if (speedOrder.isAutoBrake()) {
                            atcEb |= eb;
                            atcKmhps = Math.max(atcKmhps, kmhps);
                        } else {
                            atoEb |= eb;
                            atoKmhps = Math.max(atoKmhps, kmhps);
                        }
                    }
                }
            }
        }

        this.speedOrderList.removeAll(removeList);

        //スピードオーバー時
        boolean overSpeed = speedH > this.getSpeedLimit();
        if (overSpeed) {
            //5km/h以上オーバーの時はB7 (5km/h未満はB4)
            atcKmhps = Math.max(atcKmhps, brakes.ofRatio(speedH - this.getSpeedLimit() < 5f ? 4.0F / 7.0F : 1.0F));
        }
        if (atcEb) {
            out.put(CH_ATC, Command.emergency());
        } else if (atcKmhps > 0.0F) {
            // a notice that still asks for less than the coasting resistance keeps the lowest brake step
            out.put(CH_ATC, this.atcBrake.brake(this.train, brakes, atcKmhps));
        } else if (atcKmhps == 0.0F) {
            // the notice is met (below its target - 2 km/h): no brake, the power stays cut (the original "notch 0")
            out.put(CH_ATC, Command.powerLimit(0.0F));
        }

        //TASC
        boolean tascBrake = false;
        this.tascController.changeTargetDistance(movedDistance);
        if (this.stopHoldLever != Integer.MIN_VALUE && (this.train.getNotch() != this.stopHoldLever || this.ATO || this.tascController.isEnable())) {
            this.stopHoldLever = Integer.MIN_VALUE; // the driver moved the lever (or a new ATO / TASC run)
        }
        if (this.tascController.isEnable()) {
            if (this.tascController.isStopPosition()) {
                // less than 1 m left: B5 until the train stands, then TASC ends
                this.tascController.setBraking(true);
                this.ATO = false;
                if (speedH <= 0F || this.isManualDrive()) {
                    this.tascController.disable();
                    if (!this.isManualDrive()) {
                        this.stopHoldLever = this.train.getNotch();
                    }
                } else {
                    out.put(CH_TASC, Command.brake(TASC_STOP_BRAKE));
                    tascBrake = true;
                }
            } else {
                double need = this.tascController.getNeedDeceleration(speedH, tascBrakeStart);
                if (this.tascController.isBreaking()) {
                    this.disableATO();
                    if (!this.isManualDrive()) {
                        float kmhps = (float) (need * 3.6D);
                        float stop = tascStopDeceleration(this.train, brakes);
                        float command = Math.max(0.0F, kmhps + TASC_CONVERGE * (kmhps - stop));
                        out.put(CH_TASC, kmhps > brakes.maxService() ? Command.emergency() : this.tascBrakeSmoother.brake(this.train, brakes, command));
                        tascBrake = true;
                    }
                }
            }
        }
        if (this.stopHoldLever != Integer.MIN_VALUE) {
            out.put(CH_TASC, Command.brake(TASC_STOP_BRAKE));
            tascBrake = true;
        }

        //保安装置全処理
        this.tp.onTick(train, movedDistance);
        int tpNotch = this.tp.getNotch(speedH);
        Command tpCommand = notchCommand(tpNotch);
        String tpChannel = "atsassistmod:" + this.tp.getType().name().toLowerCase(Locale.ROOT);
        if (tpCommand != null) {
            out.put(tpChannel, tpCommand);
        }

        //非常ブレーキ: held until the train stands and the driver put the lever to EB
        if (this.emergencyBrake) {
            if (speedH <= 0F && this.train.getNotch() <= TrainControl.emergencyNotch(this.train)) {
                this.emergencyBrake = false;
            } else {
                out.put(CH_EB, Command.emergency());
            }
        }

        // ATO: the notices' brake, else the governor (fine power steps / coasting / a light brake downhill); no power
        // while anything else brakes
        boolean noticeBrake = atoEb || atoKmhps > 0.0F;
        boolean anyBrake = out.containsKey(CH_ATC) || tpCommand != null || this.emergencyBrake || tascBrake || noticeBrake;
        if (automatic && !this.tascController.isBreaking()) {
            if (this.train.tickCount != this.governorTick) {
                // once per tick of the train: the speed and the effective command of that tick
                this.governorTick = this.train.tickCount;
                boolean appliedBrake = TrainControl.brakeRatio(this.train) > 0.0F || TrainControl.isEmergencyBrake(this.train);
                float target = Math.min(this.getATOSpeedLimit(), noticeTarget) - 1.0F;
                AtoGovernor.Output o = this.governor.update(Math.abs(speedH), target, TrainControl.powerRatio(this.train),
                        appliedBrake, !anyBrake, new CarTraction(this.train, brakes));
                this.atoBrake = o.brake() ? o.value() : Float.NaN;
                this.atoCommand = o.value() > 0.0F ? Command.power(o.value()) : Command.coast();
            }
            if (atoEb) {
                out.put(CH_ATO, Command.emergency());
            } else if (atoKmhps > 0.0F) {
                out.put(CH_ATO, this.atoBrakeSmoother.brake(this.train, brakes, atoKmhps));
            } else if (anyBrake) {
                out.put(CH_ATO, Command.coast());
            } else if (!Float.isNaN(this.atoBrake)) {
                out.put(CH_ATO, this.atoBrakeSmoother.brake(this.train, brakes, this.atoBrake));
            } else {
                out.put(CH_ATO, this.atoCommand);
            }
        } else {
            this.governorTick = Integer.MIN_VALUE;
            this.governor.reset();
        }

        // a channel that no longer uses its fine brake starts again from the needed notch next time
        if (!isSmoothed(out.get(CH_ATC))) this.atcBrake.reset();
        if (!isSmoothed(out.get(CH_TASC))) this.tascBrakeSmoother.reset();
        if (!isSmoothed(out.get(CH_ATO))) this.atoBrakeSmoother.reset();

        this.send(out, tpChannel);
    }

    /** the deceleration (km/h/s) of the TASC stop brake as RealTrainMod:Reborn applies it (B5, rounded to the steps) */
    static float tascStopDeceleration(EntityTrainBase train, CarBrakes brakes) {
        float ratio = TASC_STOP_BRAKE;
        if (!TrainControl.isStepless(train)) {
            int steps = Math.max(1, TrainControl.autoSteps(train)[1] - 1);
            ratio = (float) Math.max(1, Math.round(ratio * steps)) / steps;
        }
        return brakes.ofRatio(ratio);
    }

    /** a service brake ratio below the TASC stop brake / the EB: one of the smoothed brakes (or the TASC stop brake) */
    private static boolean isSmoothed(Command c) {
        return c != null && c.type() == Command.Type.BRAKE_RATIO;
    }

    /** the car's traction table for the ATO governor (RTM's accelerateions / maxSpeed; a pack script: the table too) */
    private static final class CarTraction implements AtoGovernor.Car {
        private final TrainConfig cfg;
        private final int notches, steps;
        private final float coast;

        CarTraction(EntityTrainBase train, CarBrakes brakes) {
            this.cfg = train.getResourceState().getResourceSet().getConfig();
            this.notches = TrainControl.powerSteps(train);
            this.steps = TrainControl.isStepless(train) ? 200 : TrainControl.autoSteps(train)[0];
            this.coast = brakes.coast();
        }

        @Override
        public int steps() {
            return this.steps;
        }

        @Override
        public float traction(float ratio, float speedKmh) {
            float pos = Math.max(0.0F, Math.min(1.0F, ratio)) * this.notches;
            int n = (int) Math.floor(pos);
            float t = pos - n;
            float lo = n == 0 ? 0.0F : this.notch(n, speedKmh);
            return t <= 1.0E-4F || n >= this.notches ? lo : lo + (this.notch(n + 1, speedKmh) - lo) * t;
        }

        /** power notch k (1..) as EnumNotch: 0 at / above its maxSpeed, else the table (km/h/s) */
        private float notch(int k, float speedKmh) {
            if (speedKmh / 72.0F >= this.cfg.maxSpeed[Math.min(this.cfg.maxSpeed.length - 1, k - 1)]) {
                return 0.0F;
            }
            return this.cfg.accelerateions[Math.min(this.cfg.accelerateions.length - 1, k - 1)] * 1440.0F;
        }

        @Override
        public float coast() {
            return this.coast;
        }
    }

    /** an ATSAssistMod notch of RTM's default table as a protection command: -8 = EB, -k = k / 7 of the car's B max */
    static Command notchCommand(int notch) {
        if (notch >= 1) {
            return null;
        }
        if (notch <= -8) {
            return Command.emergency();
        }
        return notch == 0 ? Command.powerLimit(0.0F) : Command.brake(-notch / 7.0F);
    }

    private void send(Map<String, Command> out, String tpChannel) {
        for (Map.Entry<String, Command> e : out.entrySet()) {
            String id = e.getKey();
            Kind kind = CH_ATO.equals(id) || CH_TASC.equals(id) ? Kind.AUTOMATIC : Kind.PROTECTION;
            TrainControl.request(this.train, id, kind, e.getValue(), TTL);
            this.requested.put(id, kind);
        }
        this.requested.keySet().removeIf(id -> {
            if (out.containsKey(id)) {
                return false;
            }
            TrainControl.release(this.train, id);
            return true;
        });
    }

    /** releases every request of this controller (the formation is no longer tracked) */
    public void releaseAll() {
        if (this.train != null) {
            for (String id : this.requested.keySet()) {
                TrainControl.release(this.train, id);
            }
        }
        this.requested.clear();
    }

    /**
     * port (user decision 2026-12-12): {how far the formation moved this tick after {@code car}'s box first touched
     * {@code detect}, how far it moved this tick} (horizontal, as the TASC distance is counted). A ground unit sees the
     * train only after it moved (block entities tick after entities) and this tick's movement is still taken off the
     * TASC distance at the end of the server tick: a TASC distance counted from the touch is base - passed + moved.
     * {0, 0} before this controller has a position.
     */
    public double[] passedThisTick(EntityTrainBase car, net.minecraft.world.phys.AABB detect) {
        if (this.train == null || this.coordinates == null) {
            return new double[]{0.0D, 0.0D};
        }
        double dx = this.train.getX() - this.coordinates[0], dy = this.train.getY() - this.coordinates[1], dz = this.train.getZ() - this.coordinates[2];
        double moved = Math.sqrt(dx * dx + dz * dz);
        if (moved < 1.0E-6D) {
            return new double[]{0.0D, 0.0D};
        }
        net.minecraft.world.phys.AABB now = car.getBoundingBox();
        net.minecraft.world.phys.AABB old = now.move(-dx, -dy, -dz);
        if (old.intersects(detect)) {
            return new double[]{moved, moved}; // touching since before this tick: counted from its start
        }
        // the earliest fraction of this tick's movement at which the box touches (slab method)
        double enter = 0.0D, exit = 1.0D;
        double[][] axes = {{old.minX, old.maxX, detect.minX, detect.maxX, dx}, {old.minY, old.maxY, detect.minY, detect.maxY, dy},
                {old.minZ, old.maxZ, detect.minZ, detect.maxZ, dz}};
        for (double[] a : axes) {
            if (Math.abs(a[4]) < 1.0E-9D) {
                if (a[1] <= a[2] || a[0] >= a[3]) {
                    return new double[]{0.0D, moved};
                }
            } else {
                double t1 = (a[2] - a[1]) / a[4], t2 = (a[3] - a[0]) / a[4];
                enter = Math.max(enter, Math.min(t1, t2));
                exit = Math.min(exit, Math.max(t1, t2));
            }
        }
        if (enter > exit) {
            return new double[]{0.0D, moved};
        }
        return new double[]{(1.0D - enter) * moved, moved};
    }

    private double getMovedDistance() {
        if (this.coordinates == null) {
            this.coordinates = new double[]{train.getX(), train.getY(), train.getZ()};
            return 0d;
        } else {
            //前回の座標を取得
            double[] oldXYZ = this.coordinates;
            //今回の座標
            double[] XYZ = {train.getX(), train.getY(), train.getZ()};
            //今回の座標を記録
            this.coordinates = XYZ;

            //移動距離を計算
            //勾配計算ナシ
            return Math.sqrt(Math.pow((oldXYZ[0] - XYZ[0]), 2) /*+ Math.pow((oldXYZ[1]-XYZ[1]),2)*/ + Math.pow((oldXYZ[2] - XYZ[2]), 2));
        }
    }
}

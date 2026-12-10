package jp.kaiz.atsassistmod.controller;

import jp.kaiz.atsassistmod.controller.trainprotection.TrainProtection;
import jp.kaiz.atsassistmod.controller.trainprotection.TrainProtectionType;
import jp.ngt.rtm.entity.train.EntityTrainBase;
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
 */
public class TrainController {
    /** requests last a few ticks and are renewed every tick; they run out if this controller is dropped */
    private static final int TTL = 5;
    /** needed deceleration (m/s²) above which a speed notice starts to brake (the original table: B5 above 0.8) */
    public static double noticeBrakeStart = 0.8D;
    /** needed deceleration (m/s²) above which TASC starts to brake (the original table: B6 above 1.0) */
    public static double tascBrakeStart = 1.0D;

    static final String CH_ATC = "atsassistmod:atc", CH_EB = "atsassistmod:eb", CH_ATO = "atsassistmod:ato", CH_TASC = "atsassistmod:tasc";

    private final List<SpeedOrder> speedOrderList = new ArrayList<>();
    private final List<Integer> speedLimit = new ArrayList<>();
    private int maxSpeed = 0;

    private boolean ATO = false;
    private boolean acceleratorControlling = false;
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
        boolean wantAccelerate = this.acceleratorControlling;
        if (overSpeed) {
            //5km/h以上オーバーの時はB7 (5km/h未満はB4)
            atcKmhps = Math.max(atcKmhps, brakes.ofRatio(speedH - this.getSpeedLimit() < 5f ? 4.0F / 7.0F : 1.0F));
        } else if (automatic) {
            //10km/h下回っていたら加速 制限時速より2km/h下まで加速で解除
            if (!this.acceleratorControlling) {
                if ((this.getATOSpeedLimit() - speedH) > 10 || speedH == 0) {
                    wantAccelerate = true;
                }
            } else if (this.getATOSpeedLimit() - speedH < 2) {
                wantAccelerate = false;
            }
        }
        if (atcEb) {
            out.put(CH_ATC, Command.emergency());
        } else if (atcKmhps >= 0.0F) {
            // a notice below the coasting resistance still cuts the power (the original "notch 0")
            out.put(CH_ATC, atcKmhps > brakes.coast() ? Command.deceleration(atcKmhps) : Command.powerLimit(0.0F));
        }

        //TASC
        boolean tascBrake = false;
        this.tascController.changeTargetDistance(movedDistance);
        if (this.stopHoldLever != Integer.MIN_VALUE && (this.train.getNotch() != this.stopHoldLever || this.ATO || this.tascController.isEnable())) {
            this.stopHoldLever = Integer.MIN_VALUE; // the driver moved the lever (or a new ATO / TASC run)
        }
        if (this.tascController.isEnable()) {
            if (this.tascController.isStopPosition()) {
                // less than 1 m left: the highest service brake until the train stands, then TASC ends
                this.tascController.setBraking(true);
                this.ATO = false;
                if (speedH <= 0F || this.isManualDrive()) {
                    this.tascController.disable();
                    if (!this.isManualDrive()) {
                        this.stopHoldLever = this.train.getNotch();
                    }
                } else {
                    out.put(CH_TASC, Command.brake(1.0F));
                    tascBrake = true;
                }
            } else {
                double need = this.tascController.getNeedDeceleration(speedH, tascBrakeStart);
                if (this.tascController.isBreaking()) {
                    this.disableATO();
                    if (!this.isManualDrive()) {
                        float kmhps = (float) (need * 3.6D);
                        out.put(CH_TASC, kmhps > brakes.maxService() ? Command.emergency()
                                : kmhps > brakes.coast() ? Command.deceleration(kmhps) : Command.coast());
                        tascBrake = true;
                    }
                }
            }
        }
        if (this.stopHoldLever != Integer.MIN_VALUE) {
            out.put(CH_TASC, Command.brake(1.0F));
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

        // ATO: power up to the target speed, coast, or the notices' brake; no power while anything brakes
        boolean anyBrake = out.containsKey(CH_ATC) || tpCommand != null || this.emergencyBrake || tascBrake || atoKmhps >= 0.0F;
        this.acceleratorControlling = !anyBrake && automatic && wantAccelerate;
        if (automatic && !this.tascController.isBreaking()) {
            if (atoEb) {
                out.put(CH_ATO, Command.emergency());
            } else if (atoKmhps >= 0.0F) {
                out.put(CH_ATO, atoKmhps > brakes.coast() ? Command.deceleration(atoKmhps) : Command.coast());
            } else {
                out.put(CH_ATO, this.acceleratorControlling ? Command.power(1.0F) : Command.coast());
            }
        }

        this.send(out, tpChannel);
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

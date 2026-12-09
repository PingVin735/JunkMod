package me.PingVin735.junkmod.disorder;

public class PlayerDisorderData {
    private boolean isCharging;
    private int chargeLevel;
    private int maxCharge;
    private int chargingButton;

    private boolean isSustaining;
    private int sustainLevel;
    private int sustainingButton;

    public PlayerDisorderData() {
        this(false, 0, 0, 0, false, 0, 0);
    }


    public PlayerDisorderData(boolean isCharging, int chargeLevel, int maxCharge, int chargingButton,
    boolean isSustaining, int sustainLevel, int sustainingButton) {
        this.isCharging = isCharging;
        this.chargeLevel = chargeLevel;
        this.maxCharge = maxCharge;
        this.chargingButton = chargingButton;
        this.isSustaining = isSustaining;
        this.sustainLevel = sustainLevel;
        this.sustainingButton = sustainingButton;
    }


    public boolean isCharging() { return isCharging; }
    public void setCharging(boolean charging) { this.isCharging = charging; }

    public int getChargeLevel() { return chargeLevel; }
    public void setChargeLevel(int chargeLevel) { this.chargeLevel = Math.max(0, chargeLevel); }

    public int getMaxCharge() { return maxCharge; }
    public void setMaxCharge(int maxCharge) { this.maxCharge = maxCharge; }

    public int getChargingButton() { return chargingButton; }
    public void setChargingButton(int chargingButton) { this.chargingButton = chargingButton; }

    public boolean isSustaining() { return isSustaining; }
    public void setSustaining(boolean sustaining) { this.isSustaining = sustaining; }

    public int getSustainLevel() { return sustainLevel; }
    public void setSustainLevel(int sustainLevel) { this.sustainLevel = Math.max(0, sustainLevel); }

    public int getSustainingButton() { return sustainingButton; }
    public void setSustainingButton(int sustainingButton) { this.sustainingButton = sustainingButton; }


    public void tick() {

        if (isCharging) {
            chargeLevel += chargeLevel < maxCharge ? 1 : 0;
        }
        if (isSustaining) {
            sustainLevel++;
        }
    }

    public void resetCharge() {
        this.isCharging = false;
        this.chargeLevel = 0;
        this.chargingButton = 0;
    }

    public void resetSustain() {
        this.isSustaining = false;
        this.sustainLevel = 0;
        this.sustainingButton = 0;
    }
}

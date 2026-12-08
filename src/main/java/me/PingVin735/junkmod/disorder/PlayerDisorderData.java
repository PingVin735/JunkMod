package me.PingVin735.junkmod.disorder;

public class PlayerDisorderData {
    //private String currentDisorderId;
    private int cooldownN1;
    private int cooldownN2;
    private int cooldownN3;
    private boolean isCharging;
    private int chargeLevel;
    private int maxCharge;
    private int chargingButton;

    public PlayerDisorderData() {
        this(//"none",
                0, 0, 0, false, 0, 0, 0);
    }


    public PlayerDisorderData(//String currentDisorderId,
                              int cooldownN1, int cooldownN2, int cooldownN3, boolean isCharging, int chargeLevel, int maxCharge, int chargingButton) {
        //this.currentDisorderId = currentDisorderId;
        this.cooldownN1 = cooldownN1;
        this.cooldownN2 = cooldownN2;
        this.cooldownN3 = cooldownN3;
        this.isCharging = isCharging;
        this.chargeLevel = chargeLevel;
        this.maxCharge = maxCharge;
        this.chargingButton = chargingButton;
    }

    //public String getCurrentDisorderId() { return currentDisorderId; }
    //public void setCurrentDisorderId(String currentDisorderId) { this.currentDisorderId = currentDisorderId; }

    public int getCooldownN1() { return cooldownN1; }
    public void setCooldownN1(int cooldownN1) { this.cooldownN1 = Math.max(0, cooldownN1); }

    public int getCooldownN2() { return cooldownN2; }
    public void setCooldownN2(int cooldownN2) { this.cooldownN2 = Math.max(0, cooldownN2); }

    public int getCooldownN3() { return cooldownN3; }
    public void setCooldownN3(int cooldownN3) { this.cooldownN3 = Math.max(0, cooldownN3); }

    public boolean isCharging() { return isCharging; }
    public void setCharging(boolean charging) { this.isCharging = charging; }

    public int getChargeLevel() { return chargeLevel; }
    public void setChargeLevel(int chargeLevel) { this.chargeLevel = Math.max(0, chargeLevel); }

    public int getMaxCharge() { return maxCharge; }
    public void setMaxCharge(int maxCharge) { this.maxCharge = maxCharge; }

    public int getChargingButton() { return chargingButton; }
    public void setChargingButton(int chargingButton) { this.chargingButton = chargingButton; }


    public void tick() {
        if (cooldownN1 > 0) cooldownN1--;
        if (cooldownN2 > 0) cooldownN2--;
        if (cooldownN3 > 0) cooldownN3--;

        if (isCharging) {
            chargeLevel += chargeLevel < maxCharge ? 1 : 0;
        }
    }

    public void resetCharge() {
        this.isCharging = false;
        this.chargeLevel = 0;
        this.chargingButton = 0;
    }
}

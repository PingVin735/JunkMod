package me.PingVin735.junkmod.disorder;

public class PlayerDisorderData {
    private boolean isHolding;
    private int holdLevel;
    private int maxHold;
    private int holdingButton;


    public PlayerDisorderData() {
        this(false, 0, 0, 0);
    }


    public PlayerDisorderData(boolean isHolding, int holdLevel, int maxHold, int holdingButton) {
        this.isHolding = isHolding;
        this.holdLevel = holdLevel;
        this.maxHold = maxHold;
        this.holdingButton = holdingButton;

    }


    public boolean isHolding() { return isHolding; }
    public void setHolding(boolean holding) { this.isHolding = holding; }

    public int getHoldLevel() { return holdLevel; }
    public void setHoldLevel(int holdLevel) { this.holdLevel = Math.max(0, holdLevel); }

    public int getMaxHold() { return maxHold; }
    public void setMaxHold(int maxHold) { this.maxHold = maxHold; }

    public int getHoldingButton() { return holdingButton; }
    public void setHoldingButton(int holdingButton) { this.holdingButton = holdingButton; }



    public void tick() {

        if (isHolding) {
            holdLevel += holdLevel < maxHold ? 1 : 0;
        }

    }

    public void resetHolding() {
        this.isHolding = false;
        this.holdLevel = 0;
        this.holdingButton = 0;
    }

}

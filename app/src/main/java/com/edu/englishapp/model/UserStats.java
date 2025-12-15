package com.edu.englishapp.model;

/**
 * Represents user statistics (Energy, XP).
 */
public class UserStats {
    private int id;
    private int energy;
    private int xp;
    private int maxEnergy;

    public UserStats() {
        this.id = 1;
        this.energy = 0;
        this.xp = 0;
        this.maxEnergy = 100;
    }

    public UserStats(int energy, int xp) {
        this.id = 1;
        this.energy = energy;
        this.xp = xp;
        this.maxEnergy = 100;
    }

    // Getters
    public int getId() { return id; }
    public int getEnergy() { return energy; }
    public int getXp() { return xp; }
    public int getMaxEnergy() { return maxEnergy; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setEnergy(int energy) { this.energy = Math.min(energy, maxEnergy); }
    public void setXp(int xp) { this.xp = xp; }
    public void setMaxEnergy(int maxEnergy) { this.maxEnergy = maxEnergy; }

    // Helper methods
    public void addEnergy(int amount) {
        this.energy = Math.min(this.energy + amount, maxEnergy);
    }

    public void addXp(int amount) {
        this.xp += amount;
    }
}

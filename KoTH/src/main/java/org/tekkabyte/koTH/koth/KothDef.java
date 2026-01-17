package org.tekkabyte.koTH.koth;

public class KothDef {
    private final String id;
    private final String world;
    private final String region;
    private final int captureSeconds;
    private final String lootTable;
    private final int rollsPerWin;

    public KothDef(String id, String world, String region, int captureSeconds, String lootTable, int rollsPerWin) {
        this.id = id;
        this.world = world;
        this.region = region;
        this.captureSeconds = captureSeconds;
        this.lootTable = lootTable;
        this.rollsPerWin = rollsPerWin;
    }

    public String getId() { return id; }
    public String getWorld() { return world; }
    public String getRegion() { return region; }
    public int getCaptureSeconds() { return captureSeconds; }
    public String getLootTable() { return lootTable; }
    public int getRollsPerWin() { return rollsPerWin; }
}

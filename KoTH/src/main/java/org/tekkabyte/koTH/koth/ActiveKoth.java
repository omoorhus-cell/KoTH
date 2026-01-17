package org.tekkabyte.koTH.koth;

import java.util.UUID;

public class ActiveKoth {
    private final KothDef def;

    private UUID currentCapturer;
    private int progressSeconds;

    private int lastProgressBroadcast = -1;
    private int lastContestedBroadcastAtSecond = Integer.MIN_VALUE;

    public ActiveKoth(KothDef def) {
        this.def = def;
    }

    public KothDef getDef() {
        return def;
    }

    public UUID getCurrentCapturer() {
        return currentCapturer;
    }

    public int getProgressSeconds() {
        return progressSeconds;
    }

    public int getLastProgressBroadcast() {
        return lastProgressBroadcast;
    }

    public void setLastProgressBroadcast(int lastProgressBroadcast) {
        this.lastProgressBroadcast = lastProgressBroadcast;
    }

    public int getLastContestedBroadcastAtSecond() {
        return lastContestedBroadcastAtSecond;
    }

    public void setLastContestedBroadcastAtSecond(int sec) {
        this.lastContestedBroadcastAtSecond = sec;
    }

    public void reset() {
        currentCapturer = null;
        progressSeconds = 0;
        lastProgressBroadcast = -1;
    }

    public void setCapturer(UUID uuid) {
        if (uuid == null || !uuid.equals(currentCapturer)) {
            currentCapturer = uuid;
            progressSeconds = 0;
            lastProgressBroadcast = -1;
        }
    }

    public void tickProgress() {
        progressSeconds++;
    }
}

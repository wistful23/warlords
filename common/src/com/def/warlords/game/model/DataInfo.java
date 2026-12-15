package com.def.warlords.game.model;

public enum DataInfo {

    // @formatter:off
    MAP         ("illuria.map"),
    CITIES      ("cities.txt"),
    BUILDINGS   ("buildings.txt"),
    ARTIFACTS   ("artifacts.txt"),
    ALLIES      ("allies.txt"),
    HEROES      ("heroes.txt");
    // @formatter:on

    public static final int COUNT = values().length;

    private final String fileName;

    DataInfo(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}

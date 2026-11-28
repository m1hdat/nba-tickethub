package com.example.nbatickethub.ui.arena;

/** Division labels for the 30 existing catalog IDs. No fixtures or inventory are created. */
public final class TeamDirectory {
    private TeamDirectory() { }
    public static final String[] EAST_NAMES = {"Atlantic", "Central", "Southeast"};
    public static final String[] WEST_NAMES = {"Northwest", "Pacific", "Southwest"};
    public static final String[][] EAST = {{"bos", "bkn", "nyk", "phi", "tor"}, {"chi", "cle", "det", "ind", "mil"}, {"atl", "cha", "mia", "orl", "was"}};
    public static final String[][] WEST = {{"den", "min", "okc", "por", "uta"}, {"gsw", "lac", "lal", "phx", "sac"}, {"dal", "hou", "mem", "nop", "sas"}};
    public static String nickname(String id, String name) {
        return "por".equals(id) ? "Trail Blazers" : name.substring(name.lastIndexOf(' ') + 1);
    }
    public static String city(String id, String name) {
        String nickname = nickname(id, name);
        return name.substring(0, Math.max(0, name.length() - nickname.length())).trim();
    }
}

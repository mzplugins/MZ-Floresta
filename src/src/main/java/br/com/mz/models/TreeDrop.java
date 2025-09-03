package br.com.mz.models;

public class TreeDrop {

    private final String command;
    private final int chance;

    public TreeDrop(String command, int chance) {
        this.command = command;
        this.chance = chance;
    }

    public String getCommand() {
        return command;
    }

    public int getChance() {
        return chance;
    }
}
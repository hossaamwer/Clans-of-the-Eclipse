package game.model;

import java.io.Serializable;

public class Player implements Serializable{
    private String name;
    private int idx;

    public Player(int idx) {
        this.idx = idx;
    }

    public Player(String name) {
        this.name = name;
    }

    public Player(String name, int idx) {
        this.name = name;
        this.idx = idx;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getIdx() {
        return idx;
    }

    public void setIdx(int idx) {
        this.idx = idx;
    }

    public String toString() {
        return name;
    }
}

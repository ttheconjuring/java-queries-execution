package com.globant.procedure.orcl;

public class Parameter {

    private final Direction direction;
    private final String name;
    private Object value;
    private final int type;

    public Parameter(Direction direction, String name, Object value, int type) {
        this.direction = direction;
        this.name = name;
        this.value = value;
        this.type = type;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public int getType() {
        return this.type;
    }

    public Object getValue() {
        return this.value;
    }

    public String getName() {
        return this.name;
    }

}

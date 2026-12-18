package com.c2h6s.etshtinker.util;

public class Vector2i {
    public int x;
    public int y;
    public Vector2i(int x,int y){
        this.x = x;
        this.y = y;
    }
    public static Vector2i empty(){
        return new Vector2i(0,0);
    }
    public Vector2i setX(int x){
        this.x = x;
        return this;
    }
    public Vector2i setY(int y){
        this.y = y;
        return this;
    }
    public Vector2i reverse(){
        int x = -this.x;
        int y = -this.y;
        return new Vector2i(x,y);
    }
    public Vector2i add(Vector2i vector2i){
        int x = this.x + vector2i.x;
        int y = this.y + vector2i.y;
        return new Vector2i(x,y);
    }
    public Vector2i subtract(Vector2i vector2i){
        return this.add(vector2i.reverse());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Vector2i vector2i)) return false;
        return this.x == vector2i.x && this.y == vector2i.y;
    }

    @Override
    public int hashCode() {
        return this.x * 31 + this.y;
    }
}

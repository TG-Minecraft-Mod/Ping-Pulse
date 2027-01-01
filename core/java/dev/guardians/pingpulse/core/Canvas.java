package dev.guardians.pingpulse.core;

/** Minimal drawing surface implemented by each Minecraft version adapter. */
public interface Canvas {
    void fill(int x1, int y1, int x2, int y2, int argb);

    void text(String text, int x, int y, int argb, boolean shadow);

    int textWidth(String text);

    void push();

    void pop();

    void translate(float x, float y);

    void scale(float factor);
}

package com.dfined.minecraft.create.components;

/** Cells with one tick-delay setting + an invert toggle (accumulator, inductor, pulse extender): one shared GUI + packet. */
public interface ITickInvertCell {
    int getMaxTicks();
    void setMaxTicks(int maxTicks);
    boolean isInvert();
    void setInvert(boolean invert);
    /** lang key of the GUI title */
    String getGuiTitle();
}

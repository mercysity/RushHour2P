package hu.nye.bpi1116.model;

/**
 * Distinguishes between player target vehicles and neutral obstacles.
 */
public enum VehicleType {
    HERO_HUMAN,   // Target exit: Right edge
    HERO_MACHINE, // Target exit: Left edge
    OBSTACLE
}
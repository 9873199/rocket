package com.rocket.game.model;

import java.util.ArrayList;
import java.util.List;

public class GameState {
    private double altitude;
    private double velocity;
    private double fuel;
    private double thrust;
    private double maxAltitude;
    private int frame;
    private boolean gameOver;
    private boolean landed;
    private boolean crashed;
    private List<Double> altitudeHistory;
    private List<Double> velocityHistory;
    private long lastUpdateTime;
    private String playerName;
    private int score;

    public static final double GRAVITY = 1.62;
    public static final double MAX_THRUST = 5.0;
    public static final double INITIAL_ALTITUDE = 500.0;
    public static final double INITIAL_FUEL = 200.0;
    public static final double SAFE_LANDING_VELOCITY = 3.0;
    public static final double FPS = 30.0;
    public static final double DT = 1.0 / FPS;
    
    public static final double ROCKET_MASS = 1000.0;
    public static final double DRAG_COEFFICIENT = 0.01;

    public GameState() {
        reset();
    }

    public void reset() {
        this.altitude = INITIAL_ALTITUDE;
        this.velocity = 0.0;
        this.fuel = INITIAL_FUEL;
        this.thrust = 0.0;
        this.maxAltitude = INITIAL_ALTITUDE;
        this.frame = 0;
        this.gameOver = false;
        this.landed = false;
        this.crashed = false;
        this.altitudeHistory = new ArrayList<>();
        this.velocityHistory = new ArrayList<>();
        this.lastUpdateTime = System.currentTimeMillis();
        this.score = 0;
    }

    public void update(double newThrust) {
        if (gameOver) return;

        this.thrust = Math.max(0, Math.min(100, newThrust));

        double thrustForce = 0;
        if (fuel > 0 && thrust > 0) {
            double fuelConsumption = thrust * 0.1 * DT;
            if (fuel < fuelConsumption) {
                fuelConsumption = fuel;
            }
            fuel -= fuelConsumption;
            if (fuel > 0) {
                thrustForce = (thrust / 100.0) * MAX_THRUST;
            }
        }

        double acceleration = GRAVITY - thrustForce;
        velocity += acceleration * DT;
        altitude -= velocity * DT;

        if (altitude > maxAltitude) {
            maxAltitude = altitude;
        }

        altitudeHistory.add(altitude);
        velocityHistory.add(velocity);
        frame++;

        if (altitude <= 0) {
            altitude = 0;
            gameOver = true;
            if (Math.abs(velocity) <= SAFE_LANDING_VELOCITY) {
                landed = true;
                calculateScore();
            } else {
                crashed = true;
            }
        }

        lastUpdateTime = System.currentTimeMillis();
    }

    private void calculateScore() {
        double fuelScore = fuel * 10;
        double altitudeScore = maxAltitude - altitude;
        this.score = (int) (fuelScore + altitudeScore);
    }

    public double getAltitude() {
        return altitude;
    }

    public double getVelocity() {
        return velocity;
    }

    public double getFuel() {
        return fuel;
    }

    public double getThrust() {
        return thrust;
    }

    public double getMaxAltitude() {
        return maxAltitude;
    }

    public int getFrame() {
        return frame;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isLanded() {
        return landed;
    }

    public boolean isCrashed() {
        return crashed;
    }

    public List<Double> getAltitudeHistory() {
        return altitudeHistory;
    }

    public List<Double> getVelocityHistory() {
        return velocityHistory;
    }

    public long getLastUpdateTime() {
        return lastUpdateTime;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getScore() {
        return score;
    }

    public double getRocketMass() {
        return ROCKET_MASS;
    }

    public double getGravityAcceleration() {
        return GRAVITY;
    }

    public double getMaxThrustAcceleration() {
        return MAX_THRUST;
    }

    public double getThrustAcceleration() {
        if (fuel <= 0 || thrust <= 0) return 0;
        return (thrust / 100.0) * MAX_THRUST;
    }

    public double getNetAcceleration() {
        double thrustAccel = getThrustAcceleration();
        return GRAVITY - thrustAccel;
    }

    public double getGravityForce() {
        return ROCKET_MASS * GRAVITY;
    }

    public double getThrustForce() {
        return ROCKET_MASS * getThrustAcceleration();
    }

    public double getNetForce() {
        return getGravityForce() - getThrustForce();
    }

    public double getDragForce() {
        return DRAG_COEFFICIENT * velocity * Math.abs(velocity);
    }

    public double getMomentum() {
        return ROCKET_MASS * velocity;
    }

    public double getPotentialEnergy() {
        return ROCKET_MASS * GRAVITY * altitude;
    }

    public double getKineticEnergy() {
        return 0.5 * ROCKET_MASS * velocity * velocity;
    }

    public double getTotalEnergy() {
        return getPotentialEnergy() + getKineticEnergy();
    }
}

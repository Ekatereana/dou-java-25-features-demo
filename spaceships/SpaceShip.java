package dou.demo.spaceships;

public class SpaceShip {
    final int enginePower;

    public SpaceShip(int enginePower) {
        IO.println("[SpaceShip] we are in prologue");
        if (enginePower <= 0) {
            throw new IllegalArgumentException("Your engine must have some power... come on");
        }
        this.enginePower = enginePower;

        // let's imagine that here sth really complex happens
        calibrate();
    }

    public void calibrate() {
        IO.println("[SpaceShip] We are in spaceship calibrating");
        IO.println(String.format("[SpaceShip] (LOG: Callibrating some stuff whatever %s... Done)", this.enginePower));
    }
}

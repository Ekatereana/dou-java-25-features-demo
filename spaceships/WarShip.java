package dou.demo.spaceships;

/// here we explore the fabulous flexible constructors
/// if you wanna read more - please refer - https://openjdk.org/jeps/513
public class WarShip extends SpaceShip {

    final String weaponSystemID;

    public WarShip(int enginePower, String weaponSystemID) {
        IO.println("[WarShip] entering the prologue");
        if (enginePower < 10000) {
            throw new IllegalArgumentException(
                "Engine power too low for the warship (you nead at least >= 10000)!"
            );
        }

        // how we can do now, we can initialize our children-specific fields in the prologue
        this.weaponSystemID = weaponSystemID;
        IO.println(String.format("[Warship] weaponSystemID value is set %s", weaponSystemID));

        // now here we can call super
        super(enginePower);
        // how it was before
        // this.weaponSystemID = weaponSystemID;

        // now we can continue with epilogue
        IO.println("([WarShip] stuff activated)");
    }

    @Override
    public void calibrate() {
        IO.println("[WarShip] We are in warship calibrating");
        IO.println(String.format("([WarShip] Callibrating some stuff whatever %s... Done)", this.enginePower));
        IO.println(String.format("([WarShip] Callibrating warship stuff whatever %s... Done)", this.weaponSystemID));
    }
}
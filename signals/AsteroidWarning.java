package dou.demo.signals;

/// record classes give us power to enhance the immutability at it's finest
/// read more about it here - https://openjdk.org/jeps/395
public record AsteroidWarning(String asteroidId, double proximity, int dangerLevel) implements SpaceSignal {

}

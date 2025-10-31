package dou.demo.signals;
/// sealed classes - our awesome heroes of the day, they allow us to make our pattern matching as solid as possible
/// if you wanna read more about it - [here](https://openjdk.org/jeps/409)
sealed public interface SpaceSignal permits AsteroidWarning, CatSignal, SpaceNoise {

}

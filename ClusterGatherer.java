package dou.demo;

import dou.demo.signals.SpaceSignal;
import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import java.util.stream.Gatherer;

///  this api is not new in java 25, it's with us for quite a while
/// but the potential here is quite huge please read more here https://openjdk.org/jeps/485
public class ClusterGatherer implements Gatherer<SpaceSignal, ArrayList<SpaceSignal>, ArrayList<SpaceSignal>> {

    @Override
    public Supplier<ArrayList<SpaceSignal>> initializer() {
        return ArrayList::new;
    }

    @Override
    public Integrator<ArrayList<SpaceSignal>, SpaceSignal, ArrayList<SpaceSignal>> integrator() {
        return new Integrator<>() {
            @Override
            public boolean integrate(ArrayList<SpaceSignal> state, SpaceSignal element, Downstream<? super ArrayList<SpaceSignal>> downstream) {
                if (state.isEmpty()) {
                    state.add(element);
                } else {
                    Class<?> currentGroupType = state.get(0).getClass();

                    if (element.getClass() == currentGroupType) {
                        state.add(element);
                    } else {
                        downstream.push(state);
                        state.clear();
                        state.add(element);
                    }
                }
                return true;
            }
        };
    }

    @Override
    public BiConsumer<ArrayList<SpaceSignal>, Downstream<? super ArrayList<SpaceSignal>>> finisher() {
        return Gatherer.super.finisher();
    }
}

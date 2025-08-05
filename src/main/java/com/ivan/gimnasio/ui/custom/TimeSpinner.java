package com.ivan.gimnasio.ui.custom;

import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;

import java.time.LocalTime;

public class TimeSpinner extends Spinner<LocalTime> {
    private final int stepMinutes = 60;

    public TimeSpinner(LocalTime defaultTime) {
        super();

        LocalTime min = LocalTime.of(5, 0);
        LocalTime max = LocalTime.of(23, 0);

        SpinnerValueFactory<LocalTime> valueFactory = new SpinnerValueFactory<>() {
            {
                setValue(defaultTime);
            }

            @Override
            public void decrement(int steps) {
                LocalTime time = getValue();
                setValue(time.minusMinutes(steps * stepMinutes));
            }

            @Override
            public void increment(int steps) {
                LocalTime time = getValue();
                setValue(time.plusMinutes(steps * stepMinutes));
            }
        };

        this.setValueFactory(valueFactory);
        this.setEditable(true);
    }
}

package domain.util;

import java.util.Random;

public class RollDice {
    private static final Random random = new Random();

    public static int Roll (int bound) {
        if (bound <= 0 )
            throw new IllegalArgumentException("Max must be a positive");
        return random.nextInt(bound);
    }
}

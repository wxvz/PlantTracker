package com.example.planttracker.data

/**
 * The least light each kind of plant should get, in lux, which is what the phone's sensor measures.
 * A rough guide only, rounded from the University of Missouri's advice of 50, 250 and 1,000
 * foot-candles (extension.missouri.edu/publications/g6515). One foot-candle is about 10.8 lux.
 */
fun minimumLux(lightNeed: LightNeed): Int = when (lightNeed) {
    LightNeed.LOW -> 500
    LightNeed.MEDIUM -> 2_500
    LightNeed.BRIGHT -> 10_000
}

/** True when this much light is enough for the plant. */
fun isBrightEnough(lux: Float, lightNeed: LightNeed): Boolean = lux >= minimumLux(lightNeed)

package app.pisandbox

/** The missions shipped in /usr/share/pisandbox/examples (copied to ~/examples at login). */
data class Lesson(val title: String, val file: String, val level: String, val text: String) {
    /** Missions are the numbered path; anything else (Bonus) is extra. */
    val isMission get() = level.startsWith("Mission")
}

object Lessons {
    val all = listOf(
        Lesson("Blink an LED", "blink.py", "Mission 1",
            "Your first program: switch the LED on GPIO17 on and off every second with gpiozero."),
        Lesson("Push button", "button.py", "Mission 2",
            "Hold the button on GPIO2 in the GPIO tab to light the GPIO17 LED. Events, not loops."),
        Lesson("Traffic lights", "traffic_lights.py", "Mission 3",
            "A real traffic light, top to bottom: RED on GPIO17, AMBER (yellow) on GPIO27, GREEN on GPIO22. " +
                "The GPIO tab lights each one in its own colour. Press the GPIO2 button to cross."),
        Lesson("Reaction game", "reaction_game.py", "Mission 4",
            "Hit the GPIO2 button as soon as GPIO17 lights. Five rounds; your best time is shown. " +
                "Press too early and it is a false start: that round is played again."),
        Lesson("Morse code SOS", "morse_sos.py", "Mission 5",
            "GPIO17 flashes S-O-S in Morse code: short flashes are dots, long ones are dashes. " +
                "Try your own message: type python3 ~/examples/morse_sos.py HELLO"),
        Lesson("Fade an LED", "led_fade.py", "Mission 6",
            "Make GPIO17 glow brighter and dimmer, smoothly. PWM flicks the pin on and off so fast it looks dimmed."),
        Lesson("Simon memory game", "simon.py", "Mission 7",
            "Four coloured lights flash a pattern: press the matching buttons (GPIO6, 13, 19, 26) in the same order. " +
                "The pattern grows by one each round. How long can you go?"),
        Lesson("Binary counter", "binary_counter.py", "Mission 8",
            "Count from 0 to 15 with four LEDs, the way computers do: each light is worth 8, 4, 2 or 1. " +
                "Hold the GPIO2 button to count faster."),
        Lesson("Classic RPi.GPIO + PWM", "rpigpio_blink.py", "Bonus",
            "The older RPi.GPIO API used by many tutorials: blink three times, then fade with PWM."),
    )
    fun command(l: Lesson) = "python3 ~/examples/${l.file}"
}

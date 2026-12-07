#!/usr/bin/env python3
# Mission 6: fade an LED smoothly with PWM (pulse-width modulation).
# PWM switches the pin on and off very fast. The longer it stays on in each tiny cycle, the brighter
# the LED looks. A PWMLED's value goes from 0.0 (off) to 1.0 (full brightness).
from gpiozero import PWMLED
from time import sleep

led = PWMLED(17)
print("Fading GPIO17 up and down with PWM - press B or ^C to stop")
try:
    while True:
        for step in list(range(0, 21)) + list(range(19, 0, -1)):   # 0 -> 20 -> 1, then round again
            led.value = step / 20
            bar = "#" * step
            print(f"  brightness {led.value:4.0%} |{bar:<20}|")
            sleep(0.08)
except KeyboardInterrupt:      # ^C (or B in Game mode) stops the program without an error message
    print("\nStopped.")
finally:
    led.close()                # LED off, PWM stopped, GPIO17 freed

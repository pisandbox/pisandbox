#!/usr/bin/env python3
# Mission 8: count in binary with 4 LEDs. Computers count with only 0s and 1s (off and on).
#   LED:     GPIO17  GPIO27  GPIO22  GPIO5
#   worth:     8       4       2       1
# Add up the lit LEDs to get the number. 0101 = 4 + 1 = 5. Four LEDs can count from 0 to 15.
# Hold the GPIO2 button to count faster.
from gpiozero import LEDBoard, Button
from time import sleep

leds = LEDBoard(17, 27, 22, 5)         # the first one is the biggest bit (8)
button = Button(2)
print("Counting 0 to 15 in binary on GPIO17, 27, 22 and 5. Hold GPIO2 to speed up. Press B or ^C to stop.")
try:
    while True:
        for n in range(16):
            bits = format(n, "04b")      # 5 -> "0101"
            leds.value = tuple(int(b) for b in bits)
            print(f"  {n:2d} = {bits}")
            sleep(0.25 if button.is_pressed else 1)
except KeyboardInterrupt:      # ^C (or B in Game mode) stops the program without an error message
    print("\nStopped.")
finally:
    leds.close()               # all LEDs off, GPIO17/27/22/5 and GPIO2 freed
    button.close()

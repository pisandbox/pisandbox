#!/usr/bin/env python3
# Mission 7: Simon, the memory game. Watch the lights flash in a pattern, then press the
# matching buttons in the same order. Every round the pattern gets one step longer.
#   LEDs:     RED GPIO17   YELLOW GPIO27   GREEN GPIO22   BLUE GPIO5
#   Buttons:  RED GPIO6    YELLOW GPIO13   GREEN GPIO19   BLUE GPIO26
from gpiozero import LEDBoard, Button
from time import sleep, monotonic
import random

NAMES = ["red", "yellow", "green", "blue"]
# Named LEDs glow in their own colour. _order keeps them in this order, so lights[0] is red, lights[1] yellow...
# (without it gpiozero sorts the names alphabetically).
lights = LEDBoard(red=17, yellow=27, green=22, blue=5, _order=NAMES)
buttons = [Button(6), Button(13), Button(19), Button(26)]
pattern = []


def flash(i, t=0.45):
    lights[i].on(); sleep(t); lights[i].off(); sleep(0.2)


def wait_for_any_press(timeout=8):
    """Returns the number (0-3) of the button pressed, or None if nothing was pressed in time."""
    end = monotonic() + timeout
    while monotonic() < end:
        for i, b in enumerate(buttons):
            if b.is_pressed:
                lights[i].on()
                b.wait_for_release()
                lights[i].off()
                return i
        sleep(0.01)
    return None


print("Simon! Watch the lights, then press the matching buttons in the same order.")
print("Buttons: red GPIO6, yellow GPIO13, green GPIO19, blue GPIO26. Press B or ^C to stop.")
try:
    sleep(1)
    while True:
        pattern.append(random.randrange(4))
        print(f"Round {len(pattern)}: watch...")
        sleep(0.6)
        for i in pattern:
            flash(i)
        print("  Your turn!")
        for step, want in enumerate(pattern):
            got = wait_for_any_press()
            if got != want:
                said = "too slow" if got is None else f"you pressed {NAMES[got]}"
                print(f"  Oops, {said}. It was {NAMES[want]}.")
                print(f"Game over! You remembered {len(pattern) - 1} in a row.")
                for _ in range(3):
                    lights.on(); sleep(0.2); lights.off(); sleep(0.2)
                pattern = []
                print("New game in 2 seconds...")
                sleep(2)
                break
        else:
            print("  Well done!")
            sleep(0.8)
except KeyboardInterrupt:      # ^C (or B in Game mode) stops the program without an error message
    best = max(len(pattern) - 1, 0)
    print("\nStopped." + (f" You were on {best} in a row." if best else ""))
finally:
    lights.close()             # all LEDs off, every pin freed
    for b in buttons:
        b.close()

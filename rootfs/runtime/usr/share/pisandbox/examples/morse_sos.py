#!/usr/bin/env python3
# Mission 5: Morse code. The LED on GPIO17 flashes S-O-S (... --- ...) over and over.
# Want your own message? Type it after the file name:  python3 ~/examples/morse_sos.py HELLO
from gpiozero import LED
from time import sleep
import sys

MORSE = {
    "A": ".-", "B": "-...", "C": "-.-.", "D": "-..", "E": ".", "F": "..-.", "G": "--.", "H": "....",
    "I": "..", "J": ".---", "K": "-.-", "L": ".-..", "M": "--", "N": "-.", "O": "---", "P": ".--.",
    "Q": "--.-", "R": ".-.", "S": "...", "T": "-", "U": "..-", "V": "...-", "W": ".--", "X": "-..-",
    "Y": "-.--", "Z": "--..", "0": "-----", "1": ".----", "2": "..---", "3": "...--", "4": "....-",
    "5": ".....", "6": "-....", "7": "--...", "8": "---..", "9": "----.",
}
DOT = 0.2                      # one "unit" of time in seconds: a dash is 3 units, the gap between words 7

message = " ".join(sys.argv[1:]).upper() or "SOS"
led = LED(17)
print(f"Flashing '{message}' in Morse code on GPIO17 - press B or ^C to stop")
try:
    while True:
        for word in message.split():
            for letter in word:
                code = MORSE.get(letter)
                if code is None:           # skip anything Morse has no code for (like ! or ?)
                    continue
                print(f"  {letter}  {code}")
                for symbol in code:
                    led.on()
                    sleep(DOT if symbol == "." else DOT * 3)
                    led.off()
                    sleep(DOT)             # short gap between dots and dashes
                sleep(DOT * 2)             # (3 units in total) gap between letters
            sleep(DOT * 4)                 # (7 units in total) gap between words
        print("  ...and again")
except KeyboardInterrupt:      # ^C (or B in Game mode) stops the program without an error message
    print("\nStopped.")
finally:
    led.close()                # switch the LED off and free GPIO17

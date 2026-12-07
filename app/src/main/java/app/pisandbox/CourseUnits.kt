package app.pisandbox

import app.pisandbox.Check.All
import app.pisandbox.Check.Confirm
import app.pisandbox.Check.FileContains
import app.pisandbox.Check.FileExists
import app.pisandbox.Check.Output
import app.pisandbox.Check.Ran

/**
 * The units of the Class, in order. Add a new unit at the end of [all] (or where it fits) - see Course.kt.
 *
 * Writing a step: say what the idea is in one or two short, friendly sentences, give ONE thing to type, and pick a
 * check the app can confirm (a file, or something the terminal printed). Keep ids stable: progress is saved by id.
 */
object CourseUnits {
    private const val SAVE_NANO = "Save: tap CTRL, then o, then Enter. Leave nano: tap CTRL, then x."

    val terminal = unit("terminal", "Unit 1 · Terminal basics",
        "Talk to the computer by typing: find your way around folders, make files and run a program.") {
        +Step("hello", "Say hello",
            "This dark box is the terminal. You type a command, press Enter, and the computer answers. " +
                "The line ending in $ is the prompt: it means \"I'm ready, type something\". " +
                "The echo command simply repeats what you write after it.",
            type = "echo Hello there",
            then = "Press Enter on the keyboard (or A in Game mode).",
            check = Output("""^Hello there\s*$""", ignoreCase = true),
            hint = "Tap the terminal to open the keyboard, type the command exactly, then press Enter.",
            success = "The computer said it back. You just ran your first command!")
        +Step("pwd", "Where am I?",
            "Files live in folders, and the terminal is always \"in\" one folder. " +
                "pwd (print working directory) tells you which one. Yours is your home folder.",
            type = "pwd",
            check = Output("""^/home/pi\s*$"""),
            hint = "Type pwd and press Enter. If it shows another folder, type cd, press Enter, and try again.",
            success = "/home/pi is your home folder. pi is your user name in this little computer.")
        +Step("ls", "What's in here?",
            "ls (list) shows what is inside the folder you are in. Folders and files appear in different colours.",
            type = "ls",
            check = Output("""\bexamples\b"""),
            hint = "Type ls (a small L and s) and press Enter.",
            success = "You can see the examples folder. That's where the missions live.")
        +Step("cd", "Step into a folder",
            "cd (change directory) moves you into another folder. Watch the prompt: it shows where you are now.",
            type = "cd examples",
            check = Output("""(:~/examples \$)|(^/home/pi/examples\s*$)"""),
            hint = "Type cd, a space, then examples. Tip: type cd ex and tap TAB, the terminal finishes the word for you.",
            success = "The prompt now says ~/examples. The ~ is a short way of writing your home folder.")
        +Step("ls-examples", "Look around",
            "Let's see which programs are in this folder. Use ls again, now that you are inside examples.",
            type = "ls",
            check = Output("""blink\.py"""),
            hint = "Type ls and press Enter. If you don't see blink.py, do the step before again (cd examples).",
            success = "Files ending in .py are Python programs. You'll write your own soon!")
        +Step("cat", "Read a file",
            "cat shows what is inside a file. Let's read the README, a guide to the missions.",
            type = "cat README.txt",
            check = Output("""PiSandbox missions"""),
            hint = "Capital letters matter in Linux: README is all capitals. Tip: type cat R and tap TAB.",
            success = "You read a file without opening any app. Scroll up with your finger to see the top.")
        +Step("cd-up", "Go back up",
            "Two dots (..) mean \"the folder above this one\". cd .. takes you back home.",
            type = "cd ..",
            check = Output(""":~ \$"""),
            hint = "Type cd, a space, and two dots, then press Enter. (Typing just cd also takes you home.)",
            success = "Home again. The prompt shows just ~.")
        +Step("mkdir", "Make a folder",
            "mkdir (make directory) creates a new folder. Let's make one for the programs you will write.",
            type = "mkdir projects",
            check = FileExists("~/projects", directory = true),
            hint = "Type mkdir projects and press Enter. If it says \"File exists\", you already have one. That's fine!",
            success = "Your projects folder is ready. You can also see it in the Files tab.")
        +Step("cd-projects", "Go into projects",
            "Use cd again to move into your new folder.",
            type = "cd projects",
            check = Output("""(:~/projects \$)|(^/home/pi/projects\s*$)"""),
            hint = "Type cd projects and press Enter.",
            success = "You're in ~/projects. Everything you make next goes here.")
        +Step("echo-file", "Write a file in one line",
            "The > arrow sends what a command prints into a file instead of the screen. " +
                "This makes a file called note.txt with one sentence in it.",
            type = "echo \"I can use the terminal\" > note.txt",
            check = FileContains("~/projects/note.txt", "terminal"),
            hint = "Make sure you are in ~/projects (cd ~/projects), then type the line exactly, quotes and > included.",
            success = "Check it with: cat note.txt")
        +Step("nano", "Edit a file with nano",
            "nano is a simple text editor that runs inside the terminal. Open your note, move to the end with " +
                "the ↓ arrow key, press Enter, and add a sentence about you, like: My name is Sam and I like robots.",
            type = "nano note.txt",
            then = SAVE_NANO,
            check = FileContains("~/projects/note.txt", minLines = 2),
            hint = "Your note needs a second line. Open it with nano note.txt, add a line, then save with CTRL then o, " +
                "press Enter, and leave with CTRL then x.",
            success = "Saved! Type cat note.txt to see both lines.")
        +Step("script", "Write a program",
            "A program is just a file full of instructions. Python programs end in .py. " +
                "Open a new file in nano and type this one line. print shows a message on the screen.",
            type = "nano hello.py",
            code = "print(\"Hello! I wrote this program myself.\")",
            then = SAVE_NANO,
            check = FileContains("~/projects/hello.py", """print\s*\("""),
            hint = "Open it with nano hello.py (while in ~/projects), type the line, then save with CTRL then o and Enter.",
            success = "Your first program is saved. Now let's run it.")
        +Step("run-script", "Run your program",
            "python3 reads your file and does what it says, line by line.",
            type = "python3 hello.py",
            check = Ran("python3 hello.py"),
            hint = "If you see an error, open the file again with nano hello.py and check the quotes and brackets: " +
                "print(\"...\") needs both.",
            success = "That message came from YOUR program. You're a programmer now!")
        +Step("ctrl-c", "Stop a program",
            "Some programs run forever, like this one that blinks an LED. To stop a program, tap the ^C key " +
                "(Ctrl-C) in the key row. In Game mode it's the B button; on the GPIO tab it's Stop.",
            type = "python3 ~/examples/blink.py",
            then = "Watch it for a moment (the GPIO tab shows the LED), then tap ^C.",
            check = Output("""^Stopped\."""),
            gpio = true,
            hint = "Run the command, then tap the ^C key at the left of the key row.",
            success = "Stopped. ^C works on almost every program in the terminal.")
        +Step("shortcuts", "Two time-savers",
            "Press ↑ (the up arrow) to bring back a command you typed before, then Enter to run it again. " +
                "And TAB finishes names for you: type cat no and tap TAB.",
            then = "Try both, then tap \"I did it\".",
            hint = "The arrow keys and TAB are in the key row above the buttons.",
            success = "Unit 1 done! You can move around, make files and folders, edit, and run programs.")
    }

    val pythonStart = unit("python-start", "Unit 2 · Python: first words",
        "Talk to Python directly, do some maths, keep things in variables and ask questions with input().") {
        +Step("repl", "Start Python",
            "Typing python3 on its own opens the Python prompt: >>>. Anything you type there runs straight away.",
            type = "python3",
            check = Output("""^>>>"""),
            hint = "Type python3 and press Enter. You'll see a few lines about Python and then >>>.",
            success = "The >>> means Python is listening.")
        +Step("print", "Make Python talk",
            "print( ) shows whatever is inside the brackets. Text goes inside quotes, so Python knows it is text.",
            type = "print(\"Hello, world!\")", where = Where.PYTHON,
            check = Output("""^Hello, world!\s*$""", ignoreCase = true),
            hint = "Check the quotes and both brackets. If you see ... instead of >>>, press Enter once more.",
            success = "\"Hello, world!\" is the first program almost every programmer writes. Welcome to the club!")
        +Step("maths", "A pocket calculator",
            "Python is great at maths. * means times and / means divide. Like in school, it multiplies before it adds.",
            type = "3 + 4 * 2", where = Where.PYTHON,
            check = Output("""^11\s*$"""),
            hint = "Type the sum at the >>> prompt and press Enter. Python should answer 11.",
            success = "4 times 2 is 8, plus 3 is 11. Try some sums of your own!")
        +Step("variable", "A box with a label",
            "A variable is a box with a name on it that holds something for later. The = puts a value into the box. " +
                "Use your own name if you like.",
            type = "name = \"Sam\"", where = Where.PYTHON,
            check = Output(""">>> *[A-Za-z_]\w* *= *\S.*\n>>>"""),
            hint = "Type the line and press Enter. Nothing is printed: Python just remembers it quietly.",
            success = "Python stored \"Sam\" in a box called name.")
        +Step("use-variable", "Use the box",
            "Now use the variable. + joins two pieces of text together.",
            type = "print(\"Hi \" + name)", where = Where.PYTHON,
            check = Output("""^Hi \S.*$"""),
            hint = "If you see NameError, type the line from the step before first (name = \"Sam\").",
            success = "Python opened the box and used what was inside.")
        +Step("exit", "Leave Python",
            "exit() closes the Python prompt and takes you back to the Linux prompt ($).",
            type = "exit()", where = Where.PYTHON,
            check = Output("""\S+@\S+:\S*\s?\$\s*$"""),
            hint = "Type exit() with both brackets and press Enter.",
            success = "Back at the $ prompt. Next you'll save Python in a file so you can run it again and again.")
        +Step("greet-file", "A program that asks a question",
            "input( ) asks a question and waits for an answer. Whatever is typed goes into a variable. " +
                "Open a new file and type these two lines.",
            type = "nano ~/projects/greet.py",
            code = "name = input(\"What is your name? \")\nprint(\"Nice to meet you, \" + name + \"!\")",
            then = SAVE_NANO,
            check = FileContains("~/projects/greet.py", """input\s*\("""),
            hint = "Save with CTRL then o and Enter, and leave nano with CTRL then x.",
            success = "Saved. Let's run it.")
        +Step("greet-run", "Run it and answer",
            "Run your program. When it asks, type your name and press Enter.",
            type = "python3 ~/projects/greet.py",
            check = Ran("python3 ~/projects/greet.py"),
            sampleInput = "Sam\n",
            hint = "If you see an error, open the file again (nano ~/projects/greet.py) and compare it with the lines above.",
            success = "Your program had a conversation with you! Unit 2 done.")
    }

    val pythonLogic = unit("python-logic", "Unit 3 · Python: decisions and loops",
        "Make your program choose with if and else, and repeat things with for and while loops.") {
        +Step("if-file", "Making decisions",
            "if lets a program choose. == asks \"is it equal?\" (one = puts something in a box, two == compares). " +
                "Lines that belong to the if start with 4 spaces: that's how Python knows what goes together. " +
                "int( ) turns the typed text into a number.",
            type = "nano ~/projects/lucky.py",
            code = "number = int(input(\"Pick a number from 1 to 10: \"))\n" +
                "if number == 7:\n    print(\"Wow, you found my lucky number!\")\n" +
                "else:\n    print(\"Not my lucky number. Nice try!\")",
            then = SAVE_NANO,
            check = FileContains("~/projects/lucky.py", """if\b[^\n]*:[\s\S]*else\s*:"""),
            hint = "Don't forget the colons (:) at the end of the if and else lines, and the 4 spaces before each print.",
            success = "Saved. Let's see if you can guess the lucky number.")
        +Step("if-run", "Try your luck",
            "Run it and type a number. Then press ↑ and Enter to run it again with a different number.",
            type = "python3 ~/projects/lucky.py",
            check = Ran("python3 ~/projects/lucky.py"),
            sampleInput = "7\n",
            hint = "An IndentationError means the spaces at the start of a line are off: use 4 spaces before each print. " +
                "A ValueError means a word was typed instead of a number.",
            success = "Your program made a decision on its own. (The lucky number is 7!)")
        +Step("for-file", "Repeat with a for loop",
            "A loop repeats the lines inside it. range(1, 6) counts 1, 2, 3, 4, 5: it stops just before 6. " +
                "Each time round, the variable number holds the next value.",
            type = "nano ~/projects/count.py",
            code = "for number in range(1, 6):\n    print(\"Counting\", number)\nprint(\"Done counting!\")",
            then = SAVE_NANO,
            check = FileContains("~/projects/count.py", """for\s+\w+\s+in\s"""),
            hint = "The print inside the loop starts with 4 spaces; the last print has none, so it runs once at the end.",
            success = "Saved. Let's run it.")
        +Step("for-run", "Run the loop",
            "Run it and watch Python count for you. Loops are how computers do boring jobs over and over.",
            type = "python3 ~/projects/count.py",
            check = Ran("python3 ~/projects/count.py"),
            hint = "Check the colon at the end of the for line and the 4 spaces before print.",
            success = "Try changing 6 to 101 and run it again. Computers never get bored of counting!")
        +Step("while-file", "Repeat while something is true",
            "A while loop keeps going as long as its question is true. Here we count down from 5. " +
                "count = count - 1 makes the number one smaller each time, so the loop ends. sleep(1) waits a second.",
            type = "nano ~/projects/countdown.py",
            code = "from time import sleep\n\ncount = 5\nwhile count > 0:\n    print(count)\n" +
                "    count = count - 1\n    sleep(1)\nprint(\"Lift off!\")",
            then = SAVE_NANO,
            check = FileContains("~/projects/countdown.py", """while\s"""),
            hint = "All three lines inside the loop start with 4 spaces.",
            success = "Saved. Ready for launch?")
        +Step("while-run", "3, 2, 1...",
            "Run the countdown and watch the numbers go down, one second at a time.",
            type = "python3 ~/projects/countdown.py",
            check = Ran("python3 ~/projects/countdown.py"),
            hint = "If it never stops, press ^C and check the count = count - 1 line.",
            success = "Lift off! Unit 3 done: your programs can now decide and repeat.")
    }

    val pythonFunctions = unit("python-functions", "Unit 4 · Python: functions",
        "Give a group of lines a name with def, so you can use it again and again.") {
        +Step("def-file", "Make your own command",
            "def creates a function: a little named recipe. The lines inside it (4 spaces in) run each time you " +
                "call it by its name. name in the brackets is a parameter: a box that gets a new value on each call.",
            type = "nano ~/projects/cheer.py",
            code = "def cheer(name):\n    print(\"Hip hip hooray for \" + name + \"!\")\n\n" +
                "cheer(\"Ada\")\ncheer(\"Grace\")\ncheer(\"you\")",
            then = SAVE_NANO,
            check = FileContains("~/projects/cheer.py", """def\s+\w+\s*\("""),
            hint = "The def line ends with a colon, and the print inside it starts with 4 spaces.",
            success = "Saved. Let's call it.")
        +Step("def-run", "Call your function",
            "Run it: the same function cheers three times, with a different name each time.",
            type = "python3 ~/projects/cheer.py",
            check = Ran("python3 ~/projects/cheer.py"),
            hint = "A NameError usually means a spelling difference between def cheer and where you call cheer( ).",
            success = "Write it once, use it many times. That's the magic of functions.")
        +Step("return-file", "Functions that answer",
            "return sends an answer back from the function to the place that called it.",
            type = "nano ~/projects/double.py",
            code = "def double(number):\n    return number * 2\n\nprint(double(4))\nprint(double(21))",
            then = SAVE_NANO,
            check = FileContains("~/projects/double.py", """return\b"""),
            hint = "Save with CTRL then o and Enter, then CTRL then x.",
            success = "Saved. What do you think it will print?")
        +Step("return-run", "Get the answers",
            "Run it and check its maths. Each print shows the answer that double( ) sent back.",
            type = "python3 ~/projects/double.py",
            check = Ran("python3 ~/projects/double.py"),
            hint = "Compare your file with the lines in the step before.",
            success = "8 and 42. Unit 4 done: you can build your own commands.")
    }

    val gpioProject = unit("gpio-project", "Unit 5 · Your own program: light up the board",
        "Put it all together: write programs that flash LEDs and react to buttons on the GPIO board.") {
        +Step("led-file", "Flash an LED",
            "from gpiozero import LED brings in a ready-made LED helper. LED(17) is the LED on pin GPIO17. " +
                "The for loop flashes it 5 times: on, wait, off, wait.",
            type = "nano ~/projects/my_light.py",
            code = "from gpiozero import LED\nfrom time import sleep\n\nled = LED(17)\nfor flash in range(5):\n" +
                "    led.on()\n    sleep(0.5)\n    led.off()\n    sleep(0.5)\nprint(\"All done!\")",
            then = SAVE_NANO,
            check = FileContains("~/projects/my_light.py", """LED\s*\("""),
            hint = "Capital letters matter: LED and gpiozero must be written exactly like this.",
            success = "Saved. Time to see it glow.")
        +Step("led-run", "Watch it glow",
            "Run it, then tap the GPIO tab button below to watch GPIO17 flash. Come back to see \"All done!\".",
            type = "python3 ~/projects/my_light.py",
            check = Ran("python3 ~/projects/my_light.py"),
            gpio = true,
            hint = "If it says \"No module named gpiozero\", check the spelling on the first line.",
            success = "You controlled a light with code you wrote!")
        +Step("lamp-file", "A lamp with a button",
            "Now use everything: variables, functions and a button. when_pressed says which function to call when " +
                "the button goes down. pause() waits for button presses, and try / except catches ^C so the " +
                "program says goodbye nicely instead of showing an error.",
            type = "nano ~/projects/my_lamp.py",
            code = "from gpiozero import LED, Button\nfrom signal import pause\n\nled = LED(17)\nbutton = Button(2)\n\n" +
                "def lamp_on():\n    led.on()\n    print(\"Lamp on!\")\n\ndef lamp_off():\n    led.off()\n    print(\"Lamp off.\")\n\n" +
                "button.when_pressed = lamp_on\nbutton.when_released = lamp_off\n" +
                "print(\"Hold the GPIO2 button in the GPIO tab. Press ^C to finish.\")\n" +
                "try:\n    pause()\nexcept KeyboardInterrupt:\n    print(\"Bye!\")",
            then = SAVE_NANO,
            check = FileContains("~/projects/my_lamp.py", """when_pressed"""),
            hint = "It's a longer one. Take your time, and check the colons and the 4 spaces inside each def.",
            success = "Saved. Let's switch on your lamp.")
        +Step("lamp-run", "Press the button",
            "Run it, open the GPIO tab and press and hold the square GPIO2 button. Then come back and tap ^C.",
            type = "python3 ~/projects/my_lamp.py",
            check = Output("""^Lamp on!""", ignoreCase = true),
            gpio = true,
            hint = "Hold the GPIO2 button on the GPIO tab: the LED on GPIO17 lights and the terminal says Lamp on!",
            success = "Your program reacts to the outside world. That's how real gadgets work!")
        +Step("own-file", "Make it yours",
            "Your turn to invent! Start a new program that uses gpiozero. Some ideas: flash your name in Morse code, " +
                "make GPIO17 and GPIO27 take turns, or count how many times the button is pressed. " +
                "Copy bits from your other programs: real programmers do that all the time.",
            type = "nano ~/projects/my_project.py",
            then = SAVE_NANO,
            check = FileContains("~/projects/my_project.py", """gpiozero""", minLines = 3),
            hint = "Your program needs at least 3 lines and must use gpiozero (for example: from gpiozero import LED).",
            success = "Saved. Let's see what you made.")
        +Step("own-run", "Run your invention",
            "Run it and watch the GPIO tab. If something goes wrong, read the error: it says which line to look at. " +
                "Fix it in nano and try again. That's what programmers do every day.",
            type = "python3 ~/projects/my_project.py",
            check = Ran("python3 ~/projects/my_project.py"),
            gpio = true,
            hint = "The error's last line says what is wrong, and \"line 3\" (for example) says where.",
            success = "You designed and built your own program!")
        +Step("graduate", "You did it!",
            "You can use the terminal, write Python with variables, if, loops and functions, and drive real-looking " +
                "hardware. Keep going: try the missions in the Lessons tab, read their code with cat, and change them. " +
                "Your programs are waiting in ~/projects.",
            then = "Tap \"I did it\" to finish the class.",
            check = Confirm,
            success = "Congratulations, graduate!")
    }

    /** The Class, in order. */
    val all = listOf(terminal, pythonStart, pythonLogic, pythonFunctions, gpioProject)
}

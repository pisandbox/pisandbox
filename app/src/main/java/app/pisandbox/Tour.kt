package app.pisandbox

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View

/**
 * The first-run guided tour: a short walk through the tabs and keys. Shown once after the first start (skippable),
 * and again from Settings → App tour or the Lessons tab.
 */
object Tour {
    /** What a stop points at. [NAV] means the bottom-bar button of the stop's tab. */
    enum class Target { NONE, TERMINAL, KEYS, CTRL_C, ACTIONS, NAV, GPIO_STOP }

    data class Stop(val title: String, val body: String, val tab: MainActivity.Tab? = null, val target: Target = Target.NONE)

    val stops = listOf(
        Stop("Welcome to PiSandbox!",
            "A little Linux computer that lives in your phone, with a pretend electronics board to play with. " +
                "This quick tour shows you around. It takes about a minute, and you can skip it any time.",
            MainActivity.Tab.TERMINAL),
        Stop("The terminal",
            "This is where you talk to Linux. Tap it to open the keyboard, type a command and press Enter. " +
                "Don't worry about breaking anything: it's your own sandbox.",
            MainActivity.Tab.TERMINAL, Target.TERMINAL),
        Stop("Extra keys",
            "Phone keyboards have no Esc, Tab, Ctrl or arrow keys, so they live here. Tap CTRL (or ALT) and it " +
                "stays lit until you press the next key: CTRL then c is the same as ^C.",
            MainActivity.Tab.TERMINAL, Target.KEYS),
        Stop("Stopping a program",
            "Some programs run until you stop them, like a blinking LED. Tap ^C to stop whatever is running. " +
                "(It's also the Stop button on the GPIO tab, and B in Game mode.)",
            MainActivity.Tab.TERMINAL, Target.CTRL_C),
        Stop("Power, Restart, Lessons",
            "Power turns Linux off and on. Restart gives you a fresh terminal; your files are always kept. " +
                "Lessons takes you to the missions and the class.",
            MainActivity.Tab.TERMINAL, Target.ACTIONS),
        Stop("Files",
            "Everything in your home folder. Tap a file to read it, or ▶ next to a Python (.py) file to run it.",
            MainActivity.Tab.FILES, Target.NAV),
        Stop("The GPIO board",
            "A pretend 40-pin board. When a program uses a pin as an output it lights up like an LED; inputs are " +
                "buttons you press and hold with your finger. Stop ends the running program.",
            MainActivity.Tab.GPIO, Target.GPIO_STOP),
        Stop("Lessons: run a mission",
            "Each mission is a small program. Tap Run: it starts in the terminal and the GPIO tab opens so you can " +
                "watch. New to coding? The class at the top teaches you step by step.",
            MainActivity.Tab.LESSONS, Target.NAV),
        Stop("Browser",
            "Look things up on the web, or open a web page that your own Python program serves.",
            MainActivity.Tab.BROWSER, Target.NAV),
        Stop("Settings",
            "Text size, sounds, colours and Game mode. You can take this tour again from here any time.",
            MainActivity.Tab.SETTINGS, Target.NAV),
        Stop("You're ready!",
            "Start the class to learn the terminal and Python one small step at a time, or jump straight into " +
                "Mission 1 on the Lessons tab. Have fun!",
            MainActivity.Tab.LESSONS),
    )
}

/** Dims the screen except a rounded "spotlight" around [hole] (in this view's coordinates), with an outline. */
class SpotlightView(context: Context) : View(context) {
    var hole: RectF? = null; set(v) { field = v; invalidate() }
    private val dim = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCC0B0D10.toInt() }
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = Ui.ACCENT }
    private val path = Path()

    override fun onDraw(c: Canvas) {
        val d = resources.displayMetrics.density
        path.reset(); path.fillType = Path.FillType.EVEN_ODD
        path.addRect(0f, 0f, width.toFloat(), height.toFloat(), Path.Direction.CW)
        val h = hole
        if (h != null) path.addRoundRect(h, 14 * d, 14 * d, Path.Direction.CW)
        c.drawPath(path, dim)
        if (h != null) { ring.strokeWidth = 2.5f * d; c.drawRoundRect(h, 14 * d, 14 * d, ring) }
    }
}

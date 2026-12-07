package app.pisandbox

import java.io.File

/**
 * The Class: a guided, step-by-step course that teaches the terminal and beginner programming.
 *
 * Pure Kotlin (no Android), so the whole course can be unit tested. The app shows one [Step] at a time in the coach
 * card above the terminal; the learner types the command (or taps "Type it"), and the step's [Check] looks at the
 * learner's files and at what the terminal printed since the step started, to confirm it worked before moving on.
 *
 * To add a unit: write a `unit(...) { step(...) { ... } }` value (see CourseUnits.kt) and add it to [Course.units].
 * Ids must stay stable once shipped, because progress is saved by id. Set `pro = true` on a unit to mark it for a
 * future paid tier; [Course.isOpen] is the single place that decides whether a unit can be started.
 */
object Course {
    const val TITLE = "Learn to code"
    val units: List<CourseUnit> get() = CourseUnits.all

    /** Every unit is free for now. A Pro build only needs to change this. */
    fun isOpen(u: CourseUnit, proUnlocked: Boolean = false) = !u.pro || proUnlocked

    fun unit(id: String) = units.firstOrNull { it.id == id }
}

/** Where the learner types a step's text. */
enum class Where {
    /** at the Linux prompt (`pi@pisandbox:~ $`) */
    SHELL,
    /** at the Python prompt (`>>>`) after typing `python3` */
    PYTHON,
}

data class Step(
    val id: String,
    val title: String,
    /** The idea, in plain friendly words. */
    val explain: String,
    /** Exactly what to type (one line), at the prompt given by [where]. For a [code] step: the `nano <file>` that opens it. */
    val type: String? = null,
    val where: Where = Where.SHELL,
    /** Lines to type into the nano editor once [type] has opened it (the app can paste them for you). */
    val code: String? = null,
    /** What happens after typing, and any keys to press (e.g. how to save in nano). */
    val then: String = "",
    val check: Check = Check.Confirm,
    /** Shown when the check does not pass yet. */
    val hint: String = "",
    /** Shown when the step is done. */
    val success: String = "Nice work!",
    /** Shows a "GPIO tab" button: the step lights LEDs or needs the on-screen buttons. */
    val gpio: Boolean = false,
    /** What a learner might type when the program asks a question (used by the tests that run the course code). */
    val sampleInput: String = "",
)

data class CourseUnit(
    val id: String,
    val title: String,
    val blurb: String,
    val steps: List<Step>,
    /** Reserved for a future paid tier; see [Course.isOpen]. */
    val pro: Boolean = false,
) {
    fun key(s: Step) = "$id/${s.id}"
}

/** What a [Check] can look at. */
interface CheckContext {
    /** A file in the learner's Linux, by guest path (`~/projects/a.py` or `/home/pi/projects/a.py`). */
    fun file(guestPath: String): File
    /** What the terminal printed since the step started (prompts and typed commands included). */
    val output: String
}

/** How a step confirms it is done. */
sealed class Check {
    abstract fun passes(c: CheckContext): Boolean
    /** Can the app confirm this on its own (true), or does the learner tap "I did it" (false)? */
    open val automatic get() = true

    /** The learner says they did it (things the app cannot see, like pressing keys). */
    object Confirm : Check() {
        override fun passes(c: CheckContext) = false
        override val automatic get() = false
    }

    /** The terminal printed a line matching [pattern] (multi-line regex: `^` and `$` are line starts and ends). */
    data class Output(val pattern: String, val ignoreCase: Boolean = false) : Check() {
        private val re by lazy { regex(pattern, ignoreCase) }
        override fun passes(c: CheckContext) = re.containsMatchIn(c.output)
    }

    /** The terminal did NOT print [pattern] (e.g. no Python error). Combine with another check in [All]. */
    data class NoOutput(val pattern: String) : Check() {
        private val re by lazy { regex(pattern, false) }
        override fun passes(c: CheckContext) = !re.containsMatchIn(c.output)
    }

    data class FileExists(val path: String, val directory: Boolean = false) : Check() {
        override fun passes(c: CheckContext) = c.file(path).let { if (directory) it.isDirectory else it.isFile && it.length() > 0 }
    }

    /** The file exists and its text matches [pattern] (multi-line regex). [minLines]: at least this many non-blank lines. */
    data class FileContains(val path: String, val pattern: String = "", val minLines: Int = 0) : Check() {
        private val re by lazy { regex(pattern, false) }
        override fun passes(c: CheckContext): Boolean {
            val f = c.file(path)
            if (!f.isFile || f.length() > 256 * 1024) return false
            val t = runCatching { f.readText() }.getOrNull() ?: return false
            return re.containsMatchIn(t) && t.lines().count { it.isNotBlank() } >= minLines
        }
    }

    /**
     * The learner ran [command] at the Linux prompt and it finished (a new prompt came back) without a Python error.
     * [expect]: optional regex the program's output must match.
     */
    data class Ran(val command: String, val expect: String? = null) : Check() {
        private val want = norm(command)
        private val expectRe by lazy { expect?.let { regex(it, true) } }
        override fun passes(c: CheckContext): Boolean {
            val lines = c.output.lines()
            var i = lines.size - 1
            while (i >= 0) {
                val l = lines[i]
                if ("$ " in l && isPrompt(l) && norm(l.substringAfter("$ ")) == want) {
                    val rest = lines.subList(i + 1, lines.size)
                    val end = rest.indexOfFirst { isPrompt(it) }
                    if (end >= 0) {
                        val out = rest.subList(0, end).joinToString("\n")
                        if (!regex(PY_ERROR, false).containsMatchIn(out) && (expectRe?.containsMatchIn(out) ?: true)) return true
                    }
                }
                i--
            }
            return false
        }
        private fun norm(s: String) = s.trim().replace(Regex("\\s+"), " ").replace("/home/pi/", "~/")
    }

    data class All(val checks: List<Check>) : Check() {
        constructor(vararg c: Check) : this(c.toList())
        override fun passes(c: CheckContext) = checks.all { it.passes(c) }
        override val automatic get() = checks.all { it.automatic }
    }

    companion object {
        fun regex(p: String, ignoreCase: Boolean) =
            Regex(p, if (ignoreCase) setOf(RegexOption.MULTILINE, RegexOption.IGNORE_CASE) else setOf(RegexOption.MULTILINE))
        /** A Python error in the output: the program crashed or had a typo. (Stopping it with ^C is not an error.) */
        const val PY_ERROR = "\\w*Error\\b|No such file or directory|can't open file"
        /** The Linux prompt at the end of a line: `pi@pisandbox:~/projects $` */
        val SHELL_PROMPT = Regex("\\S+@\\S+:\\S*\\s?\\$\\s*$")
        /** A prompt line, maybe with a command typed after it. */
        fun isPrompt(line: String) = SHELL_PROMPT.containsMatchIn(line) || ("$ " in line && SHELL_PROMPT.containsMatchIn(line.substringBefore("$ ") + "$"))
    }
}

/** Key-value storage for progress (SharedPreferences in the app, a map in tests). */
interface ProgressStore {
    fun get(key: String): String?
    fun put(key: String, value: String?)
}

/** Which steps are done, and where the learner is. Saved after every change. */
class CourseProgress(private val store: ProgressStore, private val units: List<CourseUnit> = Course.units) {
    private val done = (store.get(DONE) ?: "").split('\n').filter { it.isNotBlank() }.toMutableSet()

    fun isDone(u: CourseUnit, s: Step) = u.key(s) in done
    fun doneCount(u: CourseUnit) = u.steps.count { isDone(u, it) }
    fun isComplete(u: CourseUnit) = doneCount(u) == u.steps.size
    val totalSteps get() = units.sumOf { it.steps.size }
    val totalDone get() = units.sumOf { doneCount(it) }

    fun markDone(u: CourseUnit, s: Step) { if (done.add(u.key(s))) save() }

    fun resetUnit(u: CourseUnit) {
        if (done.removeAll(u.steps.map { u.key(it) }.toSet())) save()
        if (current()?.first == u) store.put(AT, null)
    }

    /** First step of [u] that is not done yet (the last step when everything is done). */
    fun resumeIndex(u: CourseUnit) = u.steps.indexOfFirst { !isDone(u, it) }.let { if (it < 0) u.steps.lastIndex else it }

    /** The step the learner had open (unit, step index), if any. */
    fun current(): Pair<CourseUnit, Int>? {
        val at = store.get(AT) ?: return null
        val u = units.firstOrNull { at.startsWith(it.id + "/") } ?: return null
        val i = u.steps.indexOfFirst { u.key(it) == at }
        return if (i < 0) null else u to i
    }

    fun setCurrent(u: CourseUnit?, index: Int = 0) =
        store.put(AT, u?.steps?.getOrNull(index)?.let { u.key(it) })

    /** The unit to suggest next: the open one, else the first unfinished unit. */
    fun suggested(): CourseUnit? = current()?.first?.takeIf { !isComplete(it) } ?: units.firstOrNull { !isComplete(it) }

    private fun save() = store.put(DONE, done.sorted().joinToString("\n"))

    companion object {
        const val DONE = "course.done"
        const val AT = "course.at"
    }
}

/** Builder used by CourseUnits.kt. */
fun unit(id: String, title: String, blurb: String, pro: Boolean = false, body: UnitBuilder.() -> Unit) =
    CourseUnit(id, title, blurb, UnitBuilder().apply(body).steps.toList(), pro)

class UnitBuilder {
    val steps = mutableListOf<Step>()
    operator fun Step.unaryPlus() { steps += this }
}

/** Builds the [CheckContext] for the app: guest paths map to files under the installed rootfs; output is a transcript tail. */
class GuestCheckContext(private val home: File, override val output: String) : CheckContext {
    override fun file(guestPath: String): File = when {
        guestPath == "~" -> home
        guestPath.startsWith("~/") -> File(home, guestPath.removePrefix("~/"))
        guestPath.startsWith("/home/pi/") -> File(home, guestPath.removePrefix("/home/pi/"))
        else -> File(home.parentFile?.parentFile ?: home, guestPath.removePrefix("/"))
    }

    companion object {
        /** The part of a terminal transcript printed after [start] characters (all of it if the screen was cleared). */
        fun since(transcript: String, start: Int) = if (start in 0..transcript.length) transcript.substring(start) else transcript
    }
}

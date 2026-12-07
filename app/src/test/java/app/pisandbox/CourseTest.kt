package app.pisandbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.concurrent.TimeUnit

/**
 * The Class (Course.kt / CourseUnits.kt): the content is well-formed, the checks accept what a learner really sees in
 * the terminal (and reject mistakes), progress is saved, and every program the class asks the learner to type really
 * works - Unit 1 is replayed command by command in a real bash, the Python units in a real python3.
 */
class CourseTest {
    private val root by lazy { generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "scripts/gpio-conformance.py").exists() } }
    private val examples by lazy { File(root, "rootfs/runtime/usr/share/pisandbox/examples") }

    private class Ctx(val home: File, override val output: String) : CheckContext {
        override fun file(guestPath: String) = GuestCheckContext(home, output).file(guestPath)
    }
    private fun tmpHome() = Files.createTempDirectory("pisb-home").toFile().also { it.deleteOnExit() }

    // ------------------------------------------------------------------ content rules
    @Test fun unitsAndStepsAreWellFormed() {
        val units = Course.units
        assertTrue("at least 5 units", units.size >= 5)
        assertEquals("unit ids unique", units.size, units.map { it.id }.toSet().size)
        assertEquals("first unit is terminal basics", "terminal", units.first().id)
        for (u in units) {
            assertTrue(u.id, u.steps.size >= 3)
            assertEquals("${u.id}: step ids unique", u.steps.size, u.steps.map { it.id }.toSet().size)
            assertTrue(u.id, u.title.contains(" · ") && u.blurb.isNotBlank())
            assertTrue("${u.id} is free for now", Course.isOpen(u))
            for (s in u.steps) {
                val k = u.key(s)
                assertTrue(k, Regex("[a-z0-9-]+").matches(s.id))
                assertTrue("$k explains the idea", s.explain.length >= 30)
                if (s.check.automatic) {
                    assertTrue("$k has something to type", s.type != null)
                    assertTrue("$k has a hint", s.hint.isNotBlank())
                }
                if (s.code != null) assertTrue("$k: code is typed into nano", s.type!!.startsWith("nano "))
                if (s.where == Where.PYTHON) assertTrue("$k: python steps are one line", '\n' !in s.type!!)
                val ran = (s.check as? Check.Ran) ?: (s.check as? Check.All)?.checks?.filterIsInstance<Check.Ran>()?.firstOrNull()
                if (ran != null) assertEquals("$k: Ran checks the command the step shows", s.type, ran.command)
            }
        }
        // the class ends with a program that drives the GPIO board
        assertTrue(units.last().steps.any { it.gpio && it.check is Check.Ran })
    }

    @Test fun noThirdPartyBranding() {
        val all = Course.units.flatMap { u -> listOf(u.title, u.blurb) + u.steps.flatMap { listOfNotNull(it.title, it.explain, it.type, it.code, it.then, it.hint, it.success) } } +
            Tour.stops.flatMap { listOf(it.title, it.body) } + Lessons.all.filter { it.isMission }.flatMap { listOf(it.title, it.text) }
        for (t in all) assertFalse(t, Regex("raspberry|\\bRPi\\b|rpigpio", RegexOption.IGNORE_CASE).containsMatchIn(t))
    }

    @Test fun everyMissionFileShipsAndIsListedInTheReadme() {
        val readme = File(examples, "README.txt").readText()
        for (l in Lessons.all) {
            assertTrue(l.file, File(examples, l.file).isFile)
            assertTrue("README lists ${l.file}", readme.contains(l.file))
        }
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7, 8), Lessons.all.filter { it.isMission }.map { it.level.removePrefix("Mission ").toInt() })
    }

    // ------------------------------------------------------------------ checks
    @Test fun outputChecksOnlyMatchWhatWasPrinted() {
        val c = Check.Output("""^/home/pi\s*$""")
        assertTrue(c.passes(Ctx(tmpHome(), "pi@pisandbox:~ $ pwd\n/home/pi\npi@pisandbox:~ $")))
        assertFalse("typed, not run", c.passes(Ctx(tmpHome(), "pi@pisandbox:~ $ echo /home/pi")))
        assertFalse(c.passes(Ctx(tmpHome(), "pi@pisandbox:~/examples $ pwd\n/home/pi/examples\n")))
        assertTrue(Check.Output("hello", ignoreCase = true).passes(Ctx(tmpHome(), "HELLO")))
        assertEquals("abc", GuestCheckContext.since("xyzabc", 3))
        assertEquals("cleared screen: everything", "new", GuestCheckContext.since("new", 10))
    }

    @Test fun ranCheckNeedsAFinishedRunWithoutErrors() {
        val c = Check.Ran("python3 ~/projects/greet.py")
        fun ok(t: String) = c.passes(Ctx(tmpHome(), t))
        assertTrue(ok("pi@pisandbox:~ $ python3 ~/projects/greet.py\nWhat is your name? Sam\nNice to meet you, Sam!\npi@pisandbox:~ $"))
        assertTrue("absolute path, extra spaces", ok("pi@pisandbox:~ $ python3   /home/pi/projects/greet.py\nhi\npi@pisandbox:~ $ "))
        assertTrue("next command half typed", ok("pi@pisandbox:~ $ python3 ~/projects/greet.py\nhi\npi@pisandbox:~ $ cle"))
        assertFalse("still running", ok("pi@pisandbox:~ $ python3 ~/projects/greet.py\nWhat is your name? "))
        assertFalse("typed only", ok("pi@pisandbox:~ $ python3 ~/projects/greet.py"))
        assertFalse("error", ok("pi@pisandbox:~ $ python3 ~/projects/greet.py\n  File \"x\", line 1\nSyntaxError: invalid syntax\npi@pisandbox:~ $"))
        assertFalse("missing file", ok("pi@pisandbox:~ $ python3 ~/projects/greet.py\npython3: can't open file '/home/pi/projects/greet.py': [Errno 2] No such file or directory\npi@pisandbox:~ $"))
        assertFalse("other command", ok("pi@pisandbox:~ $ python3 ~/projects/other.py\nhi\npi@pisandbox:~ $"))
        assertTrue("a failed try, then a good one", ok("pi@pisandbox:~ $ python3 ~/projects/greet.py\nNameError: x\npi@pisandbox:~ $ python3 ~/projects/greet.py\nhi\npi@pisandbox:~ $"))
        assertTrue("^C is not an error", ok("pi@pisandbox:~ $ python3 ~/projects/greet.py\nhi\n^CTraceback (most recent call last):\nKeyboardInterrupt\npi@pisandbox:~ $"))
        assertTrue(Check.Ran("python3 x.py", expect = "^42$").passes(Ctx(tmpHome(), "pi@pisandbox:~ $ python3 x.py\n42\npi@pisandbox:~ $")))
        assertFalse(Check.Ran("python3 x.py", expect = "^42$").passes(Ctx(tmpHome(), "pi@pisandbox:~ $ python3 x.py\n41\npi@pisandbox:~ $")))
    }

    @Test fun fileChecks() {
        val h = tmpHome()
        val ctx = Ctx(h, "")
        assertFalse(Check.FileExists("~/projects", directory = true).passes(ctx))
        File(h, "projects").mkdirs()
        assertTrue(Check.FileExists("~/projects", directory = true).passes(ctx))
        assertTrue(Check.FileExists("/home/pi/projects", directory = true).passes(ctx))
        val f = File(h, "projects/note.txt")
        assertFalse(Check.FileContains("~/projects/note.txt", "terminal").passes(ctx))
        f.writeText("I can use the terminal\n")
        assertTrue(Check.FileContains("~/projects/note.txt", "terminal").passes(ctx))
        assertFalse(Check.FileContains("~/projects/note.txt", minLines = 2).passes(ctx))
        f.appendText("\nMy name is Sam\n")
        assertTrue(Check.FileContains("~/projects/note.txt", minLines = 2).passes(ctx))
        assertFalse(Check.Confirm.automatic)
        assertFalse(Check.All(Check.Confirm, Check.FileExists("~/projects", true)).automatic)
        assertTrue(Check.All(Check.FileExists("~/projects", true), Check.NoOutput("Error")).passes(ctx))
    }

    // ------------------------------------------------------------------ progress
    private class MapStore : ProgressStore {
        val m = HashMap<String, String>()
        override fun get(key: String) = m[key]
        override fun put(key: String, value: String?) { if (value == null) m.remove(key) else m[key] = value }
    }

    @Test fun progressIsSavedAndResumes() {
        val store = MapStore()
        val p = CourseProgress(store)
        val u = Course.units[1]
        assertNull(p.current()); assertEquals(Course.units[0], p.suggested())
        assertEquals(0, p.resumeIndex(u))
        p.markDone(u, u.steps[0]); p.markDone(u, u.steps[1]); p.setCurrent(u, 2)
        val q = CourseProgress(store)                       // app restarted
        assertEquals(2, q.doneCount(u)); assertEquals(2, q.resumeIndex(u))
        assertEquals(u to 2, q.current()); assertEquals(u, q.suggested())
        assertEquals(2, q.totalDone); assertEquals(Course.units.sumOf { it.steps.size }, q.totalSteps)
        u.steps.forEach { q.markDone(u, it) }
        assertTrue(q.isComplete(u)); assertEquals("complete: last step", u.steps.lastIndex, q.resumeIndex(u))
        assertEquals("complete unit is not suggested", Course.units[0], q.suggested())
        q.resetUnit(u)
        assertEquals(0, CourseProgress(store).doneCount(u)); assertNull(CourseProgress(store).current())
        store.m[CourseProgress.AT] = "gone/unit"; assertNull(CourseProgress(store).current())   // a unit removed in a later version
    }

    // ------------------------------------------------------------------ the class, for real
    private fun run(cmd: List<String>, dir: File, env: Map<String, String> = emptyMap(), stdin: String = ""): String {
        val pb = ProcessBuilder(cmd).directory(dir).redirectErrorStream(true)
        pb.environment().putAll(env)
        val p = pb.start()
        p.outputStream.use { it.write(stdin.toByteArray()) }
        val out = p.inputStream.bufferedReader().readText()
        assertTrue("timeout: $cmd", p.waitFor(30, TimeUnit.SECONDS))
        return out.trimEnd()
    }

    /** Unit 1, command by command, in a real bash with a fake home; nano edits are done the way the step says. */
    @Test fun unit1WorksInARealShell() {
        assumeTrue(File("/bin/bash").exists() && File("/usr/bin/python3").exists())
        val home = tmpHome()
        examples.copyRecursively(File(home, "examples"))
        val u = CourseUnits.terminal
        var cwd = home
        var checked = 0
        fun prompt(d: File) = "pi@pisandbox:" + (if (d == home) "~" else "~/" + d.relativeTo(home).path) + " $"
        for (s in u.steps) {
            val k = u.key(s)
            if (s.gpio || !s.check.automatic) continue                                   // ^C on blink.py: CourseGpioTest
            val cmd = s.type!!
            val before = prompt(cwd)
            val out: String
            if (cmd.startsWith("nano ")) {                                               // what the learner types in nano
                val f = File(cwd, cmd.removePrefix("nano ").trim())
                if (s.code != null) f.writeText(s.code + "\n") else f.appendText("My name is Sam and I like robots.\n")
                out = ""
            } else {
                val r = run(listOf("bash", "-c", "$cmd\necho __CWD__; pwd"), cwd, mapOf("HOME" to home.path))
                out = r.substringBefore("__CWD__").trimEnd()
                cwd = File(r.substringAfter("__CWD__").trim())
            }
            val seen = (if (cmd.startsWith("nano ")) "" else "$before $cmd\n" + (if (out.isEmpty()) "" else out + "\n")) + prompt(cwd)
            assertTrue("$k failed. Terminal showed:\n$seen", s.check.passes(Ctx(home, seen.replace(home.path, "/home/pi"))))
            checked++
        }
        assertTrue("checked $checked steps", checked >= 12)
        assertTrue(File(home, "projects/hello.py").isFile)
    }

    /** Python units: REPL steps through a real interactive console, programs run with python3 and a sample answer. */
    @Test fun pythonUnitsWorkInRealPython() {
        assumeTrue(File("/usr/bin/python3").exists())
        val home = tmpHome(); File(home, "projects").mkdirs()
        val repl = File(home, "repl.py").apply { writeText("""
            import code, sys
            con = code.InteractiveConsole()
            for line in sys.stdin.read().split("\n")[:-1]:
                print(">>> " + line, flush=True)
                try:
                    con.push(line)
                except SystemExit:
                    print("pi@pisandbox:~ $"); break
            else:
                print(">>>")
        """.trimIndent()) }
        val replLines = mutableListOf<String>()
        var checked = 0
        for (u in Course.units.filter { it.id.startsWith("python") }) for ((i, s) in u.steps.withIndex()) {
            val k = u.key(s)
            val seen: String = when {
                s.type == "python3" -> "pi@pisandbox:~ $ python3\nPython 3.11.2 (main) on linux\n>>>"
                s.where == Where.PYTHON -> {
                    val before = if (replLines.isEmpty()) "" else run(listOf("python3", repl.path), home, stdin = replLines.joinToString("") { "$it\n" })
                    replLines += s.type!!
                    val all = run(listOf("python3", repl.path), home, stdin = replLines.joinToString("") { "$it\n" })
                    all.removePrefix(before.removeSuffix(">>>")).trimStart('\n')
                }
                s.code != null -> { File(home, s.type!!.removePrefix("nano ~/")).writeText(s.code + "\n"); "" }
                s.check is Check.Ran -> {
                    val file = s.type!!.removePrefix("python3 ~/")
                    val out = run(listOf("python3", File(home, file).path), home, stdin = s.sampleInput)
                    "pi@pisandbox:~ $ ${s.type}\n$out\npi@pisandbox:~ $"
                }
                else -> continue
            }
            assertTrue("$k did not pass. Terminal showed:\n$seen", s.check.passes(Ctx(home, seen)))
            checked++
            if (s.check is Check.Ran) assertTrue("$k: program comes from the step before", u.steps[i - 1].type == "nano " + s.type!!.removePrefix("python3 "))
        }
        assertTrue("checked $checked steps", checked >= 15)
    }

    @Test fun everyCodeSnippetIsValidPython() {
        assumeTrue(File("/usr/bin/python3").exists())
        for (u in Course.units) for (s in u.steps) {
            val code = s.code ?: continue
            val out = run(listOf("python3", "-c", "import ast,sys; ast.parse(sys.stdin.read()); print('ok')"), File("."), stdin = code)
            assertEquals("${u.key(s)}:\n$out", "ok", out)
            assertFalse("${u.key(s)}: no tabs (nano would mix them with spaces)", '\t' in code)
        }
    }
}

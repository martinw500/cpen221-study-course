import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent.parent / "tools"))
import validate

FIX = Path(__file__).parent / "fixtures"


def run(name):
    return validate.validate_file(FIX / name, stepped=True, pl_file=FIX / "pl.md", net=False, gradle=False)


class ValidateTest(unittest.TestCase):
    def test_good_lesson_is_clean(self):
        self.assertEqual(run("good.md"), [])

    def test_bad_lesson_reports_all_four(self):
        text = "\n".join(run("bad.md"))
        for needle in ("starter should fail", "solution", "explanation", "student submission"):
            self.assertIn(needle, text)

    def test_shape_needs_two_code_blocks(self):
        probs = validate.check_shape([("quiz", "x"), ("code", "y")], "## Step 1\n")
        self.assertTrue(any("code" in p for p in probs))

    def test_missing_sections_and_no_cases(self):
        text = "\n".join(run("missing.md"))
        for needle in ("missing ~~~check", "missing ~~~solution", "check has no cases"):
            self.assertIn(needle, text)

    def test_steps_heading_is_not_a_step(self):
        self.assertTrue(any("Step" in p for p in validate.check_shape([], "## Steps overview\n")))
        self.assertFalse(any("Step" in p for p in validate.check_shape([], "## Step 1: a\n")))

    def test_unknown_id_and_missing_file(self):
        import io, contextlib
        buf = io.StringIO()
        with contextlib.redirect_stdout(buf):
            code = validate.main(["no-such-lesson", "--no-gradle", "--no-net"])
        self.assertEqual(code, 1)
        self.assertIn("no-such-lesson: -: not in course.json", buf.getvalue())
        self.assertIn("no-such-lesson: -: lesson file not found", buf.getvalue())


if __name__ == "__main__":
    unittest.main()

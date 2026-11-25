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


if __name__ == "__main__":
    unittest.main()

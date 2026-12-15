import unittest
from semver import next_version
class SemVerTest(unittest.TestCase):
    def test_minor(self): self.assertEqual(next_version('v1.0.0','feat: add order count'),('v1.1.0','MINOR'))
    def test_patch(self): self.assertEqual(next_version('v1.2.3','fix: count'),('v1.2.4','PATCH'))
    def test_major(self): self.assertEqual(next_version('v1.2.3','feat(api)!: change response'),('v2.0.0','MAJOR'))
    def test_footer(self): self.assertEqual(next_version('v1.2.3','feat: change\n\nBREAKING CHANGE: schema'),('v2.0.0','MAJOR'))
    def test_invalid(self):
        with self.assertRaises(ValueError): next_version('v1.02.0','feat: count')
if __name__ == '__main__': unittest.main()

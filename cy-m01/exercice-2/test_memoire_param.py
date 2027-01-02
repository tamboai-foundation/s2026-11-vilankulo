import unittest
from memoire_param import chiffrer, dechiffrer

class TestMemoireParam(unittest.TestCase):
    def test_aller_retour(self):
        msg = "BONJOUR"
        code = chiffrer(msg, cle=3, memoire_debut=5)
        self.assertEqual(dechiffrer(code, cle=3, memoire_debut=5), msg)

    def test_modulo_26(self):
        msg = "SALUT"
        self.assertEqual(chiffrer(msg, 1, 2), chiffrer(msg, 27, 28))

if __name__ == "__main__":
    unittest.main()
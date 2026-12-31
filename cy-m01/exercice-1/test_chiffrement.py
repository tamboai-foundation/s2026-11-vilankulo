
# CY-M01 - Exercice 1
# Ã‰quipe Vilankulo
# Tests de la mÃ©thode "La mÃ©moire des lettres"

import unittest
from chiffre import chiffrer


class TestChiffrement(unittest.TestCase):

    # Test d'une seule lettre
    def test_lettre_unique(self):
        self.assertEqual(chiffrer("A"), "B")

    # Test d'un mot simple
    def test_alphabet(self):
        self.assertEqual(chiffrer("ABC"), "BDG")

    # Test des lettres rÃ©pÃ©tÃ©es
    def test_repetition(self):
        self.assertEqual(chiffrer("AAA"), "BCD")

    # Test du mot BONJOUR
    def test_bonjour(self):
        self.assertEqual(chiffrer("BONJOUR"), "CRFPEZR")

    # Test du prÃ©nom GUIMOND
    def test_guimond(self):
        self.assertEqual(chiffrer("GUIMOND"), "HCLYNBF")

    # Test du retour au dÃ©but de l'alphabet
    def test_modulo(self):
        self.assertEqual(chiffrer("ZZZ"), "AAA")

    # Test d'un texte vide
    def test_texte_vide(self):
        self.assertEqual(chiffrer(""), "")

    # Test des caractÃ¨res non autorisÃ©s
    def test_caracteres_invalides(self):
        for texte in ["ABC123", "BON JOUR", "SALUT!", "CAFÃ‰"]:
            with self.subTest(texte=texte):
                with self.assertRaises(ValueError):
                    chiffrer(texte)


if __name__ == "__main__":
    unittest.main()


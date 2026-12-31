
# CY-M01 - Exercice 1
# Équipe Vilankulo
# Tests de la méthode "La mémoire des lettres"
# Partie : Decryptage

import unittest
from dechiffre import dechiffrer


class TestDechiffrement(unittest.TestCase):

    # Test d'une seule lettre
    def test_lettre_unique(self):
        self.assertEqual(dechiffrer("B"), "A")

    # Test d'un mot simple
    def test_alphabet(self):
        self.assertEqual(dechiffrer("BDG"), "ABC")

    # Test des lettres répétées
    def test_repetition(self):
        self.assertEqual(dechiffrer("BCD"), "AAA")

    # Test du mot BONJOUR
    def test_bonjour(self):
        self.assertEqual(dechiffrer("CRFPEZR"), "BONJOUR")

    # Test du prénom GUIMOND
    def test_guimond(self):
        self.assertEqual(dechiffrer("HCLYNBF"), "GUIMOND")

    # Test du retour au début de l'alphabet
    def test_modulo(self):
        self.assertEqual(dechiffrer("AAA"), "ZZZ")

    # Test d'un texte vide
    def test_texte_vide(self):
        self.assertEqual(dechiffrer(""), "")

    # Test des caractères non autorisés
    def test_caracteres_invalides(self):
        for texte in ["ABC123", "BON JOUR", "SALUT!", "CAFÉ"]:
            with self.subTest(texte=texte):
                with self.assertRaises(ValueError):
                    dechiffrer(texte)


if __name__ == "__main__":
    unittest.main()

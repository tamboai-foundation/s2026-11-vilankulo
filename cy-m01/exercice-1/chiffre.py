
# CY-M01 - Exercice 1
# Équipe Vilankulo
# Méthode : La mémoire des lettres
# Partie : Chiffrement

def chiffrer(texte):
    alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

    # Initialisation des valeurs
    somme = 0
    position = 1
    resultat = ""

    # Vérification du texte alphabétique
    for lettre in texte:
        if lettre not in alphabet:
            raise ValueError("Le texte doit contenir uniquement des lettres de A à Z.")

    # Chiffrement lettre par lettre
    for lettre in texte:

        # Rang alphabétique de la lettre originale
        rang = alphabet.index(lettre)

        # Calcul du décalage
        decalage = (position + somme) % 26

        # Calcul du nouveau rang
        nouveau_rang = (rang + decalage) % 26

        # Ajout de la lettre chiffrée au résultat
        resultat += alphabet[nouveau_rang]

        # Mise à jour de la mémoire
        somme += rang

        # Passage à la position suivante
        position += 1

    return resultat


# Exécution du programme
if __name__ == "__main__":
    texte = input("Entrez le texte à protéger : ").upper()

    try:
        resultat = chiffrer(texte)
        print("Texte original :", texte)
        print("Texte chiffré  :", resultat)
    except ValueError as erreur:
        print("Erreur :", erreur)

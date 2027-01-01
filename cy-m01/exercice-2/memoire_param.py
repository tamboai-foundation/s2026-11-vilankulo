def chiffrer(texte, cle, memoire_debut=0):
    somme = memoire_debut % 26
    pos = 1
    out = []
    for c in texte.upper():
        if "A" <= c <= "Z":
            rang = ord(c) - ord("A")
            dec = (cle + pos + somme) % 26
            out.append(chr((rang + dec) % 26 + ord("A")))
            somme = (somme + rang) % 26
            pos += 1
        else:
            out.append(c)
    return "".join(out)

def dechiffrer(texte, cle, memoire_debut=0):
    somme = memoire_debut % 26
    pos = 1
    out = []
    for c in texte.upper():
        if "A" <= c <= "Z":
            rang_c = ord(c) - ord("A")
            dec = (cle + pos + somme) % 26
            rang = (rang_c - dec) % 26
            out.append(chr(rang + ord("A")))
            somme = (somme + rang) % 26
            pos += 1
        else:
            out.append(c)
    return "".join(out)
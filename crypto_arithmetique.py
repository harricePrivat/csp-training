import itertools

words = ["ISA", "ROA", "TELO"]



# Récupère toutes les lettres uniques
letters = list(dict.fromkeys(c for word in words for c in word))

if len(letters) > 10:
    raise ValueError(f"Trop de lettres uniques ({len(letters)}), maximum 10 chiffres disponibles.")

# Première lettre de chaque mot (ne peut pas être 0)
first_letters = {word[0] for word in words}

digits = range(10)
iteration = 0

def word_to_number(word, mapping):
    value = 0
    for c in word:
        value = value * 10 + mapping[c]
    return value

for perm in itertools.permutations(digits, len(letters)):
    mapping = dict(zip(letters, perm))

    # Les nombres ne doivent pas commencer par 0
    if any(mapping[l] == 0 for l in first_letters):
        continue

    numbers = [word_to_number(word, mapping) for word in words]

    # Vérifie que la somme des n-1 premiers mots = dernier mot
    if sum(numbers[:-1]) == numbers[-1]:
        iteration += 1
        print("Solution trouvée :")
        print(mapping)
        equation = " + ".join(str(n) for n in numbers[:-1])
        print(f"{equation} = {numbers[-1]}")

print(f"\nNombre de solutions : {iteration}")

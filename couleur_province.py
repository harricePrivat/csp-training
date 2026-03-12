import itertools

colors = ["Rouge", "Vert", "Bleu"]

# relations de voisinage
graph = {
    "Toamasina": ["Antananarivo", "Antsiranana", "Fianarantsoa"],
    "Antananarivo": ["Toamasina", "Fianarantsoa", "Mahajanga"],
    "Fianarantsoa": ["Mahajanga", "Antananarivo", "Toliara"],
    "Mahajanga": ["Antananarivo", "Toliara","Antsiranana"],
    "Toliara": ["Fianarantsoa", "Mahajanga"],
    "Antsiranana": ["Mahajanga","Toamasina"]
}

provinces = list(graph.keys())

for combo in itertools.product(colors, repeat=len(provinces)):

    assignment = dict(zip(provinces, combo))
    valid = True

    for p in provinces:
        for neighbor in graph[p]:
            if assignment[p] == assignment[neighbor]:
                valid = False
                break
        if not valid:
            break

    if valid:
        print("Solution :", assignment)
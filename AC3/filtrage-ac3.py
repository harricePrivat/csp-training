def revise(csp, xi, xj):

    revised = False
    domain_xi = csp['domains'][xi]
    domain_xj = csp['domains'][xj]
    
    # On itère sur une copie pour pouvoir supprimer des éléments en toute sécurité
    for x in list(domain_xi):
        # Vérifie s'il existe AU MOINS UNE valeur y dans domain_xj qui satisfait la contrainte
        satisfies = False
        for y in domain_xj:
            if csp['constraints'](xi, x, xj, y):
                satisfies = True
                break
        
        if not satisfies:
            domain_xi.remove(x)
            revised = True
            
    return revised

def filtrageAc3(csp):

    # Initialiser la file avec tous les arcs du CSP (xi, xj)
    queue = []
    for xi in csp['variables']:
        for xj in csp['neighbors'].get(xi, []):
            queue.append((xi, xj))
            
    while queue:
        (xi, xj) = queue.pop(0)
        
        if revise(csp, xi, xj):
            if len(csp['domains'][xi]) == 0:
                return False  # Plus aucune valeur possible pour xi, échec du CSP
                                
            # Si on a réduit le domaine de xi, on doit revérifier ses voisins (sauf xj)
            for xk in csp['neighbors'].get(xi, []):
                if xk != xj:
                    queue.append((xk, xi))
                    
    return True

if __name__ == "__main__":
    # Définition du problème spécifique
    variables = ['A', 'B', 'C']
    domaines = {
        'A': [1, 2, 3],
        'B': [1, 2, 3],
        'C': [1, 2, 3]
    }
    
    # Graphe de contraintes (voisins)
    # A > B implique que A et B sont voisins
    # B = C implique que B et C sont voisins
    voisins = {
        'A': ['B'],
        'B': ['A', 'C'],
        'C': ['B']
    }
    
    def contraintes(var1, val1, var2, val2):
        if (var1 == 'A' and var2 == 'B'):
            return val1 > val2
        if (var1 == 'B' and var2 == 'A'):
            return val1 < val2
        if (var1 == 'B' and var2 == 'C') or (var1 == 'C' and var2 == 'B'):
            return val1 == val2
        return True # Si aucune contrainte est dite 
        
    csp = {
        'variables': variables,
        'domains': domaines,
        'neighbors': voisins,
        'constraints': contraintes
    }
    
    print("Domaines initiaux :")
    for v in variables:
        print(f"  {v}: {csp['domains'][v]}")
        
    print("\nExécution de l'algorithme AC-3...")
    is_consistent = filtrageAc3(csp)
    
    print(f"\nConsistant : {is_consistent}")
    print("Domaines après AC-3 :")
    for v in variables:
        print(f"  {v}: {csp['domains'][v]}")

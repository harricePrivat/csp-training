def filtrageAc2001(csp):
    variables = csp['variables']
    domains = csp['domains']
    neighbors = csp['neighbors']
    constraints = csp['constraints']
    
    last = {}
    for xi in variables:
        last[xi] = {}
        for x in domains[xi]:
            last[xi][x] = {}
            for xj in neighbors.get(xi, []):
                last[xi][x][xj] = None
                
    queue = []
    
    # Phase d'initialisation
    for xi in variables:
        for xj in neighbors.get(xi, []):
            for x in list(domains[xi]):
                support_found = False
                for y in domains[xj]:
                    if constraints(xi, x, xj, y):
                        last[xi][x][xj] = y
                        support_found = True
                        break
                if not support_found:
                    domains[xi].remove(x)
                    for xk in neighbors.get(xi, []):
                        if (xk, xi) not in queue:
                            queue.append((xk, xi))
                            
    # Phase de propagation
    while queue:
        (xi, xj) = queue.pop(0)
        
        revised = False
        for x in list(domains[xi]):
            # Si le dernier support trouvé n'est plus dans le domaine
            if last[xi][x][xj] not in domains[xj]:
                support_found = False
                for y in domains[xj]:
                    # On cherche à partir du prochain élément avec y > dernier y
                    if last[xi][x][xj] is None or y > last[xi][x][xj]:
                        if constraints(xi, x, xj, y):
                            last[xi][x][xj] = y
                            support_found = True
                            break
                
                if not support_found:
                    domains[xi].remove(x)
                    revised = True
                    
        if revised:
            if len(domains[xi]) == 0:
                return False # Échec du CSP
            for xk in neighbors.get(xi, []):
                if xk != xj:
                    if (xk, xi) not in queue:
                        queue.append((xk, xi))
                        
    return True

if __name__ == "__main__":
    variables = ['A', 'B', 'C']
    domaines = {
        'A': [1, 2, 3],
        'B': [1, 2, 3],
        'C': [1, 2, 3]
    }
    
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
        return True 
        
    csp = {
        'variables': variables,
        'domains': domaines,
        'neighbors': voisins,
        'constraints': contraintes
    }
    
    print("Domaines initiaux :")
    for v in variables:
        print(f"  {v}: {csp['domains'][v]}")
        
    print("\nExécution de l'algorithme AC-2001...")
    is_consistent = filtrageAc2001(csp)
    
    print(f"\nConsistant : {is_consistent}")
    print("Domaines après AC-2001 :")
    for v in variables:
        print(f"  {v}: {csp['domains'][v]}")

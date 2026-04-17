import java.util.*;

@FunctionalInterface
interface Constraint {
    boolean test(String var1, int val1, String var2, int val2);
}

class CSP {
    public List<String> variables;
    public Map<String, List<Integer>> domains;
    public Map<String, List<String>> neighbors;
    public Constraint constraints;

    public CSP(List<String> variables, Map<String, List<Integer>> domains, Map<String, List<String>> neighbors, Constraint constraints) {
        this.variables = variables;
        this.domains = domains;
        this.neighbors = neighbors;
        this.constraints = constraints;
    }
}

public class FiltrageAc3 {

    public static boolean revise(CSP csp, String xi, String xj) {
        boolean revised = false;
        List<Integer> domainXi = csp.domains.get(xi);
        List<Integer> domainXj = csp.domains.get(xj);

        Iterator<Integer> iterator = domainXi.iterator();
        while (iterator.hasNext()) {
            int x = iterator.next();
            boolean satisfies = false;
            for (int y : domainXj) {
                if (csp.constraints.test(xi, x, xj, y)) {
                    satisfies = true;
                    break;
                }
            }
            if (!satisfies) {
                iterator.remove();
                revised = true;
            }
        }
        return revised;
    }

    public static boolean filtrageAc3(CSP csp) {
        Queue<String[]> queue = new LinkedList<>();

        // Initialiser la file avec tous les arcs du CSP (xi, xj)
        for (String xi : csp.variables) {
            List<String> neighbors = csp.neighbors.getOrDefault(xi, new ArrayList<>());
            for (String xj : neighbors) {
                queue.add(new String[]{xi, xj});
            }
        }

        while (!queue.isEmpty()) {
            String[] arc = queue.poll();
            String xi = arc[0];
            String xj = arc[1];

            if (revise(csp, xi, xj)) {
                if (csp.domains.get(xi).isEmpty()) {
                    return false; // Plus aucune valeur possible pour xi, échec du CSP
                }

                // Si on a réduit le domaine de xi, on doit revérifier ses voisins (sauf xj)
                List<String> neighbors = csp.neighbors.getOrDefault(xi, new ArrayList<>());
                for (String xk : neighbors) {
                    if (!xk.equals(xj)) {
                        queue.add(new String[]{xk, xi});
                    }
                }
            }
        }
        return true;
    }

    public static void main(String[] args) {
        List<String> variables = Arrays.asList("A", "B", "C");

        Map<String, List<Integer>> domains = new HashMap<>();
        domains.put("A", new ArrayList<>(Arrays.asList(1, 2, 3)));
        domains.put("B", new ArrayList<>(Arrays.asList(1, 2, 3)));
        domains.put("C", new ArrayList<>(Arrays.asList(1, 2, 3)));

        Map<String, List<String>> neighbors = new HashMap<>();
        neighbors.put("A", Arrays.asList("B"));
        neighbors.put("B", Arrays.asList("A", "C"));
        neighbors.put("C", Arrays.asList("B"));

        Constraint constraints = (var1, val1, var2, val2) -> {
            if (var1.equals("A") && var2.equals("B")) return val1 > val2;
            if (var1.equals("B") && var2.equals("A")) return val1 < val2;
            if ((var1.equals("B") && var2.equals("C")) || (var1.equals("C") && var2.equals("B"))) return val1 == val2;
            return true; // Si aucune contrainte est dite
        };

        CSP csp = new CSP(variables, domains, neighbors, constraints);

        System.out.println("Domaines initiaux :");
        for (String v : variables) {
            System.out.println("  " + v + ": " + csp.domains.get(v));
        }

        System.out.println("\nExécution de l'algorithme AC-3...");
        boolean isConsistent = filtrageAc3(csp);

        System.out.println("\nConsistant : " + (isConsistent ? "True" : "False"));
        System.out.println("Domaines après AC-3 :");
        for (String v : variables) {
            System.out.println("  " + v + ": " + csp.domains.get(v));
        }
    }
}

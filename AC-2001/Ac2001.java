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

public class Ac2001 {

    public static boolean filtrageAc2001(CSP csp) {
        // last.get(xi).get(x).get(xj) = y
        Map<String, Map<Integer, Map<String, Integer>>> last = new HashMap<>();

        for (String xi : csp.variables) {
            last.put(xi, new HashMap<>());
            for (Integer x : csp.domains.get(xi)) {
                last.get(xi).put(x, new HashMap<>());
                for (String xj : csp.neighbors.getOrDefault(xi, new ArrayList<>())) {
                    last.get(xi).get(x).put(xj, null);
                }
            }
        }

        Queue<String[]> queue = new LinkedList<>();
        Set<String> inQueue = new HashSet<>();

        // Phase d'initialisation
        for (String xi : csp.variables) {
            List<String> neighbors = csp.neighbors.getOrDefault(xi, new ArrayList<>());
            for (String xj : neighbors) {
                
                List<Integer> domainXi = csp.domains.get(xi);
                List<Integer> domainXj = csp.domains.get(xj);
                
                boolean domainChanged = false;
                
                Iterator<Integer> iterator = domainXi.iterator();
                while (iterator.hasNext()) {
                    int x = iterator.next();
                    boolean supportFound = false;

                    for (int y : domainXj) {
                        if (csp.constraints.test(xi, x, xj, y)) {
                            last.get(xi).get(x).put(xj, y);
                            supportFound = true;
                            break;
                        }
                    }

                    if (!supportFound) {
                        iterator.remove();
                        domainChanged = true;
                    }
                }

                if (domainChanged) {
                    for (String xk : csp.neighbors.getOrDefault(xi, new ArrayList<>())) {
                        String arc = xk + "->" + xi;
                        if (!inQueue.contains(arc)) {
                            queue.add(new String[]{xk, xi});
                            inQueue.add(arc);
                        }
                    }
                }
                
                if (csp.domains.get(xi).isEmpty()) {
                    return false;
                }
            }
        }

        // Phase de propagation
        while (!queue.isEmpty()) {
            String[] arc = queue.poll();
            String xi = arc[0];
            String xj = arc[1];
            inQueue.remove(xi + "->" + xj);

            boolean revised = false;
            List<Integer> domainXi = csp.domains.get(xi);
            List<Integer> domainXj = csp.domains.get(xj);

            Iterator<Integer> iterator = domainXi.iterator();
            while (iterator.hasNext()) {
                int x = iterator.next();
                Integer lastY = last.get(xi).get(x).get(xj);

                if (lastY == null || !domainXj.contains(lastY)) {
                    boolean supportFound = false;
                    for (int y : domainXj) {
                        if (lastY == null || y > lastY) {
                            if (csp.constraints.test(xi, x, xj, y)) {
                                last.get(xi).get(x).put(xj, y);
                                supportFound = true;
                                break;
                            }
                        }
                    }

                    if (!supportFound) {
                        iterator.remove();
                        revised = true;
                    }
                }
            }

            if (revised) {
                if (csp.domains.get(xi).isEmpty()) {
                    return false; 
                }

                for (String xk : csp.neighbors.getOrDefault(xi, new ArrayList<>())) {
                    if (!xk.equals(xj)) {
                        String newArc = xk + "->" + xi;
                        if (!inQueue.contains(newArc)) {
                            queue.add(new String[]{xk, xi});
                            inQueue.add(newArc);
                        }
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
            return true;
        };

        CSP csp = new CSP(variables, domains, neighbors, constraints);

        System.out.println("Domaines initiaux :");
        for (String v : variables) {
            System.out.println("  " + v + ": " + csp.domains.get(v));
        }

        System.out.println("\nExécution de l'algorithme AC-2001...");
        boolean isConsistent = filtrageAc2001(csp);

        System.out.println("\nConsistant : " + (isConsistent ? "True" : "False"));
        System.out.println("Domaines après AC-2001 :");
        for (String v : variables) {
            System.out.println("  " + v + ": " + csp.domains.get(v));
        }
    }
}

#include <iostream>
#include <vector>
#include <map>
#include <string>
#include <queue>
#include <functional>

struct CSP {
    std::vector<std::string> variables;
    std::map<std::string, std::vector<int>> domains;
    std::map<std::string, std::vector<std::string>> neighbors;
    std::function<bool(const std::string&, int, const std::string&, int)> constraints;
};

bool revise(CSP& csp, const std::string& xi, const std::string& xj) {
    bool revised = false;
    auto& domain_xi = csp.domains[xi];
    const auto& domain_xj = csp.domains[xj];

    std::vector<int> new_domain_xi;
    for (int x : domain_xi) {
        bool satisfies = false;
        for (int y : domain_xj) {
            if (csp.constraints(xi, x, xj, y)) {
                satisfies = true;
                break;
            }
        }
        if (!satisfies) {
            revised = true;
        } else {
            new_domain_xi.push_back(x);
        }
    }
    csp.domains[xi] = new_domain_xi;
    return revised;
}

bool filtrageAc3(CSP& csp) {
    std::queue<std::pair<std::string, std::string>> q;

    // Initialiser la file avec tous les arcs du CSP (xi, xj)
    for (const auto& xi : csp.variables) {
        if (csp.neighbors.count(xi)) {
            for (const auto& xj : csp.neighbors.at(xi)) {
                q.push({xi, xj});
            }
        }
    }

    while (!q.empty()) {
        auto arc = q.front();
        std::string xi = arc.first;
        std::string xj = arc.second;
        q.pop();

        if (revise(csp, xi, xj)) {
            if (csp.domains[xi].empty()) {
                return false; // Plus aucune valeur possible pour xi, échec du CSP
            }

            // Si on a réduit le domaine de xi, on doit revérifier ses voisins (sauf xj)
            for (const auto& xk : csp.neighbors.at(xi)) {
                if (xk != xj) {
                    q.push({xk, xi});
                }
            }
        }
    }
    return true;
}

int main() {
    CSP csp;
    csp.variables = {"A", "B", "C"};
    
    csp.domains = {
        {"A", {1, 2, 3}},
        {"B", {1, 2, 3}},
        {"C", {1, 2, 3}}
    };
    
    csp.neighbors = {
        {"A", {"B"}},
        {"B", {"A", "C"}},
        {"C", {"B"}}
    };

    csp.constraints = [](const std::string& var1, int val1, const std::string& var2, int val2) {
        if (var1 == "A" && var2 == "B") return val1 > val2;
        if (var1 == "B" && var2 == "A") return val1 < val2;
        if ((var1 == "B" && var2 == "C") || (var1 == "C" && var2 == "B")) return val1 == val2;
        return true;
    };

    std::cout << "Domaines initiaux :" << std::endl;
    for (const auto& v : csp.variables) {
        std::cout << "  " << v << ": [";
        for (size_t i = 0; i < csp.domains[v].size(); ++i) {
            std::cout << csp.domains[v][i] << (i + 1 < csp.domains[v].size() ? ", " : "");
        }
        std::cout << "]" << std::endl;
    }

    std::cout << "\nExécution de l'algorithme AC-3..." << std::endl;
    bool is_consistent = filtrageAc3(csp);

    std::cout << "\nConsistant : " << (is_consistent ? "True" : "False") << std::endl;
    std::cout << "Domaines après AC-3 :" << std::endl;
    for (const auto& v : csp.variables) {
        std::cout << "  " << v << ": [";
        for (size_t i = 0; i < csp.domains[v].size(); ++i) {
            std::cout << csp.domains[v][i] << (i + 1 < csp.domains[v].size() ? ", " : "");
        }
        std::cout << "]" << std::endl;
    }

    return 0;
}

#include <iostream>
#include <vector>
#include <map>
#include <string>
#include <queue>
#include <functional>
#include <algorithm>
#include <set>

struct CSP {
    std::vector<std::string> variables;
    std::map<std::string, std::vector<int>> domains;
    std::map<std::string, std::vector<std::string>> neighbors;
    std::function<bool(const std::string&, int, const std::string&, int)> constraints;
};

bool contains(const std::vector<int>& vec, int val) {
    return std::find(vec.begin(), vec.end(), val) != vec.end();
}

bool filtrageAc2001(CSP& csp) {
    // last[xi][x][xj] = y
    std::map<std::string, std::map<int, std::map<std::string, int>>> last;

    std::queue<std::pair<std::string, std::string>> q;
    std::set<std::pair<std::string, std::string>> in_queue;

    auto push_queue = [&](std::pair<std::string, std::string> arc) {
        if (in_queue.find(arc) == in_queue.end()) {
            q.push(arc);
            in_queue.insert(arc);
        }
    };

    // Initialiser last avec une valeur spéciale -1 pour signifier 'aucun'
    for (const auto& xi : csp.variables) {
        for (int x : csp.domains[xi]) {
            if (csp.neighbors.count(xi)) {
                for (const auto& xj : csp.neighbors.at(xi)) {
                    last[xi][x][xj] = -1;
                }
            }
        }
    }

    // Phase d'initialisation
    for (const auto& xi : csp.variables) {
        if (csp.neighbors.count(xi)) {
            for (const auto& xj : csp.neighbors.at(xi)) {
                std::vector<int> new_domain_xi;
                bool domain_changed = false;

                for (int x : csp.domains[xi]) {
                    bool support_found = false;
                    for (int y : csp.domains[xj]) {
                        if (csp.constraints(xi, x, xj, y)) {
                            last[xi][x][xj] = y;
                            support_found = true;
                            break;
                        }
                    }

                    if (support_found) {
                        new_domain_xi.push_back(x);
                    } else {
                        domain_changed = true;
                    }
                }

                if (domain_changed) {
                    csp.domains[xi] = new_domain_xi;
                    for (const auto& xk : csp.neighbors.at(xi)) {
                        push_queue({xk, xi});
                    }
                }
                
                if (csp.domains[xi].empty()) {
                    return false;
                }
            }
        }
    }

    // Phase de propagation
    while (!q.empty()) {
        auto arc = q.front();
        std::string xi = arc.first;
        std::string xj = arc.second;
        q.pop();
        in_queue.erase(arc);

        bool revised = false;
        std::vector<int> new_domain_xi;

        for (int x : csp.domains[xi]) {
            int last_y = last[xi][x][xj];
            
            if (last_y == -1 || !contains(csp.domains[xj], last_y)) {
                bool support_found = false;
                for (int y : csp.domains[xj]) {
                    if (last_y == -1 || y > last_y) {
                        if (csp.constraints(xi, x, xj, y)) {
                            last[xi][x][xj] = y;
                            support_found = true;
                            break;
                        }
                    }
                }

                if (support_found) {
                    new_domain_xi.push_back(x);
                } else {
                    revised = true;
                }
            } else {
                new_domain_xi.push_back(x);
            }
        }

        if (revised) {
            csp.domains[xi] = new_domain_xi;
            if (csp.domains[xi].empty()) {
                return false;
            }

            for (const auto& xk : csp.neighbors.at(xi)) {
                if (xk != xj) {
                    push_queue({xk, xi});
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

    std::cout << "\nExécution de l'algorithme AC-2001..." << std::endl;
    bool is_consistent = filtrageAc2001(csp);

    std::cout << "\nConsistant : " << (is_consistent ? "True" : "False") << std::endl;
    std::cout << "Domaines après AC-2001 :" << std::endl;
    for (const auto& v : csp.variables) {
        std::cout << "  " << v << ": [";
        for (size_t i = 0; i < csp.domains[v].size(); ++i) {
            std::cout << csp.domains[v][i] << (i + 1 < csp.domains[v].size() ? ", " : "");
        }
        std::cout << "]" << std::endl;
    }

    return 0;
}

import java.util.*;
import javax.swing.SwingUtilities;

public class GraphTraversal {
    static class Graph {
        final List<List<Integer>> adj = new ArrayList<>();
        int edges;
        Graph(int n) {
            for (int i = 0; i < n; i++) adj.add(new ArrayList<>());
        }
        void addEdge(int u, int v) {
            // Grafi është i paorientuar. Secila brinjë ruhet në të dy listat.
            adj.get(u).add(v);
            adj.get(v).add(u);
            edges++;
        }
    }

    static class Result {
        final List<Integer> order = new ArrayList<>();
        final int[] parent, distance;
        long scans;
        Result(int n) {
            parent = new int[n];
            distance = new int[n];
            Arrays.fill(parent, -1);
            Arrays.fill(distance, -1);
        }
        List<Integer> path(int target) {
            List<Integer> p = new ArrayList<>();
            if (distance[target] == -1) return p;
            // Ndjekim prindërit nga caku te nisja dhe pastaj e përmbysim listën.
            for (int v = target; v != -1; v = parent[v]) p.add(v);
            Collections.reverse(p);
            return p;
        }
    }
    // Ruajmë gjendjen vetëm për animacionin e grafit të vogël.
    // Në radhë, i pari është majtas. Në stivë, maja është djathtas.
    record Step(int visited, int active, List<Integer> pending, boolean backtrack) {}

    static Result bfs(Graph g, int start) {
        return bfs(g, start, null);
    }

    // BFS e shënon kulmin sapo e fut në radhë.
    static Result bfs(Graph g, int start, List<Step> steps) {
        Result r = new Result(g.adj.size());
        Deque<Integer> q = new ArrayDeque<>();
        r.distance[start] = 0;
        q.addLast(start);
        if (steps != null) steps.add(new Step(0, -1, List.of(start), false));
        while (!q.isEmpty()) {
            int u = q.removeFirst();
            r.order.add(u);
            for (int v : g.adj.get(u)) {
                r.scans++;
                if (r.distance[v] == -1) {
                    r.parent[v] = u;
                    r.distance[v] = r.distance[u] + 1;
                    q.addLast(v);
                }
            }
            if (steps != null) steps.add(new Step(r.order.size(), u, List.copyOf(q), false));
        }
        return r;
    }
    // DFS iterativ ruan edhe pozitën e fqinjit të ardhshëm për çdo kulm.
    static class Frame {
        final int u;
        int next;
        Frame(int u) { this.u = u; }
    }
    static Result dfs(Graph g, int start) {
        return dfs(g, start, null);
    }

    static Result dfs(Graph g, int start, List<Step> steps) {
        Result r = new Result(g.adj.size());
        Deque<Frame> stack = new ArrayDeque<>();
        if (steps != null) steps.add(new Step(0, -1, List.of(), false));
        r.distance[start] = 0;
        r.order.add(start);
        stack.push(new Frame(start));
        if (steps != null) steps.add(new Step(1, start, List.of(start), false));
        while (!stack.isEmpty()) {
            Frame f = stack.peek();
            boolean backtrack = f.next == g.adj.get(f.u).size();
            if (backtrack) {
                stack.pop();
            } else {
                int v = g.adj.get(f.u).get(f.next++);
                r.scans++;
                if (r.distance[v] != -1) continue;
                r.parent[v] = f.u;
                // Te DFS kjo është thellësia në pemën e zbulimit.
                r.distance[v] = r.distance[f.u] + 1;
                r.order.add(v);
                stack.push(new Frame(v));
            }
            if (steps != null) {
                List<Integer> pending = new ArrayList<>();
                stack.descendingIterator().forEachRemaining(frame -> pending.add(frame.u));
                int active = stack.isEmpty() ? -1 : stack.peek().u;
                steps.add(new Step(r.order.size(), active, pending, backtrack));
            }
        }
        return r;
    }
    // Çdo nisje nga një kulm ende i pavizituar zbulon një komponent të ri.
    static int components(Graph g) {
        boolean[] seen = new boolean[g.adj.size()];
        int count = 0;
        Deque<Integer> q = new ArrayDeque<>();
        for (int s = 0; s < seen.length; s++) {
            if (seen[s]) continue;
            count++;
            seen[s] = true;
            q.add(s);
            while (!q.isEmpty()) {
                for (int v : g.adj.get(q.remove())) {
                    if (!seen[v]) {
                        seen[v] = true;
                        q.add(v);
                    }
                }
            }
        }
        return count;
    }
    static Graph example() {
        Graph g = new Graph(7);
        for (int[] e : new int[][]{{0,1},{0,2},{1,3},{1,4},{3,5},{2,5},{4,5}})
            g.addEdge(e[0],e[1]);
        return g;
    }
    record Measurement(int vertices, int edges, boolean complete, int bfsVisited,
                       long bfsScans, int dfsVisited, long dfsScans) {}

    static void check(boolean ok, String test) {
        if (!ok) throw new AssertionError("Dështoi testi për " + test + ".");
    }

    static List<Measurement> experiments() {
        List<Measurement> rows = new ArrayList<>();
        Graph g = example();
        Result b = bfs(g, 0), d = dfs(g, 0);
        check(b.order.equals(List.of(0,1,2,3,4,5)), "rendin e BFS");
        check(d.order.equals(List.of(0,1,3,5,2,4)), "rendin e DFS");
        check(b.path(5).equals(List.of(0,2,5)), "rrugën e BFS");
        check(d.path(5).equals(List.of(0,1,3,5)), "rrugën e DFS");
        check(b.path(6).isEmpty() && d.path(6).isEmpty(), "kulmin e izoluar");
        check(components(g)==2 && components(new Graph(0))==0, "komponentët");
        check(bfs(new Graph(1),0).order.size()==1, "BFS me një kulm");
        check(dfs(new Graph(1),0).order.size()==1, "DFS me një kulm");
        for (int n : new int[]{10, 100, 500, 1000}) {
            for (boolean dense : new boolean[]{false, true}) {
                Graph h = new Graph(n);
                for (int i = 0; i < n - 1; i++) {
                    if (dense) {
                        for (int j = i + 1; j < n; j++) h.addEdge(i, j);
                    } else {
                        h.addEdge(i, i + 1);
                    }
                }
                b = bfs(h, 0);
                d = dfs(h, 0);
                check(b.order.size()==n && d.order.size()==n, "numrin e vizitave me " + n + " kulme");
                check(b.scans==2L*h.edges && d.scans==2L*h.edges, "inspektimet me " + n + " kulme");
                rows.add(new Measurement(n, h.edges, dense, b.order.size(), b.scans,
                        d.order.size(), d.scans));
            }
        }
        return rows;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(TraversalUI::open);
    }
}

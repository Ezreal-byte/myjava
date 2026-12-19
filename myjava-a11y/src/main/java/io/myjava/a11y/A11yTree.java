package io.myjava.a11y;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Immutable accessibility tree snapshot with O(1) ID lookup and semantic query helpers.
 */
public final class A11yTree {
    public static final A11yTree EMPTY = new A11yTree(null, -1L);

    private final A11yNode root;
    private final long focusedNodeId;
    private final Map<Long, A11yNode> byId;

    public A11yTree(A11yNode root, long focusedNodeId) {
        this.root = root;
        this.focusedNodeId = focusedNodeId;
        this.byId = new HashMap<>();
        if (root != null) {
            index(root);
        }
    }

    private void index(A11yNode node) {
        byId.put(node.id(), node);
        for (A11yNode child : node.children()) {
            index(child);
        }
    }

    public A11yNode root() { return root; }
    public long focusedNodeId() { return focusedNodeId; }
    public int nodeCount() { return byId.size(); }

    public Optional<A11yNode> findById(long id) {
        return Optional.ofNullable(byId.get(id));
    }

    public List<A11yNode> findAll(Predicate<A11yNode> predicate) {
        List<A11yNode> out = new ArrayList<>();
        if (root != null) {
            collect(root, predicate, out);
        }
        return out;
    }

    public Optional<A11yNode> findFirst(Predicate<A11yNode> predicate) {
        List<A11yNode> all = findAll(predicate);
        return all.isEmpty() ? Optional.empty() : Optional.of(all.getFirst());
    }

    private void collect(A11yNode node, Predicate<A11yNode> predicate, List<A11yNode> out) {
        if (predicate.test(node)) {
            out.add(node);
        }
        for (A11yNode child : node.children()) {
            collect(child, predicate, out);
        }
    }

    public Map<Long, A11yNode> nodeMap() {
        return Map.copyOf(byId);
    }

    public List<String> formatOutline() {
        List<String> lines = new ArrayList<>();
        if (root != null) {
            formatNode(root, 0, lines);
        }
        return lines;
    }

    private void formatNode(A11yNode node, int depth, List<String> out) {
        String indent = "  ".repeat(depth);
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append("[").append(node.role()).append("]");
        if (!node.name().isEmpty()) {
            sb.append(" \"").append(node.name()).append("\"");
        }
        if (!node.value().isEmpty()) {
            sb.append(" val=\"").append(node.value()).append("\"");
        }
        if (node.state().focused()) sb.append(" *focused*");
        if (node.state().checked()) sb.append(" [checked]");
        if (node.state().selected()) sb.append(" [selected]");
        if (node.state().disabled()) sb.append(" [disabled]");
        out.add(sb.toString());
        for (A11yNode child : node.children()) {
            formatNode(child, depth + 1, out);
        }
    }
}

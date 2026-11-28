package com.autodebug.collection;

import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

/**
 * Demonstrates the {@link Queue} interface (FIFO ordering) from Section A.
 *
 * <p>Maintains a queue of pending project paths to be scanned by AutoDebug.
 * Supports standard Queue operations: {@code offer}, {@code poll}, {@code peek},
 * and bulk operations.
 */
public class ScanJobQueue {

    private final Queue<Path> queue;

    public ScanJobQueue() {
        this.queue = new ArrayDeque<>();
    }

    public ScanJobQueue(Collection<Path> initialPaths) {
        this.queue = new ArrayDeque<>(Objects.requireNonNull(initialPaths, "initialPaths must not be null"));
    }

    /**
     * Enqueues a project path for scanning.
     *
     * @param projectPath directory path of the project to scan
     * @return true if added successfully
     */
    public synchronized boolean enqueue(Path projectPath) {
        Objects.requireNonNull(projectPath, "projectPath cannot be null");
        return queue.offer(projectPath);
    }

    /**
     * Retrieves and removes the head of the queue, or returns null if empty.
     */
    public synchronized Path dequeue() {
        return queue.poll();
    }

    /**
     * Retrieves, but does not remove, the head of the queue, or returns null if empty.
     */
    public synchronized Path peek() {
        return queue.peek();
    }

    /**
     * Returns the number of pending scan jobs in the queue.
     */
    public synchronized int size() {
        return queue.size();
    }

    /**
     * Returns true if there are no pending scan jobs.
     */
    public synchronized boolean isEmpty() {
        return queue.isEmpty();
    }

    /**
     * Checks whether the specified project is already queued.
     */
    public synchronized boolean contains(Path path) {
        return queue.contains(path);
    }

    /**
     * Clears all pending jobs and returns them as a List.
     */
    public synchronized List<Path> drainAll() {
        List<Path> drained = new ArrayList<>(queue);
        queue.clear();
        return Collections.unmodifiableList(drained);
    }

    /**
     * Returns an unmodifiable snapshot of the underlying queue elements in FIFO order.
     */
    public synchronized List<Path> toList() {
        return Collections.unmodifiableList(new ArrayList<>(queue));
    }
}


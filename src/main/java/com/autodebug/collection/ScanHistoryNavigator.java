package com.autodebug.collection;

import com.autodebug.model.BugReport;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Demonstrates the {@link ListIterator} interface from Section A.
 *
 * <p>Enables bidirectional navigation through historical {@link BugReport}s
 * with cursor position inspection, index querying, and list mutation.
 */
public class ScanHistoryNavigator implements ListIterator<BugReport> {

    private final List<BugReport> historyList;
    private final ListIterator<BugReport> delegate;

    public ScanHistoryNavigator(List<BugReport> history) {
        Objects.requireNonNull(history, "history cannot be null");
        this.historyList = new ArrayList<>(history);
        this.delegate = this.historyList.listIterator();
    }

    public ScanHistoryNavigator(List<BugReport> history, int startIndex) {
        Objects.requireNonNull(history, "history cannot be null");
        this.historyList = new ArrayList<>(history);
        this.delegate = this.historyList.listIterator(startIndex);
    }

    @Override
    public boolean hasNext() {
        return delegate.hasNext();
    }

    @Override
    public BugReport next() {
        return delegate.next();
    }

    @Override
    public boolean hasPrevious() {
        return delegate.hasPrevious();
    }

    @Override
    public BugReport previous() {
        return delegate.previous();
    }

    @Override
    public int nextIndex() {
        return delegate.nextIndex();
    }

    @Override
    public int previousIndex() {
        return delegate.previousIndex();
    }

    @Override
    public void remove() {
        delegate.remove();
    }

    @Override
    public void set(BugReport bugReport) {
        delegate.set(bugReport);
    }

    @Override
    public void add(BugReport bugReport) {
        delegate.add(bugReport);
    }

    public int totalReports() {
        return historyList.size();
    }

    public List<BugReport> getHistorySnapshot() {
        return List.copyOf(historyList);
    }
}


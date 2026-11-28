package com.autodebug.collection;

import com.autodebug.model.BugIssue;
import com.autodebug.model.BugReport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests verifying the Section A Collection Framework implementations:
 * Collection, List, Queue, Set, Map, Iterator, ListIterator, and Enumeration.
 */
class CollectionFrameworkTest {

    @Test
    @DisplayName("Queue: ScanJobQueue enqueues, polls, peeks, and drains paths in FIFO order")
    void testScanJobQueue() {
        ScanJobQueue jobQueue = new ScanJobQueue();
        assertTrue(jobQueue.isEmpty());
        assertEquals(0, jobQueue.size());

        Path p1 = Path.of("projectA");
        Path p2 = Path.of("projectB");
        Path p3 = Path.of("projectC");

        jobQueue.enqueue(p1);
        jobQueue.enqueue(p2);
        jobQueue.enqueue(p3);

        assertEquals(3, jobQueue.size());
        assertTrue(jobQueue.contains(p2));
        assertEquals(p1, jobQueue.peek());

        assertEquals(p1, jobQueue.dequeue());
        assertEquals(2, jobQueue.size());

        List<Path> remaining = jobQueue.drainAll();
        assertEquals(2, remaining.size());
        assertEquals(p2, remaining.get(0));
        assertEquals(p3, remaining.get(1));
        assertTrue(jobQueue.isEmpty());
    }

    @Test
    @DisplayName("Set: IssueSignatureSet deduplicates and identifies new issues")
    void testIssueSignatureSet() {
        IssueSignatureSet set = new IssueSignatureSet();

        BugIssue issue1 = new BugIssue(
                BugIssue.Severity.HIGH,
                BugIssue.Category.NULL_POINTER,
                "src/Main.java",
                10,
                "Null dereference on str",
                "Add null check"
        );

        BugIssue duplicateOfIssue1 = new BugIssue(
                BugIssue.Severity.HIGH,
                BugIssue.Category.NULL_POINTER,
                "src/Main.java",
                10,
                "Null dereference on str",
                "Different suggestion should still match signature"
        );

        BugIssue issue2 = new BugIssue(
                BugIssue.Severity.MEDIUM,
                BugIssue.Category.RESOURCE_LEAK,
                "src/Main.java",
                25,
                "Resource leak on stream",
                "Use try-with-resources"
        );

        assertTrue(set.add(issue1));
        assertFalse(set.add(duplicateOfIssue1)); // Duplicate rejected by Set
        assertTrue(set.contains(issue1));
        assertEquals(1, set.size());

        List<BugIssue> candidates = List.of(issue1, duplicateOfIssue1, issue2);
        List<BugIssue> newIssues = set.findNewIssues(candidates);
        assertEquals(1, newIssues.size());
        assertEquals(issue2.getId(), newIssues.get(0).getId());
    }

    @Test
    @DisplayName("Iterator: IssueFilterIterator filters bug issues by severity or category")
    void testIssueFilterIterator() {
        BugIssue critical = new BugIssue(BugIssue.Severity.CRITICAL, BugIssue.Category.COMPILATION_ERROR, "A.java", 1, "Err", "Fix");
        BugIssue low = new BugIssue(BugIssue.Severity.LOW, BugIssue.Category.STYLE, "B.java", 5, "Style", "Fix");
        BugIssue medium = new BugIssue(BugIssue.Severity.MEDIUM, BugIssue.Category.NULL_POINTER, "C.java", 12, "NPE", "Fix");

        List<BugIssue> list = List.of(critical, low, medium);

        // Filter by Severity CRITICAL
        IssueFilterIterator critIter = new IssueFilterIterator(list, BugIssue.Severity.CRITICAL);
        assertTrue(critIter.hasNext());
        assertEquals(critical.getId(), critIter.next().getId());
        assertFalse(critIter.hasNext());

        // Filter by Category NULL_POINTER
        IssueFilterIterator npeIter = new IssueFilterIterator(list, BugIssue.Category.NULL_POINTER);
        assertTrue(npeIter.hasNext());
        assertEquals(medium.getId(), npeIter.next().getId());
        assertFalse(npeIter.hasNext());
    }

    @Test
    @DisplayName("ListIterator: ScanHistoryNavigator provides bidirectional navigation and mutation")
    void testScanHistoryNavigator() {
        BugReport r1 = new BugReport("Proj1", Path.of("/tmp/proj1"));
        BugReport r2 = new BugReport("Proj2", Path.of("/tmp/proj2"));
        BugReport r3 = new BugReport("Proj3", Path.of("/tmp/proj3"));

        List<BugReport> history = new ArrayList<>(List.of(r1, r2, r3));
        ScanHistoryNavigator nav = new ScanHistoryNavigator(history);

        assertEquals(0, nav.nextIndex());
        assertTrue(nav.hasNext());
        assertEquals("Proj1", nav.next().getProjectName());
        assertEquals(1, nav.nextIndex());

        assertEquals("Proj2", nav.next().getProjectName());
        assertTrue(nav.hasPrevious());
        assertEquals("Proj2", nav.previous().getProjectName());

        // Test mutation through ListIterator
        BugReport updatedR2 = new BugReport("Proj2-Updated", Path.of("/tmp/proj2"));
        nav.next(); // move cursor past Proj2
        nav.set(updatedR2); // replace Proj2
        assertEquals("Proj2-Updated", nav.previous().getProjectName());
    }

    @Test
    @DisplayName("Enumeration: AutoDebugConfiguration enumerates configuration keys and properties")
    void testAutoDebugConfigurationEnumeration() {
        AutoDebugConfiguration config = new AutoDebugConfiguration();
        assertTrue(config.size() > 5);

        Enumeration<String> propNames = config.propertyNames();
        assertNotNull(propNames);
        int count = 0;
        boolean foundEngineVersion = false;
        while (propNames.hasMoreElements()) {
            String key = propNames.nextElement();
            if ("autodebug.engine.version".equals(key)) {
                foundEngineVersion = true;
            }
            count++;
        }
        assertTrue(count > 5);
        assertTrue(foundEngineVersion);

        Enumeration<String> keysEnum = config.getKeysEnumeration();
        assertNotNull(keysEnum);
        assertTrue(keysEnum.hasMoreElements());
    }
}


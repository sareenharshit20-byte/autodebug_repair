package com.autodebug.detector;

import com.autodebug.model.BugIssue;
import com.github.javaparser.ast.CompilationUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Abstract base class for all AST-based bug detectors.
 *
 * <p>Demonstrates key Object-Oriented Programming (OOP) concepts:
 * <ul>
 *   <li><b>Abstraction</b>: Provides an abstract foundation with common detector metadata.</li>
 *   <li><b>Encapsulation</b>: Enforces private immutable fields with protected/public accessors.</li>
 *   <li><b>Inheritance</b>: Specialized detectors extend this class to inherit identity and category mapping.</li>
 *   <li><b>Polymorphism</b>: Concrete implementations provide custom AST visitation logic.</li>
 *   <li><b>Method Overriding</b>: Implements {@link BugDetector#getName()} and {@link BugDetector#getCategory()}.</li>
 * </ul>
 */
public abstract class AbstractBugDetector implements BugDetector {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    private final String name;
    private final BugIssue.Category category;
    private boolean enabled;

    /**
     * Parameterized constructor demonstrating constructor chaining and initialization.
     *
     * @param name     the descriptive name of the detector
     * @param category the defect category targeted by this detector
     */
    protected AbstractBugDetector(String name, BugIssue.Category category) {
        this.name = Objects.requireNonNull(name, "Detector name must not be null");
        this.category = Objects.requireNonNull(category, "Detector category must not be null");
        this.enabled = true;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public BugIssue.Category getCategory() {
        return category;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Template method executing detector analysis with safety guard.
     */
    @Override
    public List<BugIssue> detect(CompilationUnit cu, String filePath) {
        if (!enabled || cu == null || filePath == null) {
            return Collections.emptyList();
        }
        return doDetect(cu, filePath);
    }

    /**
     * Subclasses override this abstract method to implement AST analysis.
     */
    protected abstract List<BugIssue> doDetect(CompilationUnit cu, String filePath);

    @Override
    public String toString() {
        return "BugDetector[" + name + ", category=" + category + ", enabled=" + enabled + "]";
    }
}


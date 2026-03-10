package com.fincobox.uiautomation;

import java.util.ArrayList;
import java.util.List;

/** Collects assertion results and mandatory failures from a single run (e.g. UI or Functional thread). */
public final class PartialReport {
    public final List<AssertionResult> results = new ArrayList<>();
    public final List<AssertionResult> mandatoryFieldFailures = new ArrayList<>();
}

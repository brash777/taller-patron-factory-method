package com.globaldocs.batch;

import com.globaldocs.model.ProcessingResult;

import java.util.Collections;
import java.util.List;

public class BatchResult {

    private final List<ProcessingResult> results;
    private final int total;
    private final int successful;
    private final int failed;

    public BatchResult(List<ProcessingResult> results) {
        this.results = Collections.unmodifiableList(results);
        this.total = results.size();
        this.successful = (int) results.stream().filter(ProcessingResult::isSuccessful).count();
        this.failed = total - successful;
    }

    public List<ProcessingResult> getResults() { return results; }
    public int getTotal() { return total; }
    public int getSuccessful() { return successful; }
    public int getFailed() { return failed; }

    public double getSuccessRate() {
        return total == 0 ? 0.0 : (successful * 100.0 / total);
    }
}

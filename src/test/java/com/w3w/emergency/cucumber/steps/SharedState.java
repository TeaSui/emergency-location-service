package com.w3w.emergency.cucumber.steps;

import org.springframework.test.web.servlet.ResultActions;

/**
 * Thread-safe shared state for passing ResultActions between step definition classes
 * within a single Cucumber scenario.
 */
public class SharedState {

    private static final ThreadLocal<ResultActions> resultActionsHolder = new ThreadLocal<>();

    public static void setResultActions(ResultActions resultActions) {
        resultActionsHolder.set(resultActions);
    }

    public static ResultActions getResultActions() {
        return resultActionsHolder.get();
    }

    public static void clear() {
        resultActionsHolder.remove();
    }
}

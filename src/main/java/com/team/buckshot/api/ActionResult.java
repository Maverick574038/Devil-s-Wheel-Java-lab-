package com.team.buckshot.api;

import java.util.Objects;

/** 一次请求的执行结果。success 表示该动作是否被执行，message 可供界面显示。 */
public final class ActionResult {
    private final boolean success;
    private final String message;

    public ActionResult(boolean success, String message) {
        this.success = success;
        this.message = Objects.requireNonNull(message, "message");
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }
}

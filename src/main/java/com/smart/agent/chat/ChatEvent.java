package com.smart.agent.chat;

import com.smart.agent.run.AgentRunStatus;
import java.util.Map;

public record ChatEvent(
        String type,
        String runId,
        long sequence,
        String traceId,
        String messageId,
        String code,
        String text,
        String toolKey,
        Map<String, Object> data) {

    public ChatEvent(String type, String runId, String traceId, String messageId, String code,
            String text, String toolKey, Map<String, Object> data) {
        this(type, runId, 0L, traceId, messageId, code, text, toolKey, data);
    }

    static ChatEvent messageStart(String runId, String traceId, String messageId) {
        return new ChatEvent("message_start", runId, traceId, messageId, null, null, null, Map.of());
    }

    static ChatEvent status(String runId, String traceId, AgentRunStatus status) {
        return new ChatEvent("status", runId, traceId, null, status.name(), null, null, Map.of());
    }

    static ChatEvent toolStart(String runId, String traceId, String toolKey) {
        return new ChatEvent("tool_start", runId, traceId, null, null, null, toolKey, Map.of());
    }

    static ChatEvent toolResult(String runId, String traceId, String toolKey) {
        return new ChatEvent("tool_result", runId, traceId, null, "SUCCEEDED", null, toolKey, Map.of());
    }

    static ChatEvent debug(String runId, String traceId, String code, Map<String, Object> data) {
        return new ChatEvent("ai_debug", runId, traceId, null, code, null, null, data);
    }

    static ChatEvent businessDataset(String runId, String traceId, String toolKey,
            com.smart.agent.tool.project.ProjectQueryResult result) {
        var columns = result.columns().stream().filter(column -> {
            String key = column.key().toLowerCase(java.util.Locale.ROOT);
            return !key.equals("id") && !key.endsWith("id") && !key.endsWith("ids");
        }).toList();
        var rows = result.rows().stream().map(source -> {
            var row = new java.util.LinkedHashMap<String, Object>();
            for (var column : columns) {
                Object value = source.get(column.key());
                if (value instanceof java.math.BigDecimal decimal) row.put(column.key(), decimal.toPlainString());
                else if (value == null || value instanceof String || value instanceof Number || value instanceof Boolean
                        || value instanceof java.time.temporal.TemporalAccessor || value instanceof java.util.Date) {
                    row.put(column.key(), value);
                }
            }
            return row;
        }).toList();
        var data = new java.util.LinkedHashMap<String, Object>();
        data.put("columns", columns);
        data.put("rows", rows);
        data.put("mode", result.mode());
        data.put("page", result.page());
        data.put("pageSize", result.pageSize());
        data.put("total", result.total());
        data.put("hasNext", result.hasNext());
        return new ChatEvent("business_dataset", runId, traceId, null, null, null, toolKey, data);
    }

    static ChatEvent citation(String runId, String traceId, Map<String, Object> data) {
        return new ChatEvent("citation", runId, traceId, null, null, null, null, Map.copyOf(data));
    }

    static ChatEvent delta(String runId, String traceId, String text) {
        return new ChatEvent("message_delta", runId, traceId, null, null, text, null, Map.of());
    }

    static ChatEvent clarification(String runId, String traceId, Map<String, Object> data) {
        return new ChatEvent("clarification", runId, traceId, null, "NEEDS_CLARIFICATION",
                null, null, Map.copyOf(data));
    }

    static ChatEvent messageEnd(String runId, String traceId, String messageId) {
        return new ChatEvent("message_end", runId, traceId, messageId, null, null, null, Map.of());
    }

    static ChatEvent error(String runId, String traceId, String code) {
        return error(runId, traceId, code, AgentErrorMessageCatalog.message(code, false));
    }

    static ChatEvent error(String runId, String traceId, String code, String text) {
        return new ChatEvent("error", runId, traceId, null, code, text, null, Map.of());
    }
}

package com.performance.engine;

/**
 * 执行引擎异常类
 * 用于处理执行引擎相关的异常情况
 */
public class ExecutionException extends Exception {
    
    private static final long serialVersionUID = 1L;
    
    private final String errorCode;
    private final String executionId;
    
    /**
     * 构造函数
     */
    public ExecutionException(String message) {
        super(message);
        this.errorCode = null;
        this.executionId = null;
    }
    
    /**
     * 构造函数
     */
    public ExecutionException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = null;
        this.executionId = null;
    }
    
    /**
     * 构造函数
     */
    public ExecutionException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.executionId = null;
    }
    
    /**
     * 构造函数
     */
    public ExecutionException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.executionId = null;
    }
    
    /**
     * 构造函数
     */
    public ExecutionException(String errorCode, String message, String executionId) {
        super(message);
        this.errorCode = errorCode;
        this.executionId = executionId;
    }
    
    /**
     * 构造函数
     */
    public ExecutionException(String errorCode, String message, String executionId, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.executionId = executionId;
    }
    
    /**
     * 获取错误代码
     */
    public String getErrorCode() {
        return errorCode;
    }
    
    /**
     * 获取执行ID
     */
    public String getExecutionId() {
        return executionId;
    }
    
    /**
     * 获取详细错误信息
     */
    public String getDetailedMessage() {
        StringBuilder sb = new StringBuilder();
        
        if (errorCode != null) {
            sb.append("[").append(errorCode).append("] ");
        }
        
        if (executionId != null) {
            sb.append("(ExecutionId: ").append(executionId).append(") ");
        }
        
        sb.append(getMessage());
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return getClass().getSimpleName() + ": " + getDetailedMessage();
    }
}
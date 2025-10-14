package com.performance.model;

/**
 * 通知方式枚举类
 */
public enum NotificationMethod {
    
    EMAIL("Email", "邮件通知"),
    SMS("SMS", "短信通知"),
    WEBHOOK("Webhook", "Webhook通知"),
    SLACK("Slack", "Slack通知"),
    DINGTALK("DingTalk", "钉钉通知"),
    WECHAT("WeChat", "微信通知"),
    PHONE("Phone", "电话通知"),
    IN_APP("In-App", "应用内通知"),
    NONE("None", "不通知");
    
    private final String name;
    private final String description;
    
    NotificationMethod(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    @Override
    public String toString() {
        return name;
    }
}






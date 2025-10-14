package com.performance.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.lang.management.OperatingSystemMXBean;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.Instant;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 指标工具类
 * 用于辅助处理指标收集和转换的工作
 */
public class MetricUtils {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricUtils.class);
    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
    
    // 系统相关MXBean
    private static final OperatingSystemMXBean OS_MX_BEAN = ManagementFactory.getOperatingSystemMXBean();
    private static final MemoryMXBean MEMORY_MX_BEAN = ManagementFactory.getMemoryMXBean();
    
    // 节点ID缓存
    private static final AtomicLong NODE_ID_COUNTER = new AtomicLong(0);
    private static String cachedNodeId = null;
    
    /**
     * 生成唯一的节点ID
     * @return 节点ID
     */
    public static String generateNodeId() {
        if (cachedNodeId != null) {
            return cachedNodeId;
        }
        
        try {
            // 尝试使用主机名和MAC地址组合生成
            String hostname = InetAddress.getLocalHost().getHostName();
            String macAddress = getMacAddress();
            
            if (macAddress != null) {
                cachedNodeId = hostname + "-" + macAddress.substring(0, 12).replace(":", "");
            } else {
                cachedNodeId = hostname + "-" + System.currentTimeMillis() + "-" + NODE_ID_COUNTER.incrementAndGet();
            }
            
            return cachedNodeId;
        } catch (UnknownHostException e) {
            logger.error("Failed to get hostname: {}", e.getMessage());
            cachedNodeId = "node-" + System.currentTimeMillis() + "-" + NODE_ID_COUNTER.incrementAndGet();
            return cachedNodeId;
        }
    }
    
    /**
     * 获取MAC地址
     * @return MAC地址
     */
    private static String getMacAddress() {
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface network = networkInterfaces.nextElement();
                if (network.isLoopback() || !network.isUp()) {
                    continue;
                }
                byte[] mac = network.getHardwareAddress();
                if (mac != null && mac.length > 0) {
                    StringBuilder sb = new StringBuilder();
                    for (byte b : mac) {
                        sb.append(String.format("%02X:", b));
                    }
                    return sb.substring(0, sb.length() - 1);
                }
            }
        } catch (SocketException e) {
            logger.error("Failed to get MAC address: {}", e.getMessage());
        }
        return null;
    }
    
    /**
     * 收集节点资源指标
     * @param nodeId 节点ID
     * @return 节点资源指标对象
     */
    public static Map<String, Object> collectNodeResourceMetric(String nodeId) {
        Map<String, Object> metric = new HashMap<>();
        metric.put("nodeId", nodeId);
        metric.put("timestamp", System.currentTimeMillis());
        
        // 初始化指标映射
        Map<String, Double> metricsMap = new HashMap<>();
        
        // 收集CPU使用率
        try {
            double cpuUsage = getSystemCpuLoad();
            metricsMap.put("cpuUsage", cpuUsage);
            metric.put("metricName", "cpu.usage");
            metric.put("metricValue", cpuUsage);
        } catch (Exception e) {
            logger.warn("Failed to collect CPU usage: {}", e.getMessage());
        }
        
        // 收集内存信息
        try {
            MemoryUsage heapMemoryUsage = MEMORY_MX_BEAN.getHeapMemoryUsage();
            long heapUsedMB = heapMemoryUsage.getUsed() / 1024 / 1024; // MB
            long heapMaxMB = heapMemoryUsage.getMax() / 1024 / 1024; // MB
            metricsMap.put("heapMemoryUsed", (double) heapUsedMB);
            metricsMap.put("heapMemoryMax", (double) heapMaxMB);
            
            metric.put("heapMemoryUsed", heapUsedMB);
            metric.put("heapMemoryMax", heapMaxMB);
            
            MemoryUsage nonHeapMemoryUsage = MEMORY_MX_BEAN.getNonHeapMemoryUsage();
            long nonHeapUsedMB = nonHeapMemoryUsage.getUsed() / 1024 / 1024; // MB
            metricsMap.put("nonHeapMemoryUsed", (double) nonHeapUsedMB);
            metric.put("nonHeapMemoryUsed", nonHeapUsedMB);
        } catch (Exception e) {
            logger.warn("Failed to collect memory usage: {}", e.getMessage());
        }
        
        // 收集磁盘信息
        try {
            File file = new File(".");
            long totalSpace = file.getTotalSpace() / 1024 / 1024 / 1024; // GB
            long freeSpace = file.getFreeSpace() / 1024 / 1024 / 1024; // GB
            long usedSpace = totalSpace - freeSpace;
            metricsMap.put("diskTotal", (double) totalSpace);
            metricsMap.put("diskFree", (double) freeSpace);
            metricsMap.put("diskUsed", (double) usedSpace);
            
            metric.put("diskTotal", totalSpace);
            metric.put("diskFree", freeSpace);
            metric.put("diskUsed", usedSpace);
        } catch (Exception e) {
            logger.warn("Failed to collect disk information: {}", e.getMessage());
        }
        
        // 收集系统负载信息
        try {
            String osName = OS_MX_BEAN.getName();
            String osVersion = OS_MX_BEAN.getVersion();
            int availableProcessors = OS_MX_BEAN.getAvailableProcessors();
            
            metricsMap.put("availableProcessors", (double) availableProcessors);
            
            metric.put("osName", osName);
            metric.put("osVersion", osVersion);
            metric.put("availableProcessors", availableProcessors);
        } catch (Exception e) {
            logger.warn("Failed to collect OS information: {}", e.getMessage());
        }
        
        // 设置指标映射
        metric.put("metrics", metricsMap);
        
        return metric;
    }
    
    /**
     * 获取系统CPU负载
     * @return CPU负载百分比
     */
    private static double getSystemCpuLoad() {
        try {
            // 尝试使用扩展的操作系统MXBean获取CPU负载
            if (OS_MX_BEAN instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sunOsMxBean = 
                        (com.sun.management.OperatingSystemMXBean) OS_MX_BEAN;
                return Double.parseDouble(DECIMAL_FORMAT.format(sunOsMxBean.getSystemCpuLoad() * 100));
            }
            return -1.0; // 不支持获取CPU负载
        } catch (Exception e) {
            logger.warn("Failed to get CPU load: {}", e.getMessage());
            return -1.0;
        }
    }
    
    /**
     * 格式化时间戳为可读时间
     * @param timestamp 时间戳
     * @return 格式化后的时间字符串
     */
    public static String formatTimestamp(long timestamp) {
        synchronized (DATE_FORMAT) {
            return DATE_FORMAT.format(new Date(timestamp));
        }
    }
    
    /**
     * 验证指标数据
     * @param metric 指标对象
     * @return 是否有效
     */
    public static boolean validateMetric(com.performance.model.PerformanceMetric metric) {
        if (metric == null) {
            return false;
        }
        
        if (metric.getNodeId() == null || metric.getNodeId().trim().isEmpty()) {
            logger.warn("Invalid metric: missing nodeId");
            return false;
        }
        
        if (metric.getMetricName() == null || metric.getMetricName().trim().isEmpty()) {
            logger.warn("Invalid metric: missing metricName");
            return false;
        }
        
        if (metric.getTimestamp() == null) {
            logger.warn("Invalid metric: invalid timestamp");
            return false;
        }
        
        if (metric.getMetricValue() == null || metric.getMetricValue() < 0) {
            logger.warn("Invalid metric: negative metricValue");
            return false;
        }
        
        return true;
    }
}
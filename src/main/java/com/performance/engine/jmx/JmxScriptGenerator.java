package com.performance.engine.jmx;

import com.performance.model.ScenarioConfig;
import com.performance.model.ScenarioStep;
import com.performance.model.ScenarioStep.StepType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * JMX脚本生成器
 * 根据场景配置和步骤自动生成JMeter测试脚本
 */
@Component
public class JmxScriptGenerator {
    
    private static final Logger logger = LoggerFactory.getLogger(JmxScriptGenerator.class);
    
    /**
     * 根据场景配置生成JMX脚本
     * 
     * @param scenarioConfig 场景配置
     * @param steps 场景步骤列表
     * @return JMX脚本内容
     */
    public String generateJmxScript(ScenarioConfig scenarioConfig, List<ScenarioStep> steps) {
        logger.info("Generating JMX script for scenario config: {}", scenarioConfig.getName());
        
        StringBuilder script = new StringBuilder();
        
        // 添加XML头部
        script.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        script.append("<jmeterTestPlan version=\"1.2\" properties=\"5.0\" jmeter=\"5.6.3\">\n");
        script.append("  <hashTree>\n");
        
        // 添加测试计划
        appendTestPlan(script, scenarioConfig);
        
        // 添加线程组
        appendThreadGroup(script, scenarioConfig);
        
        // 添加测试步骤
        appendTestSteps(script, steps);
        
        // 结束标签
        script.append("      </hashTree>\n");
        script.append("    </hashTree>\n");
        script.append("  </hashTree>\n");
        script.append("</jmeterTestPlan>\n");
        
        logger.debug("Generated JMX script with {} characters", script.length());
        return script.toString();
    }
    
    /**
     * 添加测试计划
     */
    private void appendTestPlan(StringBuilder script, ScenarioConfig scenarioConfig) {
        script.append("    <TestPlan guiclass=\"TestPlanGui\" testclass=\"TestPlan\" testname=\"")
              .append(escapeXml(scenarioConfig.getName()))
              .append("\" enabled=\"true\">\n");
        script.append("      <stringProp name=\"TestPlan.comments\">")
              .append(escapeXml(scenarioConfig.getDescription() != null ? scenarioConfig.getDescription() : ""))
              .append("</stringProp>\n");
        script.append("      <boolProp name=\"TestPlan.functional_mode\">false</boolProp>\n");
        script.append("      <boolProp name=\"TestPlan.serialize_threadgroups\">false</boolProp>\n");
        script.append("      <elementProp name=\"TestPlan.user_defined_variables\" elementType=\"Arguments\" guiclass=\"ArgumentsPanel\" testclass=\"Arguments\" testname=\"用户定义的变量\" enabled=\"true\">\n");
        script.append("        <collectionProp name=\"Arguments.arguments\"/>\n");
        script.append("      </elementProp>\n");
        script.append("      <stringProp name=\"TestPlan.user_define_classpath\"></stringProp>\n");
        script.append("    </TestPlan>\n");
        script.append("    <hashTree>\n");
    }
    
    /**
     * 添加线程组
     */
    private void appendThreadGroup(StringBuilder script, ScenarioConfig scenarioConfig) {
        script.append("      <ThreadGroup guiclass=\"ThreadGroupGui\" testclass=\"ThreadGroup\" testname=\"线程组 - ")
              .append(escapeXml(scenarioConfig.getName()))
              .append("\" enabled=\"true\">\n");
        script.append("        <stringProp name=\"ThreadGroup.on_sample_error\">continue</stringProp>\n");
        script.append("        <elementProp name=\"ThreadGroup.main_controller\" elementType=\"LoopController\" guiclass=\"LoopControlPanel\" testclass=\"LoopController\" testname=\"循环控制器\" enabled=\"true\">\n");
        script.append("          <boolProp name=\"LoopController.continue_forever\">false</boolProp>\n");
        script.append("          <stringProp name=\"LoopController.loops\">1</stringProp>\n");
        script.append("        </elementProp>\n");
        script.append("        <stringProp name=\"ThreadGroup.num_threads\">")
              .append(scenarioConfig.getConcurrentUsers() != null ? scenarioConfig.getConcurrentUsers() : 1)
              .append("</stringProp>\n");
        script.append("        <stringProp name=\"ThreadGroup.ramp_time\">")
              .append(scenarioConfig.getRampUpMinutes() != null ? scenarioConfig.getRampUpMinutes() * 60 : 60)
              .append("</stringProp>\n");
        script.append("        <boolProp name=\"ThreadGroup.scheduler\">true</boolProp>\n");
        script.append("        <stringProp name=\"ThreadGroup.duration\">")
              .append(scenarioConfig.getDurationMinutes() != null ? scenarioConfig.getDurationMinutes() * 60 : 300)
              .append("</stringProp>\n");
        script.append("        <stringProp name=\"ThreadGroup.delay\"></stringProp>\n");
        script.append("        <boolProp name=\"ThreadGroup.same_user_on_next_iteration\">true</boolProp>\n");
        script.append("      </ThreadGroup>\n");
        script.append("      <hashTree>\n");
    }
    
    /**
     * 添加测试步骤
     */
    private void appendTestSteps(StringBuilder script, List<ScenarioStep> steps) {
        for (ScenarioStep step : steps) {
            if (step.getStatus() != null && step.getStatus().name().equals("ACTIVE")) {
                appendStep(script, step);
            }
        }
    }
    
    /**
     * 添加单个步骤
     */
    private void appendStep(StringBuilder script, ScenarioStep step) {
        switch (step.getType()) {
            case HTTP_REQUEST:
                appendHttpRequest(script, step);
                break;
            case WAIT:
                appendWait(script, step);
                break;
            default:
                // 对于不支持的步骤类型，添加一个简单的HTTP请求作为占位符
                appendPlaceholderRequest(script, step);
                break;
        }
    }
    
    /**
     * 添加HTTP请求
     */
    private void appendHttpRequest(StringBuilder script, ScenarioStep step) {
        String stepName = step.getName() != null ? step.getName() : "HTTP请求";
        script.append("        <HTTPSamplerProxy guiclass=\"HttpTestSampleGui\" testclass=\"HTTPSamplerProxy\" testname=\"")
              .append(escapeXml(stepName))
              .append("\" enabled=\"true\">\n");
        
        // 添加参数
        script.append("          <elementProp name=\"HTTPsampler.Arguments\" elementType=\"Arguments\" guiclass=\"HTTPArgumentsPanel\" testclass=\"Arguments\" testname=\"用户定义的变量\" enabled=\"true\">\n");
        script.append("            <collectionProp name=\"Arguments.arguments\">\n");
        
        // 添加查询参数
        if (step.getQueryParameters() != null && !step.getQueryParameters().isEmpty()) {
            appendQueryParameters(script, step.getQueryParameters());
        }
        
        script.append("            </collectionProp>\n");
        script.append("          </elementProp>\n");
        
        // 设置请求URL相关属性
        if (step.getRequestUrl() != null && !step.getRequestUrl().isEmpty()) {
            String url = step.getRequestUrl();
            if (url.startsWith("http://") || url.startsWith("https://")) {
                // 完整URL
                String protocol = url.startsWith("https://") ? "https" : "http";
                String domain = extractDomain(url);
                String path = extractPath(url);
                String port = extractPort(url);
                
                script.append("          <stringProp name=\"HTTPSampler.protocol\">").append(protocol).append("</stringProp>\n");
                script.append("          <stringProp name=\"HTTPSampler.domain\">").append(escapeXml(domain)).append("</stringProp>\n");
                if (port != null && !port.isEmpty()) {
                    script.append("          <stringProp name=\"HTTPSampler.port\">").append(port).append("</stringProp>\n");
                }
                script.append("          <stringProp name=\"HTTPSampler.path\">").append(escapeXml(path)).append("</stringProp>\n");
            } else {
                // 相对路径
                script.append("          <stringProp name=\"HTTPSampler.path\">").append(escapeXml(url)).append("</stringProp>\n");
            }
        } else {
            script.append("          <stringProp name=\"HTTPSampler.path\">/</stringProp>\n");
        }
        
        // HTTP方法
        script.append("          <stringProp name=\"HTTPSampler.method\">")
              .append(step.getHttpMethod() != null ? step.getHttpMethod() : "GET")
              .append("</stringProp>\n");
        
        // 其他HTTP请求属性
        script.append("          <boolProp name=\"HTTPSampler.follow_redirects\">true</boolProp>\n");
        script.append("          <boolProp name=\"HTTPSampler.auto_redirects\">false</boolProp>\n");
        script.append("          <boolProp name=\"HTTPSampler.use_keepalive\">true</boolProp>\n");
        script.append("          <boolProp name=\"HTTPSampler.DO_MULTIPART_POST\">false</boolProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.embedded_url_re\"></stringProp>\n");
        
        // 超时设置
        script.append("          <stringProp name=\"HTTPSampler.connect_timeout\">")
              .append(step.getTimeoutSeconds() != null ? step.getTimeoutSeconds() * 1000 : 30000)
              .append("</stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.response_timeout\">")
              .append(step.getTimeoutSeconds() != null ? step.getTimeoutSeconds() * 1000 : 30000)
              .append("</stringProp>\n");
        
        script.append("        </HTTPSamplerProxy>\n");
        script.append("        <hashTree/>\n");
    }
    
    /**
     * 添加查询参数
     */
    private void appendQueryParameters(StringBuilder script, String queryParamsJson) {
        // 简化处理，实际应用中可能需要解析JSON
        // 这里只是示例，实际实现可能需要更复杂的JSON解析
        script.append("              <!-- 查询参数需要从JSON解析 -->\n");
    }
    
    /**
     * 添加等待步骤
     */
    private void appendWait(StringBuilder script, ScenarioStep step) {
        String stepName = step.getName() != null ? step.getName() : "等待";
        int waitTime = step.getThinkTimeSeconds() != null ? step.getThinkTimeSeconds() : 1;
        
        script.append("        <TestAction guiclass=\"TestActionGui\" testclass=\"TestAction\" testname=\"")
              .append(escapeXml(stepName))
              .append("\" enabled=\"true\">\n");
        script.append("          <intProp name=\"ActionProcessor.action\">1</intProp>\n");
        script.append("          <intProp name=\"ActionProcessor.target\">0</intProp>\n");
        script.append("          <stringProp name=\"ActionProcessor.duration\">")
              .append(waitTime * 1000)
              .append("</stringProp>\n");
        script.append("        </TestAction>\n");
        script.append("        <hashTree/>\n");
    }
    
    /**
     * 添加占位符请求（用于不支持的步骤类型）
     */
    private void appendPlaceholderRequest(StringBuilder script, ScenarioStep step) {
        String stepName = step.getName() != null ? step.getName() : "占位符请求";
        script.append("        <HTTPSamplerProxy guiclass=\"HttpTestSampleGui\" testclass=\"HTTPSamplerProxy\" testname=\"")
              .append(escapeXml(stepName))
              .append(" (占位符)\" enabled=\"true\">\n");
        script.append("          <stringProp name=\"HTTPSampler.path\">/</stringProp>\n");
        script.append("          <stringProp name=\"HTTPSampler.method\">GET</stringProp>\n");
        script.append("        </HTTPSamplerProxy>\n");
        script.append("        <hashTree/>\n");
    }
    
    /**
     * 提取URL中的域名
     */
    private String extractDomain(String url) {
        try {
            int start = url.indexOf("://") + 3;
            int end = url.indexOf("/", start);
            if (end == -1) {
                end = url.length();
            }
            String hostPort = url.substring(start, end);
            int portIndex = hostPort.indexOf(":");
            if (portIndex != -1) {
                return hostPort.substring(0, portIndex);
            }
            return hostPort;
        } catch (Exception e) {
            return "example.com";
        }
    }
    
    /**
     * 提取URL中的路径
     */
    private String extractPath(String url) {
        try {
            int start = url.indexOf("://") + 3;
            start = url.indexOf("/", start);
            if (start == -1) {
                return "/";
            }
            return url.substring(start);
        } catch (Exception e) {
            return "/";
        }
    }
    
    /**
     * 提取URL中的端口
     */
    private String extractPort(String url) {
        try {
            int start = url.indexOf("://") + 3;
            int hostEnd = url.indexOf("/", start);
            if (hostEnd == -1) {
                hostEnd = url.length();
            }
            String hostPort = url.substring(start, hostEnd);
            int portIndex = hostPort.indexOf(":");
            if (portIndex != -1) {
                return hostPort.substring(portIndex + 1);
            }
            return "";
        } catch (Exception e) {
            return "";
        }
    }
    
    /**
     * 转义XML特殊字符
     */
    private String escapeXml(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&apos;");
    }
}
package com.mergeerp.notificationservice.service;

import com.mergeerp.notificationservice.entity.NotificationTemplate;
import com.mergeerp.notificationservice.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.StringTemplateResolver;

import java.util.Map;

/**
 * Service for rendering notification templates with variable substitution
 * Uses Thymeleaf for template processing
 * 
 * @author MergeERP Team
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TemplateRenderingService {
    
    private final TemplateEngine templateEngine;
    
    public TemplateRenderingService() {
        // Initialize Thymeleaf template engine with string resolver
        StringTemplateResolver templateResolver = new StringTemplateResolver();
        templateResolver.setTemplateMode(TemplateMode.HTML);
        templateResolver.setCacheable(false); // Disable caching for dynamic templates
        
        this.templateEngine = new TemplateEngine();
        this.templateEngine.setTemplateResolver(templateResolver);
    }
    
    /**
     * Render subject from template
     * 
     * @param template Notification template
     * @param variables Template variables
     * @return Rendered subject
     */
    public String renderSubject(NotificationTemplate template, Map<String, Object> variables) {
        try {
            log.debug("Rendering subject for template: {}", template.getTemplateCode());
            
            Context context = new Context();
            if (variables != null) {
                context.setVariables(variables);
            }
            
            String rendered = templateEngine.process(template.getSubjectTemplate(), context);
            log.debug("Subject rendered successfully");
            
            return rendered;
        } catch (Exception e) {
            log.error("Failed to render subject for template {}: {}", 
                    template.getTemplateCode(), e.getMessage(), e);
            throw new BusinessException("Failed to render notification subject: " + e.getMessage(), e);
        }
    }
    
    /**
     * Render content from template
     * 
     * @param template Notification template
     * @param variables Template variables
     * @return Rendered content
     */
    public String renderContent(NotificationTemplate template, Map<String, Object> variables) {
        try {
            log.debug("Rendering content for template: {}", template.getTemplateCode());
            
            Context context = new Context();
            if (variables != null) {
                context.setVariables(variables);
            }
            
            String rendered = templateEngine.process(template.getContentTemplate(), context);
            log.debug("Content rendered successfully");
            
            return rendered;
        } catch (Exception e) {
            log.error("Failed to render content for template {}: {}", 
                    template.getTemplateCode(), e.getMessage(), e);
            throw new BusinessException("Failed to render notification content: " + e.getMessage(), e);
        }
    }
    
    /**
     * Render both subject and content from template
     * 
     * @param template Notification template
     * @param variables Template variables
     * @return Map with "subject" and "content" keys
     */
    public Map<String, String> renderTemplate(NotificationTemplate template, Map<String, Object> variables) {
        String subject = renderSubject(template, variables);
        String content = renderContent(template, variables);
        
        return Map.of(
                "subject", subject,
                "content", content
        );
    }
    
    /**
     * Validate template syntax
     * 
     * @param templateString Template string to validate
     * @return true if valid, false otherwise
     */
    public boolean validateTemplate(String templateString) {
        try {
            Context context = new Context();
            templateEngine.process(templateString, context);
            return true;
        } catch (Exception e) {
            log.warn("Template validation failed: {}", e.getMessage());
            return false;
        }
    }
}

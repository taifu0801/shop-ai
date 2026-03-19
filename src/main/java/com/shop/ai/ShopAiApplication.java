package com.shop.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.retry.annotation.EnableRetry;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 电商AI管理系统启动类
 *
 * @author 开发者姓名
 * @version 1.0
 * @since 2024-01-01
 */
@SpringBootApplication
@EnableJpaAuditing // 启用JPA审计功能
@EnableCaching // 启用缓存支持
@EnableAsync // 启用异步处理
@EnableScheduling // 启用定时任务
@EnableRetry // 启用重试机制
public class ShopAiApplication {

    public static void main(String[] args) {
        // 打印启动banner
        printBanner();

        // 启动Spring Boot应用
        SpringApplication.run(ShopAiApplication.class, args);
    }

    /**
     * 打印启动banner
     */
    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                🛒 电商AI管理系统启动中...                ║");
        System.out.println("║                                                          ║");
        System.out.println("║  🤖 AI功能: 商品管理 | 客户服务 | 营销优化 | 数据分析     ║");
        System.out.println("║  🔐 安全系统: JWT认证 | API密钥 | 权限控制 | 限流保护     ║");
        System.out.println("║  📊 监控系统: 性能指标 | 健康检查 | 执行记录 | 统计分析    ║");
        System.out.println("║                                                          ║");
        System.out.println("║  🚀 技术栈: Spring Boot 3.x | Vue 3.x | Redis | MySQL     ║");
        System.out.println("║  📡 AI集成: OpenClaw | OpenAI | Claude API                ║");
        System.out.println("║                                                          ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }
}
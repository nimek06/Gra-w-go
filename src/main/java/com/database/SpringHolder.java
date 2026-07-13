package com.database;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.database.service.GameHistoryService;

public final class SpringHolder {
    private static ConfigurableApplicationContext context;

    private SpringHolder() {
    }

    public static synchronized void init(String[] args) {
        if (context != null) {
            return;
        }
        context = new SpringApplicationBuilder(DatabaseApp.class)
                .web(WebApplicationType.NONE)
                .run(args);
    }

    public static GameHistoryService getGameHistoryService() {
        ConfigurableApplicationContext ctx = context;
        if (ctx == null) {
            return null;
        }
        return ctx.getBean(GameHistoryService.class);
    }
}

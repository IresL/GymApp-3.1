package com.gym.gymapp;

import com.gym.gymapp.config.PersistenceConfig;
import com.gym.gymapp.config.WebConfig;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.servlet.ServletContextHandler;
import org.eclipse.jetty.servlet.ServletHolder;
import org.springframework.core.env.Environment;
import org.springframework.web.context.ContextLoaderListener;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

public class GymApplication {

	public static void main(String[] args) throws Exception {
		// 1) Spring root/web context
		AnnotationConfigWebApplicationContext ctx = new AnnotationConfigWebApplicationContext();
		ctx.register(PersistenceConfig.class, WebConfig.class);
		ctx.scan("com.gym.gymapp"); // controllers, services, repos, etc.
		ctx.refresh();

		// 2) Resolve port from properties (default 8080)
		int port = 8080;
		Environment env = ctx.getEnvironment();
		String configured = env.getProperty("server.port");
		if (configured != null && !configured.isBlank()) {
			try { port = Integer.parseInt(configured.trim()); } catch (NumberFormatException ignored) {}
		}

		// 3) Jetty server + Spring DispatcherServlet
		Server server = new Server(port);

		ServletContextHandler context = new ServletContextHandler(ServletContextHandler.SESSIONS);
		context.setContextPath("/");
		// Root context listener (so @Autowired works in MVC layer too)
		context.addEventListener(new ContextLoaderListener(ctx));

		// Spring MVC front controller
		DispatcherServlet dispatcherServlet = new DispatcherServlet(ctx);
		ServletHolder springServlet = new ServletHolder("dispatcher", dispatcherServlet);
		springServlet.setInitOrder(1);
		context.addServlet(springServlet, "/");

		server.setHandler(context);

		try {
			server.start();
			System.out.println("GymApp started on http://localhost:" + port);
			server.join(); // block
		} finally {
			server.destroy();
			ctx.close();
		}
	}
}

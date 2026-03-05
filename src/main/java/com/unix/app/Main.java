package com.unix.app;

import com.unix.app.servlets.EnrollServlet;
import com.unix.app.servlets.LoginServlet;
import com.unix.app.servlets.SemesterServlet;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;

import java.io.File;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = 8090;

        Tomcat tomcat = new Tomcat();
        tomcat.setPort(port);
        tomcat.getConnector();

        File webappDir = new File("webapps/ROOT");
        Context ctx = tomcat.addWebapp("", webappDir.getAbsolutePath());

        Tomcat.addServlet(ctx, "LoginServlet", new LoginServlet());
        ctx.addServletMappingDecoded("/login", "LoginServlet");

        Tomcat.addServlet(ctx, "SemesterServlet", new SemesterServlet());
        ctx.addServletMappingDecoded("/semester", "SemesterServlet");

        Tomcat.addServlet(ctx, "EnrollServlet", new EnrollServlet());
        ctx.addServletMappingDecoded("/enroll", "EnrollServlet");

        tomcat.start();
        System.out.println("Open: http://localhost:" + port + "/login");
        tomcat.getServer().await();
    }
}
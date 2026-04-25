package org.example.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HibernateUtil {
    private static final Logger log = LoggerFactory.getLogger(HibernateUtil.class);
    private static SessionFactory sessionFactory;

    static {
        try {
            sessionFactory = new MetadataSources(new StandardServiceRegistryBuilder().configure().build())
                    .buildMetadata().buildSessionFactory();
            log.info("Hibernate SessionFactory инициализирован");
        } catch (Exception e) {
            log.error("Ошибка инициализации Hibernate", e);
            throw new ExceptionInInitializerError(e);
        }
    }
    public static SessionFactory getSessionFactory() { return sessionFactory; }
    public static void shutdown() { if (sessionFactory != null && !sessionFactory.isClosed()) sessionFactory.close(); }
}

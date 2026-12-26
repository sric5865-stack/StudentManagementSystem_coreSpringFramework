package com.training.student.config;

import com.training.student.repository.InMemoryStudentRepository;
import com.training.student.repository.StudentRepository;
import com.training.student.service.StudentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Java-based Spring Framework configuration class.
 *
 * Key Core Spring Concepts Demonstrated Here:
 * - @Configuration: Tells Spring's IoC container that this class defines bean definitions.
 * - @Bean: Declares objects (Spring Beans) that will be created, configured, and managed
 *   by the Spring IoC container (singleton scope by default).
 * - Dependency Injection (Constructor Injection): When creating the StudentService bean,
 *   Spring automatically resolves the StudentRepository parameter and passes the
 *   managed repository bean into StudentService's constructor.
 *
 * Note: Component scanning (@ComponentScan) is intentionally omitted to avoid mixing
 * explicit @Bean registration with stereotype scanning.
 */
@Configuration
public class AppConfig {

    /**
     * Registers the StudentRepository bean backed by InMemoryStudentRepository.
     *
     * @return managed StudentRepository singleton bean
     */
    @Bean
    public StudentRepository studentRepository() {
        return new InMemoryStudentRepository();
    }

    /**
     * Registers the StudentService bean with constructor injection of StudentRepository.
     *
     * @param repository managed StudentRepository bean injected by Spring IoC
     * @return managed StudentService singleton bean
     */
    @Bean
    public StudentService studentService(StudentRepository repository) {
        return new StudentService(repository);
    }
}

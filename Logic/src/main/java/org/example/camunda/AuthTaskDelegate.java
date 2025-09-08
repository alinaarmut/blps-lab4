package org.example.camunda;

import lombok.extern.slf4j.Slf4j;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.example.config.BeanProvider;
import org.example.entity.LoginRequest;
import org.example.service.AuthService;
import org.springframework.stereotype.Component;

@Component("authTaskDelegate")
@Slf4j
public class AuthTaskDelegate implements JavaDelegate {
    private final AuthService authService;
    public AuthTaskDelegate() {
        authService = BeanProvider.getBean(AuthService.class);
    }

    @Override
    public void execute(DelegateExecution delegateExecution) throws Exception {
        String username = (String) delegateExecution.getVariable("textfield_ytk48");
        String password = (String) delegateExecution.getVariable("textfield_e6tsyc");
        System.out.println("🔹 Выполнение делегата authTask:(username) " + username);
        System.out.println("🔹 Выполнение делегата authTask:(password) " + password);

     

        try {
            var jwtResponse = authService.authenticate(new LoginRequest(username, password));
            System.out.println(jwtResponse);
            delegateExecution.setVariable("auth", true);
            delegateExecution.setVariable("token", jwtResponse.getToken());
            delegateExecution.setVariable("initiator", username);

        } catch (Exception e) {
            System.out.println("🔴 Ошибка при авторизации: " + e.getMessage());
            delegateExecution.setVariable("auth", false);
            delegateExecution.setVariable("adminMessage", e.getMessage());
        }
    }
}
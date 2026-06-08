package br.com.pessoaapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação.
 *
 * @SpringBootApplication engloba:
 *   @Configuration       → esta classe pode declarar beans
 *   @EnableAutoConfiguration → Spring configura tudo automaticamente
 *   @ComponentScan       → escaneia o pacote atual e filhos
 *
 * Conexão → Módulo 9 (Spring Boot): como a auto-configuração funciona por baixo.
 */
@SpringBootApplication
public class PessoaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PessoaApiApplication.class, args);
    }
}

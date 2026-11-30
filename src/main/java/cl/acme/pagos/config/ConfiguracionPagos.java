package cl.acme.pagos.config;

import cl.acme.pagos.cuotas.CalculadoraCuotas;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.ZoneId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfiguracionPagos {

    @Bean
    public Clock reloj(@Value("${pagos.zona-horaria:America/Santiago}") String zona) {
        return Clock.system(ZoneId.of(zona));
    }

    @Bean
    public CalculadoraCuotas calculadoraCuotas(
            @Value("${pagos.tasa-mensual:0.015}") BigDecimal tasaMensual,
            @Value("${pagos.cuotas-sin-interes:3}") int cuotasSinInteres) {
        return new CalculadoraCuotas(tasaMensual, cuotasSinInteres);
    }
}

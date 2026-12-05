package com.biblioteca.servicio_auxiliar;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class MultaController {

    @GetMapping("/api/multas/calcular")
    public Map<String, Object> calcularMulta(
            @RequestParam String seccion,
            @RequestParam(defaultValue = "1") int diasAtraso) {

        double tarifa = 20.0;

        if (seccion.equalsIgnoreCase("INFANTIL")) {
            tarifa = 5.0;
        } else if (seccion.equalsIgnoreCase("NOVELA")) {
            tarifa = 10.0;
        } else if (seccion.equalsIgnoreCase("TECNICO")) {
            tarifa = 15.0;
        }

        double total = tarifa * diasAtraso;

        Map<String, Object> respuesta = new HashMap<>();
        respuesta.put("seccion", seccion.toUpperCase());
        respuesta.put("diasAtraso", diasAtraso);
        respuesta.put("multaPorDia", tarifa);
        respuesta.put("multaTotal", total);

        return respuesta;
    }
}
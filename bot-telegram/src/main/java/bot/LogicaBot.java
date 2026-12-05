package bot;
import org.json.JSONArray;
import org.json.JSONObject;
// ============================================================
//  LogicaBot.java  ->  LA LOGICA DE TU BOT (ESTE SI ES TUYO)
//
//  Por ahora es un ECO: responde exactamente lo mismo que le
//  escribas. Sirve para comprobar que tu bot ya quedo conectado
//  y respondiendo en Telegram.
//
//  Mas adelante, este metodo responder() es donde va la logica
//  de tu integradora: pedirle los datos a tu API con ClienteApi
//  y armar la respuesta.
// ============================================================

public class LogicaBot {

    // ClienteApi ya viene listo para cuando tu API exista:
    // con el vas a pedir datos (get) y a crear (post).
    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        // ECO: devuelve el mismo mensaje que recibio.
        String texto = mensaje.trim();

        try {
            
            if (texto.equalsIgnoreCase("hola") || texto.equalsIgnoreCase("/start") || texto.equalsIgnoreCase("ayuda")) {
                return "Hola! Comandos de la biblioteca:\n"
                     + "- listar\n"
                     + "- buscar <id>\n"
                     + "- autores\n"
                     + "- agregar <titulo> | <seccion> | <autorId>\n"
                     + "- autor <nombre>";
            }

            
            if (texto.equalsIgnoreCase("listar")) {
                String json = api.get("/api/libros");
                JSONArray lista = new JSONArray(json);

                if (lista.length() == 0) {
                    return "No hay libros guardados todavia.";
                }

                String respuesta = "LISTA DE LIBROS:\n\n";
                for (int i = 0; i < lista.length(); i++) {
                    JSONObject libro = lista.getJSONObject(i);
                    respuesta = respuesta + "ID: " + libro.getInt("id") + "\n"
                              + "Titulo: " + libro.getString("titulo") + "\n"
                              + "Seccion: " + libro.getString("seccion") + "\n"
                              + "Autor: " + libro.optString("nombreAutor", "Sin autor") + "\n";

                    if (!libro.isNull("multaPorDia")) {
                        respuesta = respuesta + "Multa por dia: $" + libro.getDouble("multaPorDia") + "\n";
                    } else {
                        respuesta = respuesta + "Multa por dia: No disponible\n";
                    }
                    respuesta = respuesta + "------------------\n";
                }
                return respuesta;
            }

            
            if (texto.toLowerCase().startsWith("buscar ")) {
                String id = texto.substring(7).trim();
                String json = api.get("/api/libros/" + id);

                if (json == null) {
                    return "No existe ningun libro con el ID " + id;
                }

                JSONObject libro = new JSONObject(json);
                String respuesta = "LIBRO ENCONTRADO:\n"
                                 + "ID: " + libro.getInt("id") + "\n"
                                 + "Titulo: " + libro.getString("titulo") + "\n"
                                 + "Seccion: " + libro.getString("seccion") + "\n"
                                 + "Autor: " + libro.optString("nombreAutor", "Sin autor") + "\n";

                if (!libro.isNull("multaPorDia")) {
                    respuesta = respuesta + "Multa por dia: $" + libro.getDouble("multaPorDia");
                } else {
                    respuesta = respuesta + "Multa por dia: No disponible";
                }
                return respuesta;
            }

            
            if (texto.equalsIgnoreCase("autores")) {
                String json = api.get("/api/autores");
                JSONArray autores = new JSONArray(json);

                if (autores.length() == 0) {
                    return "No hay autores registrados.";
                }

                String respuesta = "AUTORES Y SUS LIBROS:\n\n";
                for (int i = 0; i < autores.length(); i++) {
                    JSONObject autor = autores.getJSONObject(i);
                    respuesta = respuesta + "ID " + autor.getInt("id") + ": " + autor.getString("nombre") + "\n";

                    JSONArray libros = autor.getJSONArray("libros");
                    if (libros.length() == 0) {
                        respuesta = respuesta + "  - Sin libros\n";
                    } else {
                        for (int j = 0; j < libros.length(); j++) {
                            JSONObject l = libros.getJSONObject(j);
                            respuesta = respuesta + "  - " + l.getString("titulo") + " (" + l.getString("seccion") + ")\n";
                        }
                    }
                    respuesta = respuesta + "\n";
                }
                return respuesta;
            }

           
            if (texto.toLowerCase().startsWith("autor ")) {
                String nombre = texto.substring(6).trim();
                JSONObject jsonEnviar = new JSONObject();
                jsonEnviar.put("nombre", nombre);

                int codigo = api.post("/api/autores", jsonEnviar.toString());
                if (codigo == 201) {
                    return "Autor guardado correctamente!";
                } else {
                    return "Error al guardar autor. Codigo: " + codigo;
                }
            }

            
            if (texto.toLowerCase().startsWith("agregar ")) {
                
                String datos = texto.substring(8).trim();
                String[] partes = datos.split("\\|");

                if (partes.length < 3) {
                    return "Faltan datos. Escribe asi:\nagregar Titulo | Seccion | IdDelAutor\nEjemplo: agregar El Principito | INFANTIL | 1";
                }

                JSONObject jsonEnviar = new JSONObject();
                jsonEnviar.put("titulo", partes[0].trim());
                jsonEnviar.put("seccion", partes[1].trim());
                jsonEnviar.put("autorId", Integer.parseInt(partes[2].trim()));

                int codigo = api.post("/api/libros", jsonEnviar.toString());
                if (codigo == 201) {
                    return "Libro agregado correctamente!";
                } else if (codigo == 400) {
                    return "Error 400: Revisa que los datos esten bien y que el ID del autor exista.";
                } else if (codigo == 401) {
                    return "Error 401: Usuario o contrasena incorrectos en credenciales.txt";
                } else {
                    return "No se pudo guardar. Codigo: " + codigo;
                }
            }

            return "No entendi ese comando. Escribe 'ayuda' para ver lo que puedo hacer.";

        } catch (Exception e) {
            return "Error: La API no responde o mandaste un dato mal escrito.";
        }
    }
   
}

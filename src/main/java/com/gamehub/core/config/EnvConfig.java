package com.gamehub.core.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Clase de utilidad para manejar variables de entorno y configuraciones.
 * Permite cargar variables desde el sistema o desde un archivo .env
 */
public class EnvConfig {
    private static Properties envProperties = null;
    private static final String ENV_FILE = ".env";

    /**
     * Inicializa las propiedades cargando el archivo .env si existe
     */
    private static void initProperties() {
        if (envProperties == null) {
            envProperties = new Properties();
            Path envPath = Paths.get(ENV_FILE);
            
            if (Files.exists(envPath)) {
                try (FileInputStream fis = new FileInputStream(ENV_FILE)) {
                    envProperties.load(fis);
                } catch (IOException e) {
                    System.err.println("Error al cargar el archivo .env: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Obtiene el valor de una variable de entorno o del archivo .env
     * Primero busca en las variables de entorno del sistema, luego en el archivo .env
     *
     * @param key Nombre de la variable
     * @return Valor de la variable o null si no se encuentra
     */
    public static String get(String key) {
        // Primero busca en las variables de entorno del sistema
        String value = System.getenv(key);
        
        // Si no se encuentra en las variables de entorno, busca en el archivo .env
        if (value == null || value.isEmpty()) {
            initProperties();
            value = envProperties.getProperty(key);
        }
        
        return value;
    }

    /**
     * Obtiene el valor de una variable de entorno o del archivo .env
     * Si no se encuentra, devuelve el valor por defecto proporcionado
     *
     * @param key Nombre de la variable
     * @param defaultValue Valor por defecto si la variable no existe
     * @return Valor de la variable o el valor por defecto
     */
    public static String get(String key, String defaultValue) {
        String value = get(key);
        return (value != null) ? value : defaultValue;
    }
}

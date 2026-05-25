package com.gamehub.ui;
import com.gamehub.identity.domain.User;
import com.gamehub.core.utils.ImageFormatter;
import com.gamehub.core.utils.ResourceManager;
import javax.swing.*;
import java.awt.*;

/**
 * Clase FriendsCellRender que personaliza el renderizado de células en una lista de amigos.
 * Extiende DefaultListCellRenderer.
 */
public class FriendsCellRender extends DefaultListCellRenderer {

    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        // Llama al método de la clase base para obtener el componente básico
        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

        // Hacer la celda transparente si no está seleccionada para heredar el fondo del contenedor principal
        setOpaque(isSelected);

        if (value instanceof User user) { // Verifica si el valor es un objeto User
            setText(user.getName()); // Establece el texto como el nombre del usuario
            setFont(new Font("Arial", Font.PLAIN, 15)); // Establece la fuente del texto

            // Obtiene la imagen de perfil y la ajusta a un tamaño circular específico
            Icon rawIcon = user.getProfileImage();
            if (rawIcon == null) {
                rawIcon = ResourceManager.loadHeader("defaultProfilePicThumb.jpg");
            }
            setIcon(ImageFormatter.makeCircularIcon(rawIcon, 32));
        }

        return this; // Devuelve el componente renderizado
    }
}

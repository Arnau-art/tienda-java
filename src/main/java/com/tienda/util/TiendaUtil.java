package com.tienda.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Utilidades expuestas a las plantillas Thymeleaf.
 * Se usa como #{tiendaUtil.imageUrl(...)} para resolver la URL de una foto:
 * primero busca la imagen entre las subidas (uploads/img), y si no está,
 * cae en las imágenes estáticas originales (/img).
 */
@Component("tiendaUtil")
public class TiendaUtil {

    private final Path uploadDir;

    public TiendaUtil(@Value("${tienda.upload-dir}") String uploadDir) {
        this.uploadDir = Path.of(uploadDir);
    }

    public String imageUrl(String photo) {
        if (photo == null || photo.isBlank()) {
            return "/img/product-1.png";
        }
        Path uploaded = uploadDir.resolve(photo);
        if (Files.exists(uploaded)) {
            return "/uploads/img/" + photo;
        }
        return "/img/" + photo;
    }
}

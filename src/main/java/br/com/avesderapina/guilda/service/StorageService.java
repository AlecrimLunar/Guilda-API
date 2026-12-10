package br.com.avesderapina.guilda.service;

import br.com.avesderapina.guilda.exception.BusinessRuleException;
import br.com.avesderapina.guilda.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class StorageService {

    private static final long MAX_SIZE_BYTES = 2L * 1024L * 1024L;
    private static final Map<String, String> ALLOWED_CONTENT_TYPES = Map.of(
            MediaType.IMAGE_PNG_VALUE, ".png",
            MediaType.IMAGE_JPEG_VALUE, ".jpg",
            "image/webp", ".webp"
    );

    private final Path uploadDir;

    public StorageService(@Value("${guilda.storage.upload-dir:uploads/fotos}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public String salvarFotoPerfil(Long usuarioId, MultipartFile arquivo) {
        return salvarImagem("user_" + usuarioId, arquivo);
    }

    public String salvarFotoGrupo(Long grupoId, MultipartFile arquivo) {
        return salvarImagem("grupo_" + grupoId, arquivo);
    }

    private String salvarImagem(String prefixo, MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new BusinessRuleException("Selecione uma imagem válida para enviar.");
        }
        if (arquivo.getSize() > MAX_SIZE_BYTES) {
            throw new BusinessRuleException("A imagem deve ter no máximo 2 MB.");
        }

        String contentType = arquivo.getContentType();
        String extensao = contentType == null ? null : ALLOWED_CONTENT_TYPES.get(contentType.toLowerCase());
        if (extensao == null) {
            throw new BusinessRuleException("Formato de imagem não suportado. Utilize PNG, JPEG ou WebP.");
        }

        try {
            Files.createDirectories(uploadDir);
            String filename = prefixo + "_" + UUID.randomUUID() + extensao;
            Path destino = uploadDir.resolve(filename).normalize();
            if (!destino.startsWith(uploadDir)) {
                throw new BusinessRuleException("Caminho de arquivo inválido.");
            }
            Files.copy(arquivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
            return filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível salvar a imagem.", ex);
        }
    }

    public LoadedFile carregarFotoPerfil(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new ResourceNotFoundException("Imagem não encontrada.");
        }
        try {
            Path arquivo = uploadDir.resolve(filename).normalize();
            if (!arquivo.startsWith(uploadDir) || !Files.exists(arquivo)) {
                throw new ResourceNotFoundException("Imagem não encontrada.");
            }
            Resource resource = new UrlResource(arquivo.toUri());
            String detected = Files.probeContentType(arquivo);
            MediaType mediaType = detected != null ? MediaType.parseMediaType(detected) : MediaType.APPLICATION_OCTET_STREAM;
            return new LoadedFile(resource, mediaType);
        } catch (IOException ex) {
            throw new ResourceNotFoundException("Imagem não encontrada.");
        }
    }

    public record LoadedFile(Resource resource, MediaType mediaType) {}
}

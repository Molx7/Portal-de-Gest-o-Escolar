package com.escola.service;

import com.escola.dto.AnexoDto;
import com.escola.entity.Anexo;
import com.escola.entity.CategoriaAnexo;
import com.escola.entity.Usuario;
import com.escola.exception.BadRequestException;
import com.escola.exception.ResourceNotFoundException;
import com.escola.repository.AnexoRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class ArquivoService {

    private final Path fileStorageLocation;
    private final AnexoRepository anexoRepository;

    public ArquivoService(@Value("${app.upload.dir:./uploads}") String uploadDir, AnexoRepository anexoRepository) {
        this.anexoRepository = anexoRepository;
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Nao foi possivel criar o diretorio onde os arquivos enviados serao armazenados.", ex);
        }
    }

    @Transactional
    public Anexo armazenarArquivo(MultipartFile file, CategoriaAnexo categoria, Usuario usuario) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("O arquivo enviado nao pode estar vazio.");
        }

        String nomeOriginal = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "documento");

        if (nomeOriginal.contains("..")) {
            throw new BadRequestException("O nome do arquivo contem uma sequencia de caminho invalida " + nomeOriginal);
        }

        // Validar tamanho maximo (50MB)
        if (file.getSize() > 50 * 1024 * 1024) {
            throw new BadRequestException("O tamanho do arquivo excede o limite maximo de 50MB.");
        }

        try {
            // Subdiretorio por categoria
            String categoriaFolder = categoria.name().toLowerCase();
            Path categoriaDir = this.fileStorageLocation.resolve(categoriaFolder);
            if (!Files.exists(categoriaDir)) {
                Files.createDirectories(categoriaDir);
            }

            // Gerar nome de arquivo unico
            String extensao = "";
            int extIndex = nomeOriginal.lastIndexOf('.');
            if (extIndex > 0) {
                extensao = nomeOriginal.substring(extIndex);
            }
            String nomeArquivoUnico = UUID.randomUUID().toString() + "_" + System.currentTimeMillis() + extensao;
            Path targetLocation = categoriaDir.resolve(nomeArquivoUnico);

            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            String relativePath = "uploads/" + categoriaFolder + "/" + nomeArquivoUnico;

            Anexo anexo = new Anexo();
            anexo.setNomeOriginal(nomeOriginal);
            anexo.setNomeArquivo(nomeArquivoUnico);
            anexo.setCaminho(relativePath);
            anexo.setTipoConteudo(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
            anexo.setTamanho(file.getSize());
            anexo.setCategoria(categoria);
            anexo.setDataEnvio(LocalDateTime.now());
            anexo.setEnviadoPor(usuario);

            return anexoRepository.save(anexo);
        } catch (IOException ex) {
            throw new RuntimeException("Nao foi possivel armazenar o arquivo " + nomeOriginal + ". Tente novamente!", ex);
        }
    }

    public Resource carregarArquivoComoRecurso(Long anexoId) {
        Anexo anexo = anexoRepository.findById(anexoId)
                .orElseThrow(() -> new ResourceNotFoundException("Arquivo nao encontrado com id: " + anexoId));

        try {
            Path filePath = Paths.get(anexo.getCaminho()).toAbsolutePath().normalize();
            if (!Files.exists(filePath)) {
                filePath = this.fileStorageLocation.resolve(anexo.getCategoria().name().toLowerCase()).resolve(anexo.getNomeArquivo());
            }
            if (!Files.exists(filePath)) {
                filePath = Paths.get("backend").resolve(anexo.getCaminho()).toAbsolutePath().normalize();
            }
            if (!Files.exists(filePath)) {
                filePath = Paths.get("..", "backend").resolve(anexo.getCaminho()).toAbsolutePath().normalize();
            }

            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("Arquivo fisico nao encontrado no servidor: " + anexo.getNomeOriginal());
            }
        } catch (MalformedURLException ex) {
            throw new ResourceNotFoundException("Arquivo nao encontrado com id: " + anexoId);
        }
    }

    public Anexo buscarPorId(Long anexoId) {
        return anexoRepository.findById(anexoId)
                .orElseThrow(() -> new ResourceNotFoundException("Anexo nao encontrado com id: " + anexoId));
    }

    public AnexoDto toDto(Anexo anexo) {
        if (anexo == null) return null;
        AnexoDto dto = new AnexoDto();
        dto.setId(anexo.getId());
        dto.setNomeOriginal(anexo.getNomeOriginal());
        dto.setNomeArquivo(anexo.getNomeArquivo());
        dto.setTipoConteudo(anexo.getTipoConteudo());
        dto.setTamanho(anexo.getTamanho());
        dto.setCategoria(anexo.getCategoria());
        dto.setDataEnvio(anexo.getDataEnvio());
        if (anexo.getEnviadoPor() != null) {
            dto.setEnviadoPorNome(anexo.getEnviadoPor().getNome());
        }
        return dto;
    }
}
